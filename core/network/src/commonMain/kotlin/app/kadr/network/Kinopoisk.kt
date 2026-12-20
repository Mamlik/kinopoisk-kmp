package app.kadr.network

import app.kadr.domain.*
import io.ktor.client.*
import io.ktor.client.plugins.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

class Kinopoisk(
    private val key: String,
    private val client: HttpClient = HttpClient {
        followRedirects = false
        install(HttpTimeout) { requestTimeoutMillis = 12_000 }
    },
) : Catalog {
    private val codec = Json { ignoreUnknownKeys = true }

    private suspend inline fun <reified T> request(
        path: String, crossinline params: HttpRequestBuilder.() -> Unit = {},
    ): T {
        val response = client.get("https://kinopoiskapiunofficial.tech/api/v2.2/films$path") {
            header("X-API-KEY", key)
            accept(ContentType.Application.Json)
            params()
        }
        when (response.status.value) {
            200 -> return codec.decodeFromString<T>(response.bodyAsText())
            401, 403 -> throw ApiFailure(Problem.ACCESS)
            402, 429 -> throw ApiFailure(Problem.LIMIT)
            else -> throw ApiFailure(Problem.CONNECTION)
        }
    }

    override suspend fun page(number: Int, collection: CollectionType, search: String): Page {
        val searching = search.isNotBlank()
        val dto = request<Feed>(if (searching) "" else "/collections") {
            parameter("page", number)
            if (searching) {
                parameter("keyword", search)
                parameter("type", "FILM")
                parameter("order", "NUM_VOTE")
            } else {
                parameter("type", when (collection) {
                    CollectionType.POPULAR -> "TOP_POPULAR_MOVIES"
                    CollectionType.TOP -> "TOP_250_MOVIES"
                })
            }
        }
        val last = minOf(dto.totalPages, if (searching) 20 else 50)
        return Page(dto.items.map { it.movie() }, dto.items.isNotEmpty() && number < last)
    }

    override suspend fun details(id: Int) = request<Film>("/$id").movie()
}

@Serializable private data class Feed(val totalPages: Int, val items: List<Film>)
@Serializable private data class Genre(val genre: String)
@Serializable private data class Country(val country: String)

@Serializable
private data class Film(
    val kinopoiskId: Int,
    val nameRu: String? = null,
    val nameOriginal: String? = null,
    val nameEn: String? = null,
    val year: Int? = null,
    val ratingKinopoisk: Double? = null,
    val posterUrlPreview: String? = null,
    val posterUrl: String? = null,
    val genres: List<Genre> = emptyList(),
    val countries: List<Country> = emptyList(),
    val description: String? = null,
    val shortDescription: String? = null,
    val filmLength: Int? = null,
) {
    fun movie() = Movie(
        id = kinopoiskId,
        title = nameRu ?: nameOriginal ?: nameEn ?: "#$kinopoiskId",
        original = nameOriginal ?: nameEn,
        year = year,
        rating = ratingKinopoisk,
        poster = (posterUrlPreview ?: posterUrl)?.replaceFirst("http://", "https://"),
        genres = genres.joinToString(", ") { it.genre },
        countries = countries.joinToString(", ") { it.country },
        description = description ?: shortDescription,
        minutes = filmLength,
    )
}
