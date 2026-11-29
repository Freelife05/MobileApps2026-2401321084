package com.milev.bookcatalog.fakes

import androidx.lifecycle.LiveData
import androidx.lifecycle.Observer
import com.milev.bookcatalog.network.Cover
import com.milev.bookcatalog.network.NamedEntry
import com.milev.bookcatalog.network.OpenLibraryBook

/** Reads the current value of a LiveData, keeping it observed so lazy sources start. */
fun <T> LiveData<T>.observedValue(): T? {
    val observer = Observer<T> { }
    observeForever(observer)
    val value = this.value
    removeObserver(observer)
    return value
}

/** A typical Open Library answer for "Dune", used by several tests. */
fun duneFromOpenLibrary() = OpenLibraryBook(
    title = "Dune",
    subtitle = null,
    authors = listOf(NamedEntry("Frank Herbert")),
    publishers = listOf(NamedEntry("Ace")),
    publishDate = "August 2020",
    numberOfPages = 896,
    cover = Cover(
        small = null,
        medium = "http://covers.openlibrary.org/b/id/123-M.jpg",
        large = null
    )
)

const val DUNE_ISBN = "9780441172719"
