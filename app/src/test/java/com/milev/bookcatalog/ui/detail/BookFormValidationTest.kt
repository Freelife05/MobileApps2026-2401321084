package com.milev.bookcatalog.ui.detail

import com.milev.bookcatalog.data.ReadingStatus
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BookFormValidationTest {

    private fun form(title: String = "Dune", pageCount: String = "") = BookForm(
        title = title,
        authors = "",
        isbn = "",
        publisher = "",
        publishedDate = "",
        pageCount = pageCount,
        status = ReadingStatus.WANT_TO_READ,
        note = ""
    )

    @Test
    fun validForm_hasNoErrors() {
        assertFalse(BookDetailViewModel.validate(form(pageCount = "412")).hasErrors)
    }

    @Test
    fun emptyPageCount_isAllowed() {
        assertFalse(BookDetailViewModel.validate(form(pageCount = "")).hasErrors)
    }

    @Test
    fun blankTitle_isMissing() {
        val errors = BookDetailViewModel.validate(form(title = "   "))
        assertTrue(errors.titleMissing)
        assertTrue(errors.hasErrors)
    }

    @Test
    fun zeroPages_isInvalid() {
        assertTrue(BookDetailViewModel.validate(form(pageCount = "0")).pageCountInvalid)
    }

    @Test
    fun negativePages_isInvalid() {
        assertTrue(BookDetailViewModel.validate(form(pageCount = "-5")).pageCountInvalid)
    }

    @Test
    fun nonNumericPages_isInvalid() {
        assertTrue(BookDetailViewModel.validate(form(pageCount = "abc")).pageCountInvalid)
    }
}
