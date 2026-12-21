package cn.qaiu.nfd.desktop;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.OverrunStyle;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.Tooltip;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;

/** Collapsible left navigation: icon and label per page, or icons only when collapsed. */
final class NavRail extends VBox {

    enum Section {
        PARSE("解析"), DOWNLOAD("下载"), HISTORY("历史"), SETTINGS("设置");

        final String title;

        Section(String title) {
            this.title = title;
        }
    }

    private final ToggleGroup group = new ToggleGroup();
    private final Map<Section, ToggleButton> buttons = new EnumMap<>(Section.class);
    private final Label downloadBadge = new Label();
    private final Label brand = Ui.label("NFD 网盘直链", "nav-brand");
    private final Button collapse = new Button();
    private final ImageView logo = Branding.logo(28);
    private final StackPane logoSlot = new StackPane(logo);
    private final Region brandSpacer = new Region();
    private final HBox brandRow = new HBox(8);
    private final VBox top = new VBox(6);
    private final Consumer<Boolean> onCollapse;
    private Consumer<Section> onChange = section -> {};
    private Section selected = Section.PARSE;
    private boolean collapsed;

    NavRail(boolean collapsed, Consumer<Boolean> onCollapse) {
        this.onCollapse = onCollapse == null ? value -> {} : onCollapse;
        getStyleClass().add("nav-rail");
        setFillWidth(true);
        setAlignment(Pos.TOP_LEFT);

        collapse.setGraphic(Icons.sidebar());
        collapse.getStyleClass().add("nav-toggle");
        collapse.setFocusTraversable(true);
        collapse.setOnAction(event -> {
            setCollapsed(!this.collapsed);
            this.onCollapse.accept(this.collapsed);
        });
        // Fixed text: never shrink it, and clip rather than ellipsize when HiDPI rounding is a fraction short.
        brand.setMinWidth(Region.USE_PREF_SIZE);
        brand.setTextOverrun(OverrunStyle.CLIP);
        logoSlot.getStyleClass().add("nav-logo");
        HBox.setHgrow(brandSpacer, Priority.ALWAYS);
        brandRow.setAlignment(Pos.CENTER_LEFT);
        brandRow.getStyleClass().add("nav-brand-row");
        top.getStyleClass().add("nav-top");

        ToggleButton parse = item(Section.PARSE, Icons.search());
        StackPane download = badged(item(Section.DOWNLOAD, Icons.download()));
        ToggleButton history = item(Section.HISTORY, Icons.history());
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        ToggleButton settings = item(Section.SETTINGS, Icons.settings());
        getChildren().addAll(top, slot(parse), download, slot(history), spacer, slot(settings));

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
        setCollapsed(collapsed);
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

    private void setCollapsed(boolean value) {
        collapsed = value;
        getStyleClass().remove("collapsed");
        if (value) {
            getStyleClass().add("collapsed");
        }
        // Expanded: logo, name and the collapse button on one row. Collapsed: logo centred, button below it.
        if (value) {
            brandRow.getChildren().setAll(logoSlot);
            brandRow.setAlignment(Pos.CENTER);
            top.getChildren().setAll(brandRow, collapse);
            top.setAlignment(Pos.TOP_CENTER);
        } else {
            brandRow.getChildren().setAll(logoSlot, brand, brandSpacer, collapse);
            brandRow.setAlignment(Pos.CENTER_LEFT);
            top.getChildren().setAll(brandRow);
            top.setAlignment(Pos.TOP_LEFT);
        }
        collapse.setTooltip(new Tooltip(value ? "展开侧边栏" : "收起侧边栏"));
        for (Map.Entry<Section, ToggleButton> entry : buttons.entrySet()) {
            ToggleButton button = entry.getValue();
            button.setContentDisplay(value ? ContentDisplay.GRAPHIC_ONLY : ContentDisplay.LEFT);
            button.setAlignment(value ? Pos.CENTER : Pos.CENTER_LEFT);
            button.setTooltip(value ? new Tooltip(entry.getKey().title) : null);
        }
        StackPane.setAlignment(downloadBadge, value ? Pos.TOP_RIGHT : Pos.CENTER_RIGHT);
        StackPane.setMargin(downloadBadge, value ? new Insets(3, 3, 0, 0) : new Insets(0, 12, 0, 0));
    }

    private ToggleButton item(Section section, Node icon) {
        ToggleButton button = new ToggleButton(section.title, icon);
        button.setToggleGroup(group);
        button.getStyleClass().add("nav-item");
        button.setGraphicTextGap(12);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setFocusTraversable(true);
        buttons.put(section, button);
        return button;
    }

    /** Wraps an item with the accent bar that marks the selected page. */
    private static StackPane slot(ToggleButton button, Node... extra) {
        Region indicator = new Region();
        indicator.getStyleClass().add("nav-indicator");
        indicator.setMouseTransparent(true);
        indicator.visibleProperty().bind(button.selectedProperty());
        indicator.setManaged(false);
        StackPane stack = new StackPane(button, indicator);
        stack.getChildren().addAll(extra);
        stack.getStyleClass().add("nav-item-slot");
        indicator.layoutYProperty().bind(stack.heightProperty().subtract(18).divide(2));
        indicator.setLayoutX(-9);
        indicator.resize(3, 18);
        return stack;
    }

    private StackPane badged(ToggleButton button) {
        downloadBadge.getStyleClass().add("nav-badge");
        downloadBadge.setMouseTransparent(true);
        downloadBadge.setVisible(false);
        downloadBadge.setManaged(false);
        return slot(button, downloadBadge);
    }

    private Section sectionOf(javafx.scene.control.Toggle toggle) {
        for (Map.Entry<Section, ToggleButton> entry : buttons.entrySet()) {
            if (entry.getValue() == toggle) {
                return entry.getKey();
            }
        }
        return null;
    }
}
