package com.milev.bookcatalog.ui.detail

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.milev.bookcatalog.R
import com.milev.bookcatalog.data.Book
import com.milev.bookcatalog.data.BookRepository
import com.milev.bookcatalog.data.ReadingStatus
import com.milev.bookcatalog.fakes.DUNE_ISBN
import com.milev.bookcatalog.fakes.FakeBookDao
import com.milev.bookcatalog.fakes.FakeOpenLibraryApi
import com.milev.bookcatalog.fakes.MainDispatcherRule
import com.milev.bookcatalog.fakes.duneFromOpenLibrary
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class BookDetailViewModelTest {

    // Makes LiveData update instantly and lets viewModelScope run in tests.
    @get:Rule val instantTaskRule = InstantTaskExecutorRule()

    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val existing = Book(id = 7, title = "Dune", authors = "Frank Herbert")
    private val dao = FakeBookDao(listOf(existing))
    private val api = FakeOpenLibraryApi()
    private val repository = BookRepository(dao, api)

    private fun form(
        title: String = "1984",
        isbn: String = "",
        pageCount: String = "",
        status: ReadingStatus = ReadingStatus.READING
    ) = BookForm(
        title = title,
        authors = "George Orwell",
        isbn = isbn,
        publisher = "",
        publishedDate = "1949",
        pageCount = pageCount,
        status = status,
        note = "Classic"
    )

    // --- Add / edit / delete ---

    @Test
    fun newBook_isNewAndHasNoBookLoaded() {
        val viewModel = BookDetailViewModel(repository, BookDetailFragment.NEW_BOOK_ID)

        assertTrue(viewModel.isNewBook)
        assertEquals(null, viewModel.book.value)
    }

    @Test
    fun saveNewBook_insertsItAndFinishes() {
        val viewModel = BookDetailViewModel(repository, BookDetailFragment.NEW_BOOK_ID)

        val errors = viewModel.save(form(pageCount = "328", isbn = "0-451-52493-4"))

        assertFalse(errors.hasErrors)
        val saved = dao.current.single { it.title == "1984" }
        assertEquals(328, saved.pageCount)
        assertEquals("0451524934", saved.isbn)
        assertEquals(ReadingStatus.READING, saved.status)
        assertEquals(true, viewModel.finished.value)
    }

    @Test
    fun saveInvalidForm_doesNotSave() {
        val viewModel = BookDetailViewModel(repository, BookDetailFragment.NEW_BOOK_ID)

        val errors = viewModel.save(form(title = ""))

        assertTrue(errors.titleMissing)
        assertEquals(1, dao.current.size)
        assertEquals(false, viewModel.finished.value)
    }

    @Test
    fun existingBook_isLoaded() {
        val viewModel = BookDetailViewModel(repository, existing.id)

        assertFalse(viewModel.isNewBook)
        assertEquals("Dune", viewModel.book.value?.title)
    }

    @Test
    fun saveExistingBook_updatesItInsteadOfAddingNew() {
        val viewModel = BookDetailViewModel(repository, existing.id)

        viewModel.save(form(title = "Dune Messiah", status = ReadingStatus.READ))

        assertEquals(1, dao.current.size)
        val updated = dao.current.single()
        assertEquals(existing.id, updated.id)
        assertEquals("Dune Messiah", updated.title)
        assertEquals(ReadingStatus.READ, updated.status)
    }

    @Test
    fun delete_removesBookAndFinishes() {
        val viewModel = BookDetailViewModel(repository, existing.id)

        viewModel.delete()

        assertTrue(dao.current.isEmpty())
        assertEquals(true, viewModel.finished.value)
    }

    @Test
    fun delete_onNewBook_doesNothing() {
        val viewModel = BookDetailViewModel(repository, BookDetailFragment.NEW_BOOK_ID)

        viewModel.delete()

        assertEquals(1, dao.current.size)
        assertEquals(false, viewModel.finished.value)
    }

    // --- ISBN lookup ---

    @Test
    fun lookupInvalidIsbn_failsWithoutCallingApi() {
        val viewModel = BookDetailViewModel(repository, BookDetailFragment.NEW_BOOK_ID)

        viewModel.lookupIsbn("123")

        assertEquals(LookupState.Failed(R.string.error_isbn_invalid), viewModel.lookupState.value)
        assertEquals(null, api.lastBibKeys)
    }

    @Test
    fun lookupKnownIsbn_returnsFoundBook() {
        api.response = mapOf("ISBN:$DUNE_ISBN" to duneFromOpenLibrary())
        val viewModel = BookDetailViewModel(repository, BookDetailFragment.NEW_BOOK_ID)

        viewModel.lookupIsbn(DUNE_ISBN)

        val state = viewModel.lookupState.value
        assertTrue(state is LookupState.Found)
        assertEquals("Frank Herbert", (state as LookupState.Found).book.authors)
    }

    @Test
    fun lookupThenSave_keepsTheCoverUrl() {
        api.response = mapOf("ISBN:$DUNE_ISBN" to duneFromOpenLibrary())
        val viewModel = BookDetailViewModel(repository, BookDetailFragment.NEW_BOOK_ID)

        viewModel.lookupIsbn(DUNE_ISBN)
        viewModel.save(form(title = "Dune (new copy)"))

        val saved = dao.current.single { it.title == "Dune (new copy)" }
        assertEquals("https://covers.openlibrary.org/b/id/123-M.jpg", saved.coverUrl)
    }

    @Test
    fun onLookupResultShown_resetsFoundToIdle() {
        api.response = mapOf("ISBN:$DUNE_ISBN" to duneFromOpenLibrary())
        val viewModel = BookDetailViewModel(repository, BookDetailFragment.NEW_BOOK_ID)
        viewModel.lookupIsbn(DUNE_ISBN)

        viewModel.onLookupResultShown()

        assertEquals(LookupState.Idle, viewModel.lookupState.value)
    }

    @Test
    fun lookupUnknownIsbn_failsWithNotFound() {
        val viewModel = BookDetailViewModel(repository, BookDetailFragment.NEW_BOOK_ID)

        viewModel.lookupIsbn(DUNE_ISBN)

        assertEquals(LookupState.Failed(R.string.error_isbn_not_found), viewModel.lookupState.value)
    }

    @Test
    fun lookupWhileOffline_failsWithNetworkError() {
        api.error = IOException("offline")
        val viewModel = BookDetailViewModel(repository, BookDetailFragment.NEW_BOOK_ID)

        viewModel.lookupIsbn(DUNE_ISBN)

        assertEquals(LookupState.Failed(R.string.error_network), viewModel.lookupState.value)
    }
}
