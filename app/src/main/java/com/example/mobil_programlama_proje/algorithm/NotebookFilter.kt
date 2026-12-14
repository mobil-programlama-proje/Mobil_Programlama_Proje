package com.example.mobil_programlama_proje.algorithm

import java.util.Locale

/**
 * Defterim ekranındaki arama ve yer filtresi.
 * Android'e bağlı değildir, bu yüzden birim testi yazılabilir.
 */
object NotebookFilter {

    private val TURKISH = Locale.forLanguageTag("tr-TR")

    /**
     * Arama metni kelimenin İngilizcesinde ya da Türkçesinde geçiyor mu?
     * Boş arama her kelimeyi kabul eder. Büyük/küçük harf ve i/ı farkı gözetilmez.
     */
    fun matchesQuery(english: String, turkish: String, query: String): Boolean {
        val q = normalize(query)
        if (q.isEmpty()) return true
        return normalize(english).contains(q) || normalize(turkish).contains(q)
    }

    /** Kelime seçili yere ait mi? Seçili yer yoksa (Tümü) her kelimeyi kabul eder. */
    fun matchesPlace(entryPlaceId: Long?, selectedPlaceId: Long?): Boolean =
        selectedPlaceId == null || entryPlaceId == selectedPlaceId

    /** Türkçe kurallarıyla küçük harfe çevirir, ardından ı'yı i yapar. */
    private fun normalize(text: String): String =
        text.trim().lowercase(TURKISH).replace('ı', 'i')
}