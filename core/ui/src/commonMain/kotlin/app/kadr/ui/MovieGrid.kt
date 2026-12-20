package app.kadr.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import app.kadr.domain.*
import app.kadr.resources.*
import coil3.compose.AsyncImage
import org.jetbrains.compose.resources.stringResource

@Composable
fun Poster(movie: Movie, modifier: Modifier) {
    Box(modifier.aspectRatio(2f/3).clip(RoundedCornerShape(16.dp))
        .background(Brush.linearGradient(listOf(Color(0xFF48414F), Panel))),
        contentAlignment = Alignment.Center) {
        Text(movie.title.take(1), fontWeight = FontWeight.Black, fontSize = 50.sp, color = Muted)
        AsyncImage(model = movie.poster, contentDescription = null,
            modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        movie.rating?.let {
            Row(Modifier.align(Alignment.TopStart).padding(10.dp)
                .background(Ink.copy(alpha = .88f), RoundedCornerShape(8.dp))
                .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Text("★ ", color = Color(0xFFFFCE60), fontSize = 13.sp)
                Text(it.toString(), fontWeight = FontWeight.Bold, color = Paper, fontSize = 13.sp)
            }
        }
    }
}

@Composable
fun MovieCard(movie: Movie, onOpen: (Int) -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable { onOpen(movie.id) }) {
        Poster(movie, Modifier.fillMaxWidth())
        Spacer(Modifier.height(9.dp))
        Text(movie.title, fontWeight = FontWeight.SemiBold, fontSize = 16.sp,
            maxLines = 2, overflow = TextOverflow.Ellipsis)
        val info = listOfNotNull(movie.year?.toString(), movie.genres.substringBefore(",").ifBlank { null })
        Text(info.joinToString("  ·  "), color = Muted, fontSize = 13.sp, maxLines = 1,
            overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun MovieGrid(
    movies: List<Movie>, loading: Boolean, hasNext: Boolean, problem: Problem?,
    more: () -> Unit, open: (Int) -> Unit,
    header: @Composable () -> Unit, empty: @Composable () -> Unit,
) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth >= 720.dp
        val gap = if (wide) 22.dp else 14.dp
        val columns = when {
            maxWidth < 300.dp -> 1
            maxWidth < 530.dp -> 2
            maxWidth < 720.dp -> 3
            else -> (maxWidth / 192.dp).toInt().coerceIn(4, 7)
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(horizontal = if (wide) 38.dp else 18.dp, vertical = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(gap),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) { header() }
            items(movies, key = { it.id }) { MovieCard(it, open) }
            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(Modifier.fillMaxWidth().padding(vertical = 14.dp), contentAlignment = Alignment.Center) {
                    when {
                        loading -> CircularProgressIndicator(Modifier.size(28.dp))
                        problem != null -> Notice(problem, more)
                        movies.isEmpty() -> empty()
                        hasNext -> OutlinedButton(onClick = more) { Text(stringResource(Res.string.more)) }
                    }
                }
            }
        }
    }
}
