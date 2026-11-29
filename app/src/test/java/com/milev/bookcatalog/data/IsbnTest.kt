package com.milev.bookcatalog.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class IsbnTest {

    @Test
    fun normalize_removesDashesAndSpaces() {
        assertEquals("9780441172719", Isbn.normalize("978-0-441 17271-9"))
    }

    @Test
    fun normalize_makesTrailingXUpperCase() {
        assertEquals("080442957X", Isbn.normalize("0-8044-2957-x"))
    }

    @Test
    fun isValid_acceptsCorrectIsbn13() {
        assertTrue(Isbn.isValid("9780441172719"))
    }

    @Test
    fun isValid_acceptsIsbn13WithDashes() {
        assertTrue(Isbn.isValid("978-0-441-17271-9"))
    }

    @Test
    fun isValid_acceptsCorrectIsbn10() {
        assertTrue(Isbn.isValid("0451524934"))
    }

    @Test
    fun isValid_acceptsIsbn10EndingInX() {
        assertTrue(Isbn.isValid("080442957X"))
    }

    @Test
    fun isValid_rejectsWrongCheckDigit() {
        assertFalse(Isbn.isValid("9780441172710"))
        assertFalse(Isbn.isValid("0451524935"))
    }

    @Test
    fun isValid_rejectsWrongLength() {
        assertFalse(Isbn.isValid("12345"))
        assertFalse(Isbn.isValid(""))
    }

    @Test
    fun isValid_rejectsLettersInIsbn13() {
        assertFalse(Isbn.isValid("97804411727X9"))
    }

    @Test
    fun isValid_rejectsXInsideIsbn10() {
        assertFalse(Isbn.isValid("04515X4934"))
    }
}
