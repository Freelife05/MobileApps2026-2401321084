package com.milev.bookcatalog.data

/** Helpers for ISBN numbers typed by the user or read from a barcode. */
object Isbn {

    private const val ISBN10_LENGTH = 10
    private const val ISBN13_LENGTH = 13

    /** ISBN-10: digit i (from 0) is multiplied by 10 - i; the sum must divide by 11. "X" stands for 10. */
    private const val ISBN10_MODULUS = 11
    private const val ISBN10_X_VALUE = 10

    /** ISBN-13: digits are multiplied by 1, 3, 1, 3, ...; the sum must divide by 10. */
    private const val ISBN13_MODULUS = 10
    private const val ISBN13_ODD_POSITION_WEIGHT = 3

    /** Removes spaces and dashes and makes a trailing "x" upper case: "978-0-441 17271-9" -> "9780441172719". */
    fun normalize(raw: String): String = raw.filterNot { it == '-' || it.isWhitespace() }.uppercase()

    /**
     * True for a well-formed ISBN-10 (9 digits + digit or X) or ISBN-13 (13 digits),
     * including the check digit, so typos are caught before calling the API.
     */
    fun isValid(raw: String): Boolean {
        val isbn = normalize(raw)
        return when (isbn.length) {
            ISBN10_LENGTH -> isValidIsbn10(isbn)
            ISBN13_LENGTH -> isValidIsbn13(isbn)
            else -> false
        }
    }

    private fun isValidIsbn10(isbn: String): Boolean {
        val firstNineAreDigits = isbn.dropLast(1).all { it.isDigit() }
        val lastIsDigitOrX = isbn.last().isDigit() || isbn.last() == 'X'
        return firstNineAreDigits && lastIsDigitOrX && isbn10Checksum(isbn) % ISBN10_MODULUS == 0
    }

    private fun isbn10Checksum(isbn: String): Int = isbn.mapIndexed { index, c ->
        val value = if (c == 'X') ISBN10_X_VALUE else c.digitToInt()
        value * (ISBN10_LENGTH - index)
    }.sum()

    private fun isValidIsbn13(isbn: String): Boolean {
        if (!isbn.all { it.isDigit() }) return false
        val sum = isbn.mapIndexed { index, c ->
            c.digitToInt() * if (index % 2 == 0) 1 else ISBN13_ODD_POSITION_WEIGHT
        }.sum()
        return sum % ISBN13_MODULUS == 0
    }
}
