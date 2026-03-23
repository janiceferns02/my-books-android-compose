package com.faithcom.mybooks.data

import android.content.Context
import androidx.room.Room

object DatabaseProvider {
    @Volatile
    private var INSTANCE: BookDatabase? = null

    fun getBookDatabase(context: Context) : BookDatabase {

        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                BookDatabase::class.java,
                "books_db"
            ).build()

            INSTANCE = instance
            instance
        }

    }
}