package com.milev.bookcatalog.ui.detail

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.milev.bookcatalog.data.Book
import com.milev.bookcatalog.data.BookRepository
import com.milev.bookcatalog.data.ReadingStatus
import kotlinx.coroutines.launch

/** What the user typed into the form, before it is checked and saved. */
data class BookForm(
    val title: String,
    val authors: String,
    val isbn: String,
    val publisher: String,
    val publishedDate: String,
    val pageCount: String,
    val status: ReadingStatus,
    val note: String,
)

/** Problems found in a [BookForm]. Empty means the form is valid. */
data class FormErrors(
    val titleMissing: Boolean = false,
    val pageCountInvalid: Boolean = false,
) {
    val hasErrors: Boolean get() = titleMissing || pageCountInvalid
}

/**
 * Logic for the add/edit screen: loads the book (when editing), validates the form
 * and saves or deletes through the repository.
 */
class BookDetailViewModel(
    private val repository: BookRepository,
    private val bookId: Long,
) : ViewModel() {

    val isNewBook: Boolean = bookId == BookDetailFragment.NEW_BOOK_ID

    private val _book = MutableLiveData<Book?>()

    /** The book being edited, or null for a new book. */
    val book: LiveData<Book?> = _book

    private val _finished = MutableLiveData(false)

    /** Becomes true after a successful save or delete, so the screen can close. */
    val finished: LiveData<Boolean> = _finished

    /** True once the form fields were filled from the database, so a rotation does not overwrite edits. */
    var formFilled: Boolean = false

    init {
        if (!isNewBook) {
            viewModelScope.launch { _book.value = repository.getBook(bookId) }
        }
    }

    /** Checks the form; saves it only if there are no errors. Returns the errors found. */
    fun save(form: BookForm): FormErrors {
        val errors = validate(form)
        if (errors.hasErrors) return errors

        val pages = form.pageCount.trim().takeIf { it.isNotEmpty() }?.toInt()
        val base = _book.value ?: Book(title = "")
        val updated = base.copy(
            title = form.title.trim(),
            authors = form.authors.trim(),
            isbn = form.isbn.trim(),
            publisher = form.publisher.trim(),
            publishedDate = form.publishedDate.trim(),
            pageCount = pages,
            status = form.status,
            note = form.note.trim(),
        )
        viewModelScope.launch {
            if (isNewBook) repository.addBook(updated) else repository.updateBook(updated)
            _finished.value = true
        }
        return errors
    }

    fun delete() {
        val current = _book.value ?: return
        viewModelScope.launch {
            repository.deleteBook(current)
            _finished.value = true
        }
    }

    companion object {
        /** Pure validation rules, kept separate so they are easy to unit test. */
        fun validate(form: BookForm): FormErrors {
            val pages = form.pageCount.trim()
            return FormErrors(
                titleMissing = form.title.isBlank(),
                pageCountInvalid = pages.isNotEmpty() && (pages.toIntOrNull()?.let { it <= 0 } ?: true),
            )
        }
    }
}
