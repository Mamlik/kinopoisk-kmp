package app.kadr

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.*
import androidx.compose.ui.test.v2.runSkikoComposeUiTest
import app.kadr.db.createFavorites
import app.kadr.domain.*
import java.nio.file.Files
import java.util.Locale
import kotlinx.coroutines.runBlocking
import kotlin.test.*

@OptIn(ExperimentalTestApi::class)
class PagesTest {
    @Test
    fun pageButtonsFetchOnlyTheNextBatch() {
        val previous = Locale.getDefault()
        val dir = Files.createTempDirectory("kadr-pages").toFile()
        val store = createFavorites(dir)
        val requested = mutableListOf<Int>()
        val source = object : Catalog {
            override suspend fun page(number: Int, collection: CollectionType, search: String): Page {
                requested += number
                return Page(listOf(Movie(number, "Film $number")), number < 2)
            }
            override suspend fun details(id: Int) = error("Unexpected network request")
        }
        try {
            setLanguage("en")
            runBlocking { for (id in 1..11) store.save(Movie(id, "Saved $id")) }
            val graph = Graph(store, source)
            runSkikoComposeUiTest(size = Size(1440f, 1150f)) {
                fun find(text: String): SemanticsNodeInteraction {
                    waitUntil(timeoutMillis = 8_000) {
                        onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
                    }
                    return onNodeWithText(text)
                }
                setContent { Kadr(graph) }
                find("Film 1").assertIsDisplayed()
                assertEquals(listOf(1), requested)
                find("Show more").performClick()
                find("Film 2").assertIsDisplayed()
                assertEquals(listOf(1, 2), requested)
                onNodeWithText("Show more").assertDoesNotExist()
                find("Favorites").performClick()
                find("Saved 11").assertIsDisplayed()
                onNodeWithText("Saved 1").assertDoesNotExist()
                find("Show more").performClick()
                find("Saved 1").assertIsDisplayed()
                onNodeWithText("Show more").assertDoesNotExist()
            }
        } finally {
            Locale.setDefault(previous)
            dir.deleteRecursively()
        }
    }
}
