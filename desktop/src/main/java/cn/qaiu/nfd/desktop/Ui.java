package cn.qaiu.nfd.desktop;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.WeakChangeListener;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;
import javafx.stage.Window;

final class Ui {

    static final String STYLESHEET = Ui.class.getResource("/app.css").toExternalForm();

    /** Palette of every open window; {@link Settings.Appearance#apply()} switches it. */
    static final ObjectProperty<Settings.Appearance> APPEARANCE = new SimpleObjectProperty<>(Settings.Appearance.DARK);

    private Ui() {
    }

    static final ButtonType OK = new ButtonType("确定", ButtonBar.ButtonData.OK_DONE);
    static final ButtonType CANCEL = new ButtonType("取消", ButtonBar.ButtonData.CANCEL_CLOSE);

    /** Keeps the root's theme class in step with {@link #APPEARANCE} for as long as the root lives. */
    static void themed(Parent root) {
        ChangeListener<Settings.Appearance> listener = (observable, before, after) -> applyTheme(root, after);
        root.getProperties().put("nfd.themeListener", listener);
        APPEARANCE.addListener(new WeakChangeListener<>(listener));
        applyTheme(root, APPEARANCE.get());
    }

    private static void applyTheme(Parent root, Settings.Appearance appearance) {
        root.getStyleClass().removeAll("theme-dark", "theme-light");
        root.getStyleClass().add(themeClass(appearance));
    }

    /** Popups do not inherit the window's theme class, so they carry it themselves. */
    static String themeClass(Settings.Appearance appearance) {
        return appearance == Settings.Appearance.DARK ? "theme-dark" : "theme-light";
    }

    static Button button(String text, String tooltip, Runnable action) {
        Button button = new Button(text);
        if (tooltip != null) {
            button.setTooltip(new Tooltip(tooltip));
        }
        button.setOnAction(event -> action.run());
        return button;
    }

    static Button accent(Button button) {
        button.getStyleClass().add("accent");
        return button;
    }

    static Button withIcon(Button button, Node icon) {
        button.setGraphic(icon);
        button.setGraphicTextGap(6);
        return button;
    }

    static Alert confirmation(Window owner, String text, ButtonType... buttons) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, text, buttons);
        alert.initOwner(owner);
        alert.getDialogPane().getStylesheets().add(STYLESHEET);
        alert.getDialogPane().getStyleClass().add("nfd-dialog");
        applyTheme(alert.getDialogPane(), APPEARANCE.get());
        if (alert.getDialogPane().getScene().getWindow() instanceof Stage dialog) {
            Branding.apply(dialog);
        }
        if (owner != null && owner.getScene() != null) {
            alert.getDialogPane().setStyle(owner.getScene().getRoot().getStyle());
        }
        return alert;
    }

    static Label label(String text, String... styles) {
        Label label = new Label(text);
        label.getStyleClass().addAll(styles);
        return label;
    }

    static Region spacer() {
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        return spacer;
    }

    static HBox row(double spacing, Node... children) {
        HBox row = new HBox(spacing, children);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    static VBox card(String title, Node actions, Region body) {
        HBox head = row(8, label(title, "card-title"));
        if (actions != null) {
            head.getChildren().addAll(spacer(), actions);
        }
        VBox card = new VBox(10, head, body);
        card.getStyleClass().add("card");
        VBox.setVgrow(body, Priority.ALWAYS);
        return card;
    }

    /** Small bold heading above a {@link #group} card. */
    static Label section(String title) {
        return label(title, "section-title");
    }

    /** Rounded card whose rows are separated by inset dividers. */
    static VBox group(Node... rows) {
        VBox group = new VBox();
        group.getStyleClass().add("group-card");
        for (Node row : rows) {
            if (!group.getChildren().isEmpty()) {
                Region divider = new Region();
                divider.getStyleClass().add("group-divider");
                divider.visibleProperty().bind(row.visibleProperty());
                divider.managedProperty().bind(row.managedProperty());
                VBox.setMargin(divider, new Insets(0, 16, 0, 50));
                group.getChildren().add(divider);
            }
            group.getChildren().add(row);
        }
        return group;
    }

    /** Icon, title and optional description on the left; the control sits on the right. */
    static HBox settingRow(Node icon, String title, Label description, Node trailing) {
        VBox text = new VBox(2, label(title, "row-title"));
        if (description != null) {
            description.getStyleClass().add("row-desc");
            description.setWrapText(true);
            description.setMinHeight(Region.USE_PREF_SIZE);
            text.getChildren().add(description);
        }
        text.setMinWidth(120);
        HBox.setHgrow(text, Priority.ALWAYS);
        HBox row = new HBox(14);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("setting-row");
        if (icon != null) {
            StackPane slot = new StackPane(icon);
            slot.getStyleClass().add("row-icon");
            row.getChildren().add(slot);
        }
        row.getChildren().add(text);
        if (trailing != null) {
            // Growable controls (path or key fields) may shrink; fixed ones keep their preferred width.
            if (trailing instanceof Region region && region.getMinWidth() == Region.USE_COMPUTED_SIZE
                    && HBox.getHgrow(region) == null) {
                region.setMinWidth(Region.USE_PREF_SIZE);
            }
            row.getChildren().add(trailing);
        }
        return row;
    }

    static HBox settingRow(Node icon, String title, String description, Node trailing) {
        return settingRow(icon, title, description == null ? null : new Label(description), trailing);
    }

    /** Full-width row for content that does not fit beside a title, such as a form. */
    static VBox blockRow(Node... children) {
        VBox row = new VBox(10, children);
        row.getStyleClass().addAll("setting-row", "block-row");
        return row;
    }

    /** Bottom status line; errors stay visible until the next message. */
    static final class StatusBar extends HBox {
        private final Label message = label("准备就绪", "status-text");
        private final Circle dot = new Circle(3.5);

        StatusBar(String right) {
            super(10);
            setAlignment(Pos.CENTER_LEFT);
            getStyleClass().add("status");
            dot.getStyleClass().add("status-dot");
            message.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(message, Priority.ALWAYS);
            getChildren().addAll(dot, message, label(right, "muted", "status-version"));
        }

        void info(String text) {
            message.setText(text);
            getStyleClass().remove("error");
        }

        void error(String text) {
            message.setText(text);
            if (!getStyleClass().contains("error")) {
                getStyleClass().add("error");
            }
        }
    }
}
