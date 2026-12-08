package com.fana06.ternakku

import android.app.Application
import com.fana06.ternakku.data.local.TokenDataStore
import com.fana06.ternakku.data.remote.ApiClient
import com.fana06.ternakku.data.repository.AuthRepository
import com.fana06.ternakku.data.repository.HewanRepository

class TernakKUApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

class AppContainer(application: Application) {
    val tokenDataStore = TokenDataStore(application)
    private val apiService = ApiClient.create(tokenDataStore)
    val authRepository = AuthRepository(apiService, tokenDataStore)
    val hewanRepository = HewanRepository(apiService)
}
