package app.kadr.main

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import app.kadr.domain.CollectionType
import app.kadr.resources.*
import app.kadr.ui.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun MainScreen(
    state: MainState, onEvent: (MainEvent) -> Unit, openMovie: (Int) -> Unit,
    openFavorites: () -> Unit, nextLanguage: String, switchLanguage: () -> Unit, demo: Boolean,
) {
    MovieGrid(state.movies, state.loading, state.hasNext, state.problem,
        more = { onEvent(MainEvent.More) }, open = openMovie,
        header = {
            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    val wide = maxWidth >= 740.dp
                    val narrow = maxWidth < 310.dp
                    val search: @Composable (Modifier) -> Unit = { modifier ->
                        SearchField(state.query, { onEvent(MainEvent.Search(it)) }, modifier)
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Brand()
                            Spacer(Modifier.weight(1f))
                            if (wide) {
                                search(Modifier.widthIn(max = 410.dp).weight(3f))
                                Spacer(Modifier.weight(1f))
                            }
                            val language = stringResource(Res.string.language)
                            TextButton(onClick = switchLanguage, modifier = Modifier.semantics {
                                contentDescription = language
                            }) { Text(nextLanguage, color = Muted, fontWeight = FontWeight.Bold) }
                            val label = stringResource(Res.string.favorites)
                            Button(onClick = openFavorites, colors = ButtonDefaults.buttonColors(
                                containerColor = Panel, contentColor = Paper),
                                contentPadding = PaddingValues(horizontal = 13.dp),
                                modifier = Modifier.semantics { contentDescription = label }) {
                                Bookmark(true, Accent)
                                if (!narrow) {
                                    Spacer(Modifier.width(6.dp))
                                    Text(label)
                                }
                            }
                        }
                        if (!wide) search(Modifier.fillMaxWidth())
                    }
                }
                if (demo) Text(stringResource(Res.string.sample), color = Muted, fontSize = 13.sp)
                if (state.query.isBlank()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                        CollectionType.entries.forEach { type ->
                            val active = state.collection == type
                            val text = when (type) {
                                CollectionType.POPULAR -> Res.string.popular
                                CollectionType.TOP -> Res.string.top
                            }
                            Column(Modifier.clickable { onEvent(MainEvent.Select(type)) }
                                .semantics { selected = active }) {
                                Text(stringResource(text), fontSize = 21.sp,
                                    fontWeight = FontWeight.Bold, color = if (active) Paper else Muted)
                                Spacer(Modifier.height(9.dp))
                                if (active) Spacer(Modifier.size(32.dp, 3.dp).background(Accent, CircleShape))
                            }
                        }
                    }
                } else Text(stringResource(Res.string.results), fontSize = 21.sp, fontWeight = FontWeight.Bold)
            }
        },
        empty = { Text(stringResource(Res.string.empty), color = Muted) },
    )
}

@Composable
private fun SearchField(value: String, update: (String) -> Unit, modifier: Modifier) {
    val hint = stringResource(Res.string.search)
    BasicTextField(
        value, update, modifier.heightIn(min = 48.dp).clip(RoundedCornerShape(14.dp))
            .background(Panel).semantics { contentDescription = hint },
        singleLine = true, textStyle = TextStyle(color = Paper, fontSize = 16.sp),
        cursorBrush = SolidColor(Accent),
        decorationBox = { input ->
            Row(Modifier.padding(start = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Canvas(Modifier.size(20.dp)) {
                    val w = size.width
                    drawCircle(Muted, .32f*w, Offset(.41f*w, .41f*w), style = Stroke(1.8.dp.toPx()))
                    drawLine(Muted, Offset(.65f*w, .65f*w), Offset(.92f*w, .92f*w), 1.8.dp.toPx(), StrokeCap.Round)
                }
                Box(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                    if (value.isEmpty()) Text(hint, color = Muted)
                    input()
                }
                if (value.isNotEmpty()) {
                    val clear = stringResource(Res.string.clear)
                    IconButton(onClick = { update("") }, modifier = Modifier.semantics {
                        contentDescription = clear
                    }) { Text("×", fontSize = 24.sp) }
                }
            }
        },
    )
}
