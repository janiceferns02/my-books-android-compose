package com.faithcom.mybooks.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "books")
data class Book(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val author: String,
    val description: String,
    val imagePath: String?,
    val hasRead: Boolean
)