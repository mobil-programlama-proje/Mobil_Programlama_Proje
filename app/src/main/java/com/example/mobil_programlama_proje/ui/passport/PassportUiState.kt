package com.example.mobil_programlama_proje.ui.passport

import com.example.mobil_programlama_proje.data.local.entity.Category

/** Pasaport ekranının o an göstereceği her şey. Ön yüz ve arka taraf arasındaki ortak sözleşme. */
data class PassportUiState(
    val visitedCount: Int = 0,               // "3 ziyaret edilen yer"
    val wordCount: Int = 0,                  // "24 öğrenilen kelime" (defterdeki toplam)
    val stamps: List<StampUi> = emptyList(), // İlk ziyaret tarihine göre, eskiden yeniye
    val isLoading: Boolean = true
)

/** Ziyaret edilmiş tek bir yerin damgası. */
data class StampUi(
    val placeId: Long,          // Dokununca bu yerin dersi açılır
    val placeName: String,
    val category: Category,     // Mühürdeki simge ve rengi için
    val firstVisitAt: Long,     // İlk ziyaret (milisaniye); ekranda "23 Ara"
    val wordCount: Int          // Bu yerde deftere eklenen kelime sayısı
)