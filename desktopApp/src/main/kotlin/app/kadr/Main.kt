package app.kadr

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.*
import java.awt.Dimension

fun main() = application {
    Window(
        title = "Kadr",
        state = rememberWindowState(width = 1140.dp, height = 800.dp),
        onCloseRequest = ::exitApplication,
    ) {
        window.minimumSize = Dimension(320, 420)
        DesktopApp()
    }
}
