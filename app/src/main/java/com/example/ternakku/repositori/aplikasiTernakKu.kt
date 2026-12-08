package com.example.ternakku.repositori

import android.app.Application
import android.content.Context
import com.example.ternakku.apiservice.ApiClient
import com.example.ternakku.apiservice.SessionManager
import com.example.ternakku.apiservice.TernakApiService

interface AppContainer {
    val sessionManager: SessionManager
    val ternakRepository: TernakRepository
}

class DefaultAppContainer(context: Context) : AppContainer {
    override val sessionManager: SessionManager by lazy {
        SessionManager(context.applicationContext)
    }

    private val apiService: TernakApiService by lazy {
        ApiClient.createService(sessionManager)
    }

    override val ternakRepository: TernakRepository by lazy {
        NetworkTernakRepository(apiService, sessionManager)
    }
}

class AplikasiTernakKU : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}