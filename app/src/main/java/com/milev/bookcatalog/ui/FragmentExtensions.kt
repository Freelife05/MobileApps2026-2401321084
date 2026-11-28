package com.milev.bookcatalog.ui

import androidx.annotation.StringRes
import androidx.fragment.app.Fragment
import com.milev.bookcatalog.AppContainer
import com.milev.bookcatalog.BookCatalogApplication
import com.milev.bookcatalog.R
import com.milev.bookcatalog.data.ReadingStatus

/** Shortcut for fragments to reach the app-wide dependency container. */
val Fragment.appContainer: AppContainer
    get() = (requireActivity().application as BookCatalogApplication).container

/** User-visible label for each reading status. */
@get:StringRes
val ReadingStatus.labelRes: Int
    get() = when (this) {
        ReadingStatus.WANT_TO_READ -> R.string.status_want_to_read
        ReadingStatus.READING -> R.string.status_reading
        ReadingStatus.READ -> R.string.status_read
    }
