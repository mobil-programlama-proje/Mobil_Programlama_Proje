package com.example.mobil_programlama_proje.data.remote

import com.example.mobil_programlama_proje.data.local.entity.Category
import com.example.mobil_programlama_proje.data.local.entity.ContentType
import org.json.JSONArray
import org.json.JSONObject

/** Listedeki tek bir kelime ya da cümle. */
data class ContentEntry(
    val category: Category,
    val type: ContentType,
    val english: String,
    val turkish: String
)

/** Bir sürüm numarası ve o sürümdeki bütün kayıtlar. */
data class ContentSnapshot(val version: Int, val items: List<ContentEntry>)

/** content.json biçimini okur ve yazar: {"version": N, "items": [...]} */
object ContentJson {

    fun parse(json: String): ContentSnapshot {
        val root = JSONObject(json)
        val array = root.getJSONArray("items")
        val items = (0 until array.length()).map { index ->
            val obj = array.getJSONObject(index)
            ContentEntry(
                category = Category.valueOf(obj.getString("category")),
                type = ContentType.valueOf(obj.getString("type")),
                english = obj.getString("english"),
                turkish = obj.getString("turkish")
            )
        }
        return ContentSnapshot(version = root.getInt("version"), items = items)
    }

    fun toJson(version: Int, items: List<ContentEntry>): String {
        val array = JSONArray()
        items.forEach { item ->
            array.put(
                JSONObject()
                    .put("category", item.category.name)
                    .put("type", item.type.name)
                    .put("english", item.english)
                    .put("turkish", item.turkish)
            )
        }
        return JSONObject().put("version", version).put("items", array).toString()
    }
}