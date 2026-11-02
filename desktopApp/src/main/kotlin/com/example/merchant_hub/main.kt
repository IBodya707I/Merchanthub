package com.example.merchant_hub

import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState

fun main() = application {
    val windowState = rememberWindowState(
        position = WindowPosition(Alignment.Center),
        width = 1020.dp,
        height = 720.dp
    )
    Window(
        onCloseRequest = ::exitApplication,
        title = "Merchant Hub",
        state = windowState,
        resizable = true
    ) {
        App()
    }
}