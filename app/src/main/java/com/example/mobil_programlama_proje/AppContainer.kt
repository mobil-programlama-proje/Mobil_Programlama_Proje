package com.example.mobil_programlama_proje

import android.content.Context
import com.example.mobil_programlama_proje.data.local.AppDatabase
import com.example.mobil_programlama_proje.data.repository.PlaceRepository

/**
 * Uygulama bağımlılık deposu: veritabanı ve Repository'leri bir kez oluşturur,
 * ViewModel'ler ihtiyaç duydukları Repository'yi buradan alır.
 * */

interface AppContainer {
    val placeRepository: PlaceRepository
}

class DefaultAppContainer(context: Context) : AppContainer {
    private val database = AppDatabase.getDatabase(context)

    override val placeRepository: PlaceRepository by lazy {
        PlaceRepository(database.placeDao(), database.visitDao())
    }
}
