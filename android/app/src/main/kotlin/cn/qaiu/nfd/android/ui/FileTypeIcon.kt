package cn.qaiu.nfd.android.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import cn.qaiu.nfd.android.daemon.Entry
import cn.qaiu.nfd.core.FileKind

/** Sheet colour plus a white glyph drawn as fill, as stroke, or both. */
data class FileTypeStyle(val color: Color, val fillGlyph: String? = null, val strokeGlyph: String? = null)

/** Same 20×20 paths and colours as the desktop client (desktop/.../FileIcons.java). */
object FileTypeIcons {
    const val SHEET = "M5 1.75h7.25l4.25 4.25v11a1.25 1.25 0 0 1-1.25 1.25h-10.25" +
        "a1.25 1.25 0 0 1-1.25-1.25v-14a1.25 1.25 0 0 1 1.25-1.25z"
    const val FOLD = "M12.25 1.75v3a1.25 1.25 0 0 0 1.25 1.25h3z"
    const val FOLDER_BACK = "M1.75 5a1.5 1.5 0 0 1 1.5-1.5h4.1l1.9 2h7.5a1.5 1.5 0 0 1 1.5 1.5v8.75" +
        "a1.5 1.5 0 0 1-1.5 1.5h-13.5a1.5 1.5 0 0 1-1.5-1.5z"
    const val FOLDER_FRONT = "M1.75 8.25a1.5 1.5 0 0 1 1.5-1.5h13.5a1.5 1.5 0 0 1 1.5 1.5v7.5" +
        "a1.5 1.5 0 0 1-1.5 1.5h-13.5a1.5 1.5 0 0 1-1.5-1.5z"
    val FolderBack = Color(0xFFDB9F2E)

    val styles: Map<FileKind, FileTypeStyle> = mapOf(
        FileKind.FOLDER to FileTypeStyle(Color(0xFFF5B83D)),
        FileKind.ARCHIVE to FileTypeStyle(
            Color(0xFF8B5CF6),
            fillGlyph = "M8.75 1.75h1.5v1.5h-1.5z M10.25 3.25h1.5v1.5h-1.5z M8.75 4.75h1.5v1.5h-1.5z M10.25 6.25h1.5v1.5h-1.5z",
            strokeGlyph = "M8.6 9.5h2.8v4.5h-2.8z M8.6 11.75h2.8",
        ),
        FileKind.VIDEO to FileTypeStyle(Color(0xFFEC4899), fillGlyph = "M8.25 9.5v6l5-3z"),
        FileKind.AUDIO to FileTypeStyle(
            Color(0xFF14B8A6),
            fillGlyph = "M12.25 8.5h2.5v1.75h-1.25v4.65h-1.25z M10.6 13a1.9 1.9 0 1 1 0 3.8a1.9 1.9 0 1 1 0-3.8z",
        ),
        FileKind.IMAGE to FileTypeStyle(
            Color(0xFF0EA5E9),
            fillGlyph = "M5.75 16l2.9-3.75l2 2.4l1.5-1.75l2.1 3.1z M12.25 8.6a1.2 1.2 0 1 1 0 2.4a1.2 1.2 0 1 1 0-2.4z",
        ),
        FileKind.PDF to FileTypeStyle(Color(0xFFEF4444), strokeGlyph = "M8.25 16v-6.5h2.5a1.9 1.9 0 0 1 0 3.8h-2.5"),
        FileKind.WORD to FileTypeStyle(Color(0xFF2563EB), strokeGlyph = "M6.25 9.75l1.4 5.75l2.35-4.25l2.35 4.25l1.4-5.75"),
        FileKind.SPREADSHEET to FileTypeStyle(
            Color(0xFF16A34A),
            strokeGlyph = "M6.25 9.25h7.5v6.5h-7.5z M6.25 12.5h7.5 M10 9.25v6.5",
        ),
        FileKind.PRESENTATION to FileTypeStyle(
            Color(0xFFF97316),
            fillGlyph = "M9.5 9.75v3.75h3.75a3.75 3.75 0 1 1-3.75-3.75z M10.75 8.5a3.75 3.75 0 0 1 3.75 3.75h-3.75z",
        ),
        FileKind.TEXT to FileTypeStyle(Color(0xFF64748B), strokeGlyph = "M6.5 9.75h7 M6.5 12.25h7 M6.5 14.75h4.5"),
        FileKind.INSTALLER to FileTypeStyle(
            Color(0xFF65A30D),
            strokeGlyph = "M10 8.75v5 M7.75 11.75l2.25 2.25l2.25-2.25 M6.5 16h7",
        ),
        FileKind.CODE to FileTypeStyle(
            Color(0xFF6366F1),
            strokeGlyph = "M8 10l-2.25 2.5l2.25 2.5 M12 10l2.25 2.5l-2.25 2.5 M10.75 9.5l-1.5 6",
        ),
        FileKind.FILE to FileTypeStyle(Color(0xFF94A3B8)),
    )

    private val vectors = HashMap<FileKind, ImageVector>()

    fun vector(kind: FileKind): ImageVector = synchronized(vectors) {
        vectors.getOrPut(kind) { build(kind) }
    }

    private fun build(kind: FileKind): ImageVector {
        val style = styles.getValue(kind)
        val builder = ImageVector.Builder(
            name = "file_${kind.name.lowercase()}",
            defaultWidth = 20.dp,
            defaultHeight = 20.dp,
            viewportWidth = 20f,
            viewportHeight = 20f,
        )
        if (kind == FileKind.FOLDER) {
            builder.addPath(addPathNodes(FOLDER_BACK), fill = SolidColor(FolderBack))
            builder.addPath(addPathNodes(FOLDER_FRONT), fill = SolidColor(style.color))
        } else {
            builder.addPath(addPathNodes(SHEET), fill = SolidColor(style.color))
            builder.addPath(addPathNodes(FOLD), fill = SolidColor(Color.White.copy(alpha = 0.45f)))
            style.fillGlyph?.let { builder.addPath(addPathNodes(it), fill = SolidColor(Color.White)) }
            style.strokeGlyph?.let {
                builder.addPath(
                    addPathNodes(it),
                    stroke = SolidColor(Color.White),
                    strokeLineWidth = 1.5f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round,
                )
            }
        }
        return builder.build()
    }
}

val Entry.kind: FileKind get() = FileKind.of(fileName, fileType, folder)

/** The type icon on a soft tile tinted with the type's colour. */
@Composable
fun FileTypeIcon(kind: FileKind, modifier: Modifier = Modifier, tile: Dp = 40.dp, icon: Dp = 26.dp) {
    val color = FileTypeIcons.styles.getValue(kind).color
    Box(
        modifier
            .size(tile)
            .background(color.copy(alpha = 0.14f), RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            FileTypeIcons.vector(kind),
            contentDescription = kind.label(),
            tint = Color.Unspecified,
            modifier = Modifier.size(icon),
        )
    }
}
