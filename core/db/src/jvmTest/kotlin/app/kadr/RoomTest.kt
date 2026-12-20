package app.kadr.db

import app.kadr.domain.Movie
import java.nio.file.Files
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlin.test.*

class RoomTest {
    @Test
    fun pagesSurviveRestartAndDeletion() = runBlocking {
        val dir = Files.createTempDirectory("kadr-room").toFile()
        val path = dir.resolve("favorites.db").absolutePath
        val movie = Movie(23, "A", "A film", 2001, 8.5, "poster", "genre", "country", "plot", 91)
        try {
            val first = openDatabase(path)
            try {
                val store = RoomFavorites(first.favorites())
                for (id in 1..23) store.save(movie.copy(id = id))
                store.save(movie)
                assertEquals(23, store.observeCount().first())
            } finally { first.close() }

            val second = openDatabase(path)
            try {
                val store = RoomFavorites(second.favorites())
                assertEquals(movie, store.find(23))
                val pages = listOf(0, 10, 20).map { store.page(it, 10) }
                assertEquals(listOf(10, 10, 3), pages.map { it.movies.size })
                assertEquals(listOf(true, true, false), pages.map { it.hasNext })
                assertEquals((23 downTo 1).toList(), pages.flatMap { it.movies }.map { it.id })
                store.remove(23)
                assertNull(store.find(23))
                assertEquals(22, store.observeCount().first())
            } finally { second.close() }
        } finally { dir.deleteRecursively() }
        Unit
    }
}
