package com.milev.bookcatalog.ui.list

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.milev.bookcatalog.data.Book
import com.milev.bookcatalog.data.BookRepository
import com.milev.bookcatalog.fakes.FakeBookDao
import com.milev.bookcatalog.fakes.FakeOpenLibraryApi
import com.milev.bookcatalog.fakes.MainDispatcherRule
import com.milev.bookcatalog.fakes.observedValue
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class BookListViewModelTest {

    @get:Rule val instantTaskRule = InstantTaskExecutorRule()

    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val dune = Book(id = 1, title = "Dune", addedAt = 1)
    private val orwell = Book(id = 2, title = "1984", addedAt = 2)
    private val dao = FakeBookDao(listOf(dune, orwell))

    // Created lazily: the ViewModel needs Dispatchers.Main, which the rule only sets up when a test starts.
    private val viewModel by lazy { BookListViewModel(BookRepository(dao, FakeOpenLibraryApi())) }

    @Test
    fun books_showsAllBooksNewestFirst() {
        val titles = viewModel.books.observedValue()?.map { it.title }

        assertEquals(listOf("1984", "Dune"), titles)
    }

    @Test
    fun deleteBook_removesItFromTheList() {
        viewModel.deleteBook(dune)

        assertEquals(listOf("1984"), viewModel.books.observedValue()?.map { it.title })
    }

    @Test
    fun restoreBook_bringsADeletedBookBack() {
        viewModel.deleteBook(dune)
        viewModel.restoreBook(dune)

        assertEquals(listOf("1984", "Dune"), viewModel.books.observedValue()?.map { it.title })
        assertEquals(1L, dao.current.single { it.title == "Dune" }.id)
    }
}
