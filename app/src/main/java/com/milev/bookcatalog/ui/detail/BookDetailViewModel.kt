package com.milev.bookcatalog.ui.detail

import androidx.annotation.StringRes
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.milev.bookcatalog.R
import com.milev.bookcatalog.data.Book
import com.milev.bookcatalog.data.BookRepository
import com.milev.bookcatalog.data.Isbn
import com.milev.bookcatalog.data.IsbnLookupResult
import com.milev.bookcatalog.data.ReadingStatus
import kotlinx.coroutines.launch

/** What the ISBN search field should show right now. */
sealed interface LookupState {
    data object Idle : LookupState
    data object Loading : LookupState
    data class Found(val book: Book) : LookupState
    data class Failed(@StringRes val messageRes: Int) : LookupState
}

/** What the user typed into the form, before it is checked and saved. */
data class BookForm(
    val title: String,
    val authors: String,
    val isbn: String,
    val publisher: String,
    val publishedDate: String,
    val pageCount: String,
    val status: ReadingStatus,
    val note: String
)

/** Problems found in a [BookForm]. Empty means the form is valid. */
data class FormErrors(val titleMissing: Boolean = false, val pageCountInvalid: Boolean = false) {
    val hasErrors: Boolean get() = titleMissing || pageCountInvalid
}

/**
 * Logic for the add/edit screen: loads the book (when editing), validates the form
 * and saves or deletes through the repository.
 */
class BookDetailViewModel(private val repository: BookRepository, private val bookId: Long) : ViewModel() {

    val isNewBook: Boolean = bookId == BookDetailFragment.NEW_BOOK_ID

    private val _book = MutableLiveData<Book?>()

    /** The book being edited, or null for a new book. */
    val book: LiveData<Book?> = _book

    private val _finished = MutableLiveData(false)

    /** Becomes true after a successful save or delete, so the screen can close. */
    val finished: LiveData<Boolean> = _finished

    /** True once the form fields were filled from the database, so a rotation does not overwrite edits. */
    var formFilled: Boolean = false

    private val _lookupState = MutableLiveData<LookupState>(LookupState.Idle)

    /** Progress and result of the last ISBN search. */
    val lookupState: LiveData<LookupState> = _lookupState

    /** Cover image found by the ISBN search; saved together with the book. */
    private var lookedUpCoverUrl: String? = null

    /** Searches Open Library for [rawIsbn]; the outcome arrives through [lookupState]. */
    fun lookupIsbn(rawIsbn: String) {
        if (_lookupState.value == LookupState.Loading) return
        if (!Isbn.isValid(rawIsbn)) {
            _lookupState.value = LookupState.Failed(R.string.error_isbn_invalid)
            return
        }
        _lookupState.value = LookupState.Loading
        viewModelScope.launch {
            _lookupState.value = when (val result = repository.lookupByIsbn(rawIsbn)) {
                is IsbnLookupResult.Found -> {
                    lookedUpCoverUrl = result.book.coverUrl
                    LookupState.Found(result.book)
                }

                IsbnLookupResult.NotFound -> LookupState.Failed(R.string.error_isbn_not_found)

                is IsbnLookupResult.NetworkError -> LookupState.Failed(R.string.error_network)
            }
        }
    }

    /**
     * Called by the screen after it has shown a found book, so the same result
     * is not applied again (for example after a screen rotation).
     */
    fun onLookupResultShown() {
        if (_lookupState.value is LookupState.Found) _lookupState.value = LookupState.Idle
    }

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
            isbn = Isbn.normalize(form.isbn),
            publisher = form.publisher.trim(),
            publishedDate = form.publishedDate.trim(),
            pageCount = pages,
            status = form.status,
            note = form.note.trim(),
            coverUrl = lookedUpCoverUrl ?: base.coverUrl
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
                pageCountInvalid = pages.isNotEmpty() && (pages.toIntOrNull()?.let { it <= 0 } ?: true)
            )
        }
    }
}
