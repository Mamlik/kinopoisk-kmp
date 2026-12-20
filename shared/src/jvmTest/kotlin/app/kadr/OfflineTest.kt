package app.kadr

import app.kadr.db.createFavorites
import app.kadr.domain.*
import app.kadr.shared.DefaultMovieRepository
import java.nio.file.Files
import kotlinx.coroutines.runBlocking
import kotlin.test.*

class OfflineTest {
    @Test
    fun saveFromPreviewReadWithoutNetworkAndRemove() = runBlocking {
        val movie = Movie(301, "Матрица", description = "Описание")
        var requests = 0
        val disconnected = object : Catalog {
            override suspend fun page(number: Int, collection: CollectionType, search: String) =
                Page(listOf(movie), false)
            override suspend fun details(id: Int): Movie {
                requests++
                error("No network")
            }
        }
        val dir = Files.createTempDirectory("offline").toFile()
        try {
            val repo = DefaultMovieRepository(disconnected, createFavorites(dir))
            DiscoverMovies(repo)(1, CollectionType.POPULAR, "")
            val preview = GetMovie(repo)(movie.id)
            assertTrue(preview.fromPreview)
            SetFavorite(repo)(preview.movie, true)
            assertEquals(listOf(movie), GetFavorites(repo)(0).movies)
            assertEquals(MovieDetails(movie, true), GetMovie(repo)(movie.id))
            assertEquals(1, requests)
            SetFavorite(repo)(movie, false)
            assertTrue(GetFavorites(repo)(0).movies.isEmpty())
        } finally { dir.deleteRecursively() }
        Unit
    }
}
