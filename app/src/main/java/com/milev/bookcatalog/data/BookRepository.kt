package com.milev.bookcatalog.data

import kotlinx.coroutines.flow.Flow

/**
 * Single source of book data for the ViewModels.
 * Today it only talks to the local database; later it will also call the Google Books API,
 * and the screens will not need to change.
 */
class BookRepository(private val bookDao: BookDao) {

    fun getAllBooks(): Flow<List<Book>> = bookDao.getAll()

    suspend fun getBook(id: Long): Book? = bookDao.getById(id)

    suspend fun addBook(book: Book): Long = bookDao.insert(book)

    suspend fun updateBook(book: Book) = bookDao.update(book)

    suspend fun deleteBook(book: Book) = bookDao.delete(book)
}
