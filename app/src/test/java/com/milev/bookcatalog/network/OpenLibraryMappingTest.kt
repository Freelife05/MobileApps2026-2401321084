package com.milev.bookcatalog.network

import com.milev.bookcatalog.data.ReadingStatus
import com.milev.bookcatalog.fakes.DUNE_ISBN
import com.milev.bookcatalog.fakes.duneFromOpenLibrary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class OpenLibraryMappingTest {

    @Test
    fun toBook_copiesAllKnownFields() {
        val book = duneFromOpenLibrary().toBook(DUNE_ISBN)

        assertEquals("Dune", book.title)
        assertEquals("Frank Herbert", book.authors)
        assertEquals(DUNE_ISBN, book.isbn)
        assertEquals("Ace", book.publisher)
        assertEquals(896, book.pageCount)
        assertEquals(0L, book.id)
        assertEquals(ReadingStatus.WANT_TO_READ, book.status)
    }

    @Test
    fun toBook_keepsOnlyTheYearOfThePublishDate() {
        assertEquals("2020", duneFromOpenLibrary().toBook(DUNE_ISBN).publishedDate)
    }

    @Test
    fun toBook_switchesCoverUrlToHttps() {
        assertEquals(
            "https://covers.openlibrary.org/b/id/123-M.jpg",
            duneFromOpenLibrary().toBook(DUNE_ISBN).coverUrl
        )
    }

    @Test
    fun toBook_joinsSeveralAuthorsAndAddsSubtitle() {
        val api = duneFromOpenLibrary().copy(
            subtitle = "Deluxe Edition",
            authors = listOf(NamedEntry("Author One"), NamedEntry(null), NamedEntry("Author Two"))
        )
        val book = api.toBook(DUNE_ISBN)

        assertEquals("Dune: Deluxe Edition", book.title)
        assertEquals("Author One, Author Two", book.authors)
    }

    @Test
    fun toBook_handlesMissingFields() {
        val api = OpenLibraryBook(
            title = "Unknown",
            subtitle = null,
            authors = null,
            publishers = null,
            publishDate = null,
            numberOfPages = 0,
            cover = null
        )
        val book = api.toBook(DUNE_ISBN)

        assertEquals("", book.authors)
        assertEquals("", book.publisher)
        assertEquals("", book.publishedDate)
        assertEquals("", book.coverUrl)
        assertNull(book.pageCount)
    }
}
