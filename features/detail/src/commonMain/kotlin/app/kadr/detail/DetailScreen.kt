package app.kadr.detail

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import app.kadr.domain.MovieDetails
import app.kadr.resources.*
import app.kadr.ui.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun DetailScreen(state: DetailState, event: (DetailEvent) -> Unit, back: () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth >= 720.dp
        Column(Modifier.align(Alignment.TopCenter).widthIn(max = 1110.dp).fillMaxWidth()
            .verticalScroll(rememberScrollState()).padding(if (wide) 38.dp else 18.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)) {
            PageHeader(stringResource(Res.string.details), back)
            val item = state.details
            if (item == null) {
                Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                    state.problem?.let { Notice(it) { event(DetailEvent.LOAD) } }
                        ?: CircularProgressIndicator()
                }
            } else if (wide) {
                Row(horizontalArrangement = Arrangement.spacedBy(38.dp)) {
                    Poster(item.movie, Modifier.weight(.37f))
                    Box(Modifier.weight(.63f)) { Description(item, state, event) }
                }
            } else {
                Poster(item.movie, Modifier.align(Alignment.CenterHorizontally).widthIn(max = 230.dp).fillMaxWidth(.65f))
                Description(item, state, event)
            }
        }
    }
}

@Composable
private fun Description(item: MovieDetails, state: DetailState, event: (DetailEvent) -> Unit) {
    val movie = item.movie
    Column(verticalArrangement = Arrangement.spacedBy(15.dp)) {
        Text(movie.title, fontWeight = FontWeight.Black, fontSize = 32.sp, lineHeight = 37.sp)
        movie.original?.takeIf { it != movie.title }?.let { Text(it, color = Muted, fontSize = 17.sp) }
        val minutes = stringResource(Res.string.minutes)
        val facts = listOfNotNull(movie.year?.toString(), movie.minutes?.let { "$it $minutes" },
            movie.countries.takeIf { it.isNotBlank() })
        if (facts.isNotEmpty()) Text(facts.joinToString("  ·  "), color = Paper)
        if (movie.genres.isNotBlank()) Text(movie.genres, color = Muted)
        Button(onClick = { event(DetailEvent.TOGGLE) }, enabled = !state.busy,
            modifier = Modifier.heightIn(min = 50.dp), colors = ButtonDefaults.buttonColors(
                containerColor = if (item.saved) Panel else Accent,
                contentColor = if (item.saved) Paper else Ink,
            )) {
            Bookmark(item.saved, LocalContentColor.current)
            Spacer(Modifier.width(9.dp))
            Text(stringResource(if (item.saved) Res.string.remove else Res.string.save))
        }
        state.problem?.let { Notice(it) { event(DetailEvent.TOGGLE) } }
        if (item.fromPreview) Text(stringResource(Res.string.preview), color = Muted)
        HorizontalDivider(color = Panel)
        Text(stringResource(Res.string.synopsis), fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(movie.description ?: stringResource(Res.string.no_description),
            color = Paper.copy(alpha = .85f), fontSize = 17.sp, lineHeight = 26.sp)
    }
}
