package cn.qaiu.nfd.desktop;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Shape;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

/** Slim left navigation; labels stay upright (unlike {@code TabPane.setSide(LEFT)}). */
final class NavRail extends VBox {

    enum Section { PARSE, DOWNLOAD, HISTORY, SETTINGS }

    private final ToggleGroup group = new ToggleGroup();
    private final Map<Section, ToggleButton> buttons = new EnumMap<>(Section.class);
    private final Label downloadBadge = new Label();
    private Consumer<Section> onChange = section -> {};
    private Section selected = Section.PARSE;

    NavRail() {
        getStyleClass().add("nav-rail");
        setFillWidth(true);
        setAlignment(Pos.TOP_CENTER);

        ToggleButton parse = item(Section.PARSE, "解析", Icons.search());
        StackPane download = badged(item(Section.DOWNLOAD, "下载", Icons.download()));
        ToggleButton history = item(Section.HISTORY, "历史", Icons.history());
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        ToggleButton settings = item(Section.SETTINGS, "设置", Icons.settings());
        getChildren().addAll(parse, download, history, spacer, settings);

        group.selectedToggleProperty().addListener((observable, was, now) -> {
            if (now == null) {
                group.selectToggle(was);
                return;
            }
            Section next = sectionOf(now);
            if (next == null || next == selected) {
                return;
            }
            selected = next;
            onChange.accept(next);
        });
        group.selectToggle(parse);
    }

    void onChange(Consumer<Section> onChange) {
        this.onChange = onChange == null ? section -> {} : onChange;
    }

    Section selected() {
        return selected;
    }

    void select(Section section) {
        ToggleButton button = buttons.get(section);
        if (button != null) {
            group.selectToggle(button);
        }
    }

    void setDownloadBadge(long active) {
        if (active <= 0) {
            downloadBadge.setVisible(false);
            downloadBadge.setManaged(false);
            downloadBadge.setText("");
            return;
        }
        downloadBadge.setText(active > 99 ? "99+" : Long.toString(active));
        downloadBadge.setVisible(true);
        downloadBadge.setManaged(true);
    }

    private ToggleButton item(Section section, String text, Node icon) {
        ToggleButton button = new ToggleButton(text, icon);
        button.setToggleGroup(group);
        button.getStyleClass().add("nav-item");
        button.setContentDisplay(ContentDisplay.TOP);
        button.setAlignment(Pos.CENTER);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setFocusTraversable(true);
        buttons.put(section, button);
        return button;
    }

    private StackPane badged(ToggleButton button) {
        downloadBadge.getStyleClass().add("nav-badge");
        downloadBadge.setMouseTransparent(true);
        downloadBadge.setVisible(false);
        downloadBadge.setManaged(false);
        StackPane.setAlignment(downloadBadge, Pos.TOP_RIGHT);
        StackPane.setMargin(downloadBadge, new Insets(2, 2, 0, 0));
        StackPane stack = new StackPane(button, downloadBadge);
        stack.getStyleClass().add("nav-item-slot");
        return stack;
    }

    private Section sectionOf(javafx.scene.control.Toggle toggle) {
        for (Map.Entry<Section, ToggleButton> entry : buttons.entrySet()) {
            if (entry.getValue() == toggle) {
                return entry.getKey();
            }
        }
        return null;
    }

    /** Stroke icons so the rail does not depend on a symbol font. */
    private static final class Icons {
        private Icons() {
        }

        static Node search() {
            Circle lens = new Circle(9, 9, 6.4);
            Line handle = new Line(13.8, 13.8, 18.2, 18.2);
            return icon(lens, handle);
        }

        static Node download() {
            Line shaft = new Line(11, 3.5, 11, 13);
            Line left = new Line(11, 14.2, 6.4, 9.6);
            Line right = new Line(11, 14.2, 15.6, 9.6);
            Line base = new Line(5, 18.2, 17, 18.2);
            Line lipL = new Line(5, 18.2, 5, 15.4);
            Line lipR = new Line(17, 18.2, 17, 15.4);
            return icon(shaft, left, right, base, lipL, lipR);
        }

        static Node history() {
            Circle face = new Circle(11, 11, 8);
            Line hour = new Line(11, 11, 11, 6.5);
            Line minute = new Line(11, 11, 15.2, 13.2);
            return icon(face, hour, minute);
        }

        static Node settings() {
            Node[] parts = new Node[10];
            parts[0] = new Circle(11, 11, 3.4);
            parts[1] = new Circle(11, 11, 6);
            for (int i = 0; i < 8; i++) {
                double angle = Math.toRadians(i * 45);
                parts[i + 2] = new Line(
                        11 + Math.cos(angle) * 7.1, 11 + Math.sin(angle) * 7.1,
                        11 + Math.cos(angle) * 10.1, 11 + Math.sin(angle) * 10.1);
            }
            return icon(parts);
        }

        private static Node icon(Node... parts) {
            Group group = new Group();
            for (Node part : parts) {
                if (part instanceof Shape shape) {
                    shape.getStyleClass().add("nav-icon");
                    shape.setFill(null);
                    shape.setStrokeWidth(1.7);
                    shape.setStrokeLineCap(StrokeLineCap.ROUND);
                    shape.setStrokeLineJoin(StrokeLineJoin.ROUND);
                }
                group.getChildren().add(part);
            }
            group.setMouseTransparent(true);
            return group;
        }
    }
}
