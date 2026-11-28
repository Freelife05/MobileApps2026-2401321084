package com.milev.bookcatalog.ui.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.MenuProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.fragment.findNavController
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.milev.bookcatalog.R
import com.milev.bookcatalog.data.Book
import com.milev.bookcatalog.data.ReadingStatus
import com.milev.bookcatalog.databinding.FragmentBookDetailBinding
import com.milev.bookcatalog.ui.appContainer

/**
 * Add/edit screen. With [NEW_BOOK_ID] it shows an empty form for a new book;
 * with a real id it loads that book so the user can change or delete it.
 */
class BookDetailFragment : Fragment() {

    private var _binding: FragmentBookDetailBinding? = null
    private val binding get() = _binding!!

    private val bookId: Long
        get() = arguments?.getLong(ARG_BOOK_ID, NEW_BOOK_ID) ?: NEW_BOOK_ID

    private val viewModel: BookDetailViewModel by viewModels {
        viewModelFactory {
            initializer { BookDetailViewModel(appContainer.bookRepository, bookId) }
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = FragmentBookDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        (requireActivity() as AppCompatActivity).supportActionBar?.title = getString(
            if (viewModel.isNewBook) R.string.title_add_book else R.string.title_edit_book,
        )

        if (!viewModel.isNewBook) addDeleteMenu()

        viewModel.book.observe(viewLifecycleOwner) { book ->
            if (book != null && !viewModel.formFilled) {
                fillForm(book)
                viewModel.formFilled = true
            }
        }

        viewModel.finished.observe(viewLifecycleOwner) { finished ->
            if (finished) findNavController().navigateUp()
        }

        binding.saveButton.setOnClickListener { onSaveClicked() }
    }

    private fun fillForm(book: Book) = with(binding) {
        titleInput.setText(book.title)
        authorsInput.setText(book.authors)
        isbnInput.setText(book.isbn)
        publisherInput.setText(book.publisher)
        publishedDateInput.setText(book.publishedDate)
        pageCountInput.setText(book.pageCount?.toString().orEmpty())
        noteInput.setText(book.note)
        statusGroup.check(
            when (book.status) {
                ReadingStatus.WANT_TO_READ -> R.id.statusWantToRead
                ReadingStatus.READING -> R.id.statusReading
                ReadingStatus.READ -> R.id.statusRead
            },
        )
    }

    private fun readForm() = with(binding) {
        BookForm(
            title = titleInput.text.toString(),
            authors = authorsInput.text.toString(),
            isbn = isbnInput.text.toString(),
            publisher = publisherInput.text.toString(),
            publishedDate = publishedDateInput.text.toString(),
            pageCount = pageCountInput.text.toString(),
            status = when (statusGroup.checkedChipId) {
                R.id.statusReading -> ReadingStatus.READING
                R.id.statusRead -> ReadingStatus.READ
                else -> ReadingStatus.WANT_TO_READ
            },
            note = noteInput.text.toString(),
        )
    }

    private fun onSaveClicked() {
        val errors = viewModel.save(readForm())
        binding.titleLayout.error =
            if (errors.titleMissing) getString(R.string.error_title_required) else null
        binding.pageCountLayout.error =
            if (errors.pageCountInvalid) getString(R.string.error_page_count_invalid) else null
        if (!errors.hasErrors) {
            Toast.makeText(requireContext(), R.string.book_saved, Toast.LENGTH_SHORT).show()
        }
    }

    /** Adds a trash icon to the toolbar; it is removed automatically when this screen closes. */
    private fun addDeleteMenu() {
        requireActivity().addMenuProvider(
            object : MenuProvider {
                override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                    menuInflater.inflate(R.menu.menu_book_detail, menu)
                }

                override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                    if (menuItem.itemId != R.id.action_delete) return false
                    confirmDelete()
                    return true
                }
            },
            viewLifecycleOwner,
            Lifecycle.State.RESUMED,
        )
    }

    private fun confirmDelete() {
        val title = viewModel.book.value?.title ?: return
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.delete_book_title)
            .setMessage(getString(R.string.delete_book_message, title))
            .setNegativeButton(R.string.cancel, null)
            .setPositiveButton(R.string.delete) { _, _ -> viewModel.delete() }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val ARG_BOOK_ID = "bookId"
        const val NEW_BOOK_ID = -1L
    }
}
