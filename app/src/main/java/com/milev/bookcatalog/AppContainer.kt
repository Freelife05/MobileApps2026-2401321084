package com.milev.bookcatalog

import android.content.Context
import com.milev.bookcatalog.data.AppDatabase
import com.milev.bookcatalog.data.BookRepository
import com.milev.bookcatalog.data.ThemeSettings
import com.milev.bookcatalog.network.OpenLibraryApi
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Manual dependency injection: creates the shared objects once and hands them out.
 * Screens ask the container for a repository instead of building their own database
 * or network client.
 */
class AppContainer(context: Context) {

    private val database: AppDatabase by lazy { AppDatabase.create(context) }

    private val openLibraryApi: OpenLibraryApi by lazy {
        Retrofit.Builder()
            .baseUrl(OpenLibraryApi.BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(OpenLibraryApi::class.java)
    }

    val bookRepository: BookRepository by lazy {
        BookRepository(database.bookDao(), openLibraryApi)
    }

    val themeSettings: ThemeSettings by lazy {
        ThemeSettings(context.getSharedPreferences(SETTINGS_FILE, Context.MODE_PRIVATE))
    }

    private companion object {
        const val SETTINGS_FILE = "settings"
    }
}
