package app.kadr.network

import app.kadr.domain.*
import io.ktor.client.*
import io.ktor.client.engine.mock.*
import io.ktor.http.*
import kotlinx.coroutines.test.runTest
import kotlin.test.*

class KinopoiskTest {
    @Test
    fun sendsHeaderAndRequestsExactlyOnePage() = runTest {
        val engine = MockEngine { req ->
            assertEquals("test", req.headers["X-API-KEY"])
            assertEquals("/api/v2.2/films/collections", req.url.encodedPath)
            assertEquals("2", req.url.parameters["page"])
            assertEquals("TOP_250_MOVIES", req.url.parameters["type"])
            respond("""{"totalPages":2,"items":[{"kinopoiskId":301,"nameRu":null,"nameOriginal":"The Matrix","extra":1}]}""")
        }
        HttpClient(engine).use {
            val page = Kinopoisk("test", it).page(2, CollectionType.TOP, "")
            assertEquals("The Matrix", page.movies.single().title)
            assertFalse(page.hasNext)
            assertEquals(1, engine.requestHistory.size)
        }
    }

    @Test
    fun mapsQuotaAndAccessErrors() = runTest {
        for ((status, issue) in listOf(401 to Problem.ACCESS, 402 to Problem.LIMIT, 429 to Problem.LIMIT)) {
            HttpClient(MockEngine { respond("{}", HttpStatusCode.fromValue(status)) }).use {
                val api = Kinopoisk("test", it)
                assertEquals(issue, assertFailsWith<ApiFailure> { api.details(301) }.problem)
            }
        }
    }
}
