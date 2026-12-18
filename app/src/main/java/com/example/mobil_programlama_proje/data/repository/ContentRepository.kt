package com.example.mobil_programlama_proje.data.repository

import android.content.SharedPreferences
import android.content.res.AssetManager
import com.example.mobil_programlama_proje.algorithm.ContentPicker
import com.example.mobil_programlama_proje.data.local.dao.ContentDao
import com.example.mobil_programlama_proje.data.local.entity.Category
import com.example.mobil_programlama_proje.data.local.entity.ContentItemEntity
import com.example.mobil_programlama_proje.data.local.entity.ContentType
import com.example.mobil_programlama_proje.data.remote.ContentRemoteClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.util.TimeZone

/**
 * Ders içeriğinin (kelime ve kalıp cümleler) tek erişim noktası.
 * İçerik iki yerden gelir: uygulamadaki content.json (hazır liste) ve internetteki güncel liste.
 * Her listede bir sürüm numarası vardır: numara telefondakinden büyükse içerik yeniden yüklenir.
 * İnternet yoksa ya da bir hata olursa hazır liste kullanılmaya devam eder.
 */
class ContentRepository(
    private val contentDao: ContentDao,
    private val assets: AssetManager,
    private val prefs: SharedPreferences,
    private val remoteClient: ContentRemoteClient
) {

    /** Aynı anda iki işlem yüklemeye kalkarsa içerik iki kez eklenmesin. */
    private val syncMutex = Mutex()

    /** İçeriğin sürümü ve kelime/cümle listesi: dosyadan okunan hali. */
    private class ParsedContent(val version: Int, val items: List<ContentItemEntity>)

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
                val bundled = parseContent(json)
                if (bundled.version <= installedVersion && contentDao.count() > 0) return@withLock
                applyContent(bundled)
            }
        }
    }

    /**
     * İnternetten güncel listeyi indirir; sürümü telefondakinden büyükse uygular.
     * İnternet yoksa, dosya bozuksa ya da liste boşsa sessizce hiçbir şey yapmaz.
     */
    suspend fun updateFromRemote() {
        try {
            val remote = parseContent(remoteClient.fetchContentJson())
            if (!isComplete(remote.items)) return   // eksik dosya gelirse eski içerik korunur
            withContext(Dispatchers.IO) {
                syncMutex.withLock {
                    if (remote.version > prefs.getInt(KEY_VERSION, 0)) applyContent(remote)
                }
            }
        } catch (e: IOException) {
            // internet yok ya da sunucu cevap vermedi: hazır liste kullanılır
        } catch (e: JSONException) {
            // dosya bozuk: eski içerik korunur
        } catch (e: IllegalArgumentException) {
            // bilinmeyen kategori ya da tür: eski içerik korunur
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
            val words = ContentPicker.pick(all.filter { it.type == ContentType.WORD }, WORDS_PER_DAY, seed)
            val phrases = ContentPicker.pick(all.filter { it.type == ContentType.PHRASE }, PHRASES_PER_DAY, seed)
            words + phrases
        }

    /** Eski içeriği tek işlemde yenisiyle değiştirir ve sürümü kaydeder. Defterdeki kelimelere dokunmaz. */
    private suspend fun applyContent(content: ParsedContent) {
        contentDao.replaceAll(content.items)
        prefs.edit().putInt(KEY_VERSION, content.version).apply()
    }
    /**
     * İnternetten gelen listenin her kategoride günlük ders için yeterli kelime ve cümlesi var mı?
     * Eksik bir dosya gelirse bir kategorinin dersi boş kalmasın diye reddedilir.
     */
    private fun isComplete(items: List<ContentItemEntity>): Boolean =
        Category.values().all { category ->
            val inCategory = items.filter { it.category == category }
            inCategory.count { it.type == ContentType.WORD } >= WORDS_PER_DAY &&
                    inCategory.count { it.type == ContentType.PHRASE } >= PHRASES_PER_DAY
        }
    private fun parseContent(json: String): ParsedContent {
        val root = JSONObject(json)
        val array = root.getJSONArray("items")
        val items = (0 until array.length()).map { index ->
            val obj = array.getJSONObject(index)
            ContentItemEntity(
                category = Category.valueOf(obj.getString("category")),
                type = ContentType.valueOf(obj.getString("type")),
                english = obj.getString("english"),
                turkish = obj.getString("turkish")
            )
        }
        return ParsedContent(version = root.getInt("version"), items = items)
    }

    companion object {
        private const val CONTENT_FILE = "content.json"
        private const val KEY_VERSION = "content_version"

        private const val WORDS_PER_DAY = 10
        private const val PHRASES_PER_DAY = 5
    }
}