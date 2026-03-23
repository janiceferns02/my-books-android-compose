package com.faithcom.mybooks.ui

sealed class UiEvent {
    data class ShowMessage(val message: String) : UiEvent()
}