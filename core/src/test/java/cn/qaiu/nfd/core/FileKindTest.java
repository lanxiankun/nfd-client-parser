package cn.qaiu.nfd.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class FileKindTest {

    @Test
    void foldersWinOverAnyName() {
        assertEquals(FileKind.FOLDER, FileKind.of("photos.zip", true));
        assertEquals(FileKind.FOLDER, FileKind.of(null, true));
    }

    @Test
    void mapsEveryListedExtension() {
        Map<FileKind, List<String>> expected = Map.of(
                FileKind.ARCHIVE, List.of("zip", "rar", "7z", "tar", "gz", "bz2", "xz", "iso"),
                FileKind.VIDEO, List.of("mp4", "mkv", "avi", "mov", "wmv", "flv", "webm", "rmvb", "ts"),
                FileKind.AUDIO, List.of("mp3", "flac", "wav", "aac", "ogg", "m4a", "wma"),
                FileKind.IMAGE, List.of("png", "jpg", "jpeg", "gif", "webp", "svg", "bmp", "heic", "ico", "psd"),
                FileKind.INSTALLER, List.of("apk", "exe", "msi", "dmg", "pkg", "deb", "rpm", "appimage", "ipa"),
                FileKind.CODE, List.of("java", "kt", "py", "js", "json", "xml", "yml", "yaml", "sh", "html", "css",
                        "sql", "c", "cpp", "go", "rs"));
        expected.forEach((kind, extensions) -> extensions.forEach(extension ->
                assertEquals(kind, FileKind.of("file." + extension, false), extension)));
    }

    @Test
    void splitsDocumentsByApplication() {
        assertEquals(FileKind.PDF, FileKind.of("手册.pdf", false));
        assertEquals(FileKind.WORD, FileKind.of("a.doc", false));
        assertEquals(FileKind.WORD, FileKind.of("a.docx", false));
        assertEquals(FileKind.SPREADSHEET, FileKind.of("a.xls", false));
        assertEquals(FileKind.SPREADSHEET, FileKind.of("a.xlsx", false));
        assertEquals(FileKind.SPREADSHEET, FileKind.of("a.csv", false));
        assertEquals(FileKind.PRESENTATION, FileKind.of("a.ppt", false));
        assertEquals(FileKind.PRESENTATION, FileKind.of("a.pptx", false));
        for (String extension : List.of("txt", "md", "rtf", "epub")) {
            assertEquals(FileKind.TEXT, FileKind.of("a." + extension, false), extension);
        }
    }

    @Test
    void ignoresCaseAndStraySpacesOrDots() {
        assertEquals(FileKind.VIDEO, FileKind.of("Movie.MKV", false));
        assertEquals(FileKind.INSTALLER, FileKind.of("  NFD.AppImage ", false));
        assertEquals(FileKind.IMAGE, FileKind.of("cover.JPG.", false));
    }

    @Test
    void usesTheLastExtension() {
        assertEquals(FileKind.ARCHIVE, FileKind.of("src.tar.gz", false));
        assertEquals(FileKind.TEXT, FileKind.of("v1.2.3-notes.txt", false));
    }

    @Test
    void treatsSplitVolumesAsArchives() {
        assertEquals(FileKind.ARCHIVE, FileKind.of("movie.7z.001", false));
        assertEquals(FileKind.ARCHIVE, FileKind.of("backup.zip.012", false));
        assertEquals(FileKind.FILE, FileKind.of("track.001", false));
    }

    @Test
    void fallsBackToTheProviderTypeThenToAPlainFile() {
        assertEquals(FileKind.VIDEO, FileKind.of("没有扩展名", "MP4", false));
        assertEquals(FileKind.PDF, FileKind.of("report.pdf", "zip", false));
        assertEquals(FileKind.FILE, FileKind.of("README", "file", false));
        assertEquals(FileKind.FILE, FileKind.of(".env", false));
        assertEquals(FileKind.FILE, FileKind.of("archive.", false));
        assertEquals(FileKind.FILE, FileKind.of("data.unknownext", false));
        assertEquals(FileKind.FILE, FileKind.of(null, null, false));
    }

    @Test
    void everyKindHasALabel() {
        for (FileKind kind : FileKind.values()) {
            assertFalse(kind.label().isBlank(), kind.name());
        }
    }
}
