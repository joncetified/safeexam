package com.example.elearning.data

import android.content.Context
import com.example.elearning.R
import com.example.elearning.data.network.PhpApiClient

object PortalRepositoryProvider {

    @Volatile
    private var repositoryInstance: ElearningRepository? = null

    fun initialize(context: Context) {
        if (repositoryInstance != null) {
            return
        }

        synchronized(this) {
            if (repositoryInstance == null) {
                val appContext = context.applicationContext
                repositoryInstance = MysqlApiElearningRepository(
                    sessionStore = PortalSessionStore(appContext),
                    apiClient = PhpApiClient(appContext.getString(R.string.api_base_url)),
                )
            }
        }
    }

    val repository: ElearningRepository
        get() = repositoryInstance
            ?: error("PortalRepositoryProvider.initialize(context) must be called first.")
}
