package cn.qaiu.nfd.core;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/** Icon category of a listed share entry, picked from its file name extension. */
public enum FileKind {
    FOLDER("文件夹"),
    ARCHIVE("压缩包", "zip", "rar", "7z", "tar", "gz", "tgz", "bz2", "tbz2", "xz", "txz", "zst", "lz4", "lzma",
            "z", "cab", "iso", "img", "jar"),
    VIDEO("视频", "mp4", "mkv", "avi", "mov", "wmv", "flv", "webm", "rmvb", "rm", "ts", "m2ts", "mts", "m4v",
            "mpg", "mpeg", "3gp", "vob", "f4v"),
    AUDIO("音频", "mp3", "flac", "wav", "aac", "ogg", "oga", "opus", "m4a", "wma", "ape", "alac", "aiff", "mid",
            "midi", "amr"),
    IMAGE("图片", "png", "jpg", "jpeg", "gif", "webp", "svg", "bmp", "heic", "heif", "ico", "psd", "tif", "tiff",
            "avif", "raw", "dng", "ai"),
    PDF("PDF 文档", "pdf"),
    WORD("Word 文档", "doc", "docx", "odt", "wps", "pages"),
    SPREADSHEET("表格", "xls", "xlsx", "xlsm", "csv", "ods", "et", "numbers"),
    PRESENTATION("演示文稿", "ppt", "pptx", "odp", "dps", "key"),
    TEXT("文本", "txt", "md", "markdown", "rtf", "epub", "mobi", "azw3", "log", "srt", "ass", "nfo"),
    INSTALLER("安装包", "apk", "apks", "xapk", "apkm", "hap", "exe", "msi", "msix", "dmg", "pkg", "deb", "rpm",
            "appimage", "ipa", "run", "bat", "cmd"),
    CODE("代码", "java", "kt", "kts", "py", "js", "mjs", "jsx", "tsx", "json", "xml", "yml", "yaml", "toml", "ini",
            "conf", "properties", "gradle", "sh", "ps1", "html", "htm", "css", "scss", "vue", "sql", "c", "h",
            "cpp", "cc", "hpp", "cs", "go", "rs", "rb", "php", "swift", "lua", "dart"),
    FILE("文件");

    private static final Map<String, FileKind> BY_EXTENSION = new HashMap<>();

    static {
        for (FileKind kind : values()) {
            for (String extension : kind.extensions) {
                FileKind previous = BY_EXTENSION.put(extension, kind);
                if (previous != null) {
                    throw new IllegalStateException(extension + " is listed as " + previous + " and " + kind);
                }
            }
        }
    }

    private final String label;
    private final String[] extensions;

    FileKind(String label, String... extensions) {
        this.label = label;
        this.extensions = extensions;
    }

    /** Short Chinese name, for tooltips and screen readers. */
    public String label() {
        return label;
    }

    public static FileKind of(String fileName, boolean folder) {
        return of(fileName, null, folder);
    }

    /**
     * Picks the kind from the name's extension; {@code typeHint} (a provider's file type such as
     * "mp4") is used when the name has none. ".ts" counts as video: on share links it is MPEG-TS
     * far more often than TypeScript.
     */
    public static FileKind of(String fileName, String typeHint, boolean folder) {
        if (folder) {
            return FOLDER;
        }
        FileKind byName = byName(fileName);
        if (byName != FILE) {
            return byName;
        }
        if (typeHint != null) {
            FileKind byHint = BY_EXTENSION.get(typeHint.trim().toLowerCase(Locale.ROOT));
            if (byHint != null) {
                return byHint;
            }
        }
        return FILE;
    }

    private static FileKind byName(String fileName) {
        if (fileName == null) {
            return FILE;
        }
        String name = fileName.strip().toLowerCase(Locale.ROOT);
        while (name.endsWith(".")) {
            name = name.substring(0, name.length() - 1);
        }
        String extension = extension(name);
        if (extension == null) {
            return FILE;
        }
        // Split volumes such as movie.7z.001 or backup.zip.002 belong to their archive.
        if (extension.matches("\\d{3}")) {
            String inner = extension(name.substring(0, name.length() - 4));
            return inner != null && BY_EXTENSION.get(inner) == ARCHIVE ? ARCHIVE : FILE;
        }
        return BY_EXTENSION.getOrDefault(extension, FILE);
    }

    /** Text after the last dot, or null for names without one and dot files like ".env". */
    private static String extension(String name) {
        int dot = name.lastIndexOf('.');
        return dot > 0 && dot < name.length() - 1 ? name.substring(dot + 1) : null;
    }
}
