package com.faithcom.mybooks

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.faithcom.mybooks.data.BookRepository
import com.faithcom.mybooks.data.DatabaseProvider
import com.faithcom.mybooks.navigation.NavScreen
import com.faithcom.mybooks.ui.books.BookDetailScreen
import com.faithcom.mybooks.ui.books.BookViewmodel
import com.faithcom.mybooks.ui.books.BookViewmodelFactory
import com.faithcom.mybooks.ui.books.BooksScreen
import com.faithcom.mybooks.ui.theme.MyBooksTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyBooksTheme {

                val db = remember {
                    DatabaseProvider.getBookDatabase(this)
                }

                val repo = remember {
                    BookRepository(db.bookDao())
                }
                val viewModel: BookViewmodel = viewModel(
                    factory = BookViewmodelFactory(repo)
                )

                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = NavScreen.Books.route
                ) {
                    composable(
                        route = NavScreen.Books.route,
                        enterTransition = {
                            slideInHorizontally(
                                initialOffsetX = { -it } // coming back from detail
                            )
                        },
                        exitTransition = {
                            slideOutHorizontally(
                                targetOffsetX = { -it }
                            )
                        }
                    ) {
                        BooksScreen(
                            viewModel,
                            onBookClick = { bookId ->
                                navController.navigate(NavScreen.BookDetail.createRoute(bookId))
                            }
                        )
                    }

                    composable(
                        route = NavScreen.BookDetail.routeWithArgument,
                        arguments = listOf(
                            navArgument(NavScreen.BookDetail.argument0) { type = NavType.IntType}
                        ),
                        enterTransition = {
                            slideInHorizontally(
                                initialOffsetX = { it } // from right → detail
                            )
                        },
                        exitTransition = {
                            slideOutHorizontally(
                                targetOffsetX = { it } // detail exits → right
                            )
                        }
                    ) { backStackEntry ->
                        val bookId = backStackEntry.arguments
                            ?.getInt(NavScreen.BookDetail.argument0) ?: 0

                        BookDetailScreen(
                            bookId,
                            viewModel,
                            onBackClick = {
                                navController.navigateUp()
                            },
                            onNavigateBack = {
                                navController.popBackStack()
                            }
                        )
                    }
                }
            }
        }
    }
}