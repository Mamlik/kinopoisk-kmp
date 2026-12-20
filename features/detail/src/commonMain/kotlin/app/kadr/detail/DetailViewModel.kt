package app.kadr.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.kadr.domain.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

data class DetailState(
    val details: MovieDetails? = null,
    val busy: Boolean = false,
    val problem: Problem? = null,
)

enum class DetailEvent { LOAD, TOGGLE }

class DetailViewModel(
    private val id: Int,
    private val getMovie: GetMovie,
    private val setFavorite: SetFavorite,
) : ViewModel() {
    private val current = MutableStateFlow(DetailState())
    val state = current.asStateFlow()

    init { accept(DetailEvent.LOAD) }

    fun accept(event: DetailEvent) {
        val before = current.value
        if (before.busy) return
        current.value = before.copy(busy = true, problem = null)
        viewModelScope.launch {
            try {
                val result = when (event) {
                    DetailEvent.LOAD -> getMovie(id)
                    DetailEvent.TOGGLE -> {
                        val item = checkNotNull(before.details)
                        setFavorite(item.movie, !item.saved)
                        item.copy(saved = !item.saved)
                    }
                }
                current.value = DetailState(result)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val issue = if (event == DetailEvent.TOGGLE) Problem.STORAGE
                    else (e as? ApiFailure)?.problem ?: Problem.CONNECTION
                current.value = before.copy(problem = issue)
            }
        }
    }
}
