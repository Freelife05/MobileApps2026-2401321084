package com.milev.bookcatalog.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** One book in the user's catalog. Each instance is one row in the "books" table. */
@Entity(tableName = "books")
data class Book(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val authors: String = "",
    val isbn: String = "",
    val publisher: String = "",
    val publishedDate: String = "",
    val pageCount: Int? = null,
    val description: String = "",
    val coverUrl: String = "",
    val status: ReadingStatus = ReadingStatus.WANT_TO_READ,
    val note: String = "",
    val addedAt: Long = System.currentTimeMillis(),
)
