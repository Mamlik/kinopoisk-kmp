package app.kadr.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.kadr.domain.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class MainState(
    val movies: List<Movie> = emptyList(),
    val collection: CollectionType = CollectionType.POPULAR,
    val query: String = "",
    val loading: Boolean = false,
    val hasNext: Boolean = true,
    val problem: Problem? = null,
)

sealed interface MainEvent {
    data class Search(val text: String) : MainEvent
    data class Select(val collection: CollectionType) : MainEvent
    data object More : MainEvent
}

class MainViewModel(private val discover: DiscoverMovies) : ViewModel() {
    private val current = MutableStateFlow(MainState())
    val state = current.asStateFlow()
    private var request: Job? = null
    private var page = 1

    init { load() }

    fun accept(event: MainEvent) {
        when (event) {
            is MainEvent.Search -> reset(MainState(collection = current.value.collection, query = event.text))
            is MainEvent.Select -> reset(MainState(collection = event.collection))
            MainEvent.More -> load()
        }
    }

    private fun reset(next: MainState) {
        request?.cancel()
        page = 1
        current.value = next
        load()
    }

    private fun load() {
        val before = current.value
        if (before.loading || !before.hasNext) return
        current.value = before.copy(loading = true, problem = null)
        request = viewModelScope.launch {
            try {
                if (before.query.isNotBlank() && page == 1) delay(450)
                val result = discover(page, before.collection, before.query)
                ensureActive()
                page++
                current.value = before.copy(
                    movies = (before.movies + result.movies).distinctBy { it.id },
                    hasNext = result.hasNext, problem = null,
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                ensureActive()
                current.value = before.copy(problem = (e as? ApiFailure)?.problem ?: Problem.CONNECTION)
            }
        }
    }
}
