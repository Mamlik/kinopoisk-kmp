package app.kadr

import android.os.LocaleList
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import app.kadr.db.createFavorites
import java.util.Locale

private var applicationGraph: Graph? = null

internal actual fun setLanguage(tag: String) {
    LocaleList.setDefault(LocaleList(Locale.forLanguageTag(tag)))
}

@Composable
fun AndroidApp() {
    val context = LocalContext.current.applicationContext
    val graph = remember {
        applicationGraph ?: Graph(createFavorites(context)).also { applicationGraph = it }
    }
    Kadr(graph)
}
