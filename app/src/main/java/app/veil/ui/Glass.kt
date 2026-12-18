package app.veil.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Accent = Color(0xFF7AA2FF)
val TextDim = Color(0xFF9AA3B2)

@Composable
fun VeilTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Accent,
            background = Color.Black,
            surface = Color.Black,
            onSurface = Color.White,
        ),
        content = content,
    )
}

/** Fond noir profond avec deux halos diffus, pour que le verre ait quelque chose à "réfracter". */
@Composable
fun VeilBackground(modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier
            .fillMaxSize()
            .background(Color.Black)
            .drawBehind {
                val r = size.width * 0.95f
                val c1 = Offset(size.width * 0.1f, size.height * 0.08f)
                val c2 = Offset(size.width * 0.95f, size.height * 0.7f)
                drawCircle(
                    Brush.radialGradient(listOf(Color(0x403B82F6), Color.Transparent), center = c1, radius = r),
                    radius = r, center = c1,
                )
                drawCircle(
                    Brush.radialGradient(listOf(Color(0x338B5CF6), Color.Transparent), center = c2, radius = r),
                    radius = r, center = c2,
                )
            },
        content = content,
    )
}

/** Surface "liquid glass" : dégradé translucide + liseré lumineux. */
@Composable
fun Glass(
    modifier: Modifier = Modifier,
    corner: Dp = 28.dp,
    padding: Dp = 18.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(corner)
    Column(
        modifier
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Color(0x24FFFFFF), Color(0x0AFFFFFF))))
            .border(
                1.dp,
                Brush.linearGradient(listOf(Color(0x66FFFFFF), Color(0x0DFFFFFF), Color(0x33FFFFFF))),
                shape,
            )
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(padding),
        content = content,
    )
}

@Composable
fun GlassButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Boolean = false,
) {
    val shape = RoundedCornerShape(18.dp)
    val brush = if (accent) {
        Brush.verticalGradient(listOf(Color(0xFF8DB0FF), Color(0xFF5B87F0)))
    } else {
        Brush.verticalGradient(listOf(Color(0x30FFFFFF), Color(0x12FFFFFF)))
    }
    Box(
        modifier
            .clip(shape)
            .background(brush)
            .border(1.dp, Color(0x40FFFFFF), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 11.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            color = if (accent) Color.Black else Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}
