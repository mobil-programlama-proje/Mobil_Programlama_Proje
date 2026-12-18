package com.example.mobil_programlama_proje

import android.content.Context
import com.example.mobil_programlama_proje.data.local.AppDatabase
import com.example.mobil_programlama_proje.data.remote.ContentFirestoreClient
import com.example.mobil_programlama_proje.data.remote.ContentRemoteClient
import com.example.mobil_programlama_proje.data.remote.OverpassClient
import com.example.mobil_programlama_proje.data.remote.UserCloudStore
import com.example.mobil_programlama_proje.data.repository.AdminRepository
import com.example.mobil_programlama_proje.data.repository.ContentRepository
import com.example.mobil_programlama_proje.data.repository.PassportRepository
import com.example.mobil_programlama_proje.data.repository.PlaceRepository
import com.example.mobil_programlama_proje.data.repository.ShadowRepository
import com.example.mobil_programlama_proje.data.repository.VocabRepository
import com.example.mobil_programlama_proje.data.sync.UserDataSync
import com.example.mobil_programlama_proje.platform.LocationClient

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
    val userDataSync: UserDataSync
}

class DefaultAppContainer(context: Context) : AppContainer {
    private val database = AppDatabase.getDatabase(context)

    private val userCloudStore: UserCloudStore by lazy { UserCloudStore() }

    override val placeRepository: PlaceRepository by lazy {
        PlaceRepository(
            placeDao = database.placeDao(),
            visitDao = database.visitDao(),
            overpassClient = OverpassClient(),
            prefs = context.applicationContext.getSharedPreferences("place_cache", Context.MODE_PRIVATE),
            cloud = userCloudStore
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
        VocabRepository(
            vocabDao = database.vocabDao(),
            placeDao = database.placeDao(),
            cloud = userCloudStore
        )
    }

    override val shadowRepository: ShadowRepository by lazy {
        ShadowRepository(shadowAttemptDao = database.shadowAttemptDao())
    }

    override val adminRepository: AdminRepository by lazy {
        AdminRepository(remoteClient = ContentRemoteClient())
    }

    override val userDataSync: UserDataSync by lazy {
        UserDataSync(
            cloud = userCloudStore,
            placeDao = database.placeDao(),
            vocabDao = database.vocabDao(),
            visitDao = database.visitDao(),
            shadowAttemptDao = database.shadowAttemptDao(),
            prefs = context.applicationContext.getSharedPreferences("user_sync", Context.MODE_PRIVATE)
        )
    }
}