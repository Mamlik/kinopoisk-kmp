package app.kadr.shared

import app.kadr.domain.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class DefaultMovieRepository(
    private val catalog: Catalog,
    private val local: Favorites,
) : MovieRepository {
    // Previews already received from the feed can still be saved after a disconnect.
    private val previews = linkedMapOf<Int, Movie>()
    private val lock = Mutex()

    override suspend fun discover(number: Int, collection: CollectionType, search: String): Page {
        val page = catalog.page(number, collection, search)
        lock.withLock {
            page.movies.forEach { previews[it.id] = it }
            while (previews.size > 1000) previews.remove(previews.keys.first())
        }
        return page
    }

    override suspend fun details(id: Int): MovieDetails {
        local.find(id)?.let { return MovieDetails(it, saved = true) }
        return try {
            MovieDetails(catalog.details(id), saved = false)
        } catch (cancel: CancellationException) {
            throw cancel
        } catch (error: Exception) {
            val preview = lock.withLock { previews[id] } ?: throw error
            MovieDetails(preview, saved = false, fromPreview = true)
        }
    }

    override suspend fun changeFavorite(movie: Movie, save: Boolean) {
        if (save) local.save(movie) else local.remove(movie.id)
    }

    override fun favoriteCount() = local.observeCount()
    override suspend fun favorites(offset: Int, size: Int) = local.page(offset, size)
}
