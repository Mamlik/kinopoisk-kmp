package app.kadr

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.*
import androidx.compose.ui.test.v2.runSkikoComposeUiTest
import app.kadr.db.createFavorites
import app.kadr.domain.*
import java.nio.file.Files
import java.util.Locale
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class NavigationTest {
    private val catalog = object : Catalog {
        val movie = Movie(301, "Матрица", "The Matrix", 1999, 8.5, description = "Описание")
        override suspend fun page(number: Int, collection: CollectionType, search: String) =
            Page(listOf(movie), false)
        override suspend fun details(id: Int) = movie.also { check(it.id == id) }
    }

    @Test fun compact() = exercise(390f)
    @Test fun expanded() = exercise(1100f)

    private fun exercise(width: Float) {
        val previous = Locale.getDefault()
        val dir = Files.createTempDirectory("kadr-ui").toFile()
        try {
            setLanguage("en")
            val graph = Graph(createFavorites(dir), catalog)
            runSkikoComposeUiTest(size = Size(width, 860f)) {
                fun find(text: String): SemanticsNodeInteraction {
                    waitUntil(timeoutMillis = 8_000) {
                        onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
                    }
                    return onNodeWithText(text)
                }
                setContent { Kadr(graph) }
                find("Popular").assertIsDisplayed()
                find("RU").performClick()
                find("Популярное").assertIsDisplayed()
                find("Матрица").performClick()
                find("В избранное").performScrollTo().performClick()
                find("Убрать из избранного").assertExists()
                onNodeWithContentDescription("Назад").performClick()
                find("Избранное").performClick()
                find("Матрица").performClick()
                find("Убрать из избранного").performScrollTo().performClick()
                find("В избранное").assertExists()
                onNodeWithContentDescription("Назад").performClick()
                find("Здесь будут ваши фильмы").assertExists()
            }
        } finally {
            Locale.setDefault(previous)
            dir.deleteRecursively()
        }
    }
}
