package com.faithcom.mybooks.ui.books

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.faithcom.mybooks.data.Book
import com.faithcom.mybooks.data.BookRepository
import com.faithcom.mybooks.ui.UiEvent
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BookViewmodel(
    private val bookRepository: BookRepository
): ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val _eventFlow = MutableSharedFlow<UiEvent>()
    val eventFlow = _eventFlow.asSharedFlow()
//
//    val books: StateFlow<List<Book>> = bookRepository.books.stateIn(
//        scope = viewModelScope,
//        initialValue = emptyList(),
//        started = SharingStarted.WhileSubscribed(5000)
//    ) -> returning plain books

    @OptIn(FlowPreview::class)
    val books: StateFlow<List<Book>> = searchQuery
        .debounce(300)
        .distinctUntilChanged()
        .combine(bookRepository.books) { query, books ->
            if(query.isBlank()) {
                books
            } else {
                books.filter {
                    it.name.contains(query, ignoreCase = true)
                }
            }
        }.stateIn(
            viewModelScope,
            SharingStarted.Companion.WhileSubscribed(5000),
            emptyList()
        )

//
//    val books: StateFlow<List<Book>> =
//        combine(
//            bookRepository.books,
//            searchQuery
//        ) { books, query ->
//            if(query.isBlank()) {
//                books
//            } else {
//                books.filter {
//                    it.name.contains(query, ignoreCase = true)
//                }
//            }
//        }.stateIn(
//            viewModelScope,
//            SharingStarted.WhileSubscribed(5000),
//                    emptyList()
//        )

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun addBook(
        name: String,
        author: String,
        description: String,
        imagePath: String?,
        hasRead: Boolean
    ) {
        viewModelScope.launch {
            bookRepository.addBook(
                name,
                author,
                description,
                imagePath,
                hasRead
            )

            _eventFlow.emit(UiEvent.ShowMessage("Book Added"))
        }
    }

    fun getBookById(id: Int): Flow<Book> {
        return bookRepository.getBookById(id)
    }

    fun updateReadStatus(bookId: Int, isRead: Boolean) {
        viewModelScope.launch {
            bookRepository.updateReadStatus(bookId, isRead)
        }
    }

    fun deleteBook(bookId: Int) {
        viewModelScope.launch {
            bookRepository.deleteBook(bookId)

            _eventFlow.emit(UiEvent.ShowMessage("Book deleted"))
        }
    }

}