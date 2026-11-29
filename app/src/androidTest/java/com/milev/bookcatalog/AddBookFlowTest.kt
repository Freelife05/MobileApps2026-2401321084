package com.milev.bookcatalog

import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.action.ViewActions.closeSoftKeyboard
import androidx.test.espresso.action.ViewActions.replaceText
import androidx.test.espresso.action.ViewActions.scrollTo
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.hasDescendant
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.rules.ActivityScenarioRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * UI test of the main scenario on a real device/emulator:
 * open the form, fill it in, save, and see the new book in the list.
 */
@RunWith(AndroidJUnit4::class)
class AddBookFlowTest {

    @get:Rule
    val activityRule = ActivityScenarioRule(MainActivity::class.java)

    // A unique title, so the test never confuses its book with one already on the device.
    private val title = "Espresso Test Book ${System.currentTimeMillis()}"

    private val repository
        get() = ApplicationProvider.getApplicationContext<BookCatalogApplication>()
            .container.bookRepository

    @After
    fun removeTestBook() = runBlocking {
        repository.getAllBooks().first()
            .filter { it.title == title }
            .forEach { repository.deleteBook(it) }
    }

    @Test
    fun addingABook_showsItInTheList() {
        onView(withId(R.id.addBookButton)).perform(click())

        onView(withId(R.id.titleInput)).perform(scrollTo(), replaceText(title), closeSoftKeyboard())
        onView(withId(R.id.authorsInput)).perform(scrollTo(), replaceText("Test Author"), closeSoftKeyboard())
        onView(withId(R.id.statusReading)).perform(scrollTo(), click())
        onView(withId(R.id.saveButton)).perform(scrollTo(), click())

        // Back on the list: the new book is there with its author and status.
        onView(withId(R.id.bookList)).check(matches(hasDescendant(withText(title))))
        onView(withText(title)).check(matches(isDisplayed()))
        onView(withText("Test Author")).check(matches(isDisplayed()))
    }

    @Test
    fun savingWithoutTitle_showsAnErrorAndStaysOnTheForm() {
        onView(withId(R.id.addBookButton)).perform(click())

        onView(withId(R.id.saveButton)).perform(scrollTo(), click())

        onView(withText(R.string.error_title_required)).check(matches(isDisplayed()))
        onView(withId(R.id.saveButton)).check(matches(isDisplayed()))
    }
}
