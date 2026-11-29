package com.milev.bookcatalog.data

import com.milev.bookcatalog.network.OpenLibraryApi
import com.milev.bookcatalog.network.toBook
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import retrofit2.HttpException

/**
 * Single source of book data for the ViewModels.
 * Saved books come from the local Room database; ISBN lookups go to the Open Library REST API.
 * The screens do not know or care where the data comes from.
 */
class BookRepository(private val bookDao: BookDao, private val openLibraryApi: OpenLibraryApi) {

    fun getAllBooks(): Flow<List<Book>> = bookDao.getAll()

    suspend fun getBook(id: Long): Book? = bookDao.getById(id)

    suspend fun addBook(book: Book): Long = bookDao.insert(book)

    suspend fun updateBook(book: Book) = bookDao.update(book)

    suspend fun deleteBook(book: Book) = bookDao.delete(book)

    /** Asks Open Library for the book with this ISBN. Never throws: every outcome is a result. */
    suspend fun lookupByIsbn(rawIsbn: String): IsbnLookupResult {
        val isbn = Isbn.normalize(rawIsbn)
        return try {
            val response = openLibraryApi.getBooksByIsbn(OpenLibraryApi.isbnKey(isbn))
            val found = response[OpenLibraryApi.isbnKey(isbn)]
            if (found == null || found.title.isNullOrBlank()) {
                IsbnLookupResult.NotFound
            } else {
                IsbnLookupResult.Found(found.toBook(isbn))
            }
        } catch (e: IOException) {
            // No connection, timeout or unreadable response.
            IsbnLookupResult.NetworkError(e)
        } catch (e: HttpException) {
            // The server answered with an error code (e.g. 500).
            IsbnLookupResult.NetworkError(e)
        }
    }
}
