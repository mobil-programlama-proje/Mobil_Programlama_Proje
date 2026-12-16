package com.example.mobil_programlama_proje.ui.shadow

/** Gölge çalışması ekranının o an göstereceği her şey. Ön yüz ve arka taraf arasındaki ortak sözleşme. */
data class ShadowUiState(
    val placeName: String = "",
    val sentenceIndex: Int = 0,                      // 0'dan başlar; ekranda "Cümle 1 / 5"
    val sentenceCount: Int = 0,                      // Bu yerdeki kalıp cümle sayısı
    val targetEnglish: String = "",                  // Hedef cümle: "When was this building built?"
    val targetTurkish: String = "",                  // Türkçesi: "Bu bina ne zaman yapıldı?"
    val listenState: ListenState = ListenState.IDLE, // Mikrofonun durumu
    val result: ShadowResultUi? = null,              // Son denemenin sonucu; null = henüz denenmedi
    val error: ShadowError? = null,                  // Son denemede hata olduysa
    val needsMicPermission: Boolean = false,         // Mikrofon izni yoksa true
    val isRecognitionAvailable: Boolean = true,      // Cihazda konuşma tanıma yoksa false
    val isSpeechAvailable: Boolean = true,           // Sesli okuma (Dinle) yoksa false
    val isLoading: Boolean = true
)

/** Mikrofon butonunun durumu. */
enum class ListenState {
    IDLE,       // Bekliyor: "Dokun ve cümleyi tekrar et"
    LISTENING,  // Dinliyor: kullanıcı konuşuyor
    PROCESSING  // Konuşma bitti, sonuç hesaplanıyor
}

/** Bir denemenin sonucu. */
data class ShadowResultUi(
    val score: Int,               // 0–100
    val heardText: String,        // Telefonun duyduğu: "when was this building build"
    val words: List<WordMatchUi>  // Hedef cümlenin kelimeleri, eşleşti mi?
)

/** Hedef cümledeki tek bir kelime: "When ✓" ya da "built ✗". */
data class WordMatchUi(
    val text: String,
    val matched: Boolean
)

/** Dinleme sırasında çıkabilecek hatalar. Ekran her biri için ayrı mesaj gösterir. */
enum class ShadowError {
    NO_MATCH,  // Konuşma anlaşılamadı → "Anlaşılamadı, tekrar dene"
    BUSY,      // Çok sık deneme → "Birkaç saniye bekle"
    NETWORK,   // İnternet gerekiyordu ama yok → "İnternet bağlantını kontrol et"
    OTHER      // Diğer → "Bir sorun oldu, tekrar dene"
}