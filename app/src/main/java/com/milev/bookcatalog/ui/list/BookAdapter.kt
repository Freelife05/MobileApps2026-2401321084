package com.milev.bookcatalog.ui.list

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.milev.bookcatalog.R
import com.milev.bookcatalog.data.Book
import com.milev.bookcatalog.databinding.ItemBookBinding
import com.milev.bookcatalog.ui.labelRes

/**
 * Turns the list of books into rows. ListAdapter + DiffUtil only redraw
 * the rows that actually changed, instead of the whole list.
 */
class BookAdapter(
    private val onBookClick: (Book) -> Unit,
) : ListAdapter<Book, BookAdapter.BookViewHolder>(BookDiff) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookViewHolder {
        val binding = ItemBookBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BookViewHolder(binding, onBookClick)
    }

    override fun onBindViewHolder(holder: BookViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    fun bookAt(position: Int): Book = getItem(position)

    class BookViewHolder(
        private val binding: ItemBookBinding,
        private val onBookClick: (Book) -> Unit,
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(book: Book) {
            val context = binding.root.context
            binding.bookTitle.text = book.title
            binding.bookAuthors.text =
                book.authors.ifBlank { context.getString(R.string.unknown_author) }
            binding.bookStatus.text = context.getString(book.status.labelRes)
            binding.root.setOnClickListener { onBookClick(book) }
        }
    }

    private object BookDiff : DiffUtil.ItemCallback<Book>() {
        override fun areItemsTheSame(oldItem: Book, newItem: Book) = oldItem.id == newItem.id
        override fun areContentsTheSame(oldItem: Book, newItem: Book) = oldItem == newItem
    }
}
