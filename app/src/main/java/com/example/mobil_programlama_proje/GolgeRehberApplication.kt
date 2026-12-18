package com.example.mobil_programlama_proje

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Uygulama açılırken ilk çalışan sınıf. AppContainer'ı bir kez oluşturur;
 * ekranlar ve ViewModel'ler container'a buradan ulaşır.
 * Açılışta arka planda güncel kelime listesini de kontrol eder.
 */
class GolgeRehberApplication : Application() {

    lateinit var container: AppContainer

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
        appScope.launch { container.contentRepository.updateFromRemote() }
    }
}