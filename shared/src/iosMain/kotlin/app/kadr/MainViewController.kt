package app.kadr

import androidx.compose.ui.window.ComposeUIViewController
import app.kadr.db.createFavorites
import platform.Foundation.NSUserDefaults

private val graph by lazy { Graph(createFavorites()) }

internal actual fun setLanguage(tag: String) {
    NSUserDefaults.standardUserDefaults.setObject(listOf(tag), forKey = "AppleLanguages")
}

fun MainViewController() = ComposeUIViewController { Kadr(graph) }
