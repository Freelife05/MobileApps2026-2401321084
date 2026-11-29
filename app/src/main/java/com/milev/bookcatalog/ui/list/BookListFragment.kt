package com.milev.bookcatalog.ui.list

import android.os.Bundle
import android.view.LayoutInflater
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.view.MenuProvider
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.milev.bookcatalog.R
import com.milev.bookcatalog.data.ThemeMode
import com.milev.bookcatalog.databinding.FragmentBookListBinding
import com.milev.bookcatalog.ui.appContainer
import com.milev.bookcatalog.ui.detail.BookDetailFragment
import com.milev.bookcatalog.ui.labelRes

/**
 * Start screen: the list of the user's books.
 * Tap a book to edit it, swipe it sideways to delete it, tap + to add a new one.
 */
class BookListFragment : Fragment() {

    // The binding exists only between onCreateView and onDestroyView.
    // Clearing it in onDestroyView prevents a memory leak of the old view.
    private var _binding: FragmentBookListBinding? = null
    private val binding get() = _binding!!

    private val viewModel: BookListViewModel by viewModels {
        viewModelFactory { initializer { BookListViewModel(appContainer.bookRepository) } }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentBookListBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val adapter = BookAdapter(onBookClick = { book -> openBook(book.id) })
        binding.bookList.adapter = adapter
        attachSwipeToDelete(adapter)

        // Observing with viewLifecycleOwner stops updates when the view is destroyed.
        viewModel.books.observe(viewLifecycleOwner) { books ->
            adapter.submitList(books)
            binding.emptyState.isVisible = books.isEmpty()
        }

        binding.addBookButton.setOnClickListener { openBook(BookDetailFragment.NEW_BOOK_ID) }
        addThemeMenu()
    }

    /** Adds the theme icon to the toolbar; it disappears automatically when this screen closes. */
    private fun addThemeMenu() {
        requireActivity().addMenuProvider(
            object : MenuProvider {
                override fun onCreateMenu(menu: Menu, menuInflater: MenuInflater) {
                    menuInflater.inflate(R.menu.menu_book_list, menu)
                }

                override fun onMenuItemSelected(menuItem: MenuItem): Boolean {
                    if (menuItem.itemId != R.id.action_theme) return false
                    showThemeDialog()
                    return true
                }
            },
            viewLifecycleOwner,
            Lifecycle.State.RESUMED
        )
    }

    /** Lets the user pick light, dark or "same as the phone"; the choice is saved and applied at once. */
    private fun showThemeDialog() {
        val themeSettings = appContainer.themeSettings
        val modes = ThemeMode.entries
        val labels = modes.map { getString(it.labelRes) }.toTypedArray()
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.choose_theme)
            .setSingleChoiceItems(labels, modes.indexOf(themeSettings.themeMode)) { dialog, which ->
                dialog.dismiss()
                themeSettings.changeTheme(modes[which])
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun openBook(bookId: Long) {
        findNavController().navigate(
            R.id.action_list_to_detail,
            bundleOf(BookDetailFragment.ARG_BOOK_ID to bookId)
        )
    }

    private fun attachSwipeToDelete(adapter: BookAdapter) {
        val callback = object : ItemTouchHelper.SimpleCallback(
            0,
            ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ) = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val book = adapter.bookAt(viewHolder.bindingAdapterPosition)
                viewModel.deleteBook(book)
                Snackbar.make(
                    binding.root,
                    getString(R.string.book_deleted, book.title),
                    Snackbar.LENGTH_LONG
                )
                    .setAnchorView(binding.addBookButton)
                    .setAction(R.string.undo) { viewModel.restoreBook(book) }
                    .show()
            }
        }
        ItemTouchHelper(callback).attachToRecyclerView(binding.bookList)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
