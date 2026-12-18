package com.example.mobil_programlama_proje

import android.app.Application
import android.util.Log
import kotlinx.coroutines.CoroutineExceptionHandler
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

    /** Arka plan işinde beklenmedik bir hata olursa uygulama kapanmasın, sadece kayda geçsin. */
    private val exceptionHandler = CoroutineExceptionHandler { _, error ->
        Log.w("GolgeRehber", "Arka plan içerik güncellemesi başarısız oldu", error)
    }

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO + exceptionHandler)

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
        appScope.launch { container.contentRepository.updateFromRemote() }
    }
}