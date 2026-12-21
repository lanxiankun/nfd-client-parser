package cn.qaiu.nfd.desktop;

import cn.qaiu.nfd.core.FileKind;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.transform.Scale;

import java.util.EnumMap;
import java.util.Map;

/**
 * Filled file-type icons on a 20×20 grid: a tinted sheet with a white glyph, or an amber folder.
 * The Android client draws the same paths and colours (android/.../ui/FileTypeIcon.kt).
 */
final class FileIcons {

    static final String SHEET = "M5 1.75h7.25l4.25 4.25v11a1.25 1.25 0 0 1-1.25 1.25h-10.25"
            + "a1.25 1.25 0 0 1-1.25-1.25v-14a1.25 1.25 0 0 1 1.25-1.25z";
    static final String FOLD = "M12.25 1.75v3a1.25 1.25 0 0 0 1.25 1.25h3z";
    static final String FOLDER_BACK = "M1.75 5a1.5 1.5 0 0 1 1.5-1.5h4.1l1.9 2h7.5a1.5 1.5 0 0 1 1.5 1.5v8.75"
            + "a1.5 1.5 0 0 1-1.5 1.5h-13.5a1.5 1.5 0 0 1-1.5-1.5z";
    static final String FOLDER_FRONT = "M1.75 8.25a1.5 1.5 0 0 1 1.5-1.5h13.5a1.5 1.5 0 0 1 1.5 1.5v7.5"
            + "a1.5 1.5 0 0 1-1.5 1.5h-13.5a1.5 1.5 0 0 1-1.5-1.5z";

    static final String FOLDER_BACK_COLOR = "#DB9F2E";

    /** Sheet colour plus a white glyph drawn as fill, as stroke, or both. */
    record Style(String color, String fillGlyph, String strokeGlyph) {
    }

    static final Map<FileKind, Style> STYLES = new EnumMap<>(FileKind.class);

    static {
        STYLES.put(FileKind.FOLDER, new Style("#F5B83D", null, null));
        STYLES.put(FileKind.ARCHIVE, new Style("#8B5CF6",
                "M8.75 1.75h1.5v1.5h-1.5z M10.25 3.25h1.5v1.5h-1.5z M8.75 4.75h1.5v1.5h-1.5z M10.25 6.25h1.5v1.5h-1.5z",
                "M8.6 9.5h2.8v4.5h-2.8z M8.6 11.75h2.8"));
        STYLES.put(FileKind.VIDEO, new Style("#EC4899", "M8.25 9.5v6l5-3z", null));
        STYLES.put(FileKind.AUDIO, new Style("#14B8A6",
                "M12.25 8.5h2.5v1.75h-1.25v4.65h-1.25z M10.6 13a1.9 1.9 0 1 1 0 3.8a1.9 1.9 0 1 1 0-3.8z", null));
        STYLES.put(FileKind.IMAGE, new Style("#0EA5E9",
                "M5.75 16l2.9-3.75l2 2.4l1.5-1.75l2.1 3.1z M12.25 8.6a1.2 1.2 0 1 1 0 2.4a1.2 1.2 0 1 1 0-2.4z", null));
        STYLES.put(FileKind.PDF, new Style("#EF4444", null, "M8.25 16v-6.5h2.5a1.9 1.9 0 0 1 0 3.8h-2.5"));
        STYLES.put(FileKind.WORD, new Style("#2563EB", null, "M6.25 9.75l1.4 5.75l2.35-4.25l2.35 4.25l1.4-5.75"));
        STYLES.put(FileKind.SPREADSHEET, new Style("#16A34A", null,
                "M6.25 9.25h7.5v6.5h-7.5z M6.25 12.5h7.5 M10 9.25v6.5"));
        STYLES.put(FileKind.PRESENTATION, new Style("#F97316",
                "M9.5 9.75v3.75h3.75a3.75 3.75 0 1 1-3.75-3.75z M10.75 8.5a3.75 3.75 0 0 1 3.75 3.75h-3.75z", null));
        STYLES.put(FileKind.TEXT, new Style("#64748B", null, "M6.5 9.75h7 M6.5 12.25h7 M6.5 14.75h4.5"));
        STYLES.put(FileKind.INSTALLER, new Style("#65A30D", null,
                "M10 8.75v5 M7.75 11.75l2.25 2.25l2.25-2.25 M6.5 16h7"));
        STYLES.put(FileKind.CODE, new Style("#6366F1", null,
                "M8 10l-2.25 2.5l2.25 2.5 M12 10l2.25 2.5l-2.25 2.5 M10.75 9.5l-1.5 6"));
        STYLES.put(FileKind.FILE, new Style("#94A3B8", null, null));
    }

    private FileIcons() {
    }

    /** Icon of {@code size} px (the grid is 20 units), e.g. 18 for table rows. */
    static Node of(FileKind kind, double size) {
        Style style = STYLES.get(kind);
        Color base = Color.web(style.color());
        Group shapes = new Group(new Rectangle(20, 20, Color.TRANSPARENT));
        if (kind == FileKind.FOLDER) {
            shapes.getChildren().addAll(filled(FOLDER_BACK, Color.web(FOLDER_BACK_COLOR)),
                    filled(FOLDER_FRONT, base));
        } else {
            shapes.getChildren().addAll(filled(SHEET, base), filled(FOLD, Color.rgb(255, 255, 255, 0.45)));
            if (style.fillGlyph() != null) {
                shapes.getChildren().add(filled(style.fillGlyph(), Color.WHITE));
            }
            if (style.strokeGlyph() != null) {
                shapes.getChildren().add(stroked(style.strokeGlyph()));
            }
        }
        shapes.getTransforms().add(new Scale(size / 20, size / 20, 0, 0));
        Group icon = new Group(shapes);
        icon.getStyleClass().addAll("file-icon", "file-icon-" + kind.name().toLowerCase(java.util.Locale.ROOT));
        icon.setMouseTransparent(true);
        return icon;
    }

    private static SVGPath filled(String content, Color color) {
        SVGPath path = new SVGPath();
        path.setContent(content);
        path.setFill(color);
        return path;
    }

    private static SVGPath stroked(String content) {
        SVGPath path = new SVGPath();
        path.setContent(content);
        path.setFill(null);
        path.setStroke(Color.WHITE);
        path.setStrokeWidth(1.5);
        path.setStrokeLineCap(StrokeLineCap.ROUND);
        path.setStrokeLineJoin(StrokeLineJoin.ROUND);
        return path;
    }
}
