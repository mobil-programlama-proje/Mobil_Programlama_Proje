package com.example.mobil_programlama_proje

import android.app.Application

/**
 * Uygulama açılırken ilk çalışan sınıf. AppContainer'ı bir kez oluşturur;
 * ekranlar ve ViewModel'ler container'a buradan ulaşır.
 * */

class GolgeRehberApplication: Application() {

    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}