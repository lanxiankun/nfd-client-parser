package cn.qaiu.nfd.android.ui

import cn.qaiu.nfd.android.daemon.Entry
import cn.qaiu.nfd.core.FileKind
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class FileTypeIconTest {

    private fun entry(name: String, type: String = "file", folder: Boolean = false) =
        Entry(name, "id", type, 0, "", null, folder)

    @Test
    fun entriesUseTheSharedMapping() {
        assertEquals(FileKind.FOLDER, entry("视频.mp4", folder = true).kind)
        assertEquals(FileKind.VIDEO, entry("movie.MKV").kind)
        assertEquals(FileKind.INSTALLER, entry("nfd.apk").kind)
        assertEquals(FileKind.SPREADSHEET, entry("账单.xlsx").kind)
        assertEquals(FileKind.ARCHIVE, entry("pack.7z.001").kind)
        assertEquals(FileKind.AUDIO, entry("无扩展名", type = "flac").kind)
        assertEquals(FileKind.FILE, entry("README").kind)
    }

    @Test
    fun everyKindHasItsOwnColour() {
        val colours = FileKind.entries.map { kind ->
            requireNotNull(FileTypeIcons.styles[kind]) { "no style for $kind" }.color
        }
        assertEquals(colours.size, colours.toSet().size)
    }

    @Test
    fun sheetKindsBesidesThePlainFileHaveAGlyph() {
        FileKind.entries.filter { it != FileKind.FOLDER && it != FileKind.FILE }.forEach { kind ->
            val style = FileTypeIcons.styles.getValue(kind)
            assertTrue(style.fillGlyph != null || style.strokeGlyph != null, kind.name)
        }
    }
}
