package com.faithcom.mybooks.data

import kotlinx.coroutines.flow.Flow

class BookRepository(
    private val bookDao: BookDao
) {

    val books : Flow<List<Book>> = bookDao.getAllBooks()

    suspend fun addBook(
        name: String,
        author: String,
        description: String,
        imagePath: String?,
        hasRead: Boolean
    ) {
        val book = Book(
            name = name,
            author = author,
            description = description,
            imagePath = imagePath,
            hasRead = hasRead
        )

        bookDao.insertBook(book)
    }

    fun getBookById(id: Int): Flow<Book> {
        return bookDao.getBookById(id)
    }

    suspend fun updateReadStatus(bookId: Int, isRead: Boolean) {
        bookDao.updateReadStatus(bookId, isRead)
    }

    suspend fun deleteBook(bookId: Int) {
        bookDao.deleteBook(bookId)
    }
}