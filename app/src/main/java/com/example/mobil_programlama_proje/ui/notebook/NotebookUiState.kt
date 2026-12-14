package com.example.mobil_programlama_proje.ui.notebook

import com.example.mobil_programlama_proje.data.local.entity.VocabSource

/** Defterim ekranının o an göstereceği her şey. Ön yüz ve arka taraf arasındaki ortak sözleşme. */
data class NotebookUiState(
    val totalCount: Int = 0,                               // Defterdeki toplam kelime ("24 kelime")
    val dueCount: Int = 0,                                 // Tekrarı gelen kelime ("7 kelime seni bekliyor")
    val query: String = "",                                // Arama kutusundaki metin
    val placeFilter: PlaceFilterUi? = null,                // Seçili yer filtresi, null = Tümü
    val placeOptions: List<PlaceFilterUi> = emptyList(),   // Yer filtresi menüsündeki seçenekler
    val entries: List<VocabEntryUi> = emptyList(),         // Arama ve filtreden sonra kalan kelimeler
    val expandedEntryId: Long? = null,                     // Düzenle/Sil butonları açık olan kart
    val isLoading: Boolean = true
)

/** Defterdeki tek bir kelime kartı. */
data class VocabEntryUi(
    val id: Long,
    val english: String,
    val turkish: String,
    val note: String?,
    val placeName: String?,   // null → "Yer yok"
    val source: VocabSource,  // LESSON → "Ders", HUNT → "Nesne avı", MANUAL → "Elle eklendi"
    val box: Int              // 1–5, karttaki "Kutu 2" rozeti
)

/** Yer filtresindeki bir seçenek. */
data class PlaceFilterUi(
    val placeId: Long,
    val name: String
)