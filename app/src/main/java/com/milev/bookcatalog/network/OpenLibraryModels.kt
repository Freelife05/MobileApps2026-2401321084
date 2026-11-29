package com.milev.bookcatalog.network

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.milev.bookcatalog.data.Book

/*
 * Shapes of the Open Library JSON response. Gson fills these classes by field name;
 * every field is nullable because Open Library leaves out whatever it does not know.
 * @Keep stops code shrinking in release builds from renaming the fields.
 */

@Keep
data class OpenLibraryBook(
    @SerializedName("title") val title: String?,
    @SerializedName("subtitle") val subtitle: String?,
    @SerializedName("authors") val authors: List<NamedEntry>?,
    @SerializedName("publishers") val publishers: List<NamedEntry>?,
    @SerializedName("publish_date") val publishDate: String?,
    @SerializedName("number_of_pages") val numberOfPages: Int?,
    @SerializedName("cover") val cover: Cover?
)

@Keep
data class NamedEntry(@SerializedName("name") val name: String?)

@Keep
data class Cover(
    @SerializedName("small") val small: String?,
    @SerializedName("medium") val medium: String?,
    @SerializedName("large") val large: String?
)

private val YEAR = Regex("""\d{4}""")

/** Converts the API answer into our own [Book] model (not yet saved, so id = 0). */
fun OpenLibraryBook.toBook(isbn: String): Book = Book(
    title = listOfNotNull(title, subtitle).joinToString(": "),
    authors = authors.orEmpty().mapNotNull { it.name }.joinToString(", "),
    isbn = isbn,
    publisher = publishers.orEmpty().firstNotNullOfOrNull { it.name }.orEmpty(),
    // Open Library dates look like "2020", "May 1990" or "1990-05-01"; we only keep the year.
    publishedDate = publishDate?.let { YEAR.find(it)?.value }.orEmpty(),
    pageCount = numberOfPages?.takeIf { it > 0 },
    coverUrl = (cover?.medium ?: cover?.large ?: cover?.small).orEmpty()
        .replace("http://", "https://")
)
