package com.milev.bookcatalog.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/** Database operations for books. Room generates the implementation at compile time. */
@Dao
interface BookDao {

    /** Emits the full list again every time the table changes. */
    @Query("SELECT * FROM books ORDER BY addedAt DESC")
    fun getAll(): Flow<List<Book>>

    @Query("SELECT * FROM books WHERE id = :id")
    suspend fun getById(id: Long): Book?

    /** Returns the id of the new row. */
    @Insert
    suspend fun insert(book: Book): Long

    @Update
    suspend fun update(book: Book)

    @Delete
    suspend fun delete(book: Book)
}
