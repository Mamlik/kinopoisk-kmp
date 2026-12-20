package app.kadr.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.kadr.domain.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class FavoritesState(
    val movies: List<Movie> = emptyList(),
    val total: Int = 0,
    val loading: Boolean = true,
    val hasNext: Boolean = false,
    val problem: Problem? = null,
)

class FavoritesViewModel(private val favorites: GetFavorites) : ViewModel() {
    private val current = MutableStateFlow(FavoritesState())
    val state = current.asStateFlow()
    private var request: Job? = null
    private var observer: Job? = null

    init { observe() }

    private fun observe() {
        observer = viewModelScope.launch {
            favorites.count().catch {
                current.value = FavoritesState(loading = false, problem = Problem.STORAGE)
            }.collect { count ->
                request?.cancel()
                current.value = FavoritesState(total = count, loading = false, hasNext = count > 0)
                more()
            }
        }
    }

    fun more() {
        val before = current.value
        if (before.loading) return
        if (before.problem != null && observer?.isActive != true) return observe()
        if (!before.hasNext) return
        current.value = before.copy(loading = true, problem = null)
        request = viewModelScope.launch {
            try {
                val page = favorites(before.movies.size)
                ensureActive()
                current.value = before.copy(movies = before.movies + page.movies,
                    hasNext = page.hasNext, problem = null)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                current.value = before.copy(problem = Problem.STORAGE)
            }
        }
    }
}
