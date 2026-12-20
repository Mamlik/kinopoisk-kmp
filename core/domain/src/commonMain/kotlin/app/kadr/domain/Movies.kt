package app.kadr.domain

import kotlinx.coroutines.flow.Flow

data class Movie(
    val id: Int,
    val title: String,
    val original: String? = null,
    val year: Int? = null,
    val rating: Double? = null,
    val poster: String? = null,
    val genres: String = "",
    val countries: String = "",
    val description: String? = null,
    val minutes: Int? = null,
)

data class Page(val movies: List<Movie>, val hasNext: Boolean)
data class MovieDetails(val movie: Movie, val saved: Boolean, val fromPreview: Boolean = false)
enum class CollectionType { POPULAR, TOP }
enum class Problem { CONNECTION, ACCESS, LIMIT, STORAGE }
class ApiFailure(val problem: Problem) : Exception()

interface Catalog {
    suspend fun page(number: Int, collection: CollectionType, search: String): Page
    suspend fun details(id: Int): Movie
}

interface Favorites {
    fun observeCount(): Flow<Int>
    suspend fun find(id: Int): Movie?
    suspend fun page(offset: Int, size: Int): Page
    suspend fun save(movie: Movie)
    suspend fun remove(id: Int)
}

interface MovieRepository {
    suspend fun discover(number: Int, collection: CollectionType, search: String): Page
    suspend fun details(id: Int): MovieDetails
    suspend fun changeFavorite(movie: Movie, save: Boolean)
    fun favoriteCount(): Flow<Int>
    suspend fun favorites(offset: Int, size: Int): Page
}

class DiscoverMovies(private val repository: MovieRepository) {
    suspend operator fun invoke(page: Int, collection: CollectionType, search: String) =
        repository.discover(page, collection, search.trim())
}

class GetMovie(private val repository: MovieRepository) {
    suspend operator fun invoke(id: Int) = repository.details(id)
}

class SetFavorite(private val repository: MovieRepository) {
    suspend operator fun invoke(movie: Movie, save: Boolean) = repository.changeFavorite(movie, save)
}

class GetFavorites(private val repository: MovieRepository) {
    fun count() = repository.favoriteCount()
    suspend operator fun invoke(offset: Int) = repository.favorites(offset, size = 10)
}
