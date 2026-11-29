package com.milev.bookcatalog.network

import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Open Library "Books API" (free, no API key needed).
 * Example: https://openlibrary.org/api/books?bibkeys=ISBN:9780441172719&format=json&jscmd=data
 *
 * The response is a JSON object whose key is the requested "ISBN:..." value,
 * or an empty object when the book is unknown.
 */
interface OpenLibraryApi {

    @GET("api/books")
    suspend fun getBooksByIsbn(
        @Query("bibkeys") bibKeys: String,
        @Query("format") format: String = "json",
        @Query("jscmd") command: String = "data"
    ): Map<String, OpenLibraryBook>

    companion object {
        const val BASE_URL = "https://openlibrary.org/"

        /** Builds the "bibkeys" value Open Library expects for one ISBN. */
        fun isbnKey(isbn: String) = "ISBN:$isbn"
    }
}
