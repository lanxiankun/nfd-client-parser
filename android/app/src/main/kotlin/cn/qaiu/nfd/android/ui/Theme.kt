package cn.qaiu.nfd.android.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Same neutral charcoal / soft grey palette as the desktop client (desktop/src/main/resources/app.css).
private val DarkColors = darkColorScheme(
    primary = Color(0xFF5B9BFF),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF1D3560),
    onPrimaryContainer = Color(0xFFD7E5FF),
    secondaryContainer = Color(0xFF2C2D33),
    onSecondaryContainer = Color(0xFFE7E8EB),
    background = Color(0xFF141518),
    onBackground = Color(0xFFE7E8EB),
    surface = Color(0xFF141518),
    onSurface = Color(0xFFE7E8EB),
    surfaceVariant = Color(0xFF26272C),
    onSurfaceVariant = Color(0xFF9A9DA6),
    surfaceContainerLowest = Color(0xFF101113),
    surfaceContainerLow = Color(0xFF18191C),
    surfaceContainer = Color(0xFF1B1C20),
    surfaceContainerHigh = Color(0xFF212226),
    surfaceContainerHighest = Color(0xFF222327),
    outline = Color(0xFF3A3B41),
    outlineVariant = Color(0xFF2D2E33),
    error = Color(0xFFFF7A7A),
    errorContainer = Color(0xFF3B1E22),
    onErrorContainer = Color(0xFFFFC4C4),
)

private val LightColors = lightColorScheme(
    primary = Color(0xFF2563EB),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDDE7FD),
    onPrimaryContainer = Color(0xFF0B2A66),
    secondaryContainer = Color(0xFFDFE5F2),
    onSecondaryContainer = Color(0xFF1C1F25),
    background = Color(0xFFF3F4F6),
    onBackground = Color(0xFF1C1F25),
    surface = Color(0xFFF3F4F6),
    onSurface = Color(0xFF1C1F25),
    surfaceVariant = Color(0xFFECEEF1),
    onSurfaceVariant = Color(0xFF646974),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF7F8FA),
    surfaceContainer = Color(0xFFEAECEF),
    surfaceContainerHigh = Color(0xFFFFFFFF),
    surfaceContainerHighest = Color(0xFFFFFFFF),
    outline = Color(0xFFD8DBE0),
    outlineVariant = Color(0xFFE4E6EA),
    error = Color(0xFFD93636),
    errorContainer = Color(0xFFFDE4E4),
    onErrorContainer = Color(0xFF7A1414),
)

private val NfdShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun NfdTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        shapes = NfdShapes,
        content = content,
    )
}

/** Rounded card with a hairline edge, as used by the grouped settings sections. */
@Composable
internal fun SectionCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHighest),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        content = content,
    )
}

/** Small rounded status pill, e.g. 「已完成」「已配置」. */
@Composable
internal fun StatusPill(text: String, active: Boolean) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        contentColor = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
    ) {
        Text(text, Modifier.padding(horizontal = 10.dp, vertical = 3.dp), style = MaterialTheme.typography.labelMedium)
    }
}
