package com.faithcom.mybooks.ui.books

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.faithcom.mybooks.data.BookRepository

class BookViewmodelFactory(
    private val bookRepository: BookRepository
): ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return BookViewmodel(bookRepository) as T
    }
}