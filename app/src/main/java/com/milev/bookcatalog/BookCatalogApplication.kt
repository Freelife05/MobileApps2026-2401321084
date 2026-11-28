package com.milev.bookcatalog

import android.app.Application

/** Created once when the app process starts; owns the dependency container. */
class BookCatalogApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
