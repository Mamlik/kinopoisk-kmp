package app.kadr

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.intl.Locale
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.*
import androidx.navigation3.ui.NavDisplay
import app.kadr.detail.*
import app.kadr.domain.*
import app.kadr.favorites.*
import app.kadr.main.*
import app.kadr.network.*
import app.kadr.shared.DefaultMovieRepository
import app.kadr.ui.KadrTheme

private sealed interface Route {
    data object Home : Route
    data object Saved : Route
    data class Film(val id: Int) : Route
}

private val routesSaver = listSaver<androidx.compose.runtime.snapshots.SnapshotStateList<Route>, String>(
    save = { stack -> stack.map { route ->
        when (route) {
            Route.Home -> "home"
            Route.Saved -> "favorites"
            is Route.Film -> route.id.toString()
        }
    } },
    restore = { list -> list.map {
        when (it) {
            "home" -> Route.Home
            "favorites" -> Route.Saved
            else -> Route.Film(it.toInt())
        }
    }.toMutableStateList() },
)

internal class Graph(
    favorites: Favorites,
    source: Catalog = if (API_KEY.isBlank()) SampleCatalog() else Kinopoisk(API_KEY),
) {
    val demo = source is SampleCatalog
    private val repository = DefaultMovieRepository(source, favorites)
    fun main() = MainViewModel(DiscoverMovies(repository))
    fun favorites() = FavoritesViewModel(GetFavorites(repository))
    fun detail(id: Int) = DetailViewModel(id, GetMovie(repository), SetFavorite(repository))
}

internal expect fun setLanguage(tag: String)

@Composable
internal fun Kadr(graph: Graph) {
    val stack = rememberSaveable(saver = routesSaver) { mutableStateListOf<Route>(Route.Home) }
    val back: () -> Unit = { if (stack.size > 1) stack.removeAt(stack.lastIndex) }
    val open: (Int) -> Unit = { if (stack.last() !is Route.Film) stack.add(Route.Film(it)) }
    var language by rememberSaveable { mutableStateOf(Locale.current.language) }
    val next = if (language == "ru") "en" else "ru"

    KadrTheme {
        NavDisplay(
            modifier = Modifier.fillMaxSize().safeDrawingPadding(),
            backStack = stack,
            onBack = back,
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            entryProvider = entryProvider {
                entry<Route.Home> {
                    val vm = viewModel { graph.main() }
                    val state by vm.state.collectAsState()
                    key(language) {
                        MainScreen(state, vm::accept, open,
                            openFavorites = { if (stack.last() == Route.Home) stack.add(Route.Saved) },
                            nextLanguage = next.uppercase(),
                            switchLanguage = {
                                setLanguage(next)
                                language = next
                            },
                            demo = graph.demo,
                        )
                    }
                }
                entry<Route.Saved> {
                    val vm = viewModel { graph.favorites() }
                    val state by vm.state.collectAsState()
                    FavoritesScreen(state, vm::more, open, back)
                }
                entry<Route.Film> { film ->
                    val vm = viewModel { graph.detail(film.id) }
                    val state by vm.state.collectAsState()
                    DetailScreen(state, vm::accept, back)
                }
            },
        )
    }
}
