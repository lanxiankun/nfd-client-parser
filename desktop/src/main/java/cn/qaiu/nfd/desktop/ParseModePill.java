package cn.qaiu.nfd.desktop;

import cn.qaiu.nfd.desktop.Settings.ParseMode;
import javafx.geometry.Bounds;
import javafx.geometry.Side;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.CustomMenuItem;
import javafx.scene.control.Label;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

/** Header pill that shows the parse mode and switches it from a drop-down menu. */
final class ParseModePill extends Button {

    private final Settings settings;
    private final Ui.StatusBar status;
    private final Runnable openApiSettings;
    private final Circle dot = new Circle(3.5);
    private final Label text = new Label();
    private final ContextMenu menu = new ContextMenu();

    ParseModePill(Settings settings, Ui.StatusBar status, Runnable openApiSettings) {
        this.settings = settings;
        this.status = status;
        this.openApiSettings = openApiSettings;
        getStyleClass().add("mode-pill");
        dot.getStyleClass().add("runtime-dot");
        text.getStyleClass().add("mode-pill-text");
        HBox content = Ui.row(7, dot, text, chevron());
        setGraphic(content);
        setFocusTraversable(true);
        setAccessibleText("解析模式");

        menu.getStyleClass().add("mode-menu");
        // ContextMenu.show() does nothing while the menu is empty, so it is never left empty.
        rebuildMenu();
        syncTheme();
        menu.setOnShowing(event -> {
            syncTheme();
            rebuildMenu();
            getStyleClass().add("open");
        });
        menu.setOnShown(event -> alignMenuRight());
        menu.setOnHidden(event -> getStyleClass().remove("open"));
        setOnAction(event -> {
            if (menu.isShowing()) {
                menu.hide();
            } else {
                menu.show(this, Side.BOTTOM, 0, 6);
            }
        });

        settings.parseModeProperty().addListener((observable, before, after) -> show(after));
        show(settings.parseMode());
    }

    private void syncTheme() {
        menu.getStyleClass().removeAll("theme-dark", "theme-light");
        menu.getStyleClass().add(Ui.themeClass(Ui.APPEARANCE.get()));
    }

    private void show(ParseMode mode) {
        text.setText(mode.label);
        String state = mode == ParseMode.ONLINE ? "online" : "local";
        getStyleClass().removeAll("local", "online");
        getStyleClass().add(state);
        dot.getStyleClass().removeAll("local", "online");
        dot.getStyleClass().add(state);
        setTooltip(new Tooltip(mode.description + "\n点击切换解析模式"));
    }

    void choose(ParseMode mode) {
        switch (settings.switchParseMode(mode)) {
            case SWITCHED -> status.info("已切换为" + mode.label + "，下次解析生效");
            case NEEDS_API_KEY -> {
                status.error("在线解析需要 API Key，请先在「设置 → 在线解析」中填写并保存");
                openApiSettings.run();
            }
            case UNCHANGED -> {
            }
        }
    }

    private void rebuildMenu() {
        menu.getItems().clear();
        for (ParseMode mode : ParseMode.values()) {
            menu.getItems().add(item(mode));
        }
        CustomMenuItem configure = new CustomMenuItem(menuRow(null, "解析设置…", "API Key、网盘账号等", false), true);
        configure.getStyleClass().add("mode-menu-item");
        configure.setOnAction(event -> openApiSettings.run());
        menu.getItems().addAll(new SeparatorMenuItem(), configure);
    }

    private CustomMenuItem item(ParseMode mode) {
        boolean current = mode == settings.parseMode();
        String detail = mode == ParseMode.ONLINE && settings.apiKey().isBlank()
                ? "未配置 API Key，点击前往设置填写" : mode.description;
        Circle swatch = new Circle(3.5);
        swatch.getStyleClass().addAll("runtime-dot", mode == ParseMode.ONLINE ? "online" : "local");
        CustomMenuItem item = new CustomMenuItem(menuRow(swatch, mode.label, detail, current), true);
        item.getStyleClass().add("mode-menu-item");
        if (current) {
            item.getStyleClass().add("current");
        }
        item.setOnAction(event -> choose(mode));
        return item;
    }

    private static Node menuRow(Node swatch, String title, String detail, boolean current) {
        Label name = Ui.label(title, "mode-menu-title");
        if (swatch != null) {
            name.setGraphic(swatch);
            name.setGraphicTextGap(8);
        }
        Label desc = Ui.label(detail, "mode-menu-desc");
        VBox texts = new VBox(2, name, desc);
        Node check = Icons.icon("M5 10.5l3.25 3.25l6.75-7");
        check.getStyleClass().add("mode-menu-check");
        check.setVisible(current);
        HBox row = Ui.row(10, texts, Ui.spacer(), new StackPane(check));
        row.setMinWidth(260);
        return row;
    }

    /** The pill sits at the right edge, so the menu opens leftwards from the pill's right side. */
    private void alignMenuRight() {
        Bounds bounds = localToScreen(getBoundsInLocal());
        if (bounds != null) {
            menu.setX(bounds.getMaxX() - menu.getWidth() + 8);
        }
    }

    private static Node chevron() {
        SVGPath path = new SVGPath();
        path.setContent("M1 1l4 4l4-4");
        path.setFill(null);
        path.setStrokeWidth(1.5);
        path.setStrokeLineCap(StrokeLineCap.ROUND);
        path.setStrokeLineJoin(StrokeLineJoin.ROUND);
        path.getStyleClass().addAll("line-icon", "mode-chevron");
        Group group = new Group(new Rectangle(10, 6, Color.TRANSPARENT), path);
        group.setMouseTransparent(true);
        return group;
    }
}
