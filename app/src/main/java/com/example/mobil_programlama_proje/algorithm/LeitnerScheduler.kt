package com.example.mobil_programlama_proje.algorithm

/**
 * Leitner kutu sistemi (yol haritası 7.2).
 * Bilinen kelime bir üst kutuya çıkar, bilinmeyen 1. kutuya döner.
 * Kutu ne kadar yüksekse tekrar o kadar seyrek olur: 1, 2, 4, 8, 16 gün.
 * Android'e bağlı değildir, bu yüzden birim testi yazılabilir.
 */
object LeitnerScheduler {

    const val MIN_BOX = 1
    const val MAX_BOX = 5

    /** Cevaba göre kelimenin yeni kutusu. */
    fun nextBox(currentBox: Int, known: Boolean): Int =
        if (known) (currentBox + 1).coerceIn(MIN_BOX, MAX_BOX) else MIN_BOX

    /** Bu kutudaki kelime kaç gün sonra tekrar edilir: 2^(kutu - 1). */
    fun intervalDays(box: Int): Int = 1 shl (box.coerceIn(MIN_BOX, MAX_BOX) - 1)

    /** Yeni tekrar tarihi (milisaniye). */
    fun nextReviewAt(now: Long, box: Int): Long =
        now + intervalDays(box) * ReviewDate.ONE_DAY_MS
}