package cn.qaiu.nfd.desktop;

import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

import java.util.Locale;

/** 20×20 stroke icons drawn as paths, so the UI does not depend on a symbol font. */
final class Icons {

    private Icons() {
    }

    static Node search() {
        return icon("M8.5 2.75a5.75 5.75 0 1 1 0 11.5a5.75 5.75 0 1 1 0-11.5z M12.8 12.8L17.25 17.25");
    }

    static Node download() {
        return icon("M10 2.75v9.5 M6 8.5l4 4l4-4 M3.5 13.5v2.25a1.5 1.5 0 0 0 1.5 1.5h10a1.5 1.5 0 0 0 1.5-1.5v-2.25");
    }

    static Node history() {
        return icon("M10 2.75a7.25 7.25 0 1 1 0 14.5a7.25 7.25 0 1 1 0-14.5z M10 6.25v4l2.75 1.75");
    }

    static Node settings() {
        StringBuilder gear = new StringBuilder();
        int teeth = 8;
        for (int i = 0; i < teeth * 4; i++) {
            double angle = Math.toRadians(i * 360.0 / (teeth * 4) - 90 + 360.0 / (teeth * 8));
            double radius = (i / 2) % 2 == 0 ? 8.1 : 6.3;
            gear.append(i == 0 ? "M" : "L")
                    .append(String.format(Locale.ROOT, "%.2f %.2f ", 10 + Math.cos(angle) * radius, 10 + Math.sin(angle) * radius));
        }
        gear.append("Z M10 7.4a2.6 2.6 0 1 1 0 5.2a2.6 2.6 0 1 1 0-5.2z");
        return icon(gear.toString());
    }

    static Node sidebar() {
        return icon("M4 3.75h12a1.75 1.75 0 0 1 1.75 1.75v9a1.75 1.75 0 0 1-1.75 1.75H4a1.75 1.75 0 0 1-1.75-1.75v-9A1.75 1.75 0 0 1 4 3.75z M7.75 3.75v12.5");
    }

    static Node folder() {
        return icon("M2.75 5.5a1.5 1.5 0 0 1 1.5-1.5h3.4l1.8 2h6.3a1.5 1.5 0 0 1 1.5 1.5v7a1.5 1.5 0 0 1-1.5 1.5h-11.5a1.5 1.5 0 0 1-1.5-1.5z");
    }

    static Node layers() {
        return icon("M10 2.75l7.25 3.75l-7.25 3.75l-7.25-3.75z M2.75 10l7.25 3.75l7.25-3.75 M2.75 13.5l7.25 3.75l7.25-3.75");
    }

    static Node link() {
        return icon("M8.4 11.6a3.4 3.4 0 0 0 4.8 0l2.6-2.6a3.4 3.4 0 0 0-4.8-4.8l-1 1 M11.6 8.4a3.4 3.4 0 0 0-4.8 0l-2.6 2.6a3.4 3.4 0 0 0 4.8 4.8l1-1");
    }

    static Node cloud() {
        return icon("M6 15.75h8.25a3.5 3.5 0 0 0 .5-6.96a5 5 0 0 0-9.6 1.3A2.85 2.85 0 0 0 6 15.75z");
    }

    static Node key() {
        return icon("M3 10a3.75 3.75 0 1 0 7.5 0a3.75 3.75 0 1 0-7.5 0z M10.5 10h6.75 M15 10v2.75 M17.25 10v2");
    }

    static Node user() {
        return icon("M10 9.75a3.25 3.25 0 1 0 0-6.5a3.25 3.25 0 1 0 0 6.5z M3.75 17a6.25 6.25 0 0 1 12.5 0");
    }

    static Node globe() {
        return icon("M10 2.75a7.25 7.25 0 1 0 0 14.5a7.25 7.25 0 1 0 0-14.5z M2.75 10h14.5"
                + " M10 2.75c2.1 2.2 2.1 12.3 0 14.5 M10 2.75c-2.1 2.2-2.1 12.3 0 14.5");
    }

    static Node brush() {
        return icon("M16.75 3.25l-7.5 7.75 M8.25 10.25l1.5 1.5 M6.75 11.75c-1.9 0-2.6 1.3-2.6 2.6c0 1.1-.6 1.9-1.4 2.4c3.6.4 6-1 6-3.2");
    }

    static Node info() {
        return icon("M10 2.75a7.25 7.25 0 1 0 0 14.5a7.25 7.25 0 1 0 0-14.5z M10 9v4.5 M10 6.4v.1");
    }

    static Node alert() {
        return icon("M10 2.75a7.25 7.25 0 1 0 0 14.5a7.25 7.25 0 1 0 0-14.5z M10 6.25v4.5 M10 13.6v.1");
    }

    static Node check() {
        return icon("M10 2.75a7.25 7.25 0 1 0 0 14.5a7.25 7.25 0 1 0 0-14.5z M6.75 10.25l2.25 2.25l4.25-4.5");
    }

    static Node lock() {
        return icon("M5.5 9h9a.75.75 0 0 1 .75.75v6.5a.75.75 0 0 1-.75.75h-9a.75.75 0 0 1-.75-.75v-6.5A.75.75 0 0 1 5.5 9z M7.25 9V6.75a2.75 2.75 0 0 1 5.5 0V9");
    }

    static Node close() {
        return icon("M5.5 5.5l9 9 M14.5 5.5l-9 9");
    }

    static Node eraser() {
        return icon("M8.5 16.75h8.25 M3.6 12.4l6.9-6.9a1.5 1.5 0 0 1 2.1 0l2.9 2.9a1.5 1.5 0 0 1 0 2.1l-6.2 6.25H7.9l-4.3-4.35z M7.25 8.75l4 4");
    }

    static Node save() {
        return icon("M4.75 2.75h8.5l3.5 3.5v9.5a1.5 1.5 0 0 1-1.5 1.5h-11a1.5 1.5 0 0 1-1.5-1.5v-11.5a1.5 1.5 0 0 1 1.5-1.5z"
                + " M6.75 2.75v4h6v-4 M6.25 17.25v-5h7.5v5");
    }

    /** The transparent frame keeps every icon 20×20, so paths line up regardless of their own bounds. */
    static Node icon(String content) {
        Rectangle frame = new Rectangle(20, 20, Color.TRANSPARENT);
        SVGPath path = new SVGPath();
        path.setContent(content);
        path.getStyleClass().add("line-icon");
        path.setFill(null);
        path.setStrokeWidth(1.6);
        path.setStrokeLineCap(StrokeLineCap.ROUND);
        path.setStrokeLineJoin(StrokeLineJoin.ROUND);
        Group group = new Group(frame, path);
        group.getStyleClass().add("icon");
        group.setMouseTransparent(true);
        return group;
    }
}
