package com.faithcom.mybooks.navigation

import androidx.compose.runtime.Immutable

@Immutable
sealed class NavScreen(val route: String) {

    object Books: NavScreen("Books")

    object BookDetail: NavScreen("BookDetail") {
        const val routeWithArgument: String = "BookDetail/{bookId}"

        const val argument0: String = "bookId"

        fun createRoute(bookId: Int) = "BookDetail/$bookId"
    }

}