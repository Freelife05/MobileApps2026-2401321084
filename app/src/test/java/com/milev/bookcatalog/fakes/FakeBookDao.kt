package com.milev.bookcatalog.fakes

import com.milev.bookcatalog.data.Book
import com.milev.bookcatalog.data.BookDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** In-memory stand-in for the Room DAO, so tests run fast on the JVM without a device. */
class FakeBookDao(initial: List<Book> = emptyList()) : BookDao {

    private val books = MutableStateFlow(initial)
    private var nextId = (initial.maxOfOrNull { it.id } ?: 0) + 1

    val current: List<Book> get() = books.value

    override fun getAll(): Flow<List<Book>> = books.map { list -> list.sortedByDescending { it.addedAt } }

    override suspend fun getById(id: Long): Book? = books.value.firstOrNull { it.id == id }

    override suspend fun insert(book: Book): Long {
        val id = if (book.id != 0L) book.id else nextId++
        books.value = books.value + book.copy(id = id)
        return id
    }

    override suspend fun update(book: Book) {
        books.value = books.value.map { if (it.id == book.id) book else it }
    }

    override suspend fun delete(book: Book) {
        books.value = books.value.filterNot { it.id == book.id }
    }
}
