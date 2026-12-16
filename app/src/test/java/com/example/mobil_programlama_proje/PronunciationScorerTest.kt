package com.example.mobil_programlama_proje

import com.example.mobil_programlama_proje.algorithm.PronunciationScorer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PronunciationScorerTest {

    @Test
    fun yol_haritasi_ornegi_75_puan() {
        // Hedef 8 kelime, söylenen 6 kelime eşleşir: 6/8 = 75
        val result = PronunciationScorer.score(
            "Could I have a cup of tea, please?",
            "could I have cup of tea"
        )
        assertEquals(75, result.score)
        val missing = result.words.filter { !it.matched }.map { it.word }
        assertEquals(listOf("a", "please"), missing)
    }

    @Test
    fun birebir_ayni_cumle_100_puan() {
        val result = PronunciationScorer.score("When was this building built?", "when was this building built")
        assertEquals(100, result.score)
        assertTrue(result.words.all { it.matched })
    }

    @Test
    fun hic_eslesme_yoksa_0_puan() {
        val result = PronunciationScorer.score("Where is the museum", "banana pizza")
        assertEquals(0, result.score)
        assertFalse(result.words.any { it.matched })
    }

    @Test
    fun kisaltmalar_acilir() {
        val result = PronunciationScorer.score("I'm happy", "I am happy")
        assertEquals(100, result.score)
    }

    @Test
    fun en_yuksek_tahmin_secilir() {
        val result = PronunciationScorer.bestScore(
            "When was this building built",
            listOf("when was this build", "when was this building built", "went was")
        )
        assertEquals(100, result.score)
    }

    @Test
    fun bos_soylenen_0_puan() {
        assertEquals(0, PronunciationScorer.score("Hello there", "").score)
    }
}