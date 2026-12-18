package com.example.mobil_programlama_proje.data.remote

import com.example.mobil_programlama_proje.data.local.entity.Category
import com.example.mobil_programlama_proje.data.local.entity.ContentType
import org.json.JSONObject

/** suggestions.json dosyasını okur. Her öneri bir kelimedir (WORD). */
object SuggestionsJson {

    fun parse(json: String): List<ContentEntry> {
        val array = JSONObject(json).getJSONArray("items")
        val result = mutableListOf<ContentEntry>()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val category = Category.entries.firstOrNull { it.name == obj.optString("category") } ?: continue
            val english = obj.optString("english").trim()
            val turkish = obj.optString("turkish").trim()
            if (english.isEmpty() || turkish.isEmpty()) continue
            result.add(
                ContentEntry(
                    category = category,
                    type = ContentType.WORD,
                    english = english,
                    turkish = turkish
                )
            )
        }
        return result
    }
}