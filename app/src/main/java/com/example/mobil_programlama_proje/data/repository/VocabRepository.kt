package com.example.mobil_programlama_proje.data.repository

import com.example.mobil_programlama_proje.algorithm.LeitnerScheduler
import com.example.mobil_programlama_proje.algorithm.ReviewDate
import com.example.mobil_programlama_proje.data.local.dao.PlaceDao
import com.example.mobil_programlama_proje.data.local.dao.VocabDao
import com.example.mobil_programlama_proje.data.local.dao.VocabWithPlace
import com.example.mobil_programlama_proje.data.local.entity.PlaceEntity
import com.example.mobil_programlama_proje.data.local.entity.VocabEntryEntity
import com.example.mobil_programlama_proje.data.local.entity.VocabSource
import com.example.mobil_programlama_proje.data.remote.UserCloudStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/**
 * Kelime defterinin erişim noktası. Her değişiklik önce telefona (Room),
 * sonra kullanıcının bulut defterine (Firestore) yazılır.
 */
class VocabRepository(
    private val vocabDao: VocabDao,
    private val placeDao: PlaceDao,
    private val cloud: UserCloudStore
) {

    /** Bir yerde deftere eklenmiş İngilizce kelimeler (küçük harfe çevrilmiş). Ders ekranındaki ✓ için. */
    fun observeEnglishForPlace(placeId: Long): Flow<Set<String>> =
        vocabDao.observeEnglishForPlace(placeId)
            .map { list -> list.map { it.lowercase() }.toSet() }

    /**
     * Dersten bir kelimeyi deftere ekler. Leitner kuralı: yeni kelime 1. kutuya girer,
     * tekrar tarihi ertesi gündür. Aynı yerde aynı kelime zaten varsa tekrar eklemez.
     * Eklendiyse true döner.
     */
    suspend fun addFromLesson(
        english: String,
        turkish: String,
        placeId: Long?
    ): Boolean {
        if (placeId != null) {
            val alreadyAdded = vocabDao.observeEnglishForPlace(placeId).first()
                .any { it.equals(english, ignoreCase = true) }
            if (alreadyAdded) return false
        }
        val entry = VocabEntryEntity(
            english = english,
            turkish = turkish,
            placeId = placeId,
            source = VocabSource.LESSON,
            box = 1,
            nextReviewAt = ReviewDate.tomorrow(System.currentTimeMillis())
        )
        vocabDao.insert(entry)
        upload(entry)
        return true
    }

    // ---------- Defterim (E5) ----------

    /** Defterdeki bütün kelimeler, öğrenildiği yerin adıyla (en yeni en üstte). */
    fun observeNotebook(): Flow<List<VocabWithPlace>> = vocabDao.observeAllWithPlace()

    /** Defterdeki toplam kelime sayısı ("24 kelime"). */
    fun observeCount(): Flow<Int> = vocabDao.observeCount()

    /** Tekrar zamanı gelmiş kelime sayısı ("7 kelime seni bekliyor"). Ekran açıldığı ana göre hesaplanır. */
    fun observeDueCount(): Flow<Int> = vocabDao.observeDueCount(System.currentTimeMillis())

    /** Defterde kelimesi olan yerler (yer filtresi menüsü için). */
    fun observePlacesWithVocab(): Flow<List<PlaceEntity>> = vocabDao.observePlacesWithVocab()

    /**
     * Elle kelime ekler: yer yok, 1. kutu, tekrar tarihi yarın.
     * Alanlardan biri boşsa ya da kelime defterde zaten varsa eklemez ve false döner.
     */
    suspend fun addManual(english: String, turkish: String, note: String?): Boolean {
        val cleanEnglish = english.trim()
        val cleanTurkish = turkish.trim()
        if (cleanEnglish.isEmpty() || cleanTurkish.isEmpty()) return false
        if (vocabDao.countByEnglish(cleanEnglish) > 0) return false
        val entry = VocabEntryEntity(
            english = cleanEnglish,
            turkish = cleanTurkish,
            note = note?.trim()?.ifEmpty { null },
            placeId = null,
            source = VocabSource.MANUAL,
            box = 1,
            nextReviewAt = ReviewDate.tomorrow(System.currentTimeMillis())
        )
        vocabDao.insert(entry)
        upload(entry)
        return true
    }

    /**
     * Kelimenin İngilizce, Türkçe ve notunu günceller.
     * Kutu, tekrar tarihi, yer ve kaynak olduğu gibi kalır. Başarılıysa true döner.
     */
    suspend fun editEntry(id: Long, english: String, turkish: String, note: String?): Boolean {
        val cleanEnglish = english.trim()
        val cleanTurkish = turkish.trim()
        if (cleanEnglish.isEmpty() || cleanTurkish.isEmpty()) return false
        val entry = vocabDao.getById(id) ?: return false
        val updated = entry.copy(
            english = cleanEnglish,
            turkish = cleanTurkish,
            note = note?.trim()?.ifEmpty { null }
        )
        vocabDao.update(updated)

        // İngilizce değiştiyse buluttaki anahtar da değişir: eskisini sil, yenisini yaz.
        val place = placeOf(updated)
        if (UserCloudStore.vocabDocId(entry.english, place) != UserCloudStore.vocabDocId(updated.english, place)) {
            cloud.deleteVocab(entry.english, place)
        }
        cloud.saveVocab(updated, place)
        return true
    }

    /** Kelimeyi siler ve silinen kaydı döndürür. ViewModel bunu "Geri al" için saklar. */
    suspend fun deleteEntry(id: Long): VocabEntryEntity? {
        val entry = vocabDao.getById(id) ?: return null
        vocabDao.delete(entry)
        cloud.deleteVocab(entry.english, placeOf(entry))
        return entry
    }

    /** Silinen kelimeyi aynı id, kutu ve tarihlerle geri koyar ("Geri al"). */
    suspend fun restoreEntry(entry: VocabEntryEntity) {
        vocabDao.insert(entry)
        upload(entry)
    }

    // ---------- Tekrar (E6) ----------

    /** Tekrar zamanı gelmiş kelimeler, yer adıyla; en eskisi önce, en fazla [limit] tane. */
    suspend fun getDueCards(now: Long, limit: Int): List<VocabWithPlace> =
        vocabDao.getDue(now, limit)

    /**
     * Tekrar cevabını kaydeder: Leitner kuralına göre yeni kutu ve yeni tekrar tarihi.
     * Yeni kutuyu döndürür; kelime bulunamazsa null.
     */
    suspend fun applyReview(id: Long, known: Boolean): Int? {
        val entry = vocabDao.getById(id) ?: return null
        val newBox = LeitnerScheduler.nextBox(entry.box, known)
        val updated = entry.copy(
            box = newBox,
            nextReviewAt = LeitnerScheduler.nextReviewAt(System.currentTimeMillis(), newBox)
        )
        vocabDao.update(updated)
        upload(updated)
        return newBox
    }

    // ---------- Bulut ----------

    private suspend fun placeOf(entry: VocabEntryEntity): PlaceEntity? =
        entry.placeId?.let { placeDao.getById(it) }

    private suspend fun upload(entry: VocabEntryEntity) {
        cloud.saveVocab(entry, placeOf(entry))
    }
}