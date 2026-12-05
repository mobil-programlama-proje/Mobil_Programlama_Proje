package com.example.mobil_programlama_proje.data.remote

import com.example.mobil_programlama_proje.algorithm.CategoryMapper
import com.example.mobil_programlama_proje.data.local.entity.PlaceEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * OpenStreetMap Overpass servisinden yakındaki yerleri çeker.
 * Ücretsizdir, anahtar gerektirmez. Bir sunucu cevap vermezse yedek sunucuyu dener;
 * hepsi başarısız olursa IOException fırlatır. Hatayı yakalamak Repository'nin işidir.
 */
class OverpassClient {

    suspend fun fetchNearbyPlaces(lat: Double, lon: Double, radiusMeters: Int = 1500): List<PlaceEntity> =
        withContext(Dispatchers.IO) {
            val query = buildQuery(lat, lon, radiusMeters)
            var lastError: IOException? = null
            for (endpoint in ENDPOINTS) {
                try {
                    return@withContext parse(post(endpoint, query))
                } catch (e: IOException) {
                    lastError = e // bu sunucu cevap vermedi, sıradakini dene
                }
            }
            throw lastError ?: IOException("Overpass unreachable")
        }

    // timeout ve maxsize küçük tutuldu: sunucu doluyken hafif sorgular daha kolay kabul ediliyor
    private fun buildQuery(lat: Double, lon: Double, radius: Int): String {
        val around = "(around:$radius,$lat,$lon)"
        return """
            [out:json][timeout:15][maxsize:8388608];
            (
              nwr["historic"]["name"]$around;
              nwr["tourism"~"^(attraction|museum|gallery)$"]["name"]$around;
              nwr["amenity"~"^(place_of_worship|university|college|library|cafe|restaurant|fast_food|bus_station)$"]["name"]$around;
              nwr["leisure"~"^(park|garden)$"]["name"]$around;
              nwr["public_transport"="station"]["name"]$around;
              nwr["shop"~"^(mall|books|clothes|supermarket)$"]["name"]$around;
            );
            out center 60;
        """.trimIndent()
    }

    private fun post(endpoint: String, query: String): String {
        val connection = URL(endpoint).openConnection() as HttpURLConnection
        try {
            connection.requestMethod = "POST"
            connection.connectTimeout = 15_000
            connection.readTimeout = 30_000
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            connection.setRequestProperty("User-Agent", "GolgeRehber/1.0 (university student project)")
            val body = "data=" + URLEncoder.encode(query, "UTF-8")
            connection.outputStream.use { it.write(body.toByteArray()) }

            val code = connection.responseCode
            if (code != HttpURLConnection.HTTP_OK) throw IOException("Overpass HTTP $code at $endpoint")

            val text = connection.inputStream.bufferedReader().use { it.readText() }
            if (!text.trimStart().startsWith("{")) {
                // JSON yerine hata sayfası geldi: bunu da sunucu hatası say, yedek denensin
                throw IOException(
                    "Unexpected response from $endpoint: " +
                            text.replace(Regex("<[^>]*>"), " ").replace(Regex("\\s+"), " ").trim().take(500)
                )
            }
            return text
        } finally {
            connection.disconnect()
        }
    }

    private fun parse(json: String): List<PlaceEntity> {
        val elements = JSONObject(json).getJSONArray("elements")
        val now = System.currentTimeMillis()
        val places = mutableListOf<PlaceEntity>()

        for (i in 0 until elements.length()) {
            val element = elements.getJSONObject(i)
            val tagsJson = element.optJSONObject("tags") ?: continue
            val tags = tagsJson.keys().asSequence().associateWith { tagsJson.getString(it) }

            val name = tags["name"] ?: continue
            val category = CategoryMapper.map(tags) ?: continue
            val point = if (element.has("lat")) element else element.optJSONObject("center") ?: continue

            places += PlaceEntity(
                osmId = element.getLong("id") * 10 + typeCode(element.getString("type")),
                name = name,
                category = category,
                lat = point.getDouble("lat"),
                lon = point.getDouble("lon"),
                cachedAt = now
            )
        }
        return places
    }

    // OSM'de nokta, yol ve ilişki numaraları ayrı sayılır; çakışmasın diye türü numaraya ekliyoruz
    private fun typeCode(type: String): Long = when (type) {
        "node" -> 0
        "way" -> 1
        else -> 2
    }
    companion object {
        private val ENDPOINTS = listOf(
            "https://overpass-api.de/api/interpreter",
            "https://overpass.private.coffee/api/interpreter",
            "https://maps.mail.ru/osm/tools/overpass/api/interpreter"
        )
    }
}