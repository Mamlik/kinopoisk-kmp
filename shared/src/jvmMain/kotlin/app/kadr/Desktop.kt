package app.kadr

import androidx.compose.runtime.Composable
import app.kadr.db.createFavorites
import java.util.Locale

private val desktopGraph by lazy { Graph(createFavorites()) }

internal actual fun setLanguage(tag: String) {
    Locale.setDefault(Locale.forLanguageTag(tag))
}

@Composable
fun DesktopApp() = Kadr(desktopGraph)
