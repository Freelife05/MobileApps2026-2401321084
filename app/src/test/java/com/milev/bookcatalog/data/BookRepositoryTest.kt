package com.milev.bookcatalog.data

import com.milev.bookcatalog.fakes.DUNE_ISBN
import com.milev.bookcatalog.fakes.FakeBookDao
import com.milev.bookcatalog.fakes.FakeOpenLibraryApi
import com.milev.bookcatalog.fakes.duneFromOpenLibrary
import java.io.IOException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class BookRepositoryTest {

    private val dao = FakeBookDao()
    private val api = FakeOpenLibraryApi()
    private val repository = BookRepository(dao, api)

    // --- Local database (CRUD) ---

    @Test
    fun addBook_thenGetBook_returnsIt() = runTest {
        val id = repository.addBook(Book(title = "Dune"))

        assertEquals("Dune", repository.getBook(id)?.title)
    }

    @Test
    fun getAllBooks_returnsNewestFirst() = runTest {
        repository.addBook(Book(title = "Old", addedAt = 1))
        repository.addBook(Book(title = "New", addedAt = 2))

        val titles = repository.getAllBooks().first().map { it.title }
        assertEquals(listOf("New", "Old"), titles)
    }

    @Test
    fun updateBook_changesStoredBook() = runTest {
        val id = repository.addBook(Book(title = "Dune"))

        repository.updateBook(Book(id = id, title = "Dune", status = ReadingStatus.READ))

        assertEquals(ReadingStatus.READ, repository.getBook(id)?.status)
    }

    @Test
    fun deleteBook_removesIt() = runTest {
        val id = repository.addBook(Book(title = "Dune"))

        repository.deleteBook(Book(id = id, title = "Dune"))

        assertNull(repository.getBook(id))
    }

    // --- Open Library lookup ---

    @Test
    fun lookupByIsbn_found_returnsMappedBook() = runTest {
        api.response = mapOf("ISBN:$DUNE_ISBN" to duneFromOpenLibrary())

        val result = repository.lookupByIsbn(DUNE_ISBN)

        assertTrue(result is IsbnLookupResult.Found)
        assertEquals("Dune", (result as IsbnLookupResult.Found).book.title)
    }

    @Test
    fun lookupByIsbn_sendsNormalizedIsbn() = runTest {
        repository.lookupByIsbn("978-0-441-17271-9")

        assertEquals("ISBN:$DUNE_ISBN", api.lastBibKeys)
    }

    @Test
    fun lookupByIsbn_emptyAnswer_returnsNotFound() = runTest {
        api.response = emptyMap()

        assertEquals(IsbnLookupResult.NotFound, repository.lookupByIsbn(DUNE_ISBN))
    }

    @Test
    fun lookupByIsbn_bookWithoutTitle_returnsNotFound() = runTest {
        api.response = mapOf("ISBN:$DUNE_ISBN" to duneFromOpenLibrary().copy(title = " "))

        assertEquals(IsbnLookupResult.NotFound, repository.lookupByIsbn(DUNE_ISBN))
    }

    @Test
    fun lookupByIsbn_noConnection_returnsNetworkError() = runTest {
        val offline = IOException("offline")
        api.error = offline

        val result = repository.lookupByIsbn(DUNE_ISBN)

        assertTrue(result is IsbnLookupResult.NetworkError)
        assertSame(offline, (result as IsbnLookupResult.NetworkError).cause)
    }

    @Test
    fun lookupByIsbn_serverError_returnsNetworkError() = runTest {
        api.error = HttpException(Response.error<Any>(500, "".toResponseBody()))

        assertTrue(repository.lookupByIsbn(DUNE_ISBN) is IsbnLookupResult.NetworkError)
    }
}
