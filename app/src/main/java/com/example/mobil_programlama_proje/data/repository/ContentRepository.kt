package com.example.mobil_programlama_proje.data.repository

import android.content.res.AssetManager
import com.example.mobil_programlama_proje.data.local.dao.ContentDao
import com.example.mobil_programlama_proje.data.local.entity.Category
import com.example.mobil_programlama_proje.data.local.entity.ContentItemEntity
import com.example.mobil_programlama_proje.data.local.entity.ContentType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONArray

/**
 * Ders içeriğinin (kelime ve kalıp cümleler) tek erişim noktası.
 * İçerik uygulamayla gelen content.json dosyasından ilk açılışta veritabanına yüklenir.
 */
class ContentRepository(
    private val contentDao: ContentDao,
    private val assets: AssetManager
) {

    fun observeByCategory(category: Category): Flow<List<ContentItemEntity>> =
        contentDao.observeByCategory(category)

    /** Tablo boşsa content.json'u okuyup yükler. Dolu ise hiçbir şey yapmaz. */
    suspend fun seedIfEmpty() = withContext(Dispatchers.IO) {
        if (contentDao.count() > 0) return@withContext

        val json = assets.open(CONTENT_FILE).bufferedReader().use { it.readText() }
        val array = JSONArray(json)
        val items = (0 until array.length()).map { index ->
            val obj = array.getJSONObject(index)
            ContentItemEntity(
                category = Category.valueOf(obj.getString("category")),
                type = ContentType.valueOf(obj.getString("type")),
                english = obj.getString("english"),
                turkish = obj.getString("turkish")
            )
        }
        contentDao.insertAll(items)
    }

    companion object {
        private const val CONTENT_FILE = "content.json"
    }
}