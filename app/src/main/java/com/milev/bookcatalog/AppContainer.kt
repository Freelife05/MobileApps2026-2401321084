package com.milev.bookcatalog

import android.content.Context
import com.milev.bookcatalog.data.AppDatabase
import com.milev.bookcatalog.data.BookRepository

/**
 * Manual dependency injection: creates the shared objects once and hands them out.
 * Screens ask the container for a repository instead of building their own database.
 */
class AppContainer(context: Context) {

    private val database: AppDatabase by lazy { AppDatabase.create(context) }

    val bookRepository: BookRepository by lazy { BookRepository(database.bookDao()) }
}
