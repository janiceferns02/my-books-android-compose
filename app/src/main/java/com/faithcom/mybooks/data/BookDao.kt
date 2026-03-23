package com.faithcom.mybooks.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
    @Insert
    suspend fun insertBook(book: Book)

    @Query("SELECT * from books")
    fun getAllBooks() : Flow<List<Book>>

    @Query("SELECT * from books WHERE id = :id")
    fun getBookById(id: Int) : Flow<Book>

    @Query("UPDATE books SET hasRead = :isRead WHERE id = :bookId")
    suspend fun updateReadStatus(bookId: Int, isRead: Boolean)

    @Query("DELETE FROM books where id = :bookId")
    suspend fun deleteBook(bookId: Int)

//    @Delete
//    suspend fun deleteBook(book: Book)
}