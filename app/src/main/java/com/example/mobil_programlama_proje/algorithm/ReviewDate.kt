package com.example.mobil_programlama_proje.algorithm

/**
 * Tekrar tarihi hesabı. Yeni deftere giren kelime 1. kutuya konur
 * ve tekrar tarihi ertesi gün olur (yol haritası 7.2).
 * Android'e bağlı değildir, bu yüzden birim testi yazılabilir.
 */
object ReviewDate {
    const val ONE_DAY_MS = 24 * 60 * 60 * 1000L

    /** Verilen andan tam 24 saat sonrasını (milisaniye cinsinden) döndürür. */
    fun tomorrow(now: Long): Long = now + ONE_DAY_MS
}