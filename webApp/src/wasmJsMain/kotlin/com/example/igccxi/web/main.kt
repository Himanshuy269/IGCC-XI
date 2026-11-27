package com.example.igccxi.web

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.CanvasBasedWindow
import com.example.igccxi.web.ui.WebApp

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    CanvasBasedWindow(
        title = "IGCC XI — Cricket Live Scoring & Community",
        canvasElementId = "ComposeTarget"
    ) {
        WebApp()
    }
}
