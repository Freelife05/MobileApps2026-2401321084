package com.milev.bookcatalog.ui.list

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.milev.bookcatalog.data.Book
import com.milev.bookcatalog.data.BookRepository
import kotlinx.coroutines.launch

/**
 * Holds the list screen's data. It survives screen rotation, so the list
 * is not reloaded every time the fragment's view is recreated.
 */
class BookListViewModel(private val repository: BookRepository) : ViewModel() {

    /** Updates automatically whenever a book is added, changed or deleted. */
    val books: LiveData<List<Book>> = repository.getAllBooks().asLiveData()

    fun deleteBook(book: Book) {
        viewModelScope.launch { repository.deleteBook(book) }
    }

    /** Puts a just-deleted book back (used by the "Undo" action). */
    fun restoreBook(book: Book) {
        viewModelScope.launch { repository.addBook(book) }
    }
}
