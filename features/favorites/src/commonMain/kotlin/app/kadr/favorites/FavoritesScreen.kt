package app.kadr.favorites

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import app.kadr.resources.*
import app.kadr.ui.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun FavoritesScreen(state: FavoritesState, more: () -> Unit, open: (Int) -> Unit, back: () -> Unit) {
    MovieGrid(state.movies, state.loading, state.hasNext, state.problem, more, open,
        header = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                PageHeader(stringResource(Res.string.favorites), back)
                if (state.total > 0) Text(
                    stringResource(Res.string.offline) + "  ·  " + state.total, color = Muted,
                )
            }
        },
        empty = {
            Column(Modifier.widthIn(max = 360.dp).padding(top = 42.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Bookmark(true, Accent)
                Text(stringResource(Res.string.empty_favorites), style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center)
                Text(stringResource(Res.string.empty_hint), color = Muted, textAlign = TextAlign.Center)
                Button(onClick = back) { Text(stringResource(Res.string.catalog)) }
            }
        },
    )
}
