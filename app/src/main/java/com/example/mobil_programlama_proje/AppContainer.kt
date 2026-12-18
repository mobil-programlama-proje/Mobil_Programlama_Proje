package com.example.mobil_programlama_proje

import android.content.Context
import com.example.mobil_programlama_proje.data.local.AppDatabase
import com.example.mobil_programlama_proje.data.remote.ContentRemoteClient
import com.example.mobil_programlama_proje.data.remote.OverpassClient
import com.example.mobil_programlama_proje.data.repository.AdminRepository
import com.example.mobil_programlama_proje.data.repository.ContentRepository
import com.example.mobil_programlama_proje.data.repository.PassportRepository
import com.example.mobil_programlama_proje.data.repository.PlaceRepository
import com.example.mobil_programlama_proje.data.repository.ShadowRepository
import com.example.mobil_programlama_proje.data.repository.VocabRepository
import com.example.mobil_programlama_proje.platform.LocationClient
import com.example.mobil_programlama_proje.data.remote.ContentFirestoreClient
/**
 * Uygulama bağımlılık deposu: veritabanı ve Repository'leri bir kez oluşturur,
 * ViewModel'ler ihtiyaç duydukları Repository'yi buradan alır.
 */
interface AppContainer {
    val placeRepository: PlaceRepository
    val locationClient: LocationClient
    val contentRepository: ContentRepository
    val vocabRepository: VocabRepository
    val shadowRepository: ShadowRepository
    val passportRepository: PassportRepository
    val adminRepository: AdminRepository
}

class DefaultAppContainer(context: Context) : AppContainer {
    private val database = AppDatabase.getDatabase(context)

    override val placeRepository: PlaceRepository by lazy {
        PlaceRepository(
            placeDao = database.placeDao(),
            visitDao = database.visitDao(),
            overpassClient = OverpassClient(),
            prefs = context.applicationContext.getSharedPreferences("place_cache", Context.MODE_PRIVATE)
        )
    }

    override val passportRepository: PassportRepository by lazy {
        PassportRepository(
            visitDao = database.visitDao(),
            vocabDao = database.vocabDao()
        )
    }

    override val locationClient: LocationClient by lazy {
        LocationClient(context.applicationContext)
    }

    override val contentRepository: ContentRepository by lazy {
        ContentRepository(
            contentDao = database.contentDao(),
            assets = context.applicationContext.assets,
            prefs = context.applicationContext.getSharedPreferences("content_meta", Context.MODE_PRIVATE),
            remoteClient = ContentRemoteClient(),
            firestoreClient = ContentFirestoreClient()
        )
    }

    override val vocabRepository: VocabRepository by lazy {
        VocabRepository(vocabDao = database.vocabDao())
    }

    override val shadowRepository: ShadowRepository by lazy {
        ShadowRepository(shadowAttemptDao = database.shadowAttemptDao())
    }

    override val adminRepository: AdminRepository by lazy {
        AdminRepository(remoteClient = ContentRemoteClient())
    }
}