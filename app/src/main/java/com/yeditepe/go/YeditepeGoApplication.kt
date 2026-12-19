package com.yeditepe.go

import android.app.Application
import com.yeditepe.go.data.AppContainer
import com.yeditepe.go.data.AppDataContainer

class YeditepeGoApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = AppDataContainer(this)
        container.authRepository.userId?.let(container.syncRepository::start)
    }
}
