package com.example.mobil_programlama_proje.data.repository

import android.content.SharedPreferences
import android.content.res.AssetManager
import com.example.mobil_programlama_proje.algorithm.ContentPicker
import com.example.mobil_programlama_proje.data.local.dao.ContentDao
import com.example.mobil_programlama_proje.data.local.entity.Category
import com.example.mobil_programlama_proje.data.local.entity.ContentItemEntity
import com.example.mobil_programlama_proje.data.local.entity.ContentType
import com.example.mobil_programlama_proje.data.remote.ContentFirestoreClient
import com.example.mobil_programlama_proje.data.remote.ContentJson
import com.example.mobil_programlama_proje.data.remote.ContentRemoteClient
import com.example.mobil_programlama_proje.data.remote.ContentSnapshot
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.TimeZone

/**
 * Ders içeriğinin (kelime ve kalıp cümleler) tek erişim noktası.
 * İçerik üç yerden gelebilir, bu sırayla denenir:
 * 1. Firestore (admin panelinin yönettiği güncel liste)
 * 2. GitHub'daki content.json (yedek)
 * 3. Uygulamadaki hazır content.json (internet yokken)
 * Her listede bir sürüm numarası vardır: numara telefondakinden büyükse içerik yeniden yüklenir.
 */
class ContentRepository(
    private val contentDao: ContentDao,
    private val assets: AssetManager,
    private val prefs: SharedPreferences,
    private val remoteClient: ContentRemoteClient,
    private val firestoreClient: ContentFirestoreClient
) {

    /** Aynı anda iki işlem yüklemeye kalkarsa içerik iki kez eklenmesin. */
    private val syncMutex = Mutex()

    fun observeByCategory(category: Category): Flow<List<ContentItemEntity>> =
        contentDao.observeByCategory(category)

    /** Eski adı korunuyor, ViewModel'ler bunu çağırıyor. Artık sürüm kontrolü yapar. */
    suspend fun seedIfEmpty() = syncContent()

    /** Tablo boşsa ya da uygulamadaki dosyanın sürümü telefondakinden büyükse içeriği yükler. */
    suspend fun syncContent() {
        withContext(Dispatchers.IO) {
            syncMutex.withLock {
                val installedVersion = prefs.getInt(KEY_VERSION, 0)
                val json = assets.open(CONTENT_FILE).bufferedReader().use { it.readText() }
                val bundled = ContentJson.parse(json)
                if (bundled.version <= installedVersion && contentDao.count() > 0) return@withLock
                applyContent(bundled)
            }
        }
    }

    /**
     * İnternetten güncel listeyi alır (önce Firestore, olmazsa GitHub); sürümü telefondakinden büyükse uygular.
     * İnternet yoksa, liste bozuksa ya da eksikse sessizce hiçbir şey yapmaz.
     */
    suspend fun updateFromRemote() {
        val remote = loadRemoteContent() ?: return
        withContext(Dispatchers.IO) {
            syncMutex.withLock {
                if (remote.version > prefs.getInt(KEY_VERSION, 0)) applyContent(remote)
            }
        }
    }

    /**
     * Bir kategorinin bugünkü içeriği: havuzdan günün kelimeleri ve kalıp cümleleri.
     * Aynı gün hep aynı seçim gelir, ertesi gün değişir. Ders ve Gölge ekranları bunu kullanır.
     */
    fun observeDailyByCategory(category: Category): Flow<List<ContentItemEntity>> =
        contentDao.observeByCategory(category).map { all ->
            val now = System.currentTimeMillis()
            val day = ContentPicker.dayNumber(now, TimeZone.getDefault().getOffset(now))
            val seed = day * 31 + category.ordinal
            val words = ContentPicker.pick(all.filter { it.type == ContentType.WORD }, ContentRules.WORDS_PER_DAY, seed)
            val phrases = ContentPicker.pick(all.filter { it.type == ContentType.PHRASE }, ContentRules.PHRASES_PER_DAY, seed)
            words + phrases
        }

    /**
     * Kaynakları sırayla dener, geçerli ve eksiksiz ilk listeyi döndürür.
     * Bir kaynak çalışmazsa (internet yok, bozuk dosya, eksik kategori) sıradakine geçer.
     */
    private suspend fun loadRemoteContent(): ContentSnapshot? {
        val sources: List<suspend () -> String?> = listOf(
            { firestoreClient.fetchContentJson() },
            { remoteClient.fetchContentJson() }
        )
        for (source in sources) {
            try {
                val json = source() ?: continue
                val parsed = ContentJson.parse(json)
                if (ContentRules.isComplete(parsed.items)) return parsed
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // bu kaynak çalışmadı, sıradakini dene
            }
        }
        return null
    }

    /** Eski içeriği tek işlemde yenisiyle değiştirir ve sürümü kaydeder. Defterdeki kelimelere dokunmaz. */
    private suspend fun applyContent(content: ContentSnapshot) {
        contentDao.replaceAll(
            content.items.map {
                ContentItemEntity(
                    category = it.category,
                    type = it.type,
                    english = it.english,
                    turkish = it.turkish
                )
            }
        )
        prefs.edit().putInt(KEY_VERSION, content.version).apply()
    }

    companion object {
        private const val CONTENT_FILE = "content.json"
        private const val KEY_VERSION = "content_version"
    }
}