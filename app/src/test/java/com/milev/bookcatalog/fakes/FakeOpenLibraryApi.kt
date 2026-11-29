package com.milev.bookcatalog.fakes

import com.milev.bookcatalog.network.OpenLibraryApi
import com.milev.bookcatalog.network.OpenLibraryBook

/** Stand-in for the Open Library API: returns [response], or throws [error] when it is set. */
class FakeOpenLibraryApi : OpenLibraryApi {

    var response: Map<String, OpenLibraryBook> = emptyMap()
    var error: Throwable? = null
    var lastBibKeys: String? = null
        private set

    override suspend fun getBooksByIsbn(
        bibKeys: String,
        format: String,
        command: String
    ): Map<String, OpenLibraryBook> {
        lastBibKeys = bibKeys
        error?.let { throw it }
        return response
    }
}
