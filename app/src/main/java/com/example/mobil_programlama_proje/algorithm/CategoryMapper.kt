package com.example.mobil_programlama_proje.algorithm

import com.example.mobil_programlama_proje.data.local.entity.Category

/**
 * OpenStreetMap etiketlerini uygulamanın 7 kategorisinden birine çevirir.
 * Kurallar sırayla denenir, ilk eşleşen kazanır; hiçbiri uymazsa null döner.
 */
object CategoryMapper {

    fun map(tags: Map<String, String>): Category? {
        val amenity = tags["amenity"]
        val tourism = tags["tourism"]
        val leisure = tags["leisure"]
        val shop = tags["shop"]

        return when {
            tags.containsKey("historic") || tourism == "attraction" || amenity == "place_of_worship" ->
                Category.HISTORIC
            tourism == "museum" || tourism == "gallery" ->
                Category.MUSEUM
            amenity == "university" || amenity == "college" || amenity == "library" ->
                Category.CAMPUS
            amenity == "cafe" || amenity == "restaurant" || amenity == "fast_food" ->
                Category.CAFE
            leisure == "park" || leisure == "garden" ->
                Category.PARK
            amenity == "bus_station" || tags["public_transport"] == "station" ->
                Category.TRANSPORT
            shop == "mall" || shop == "books" || shop == "clothes" || shop == "supermarket" ->
                Category.SHOP
            else -> null
        }
    }
}