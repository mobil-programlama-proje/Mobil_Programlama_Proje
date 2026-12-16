package com.example.mobil_programlama_proje.ui.review

/** Tekrar ekranının o an göstereceği her şey. Ön yüz ve arka taraf arasındaki ortak sözleşme. */
data class ReviewUiState(
    val position: Int = 0,                        // 0'dan başlar; ekranda "3 / 7"
    val total: Int = 0,                           // Bu oturumdaki kart sayısı
    val card: ReviewCardUi? = null,               // Şu anki kart; null = kart yok ya da bitti
    val isAnswerShown: Boolean = false,           // "Cevabı göster"e basıldı mı?
    val knownOutcome: ReviewOutcomeUi? = null,    // Bildim'e basarsa: "Kutu 4 · 8 gün sonra"
    val unknownOutcome: ReviewOutcomeUi? = null,  // Bilemedim'e basarsa: "Kutu 1 · yarın tekrar"
    val knownCount: Int = 0,                      // Bu oturumda bilinen kart sayısı (bitiş özeti için)
    val isFinished: Boolean = false,              // Bütün kartlar bitti → özet ekranı
    val isSpeechAvailable: Boolean = true,        // Sesli okuma yoksa 🔊 pasif
    val isLoading: Boolean = true
)

/** Tekrar edilen tek bir kelime kartı. */
data class ReviewCardUi(
    val id: Long,
    val english: String,
    val turkish: String,
    val note: String?,        // Varsa cevabın altında gösterilir
    val placeName: String?,   // "… 'nde öğrendin"; null → elle eklenmiş
    val box: Int              // Şu anki kutu (1–5)
)

/** Bir butona basılırsa kelimenin gideceği kutu ve kaç gün sonra tekrar edileceği. */
data class ReviewOutcomeUi(
    val box: Int,
    val days: Int             // 1 → "yarın", diğerleri → "N gün sonra"
)