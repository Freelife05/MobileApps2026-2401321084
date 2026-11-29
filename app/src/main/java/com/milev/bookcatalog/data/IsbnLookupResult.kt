package com.milev.bookcatalog.data

/** Every possible outcome of looking a book up by ISBN. */
sealed interface IsbnLookupResult {

    /** The book was found; [book] holds the details (not yet saved). */
    data class Found(val book: Book) : IsbnLookupResult

    /** Open Library answered, but it does not know this ISBN. */
    data object NotFound : IsbnLookupResult

    /** No internet connection, timeout or a server problem; [cause] keeps the original error. */
    data class NetworkError(val cause: Exception) : IsbnLookupResult
}
