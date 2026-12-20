package app.kadr.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import app.kadr.domain.Problem
import app.kadr.resources.*
import org.jetbrains.compose.resources.stringResource

val Ink = Color(0xFF101114)
val Panel = Color(0xFF202228)
val Muted = Color(0xFFA8ABB5)
val Accent = Color(0xFFFF7049)
val Paper = Color(0xFFFFF8EE)

@Composable
fun KadrTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = darkColorScheme(
        background = Ink, surface = Ink, primary = Accent, onPrimary = Ink,
        onBackground = Paper, onSurface = Paper, surfaceVariant = Panel,
    )) {
        Surface(Modifier.fillMaxSize()) { content() }
    }
}

@Composable
fun Brand() {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
        Canvas(Modifier.size(33.dp).clip(RoundedCornerShape(10.dp)).background(Accent)) {
            val w = size.width
            drawPath(Path().apply {
                moveTo(w * .36f, w * .24f)
                lineTo(w * .76f, w * .50f)
                lineTo(w * .36f, w * .76f)
                close()
            }, Ink)
        }
        Text(stringResource(Res.string.brand), fontWeight = FontWeight.Black,
            fontSize = 26.sp, letterSpacing = (-1).sp)
    }
}

@Composable
fun Bookmark(saved: Boolean, color: Color = Paper) {
    Canvas(Modifier.size(19.dp)) {
        val w = size.width
        val path = Path().apply {
            moveTo(.19f*w, .10f*w)
            lineTo(.81f*w, .10f*w)
            lineTo(.81f*w, .91f*w)
            lineTo(.5f*w, .70f*w)
            lineTo(.19f*w, .91f*w)
            close()
        }
        if (saved) drawPath(path, color)
        else drawPath(path, color, style = Stroke(1.7.dp.toPx(), join = StrokeJoin.Round))
    }
}

@Composable
fun PageHeader(label: String, onBack: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        val back = stringResource(Res.string.back)
        IconButton(onClick = onBack, modifier = Modifier.background(Panel, CircleShape)
            .semantics { contentDescription = back }) {
            Canvas(Modifier.size(20.dp)) {
                val w = size.width
                val start = Offset(.14f*w, .5f*w)
                listOf(Offset(.88f*w, .5f*w), Offset(.48f*w, .16f*w), Offset(.48f*w, .84f*w)).forEach {
                    drawLine(Paper, start, it, 2.dp.toPx(), StrokeCap.Round)
                }
            }
        }
        Text(label, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun Notice(problem: Problem, retry: () -> Unit) {
    val message = when (problem) {
        Problem.LIMIT -> Res.string.limit
        Problem.ACCESS -> Res.string.access
        Problem.STORAGE -> Res.string.storage
        Problem.CONNECTION -> Res.string.connection
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(stringResource(message), color = Muted)
        TextButton(onClick = retry) { Text(stringResource(Res.string.retry)) }
    }
}
