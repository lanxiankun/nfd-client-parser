package cn.qaiu.nfd.desktop;

import atlantafx.base.controls.ToggleSwitch;
import cn.qaiu.nfd.core.DownloadManager;
import cn.qaiu.nfd.share.ApiShareSession;
import cn.qaiu.nfd.share.AuthStore;
import cn.qaiu.nfd.share.ParserRuntime;
import cn.qaiu.nfd.share.WebLogin;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.PasswordField;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputControl;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.DirectoryChooser;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Settings as grouped cards: downloads, online parsing, drive accounts, appearance and about. */
final class SettingsPane extends BorderPane {

    private final VBox page;
    private final ScrollPane scroll;
    private final Node apiSection = Ui.section("在线解析");
    private final PasswordField apiKey = new PasswordField();

    SettingsPane(Settings settings, DownloadManager manager, AuthStore auths, Ui.StatusBar status) {
        page = new VBox(8,
                Ui.section("下载"), downloadGroup(settings, manager, status),
                Ui.section("网盘账号"), accountsGroup(auths, () -> status.info("网盘登录信息已更新，重新解析后生效")),
                apiSection, apiGroup(settings, status),
                Ui.section("外观"), appearanceGroup(settings),
                Ui.section("其他"), aboutGroup());
        page.getStyleClass().add("settings-page");
        scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.getStyleClass().add("page-scroll");
        setCenter(scroll);
        getStyleClass().add("settings-pane");
    }

    /** Scrolls to the online parsing group and focuses the key, e.g. when online was picked without one. */
    void revealApi() {
        revealApi(6);
    }

    /** A page that was just put on screen gets its viewport a pulse or two later, so retry until it has one. */
    private void revealApi(int attempts) {
        Platform.runLater(() -> {
            applyCss();
            layout();
            double viewport = scroll.getViewportBounds().getHeight();
            if (viewport <= 0 && attempts > 0) {
                revealApi(attempts - 1);
                return;
            }
            double room = page.getHeight() - viewport;
            double top = apiSection.getBoundsInParent().getMinY();
            scroll.setVvalue(room <= 0 ? 0 : Math.min(1, top / room));
            apiKey.requestFocus();
        });
    }

    private Node downloadGroup(Settings settings, DownloadManager manager, Ui.StatusBar status) {
        TextField dir = new TextField(settings.downloadDir().toString());
        dir.setPrefColumnCount(26);
        dir.setMinWidth(80);
        HBox.setHgrow(dir, Priority.ALWAYS);
        Button browse = Ui.button("浏览…", null, () -> {
            DirectoryChooser chooser = new DirectoryChooser();
            chooser.setTitle("选择下载目录");
            File current = new File(dir.getText());
            if (current.isDirectory()) {
                chooser.setInitialDirectory(current);
            }
            File picked = chooser.showDialog(getScene().getWindow());
            if (picked != null) {
                dir.setText(picked.getAbsolutePath());
            }
        });
        Button reset = Ui.button("恢复默认", AppPaths.defaultDownloadDir().toString(),
                () -> dir.setText(AppPaths.defaultDownloadDir().toString()));
        Spinner<Integer> concurrent = new Spinner<>(1, 8, settings.maxConcurrent());
        Spinner<Integer> connections = new Spinner<>(1, 16, settings.connections());
        concurrent.setEditable(true);
        connections.setEditable(true);
        concurrent.setPrefWidth(96);
        connections.setPrefWidth(96);

        Button save = Ui.accent(Ui.button("保存下载设置", null, () -> {
            String text = dir.getText().trim();
            Path path;
            try {
                path = text.isEmpty() ? AppPaths.defaultDownloadDir() : Path.of(text);
            } catch (InvalidPathException ex) {
                status.error("下载目录格式无效：" + ex.getReason());
                dir.requestFocus();
                return;
            }
            String problem = checkWritable(path);
            if (problem != null) {
                status.error(problem.replace('\n', ' '));
                dir.requestFocus();
                return;
            }
            try {
                concurrent.commitValue();
                connections.commitValue();
            } catch (NumberFormatException ex) {
                status.error("请填写有效的并发任务数和连接数");
                return;
            }
            settings.downloadDir(path);
            settings.downloads(concurrent.getValue(), connections.getValue());
            manager.setMaxConcurrent(settings.maxConcurrent());
            manager.setConnections(settings.connections());
            dir.setText(settings.downloadDir().toString());
            status.info("设置已保存，下载目录：" + settings.downloadDir());
        }));

        keepWidth(browse, reset, save);
        HBox dirControls = Ui.row(8, dir, browse, reset);
        HBox.setHgrow(dirControls, Priority.SOMETIMES);
        dirControls.setMaxWidth(560);
        return Ui.group(
                Ui.settingRow(Icons.folder(), "下载目录", "新目录对之后加入的下载生效", dirControls),
                Ui.settingRow(Icons.layers(), "同时下载", "同时进行的下载任务数",
                        Ui.row(8, concurrent, Ui.label("个任务", "muted"))),
                Ui.settingRow(Icons.link(), "每个任务的连接数", "网盘限速时调高，被限流时调低；对新开始或继续的任务生效",
                        Ui.row(8, connections, Ui.label("个连接", "muted"))),
                footer(save));
    }

    /** Hosted parser at 189.qaiu.top: the key belongs to the user and never leaves this machine. */
    private Node apiGroup(Settings settings, Ui.StatusBar status) {
        ToggleSwitch use = new ToggleSwitch();
        use.setSelected(settings.parseMode() == Settings.ParseMode.ONLINE);
        PasswordField key = apiKey;
        key.setPrefColumnCount(26);
        key.setMinWidth(120);
        HBox.setHgrow(key, Priority.ALWAYS);
        key.setPromptText(settings.apiKey().isBlank() ? "粘贴 API Key" : "已填写，留空则保持不变");
        Label state = new Label(settings.apiKey().isBlank() ? "未配置 Key" : "已配置 Key");

        Button test = Ui.button("测试 Key", "用公开示例链接检查 Key 是否可用，不消耗解析额度", () -> { });
        test.setOnAction(event -> {
            String candidate = key.getText() == null ? "" : key.getText().trim();
            if (candidate.isEmpty()) {
                candidate = settings.apiKey();
            }
            if (candidate.isEmpty()) {
                status.error("请先填写 API Key");
                key.requestFocus();
                return;
            }
            String probe = candidate;
            test.setDisable(true);
            state.setText("正在测试…");
            Thread thread = new Thread(() -> {
                String message = null;
                try {
                    message = ApiShareSession.testKey(probe);
                } catch (RuntimeException ex) {
                    String error = ex.getMessage() == null ? ex.getClass().getSimpleName() : ex.getMessage();
                    Platform.runLater(() -> {
                        test.setDisable(false);
                        state.setText("测试失败：" + error);
                        status.error(error);
                    });
                    return;
                }
                String ok = message;
                Platform.runLater(() -> {
                    test.setDisable(false);
                    state.setText(ok);
                    status.info(ok);
                });
            }, "nfd-api-probe");
            thread.setDaemon(true);
            thread.start();
        });

        Button save = Ui.accent(Ui.button("保存", "保存在线解析设置", () -> {
            String value = key.getText() == null ? "" : key.getText().trim();
            if (value.isEmpty()) {
                value = settings.apiKey();
            }
            if (use.isSelected() && value.isEmpty()) {
                status.error("开启在线解析前请先填写 API Key");
                key.requestFocus();
                return;
            }
            settings.api(use.isSelected(), value);
            key.setText("");
            key.setPromptText(settings.apiKey().isBlank() ? "粘贴 API Key" : "已填写，留空则保持不变");
            state.setText(use.isSelected() ? "在线解析已开启" : "已切换为本机解析");
            status.info(use.isSelected() ? "在线解析已开启，下次解析生效" : "已恢复本机解析");
        }));
        Button clear = Ui.button("清除 Key", "删除保存的 API Key 并恢复本机解析", () -> {
            settings.api(false, "");
            use.setSelected(false);
            key.setText("");
            key.setPromptText("粘贴 API Key");
            state.setText("已清除");
            status.info("已清除 API Key，恢复本机解析");
        });

        settings.parseModeProperty().addListener((observable, before, after) -> {
            use.setSelected(after == Settings.ParseMode.ONLINE);
            state.setText(after == Settings.ParseMode.ONLINE ? "在线解析已开启"
                    : settings.apiKey().isBlank() ? "未配置 Key" : "已配置 Key，当前为本机解析");
        });

        keepWidth(test, save, clear);
        HBox keyControls = Ui.row(8, key, test);
        HBox.setHgrow(keyControls, Priority.SOMETIMES);
        keyControls.setMaxWidth(460);
        Label hint = Ui.label("Key 保存在本机设置中，不写入下载任务、日志或解析历史。"
                + "在线解析不支持填写网盘账号 Cookie，需要登录的网盘请用本机解析。", "muted", "row-desc");
        hint.setWrapText(true);
        hint.setMinWidth(0);
        HBox.setHgrow(hint, Priority.ALWAYS);
        hint.setMaxWidth(Double.MAX_VALUE);
        HBox footer = Ui.row(8, hint, clear, save);
        footer.getStyleClass().addAll("setting-row", "group-footer");
        return Ui.group(
                Ui.settingRow(Icons.cloud(), "使用 189 在线解析",
                        "调用 189.qaiu.top 的接口，用自己的 API Key 换取直链，适合本机解析器不支持或手机端不方便等待的场景。"
                                + "开启后分享链接会发给该服务；关闭后恢复本机解析，链接不出本机。"
                                + "目录列表和链接详情不消耗额度，每次解析文件消耗 1 次。", use),
                Ui.settingRow(Icons.key(), "API Key", state, keyControls),
                footer);
    }

    private static Node appearanceGroup(Settings settings) {
        ComboBox<Settings.Appearance> theme = new ComboBox<>();
        theme.getItems().setAll(Settings.Appearance.values());
        theme.setValue(settings.appearance());
        theme.setPrefWidth(140);
        theme.setOnAction(event -> {
            Settings.Appearance appearance = theme.getValue();
            appearance.apply();
            settings.appearance(appearance);
        });
        theme.setAccessibleText("界面主题");
        return Ui.group(Ui.settingRow(Icons.brush(), "界面主题", "深色与浅色主题，切换后立即生效", theme));
    }

    private static Node aboutGroup() {
        return Ui.group(Ui.settingRow(Icons.info(), "关于 NFD 网盘直链",
                "v" + Main.version() + " · parser " + ParserRuntime.parserVersion()
                        + " · MIT License · 不内置任何网盘账号或 Cookie", null));
    }

    /** Null when the folder exists (or was created) and accepts a file; otherwise why not. */
    static String checkWritable(Path dir) {
        if (!dir.isAbsolute()) {
            return "请填写完整路径，例如 " + AppPaths.defaultDownloadDir();
        }
        try {
            Files.createDirectories(dir);
            Path probe = Files.createTempFile(dir, ".nfd-write-test", ".tmp");
            Files.delete(probe);
            return null;
        } catch (IOException | SecurityException ex) {
            return "无法写入 " + dir + "：" + ex.getClass().getSimpleName()
                    + (ex.getMessage() == null ? "" : " " + ex.getMessage()) + "\n请换一个有写入权限的目录。";
        }
    }

    private static Node accountsGroup(AuthStore auths, Runnable changed) {
        ComboBox<AuthStore.Provider> picker = new ComboBox<>();
        picker.getItems().setAll(AuthStore.PROVIDERS);
        picker.setCellFactory(list -> new ProviderCell(auths));
        picker.setButtonCell(new ProviderCell(auths));
        picker.setPrefWidth(180);
        Label hint = Ui.label("", "muted", "row-desc");
        hint.setWrapText(true);
        hint.setMinHeight(Label.USE_PREF_SIZE);
        hint.setMaxWidth(Double.MAX_VALUE);
        GridPane fields = new GridPane();
        fields.setHgap(12);
        fields.setVgap(10);
        Label state = Ui.label("", "state-chip");
        Map<String, TextInputControl> inputs = new LinkedHashMap<>();
        VBox body = new VBox();

        Runnable render = () -> {
            AuthStore.Provider provider = picker.getValue();
            fields.getChildren().clear();
            inputs.clear();
            if (provider == null) {
                return;
            }
            hint.setText(provider.hint());
            Map<String, String> stored = auths.get(provider.type());
            int row = 0;
            for (AuthStore.Field field : provider.fields()) {
                TextInputControl input;
                if (field.multiline()) {
                    TextArea area = new TextArea();
                    area.setPrefRowCount(4);
                    area.setWrapText(true);
                    input = area;
                } else if (field.secret()) {
                    input = new PasswordField();
                } else {
                    input = new TextField();
                }
                boolean set = stored.containsKey(field.key());
                if (field.secret()) {
                    input.setPromptText(set ? "已填写，留空则保持不变" : field.hint());
                } else {
                    input.setText(stored.getOrDefault(field.key(), ""));
                    input.setPromptText(field.hint());
                }
                GridPane.setHgrow(input, Priority.ALWAYS);
                Label label = Ui.label(field.label(), "field-label");
                label.setLabelFor(input);
                fields.addRow(row++, label, input);
                inputs.put(field.key(), input);
            }
            setState(state, auths.configured(provider.type()), auths.configured(provider.type()) ? "已配置" : "未配置");
        };
        picker.valueProperty().addListener((observable, before, after) -> render.run());

        Button save = Ui.accent(Ui.button("保存", "保存这个网盘的登录信息", () -> {
            AuthStore.Provider provider = picker.getValue();
            if (provider == null) {
                return;
            }
            Map<String, String> changes = new LinkedHashMap<>();
            inputs.forEach((key, input) -> changes.put(key, input.getText() == null ? "" : input.getText()));
            try {
                auths.update(provider.type(), changes);
                changed.run();
                render.run();
                boolean configured = auths.configured(provider.type());
                setState(state, configured, (configured ? "已配置" : "未配置") + "，已保存");
            } catch (IOException | IllegalArgumentException ex) {
                setState(state, false, "保存失败：" + ex.getMessage());
            }
        }));
        Button clear = Ui.button("清除", "删除这个网盘的登录信息", () -> {
            AuthStore.Provider provider = picker.getValue();
            if (provider == null) {
                return;
            }
            try {
                auths.clear(provider.type());
                changed.run();
                render.run();
                setState(state, false, "已清除");
            } catch (IOException ex) {
                setState(state, false, "清除失败：" + ex.getMessage());
            }
        });

        Button webLogin = Ui.accent(Ui.button("网页登录", "在本机打开官网登录页并保存 Cookie 或 Token", () -> {
            AuthStore.Provider provider = picker.getValue();
            if (provider == null) {
                return;
            }
            WebLogin login = WebLogin.forType(provider.type());
            if (login == null) {
                return;
            }
            WebLoginView view = new WebLoginView(login, provider.name(), credential -> {
                auths.update(login.type(), Map.of(login.field(), credential));
                changed.run();
                render.run();
                setState(state, true, "已配置，已保存");
            });
            view.showInWindow(body.getScene().getWindow(), provider.name());
        }));
        Ui.withIcon(webLogin, Icons.globe());
        Button manual = Ui.button("手动填写 Cookie", "粘贴 Cookie、Token 或账号密码",
                () -> inputs.values().stream().findFirst().ifPresent(Node::requestFocus));

        HBox webRow = Ui.settingRow(Icons.globe(), "网页登录",
                "在内置浏览器打开官网登录页，登录后自动读取 Cookie 或 Token；也可手动粘贴", Ui.row(8, manual, webLogin));

        Runnable syncActions = () -> {
            AuthStore.Provider provider = picker.getValue();
            WebLogin login = provider == null ? null : WebLogin.forType(provider.type());
            boolean webEnabled = login != null;
            webRow.setVisible(webEnabled);
            webRow.setManaged(webEnabled);
            if (login != null) {
                manual.setText("token".equals(login.field()) ? "手动填写 Token" : "手动填写 Cookie");
            }
        };
        picker.valueProperty().addListener((observable, before, after) -> syncActions.run());

        picker.getSelectionModel().selectFirst();
        syncActions.run();

        keepWidth(clear, save, manual, webLogin);
        picker.setMinWidth(Region.USE_PREF_SIZE);
        HBox providerControls = Ui.row(10, state, picker);
        providerControls.setAlignment(Pos.CENTER_RIGHT);
        HBox actions = Ui.row(8, Ui.spacer(), clear, save);
        VBox form = Ui.blockRow(hint, fields, actions);
        body.getChildren().setAll(Ui.group(
                Ui.settingRow(Icons.user(), "网盘",
                        "夸克、UC 等网盘需要登录后才能解析或下载，夸克、UC、123 支持网页登录。"
                                + "登录信息只保存在本机数据目录的 auths.json，不会上传，也不会写入下载任务。"
                                + "请只填写自己的账号，不要分享 Cookie 或 Token。", providerControls),
                webRow,
                form));
        return body;
    }

    private static void setState(Label state, boolean ok, String text) {
        state.setText(text);
        state.getStyleClass().removeAll("ok");
        if (ok) {
            state.getStyleClass().add("ok");
        }
    }

    private static void keepWidth(Region... regions) {
        for (Region region : regions) {
            region.setMinWidth(Region.USE_PREF_SIZE);
        }
    }

    private static HBox footer(Button... buttons) {
        HBox footer = Ui.row(8, Ui.spacer());
        footer.getChildren().addAll(buttons);
        footer.getStyleClass().addAll("setting-row", "group-footer");
        return footer;
    }

    private static final class ProviderCell extends ListCell<AuthStore.Provider> {
        private final AuthStore auths;

        ProviderCell(AuthStore auths) {
            this.auths = auths;
        }

        @Override
        protected void updateItem(AuthStore.Provider item, boolean empty) {
            super.updateItem(item, empty);
            setText(empty || item == null ? null
                    : item.name() + (auths.configured(item.type()) ? "（已配置）" : ""));
        }
    }
}
