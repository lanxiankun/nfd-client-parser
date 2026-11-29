package cn.qaiu.nfd.desktop;

import cn.qaiu.nfd.share.WebLogin;
import javafx.concurrent.Worker;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;

import java.io.IOException;
import java.net.CookieHandler;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.util.Map;
import java.util.function.Consumer;

/**
 * In-settings official login page. Cookie capture goes through
 * {@link CookieHandler} so HttpOnly cookies are included; 123 reads
 * {@code localStorage.authorToken} the same way Android does.
 */
final class WebLoginView extends BorderPane {

    private final WebLogin login;
    private final Consumer<String> onCredential;
    private final Runnable onClose;
    private final WebView view = new WebView();
    private final WebEngine engine = view.getEngine();
    private final TextField address = new TextField();
    private final Label error = Ui.label("", "error-text");
    private final CookieHandler previous;
    private final CookieManager cookies;
    private boolean closed;

    WebLoginView(WebLogin login, String name, Consumer<String> onCredential, Runnable onClose) {
        this.login = login;
        this.onCredential = onCredential;
        this.onClose = onClose;

        previous = CookieHandler.getDefault();
        cookies = new CookieManager(null, CookiePolicy.ACCEPT_ALL);
        CookieHandler.setDefault(cookies);

        engine.setJavaScriptEnabled(true);
        engine.setUserAgent(WebLogin.desktopChromeUserAgent(engine.getUserAgent()));
        engine.setCreatePopupHandler(features -> null);
        engine.locationProperty().addListener((observable, from, url) -> {
            if (!closed) {
                onLocation(url);
            }
        });
        engine.getLoadWorker().stateProperty().addListener((observable, from, state) -> {
            if (closed) {
                return;
            }
            if (state == Worker.State.FAILED) {
                Throwable failure = engine.getLoadWorker().getException();
                showError("页面加载失败" + (failure == null || failure.getMessage() == null
                        ? "。" : "：" + failure.getMessage()));
            }
        });

        Button close = Ui.button("关闭", "关闭网页登录", this::close);
        Label title = Ui.label(name, "web-login-title");
        title.setMaxWidth(Double.MAX_VALUE);
        title.setAlignment(Pos.CENTER);
        HBox.setHgrow(title, Priority.ALWAYS);
        Button saveButton = Ui.accent(Ui.button("保存登录", "从已登录的网盘主页读取 Cookie 或 Token", this::save));
        HBox toolbar = Ui.row(8, close, title, saveButton);
        toolbar.getStyleClass().add("web-login-toolbar");

        address.setEditable(false);
        address.setFocusTraversable(false);
        address.getStyleClass().add("web-login-address");
        address.setPromptText("https://");

        error.setWrapText(true);
        error.setManaged(false);
        error.setVisible(false);

        String credentialLabel = "token".equals(login.field()) ? "Token" : "Cookie";
        Label hint = Ui.label("登录完成后回到网盘主页，点「保存登录」即可自动获取 " + credentialLabel + "。", "muted");
        hint.setWrapText(true);
        hint.setMinHeight(Region.USE_PREF_SIZE);
        hint.setMaxWidth(Double.MAX_VALUE);
        hint.setPadding(new Insets(8, 12, 8, 12));

        view.setMinHeight(200);
        view.setContextMenuEnabled(true);
        VBox.setVgrow(view, Priority.ALWAYS);

        VBox chrome = new VBox(6, toolbar, address, error);
        chrome.setPadding(new Insets(8, 12, 0, 12));
        setTop(chrome);
        setCenter(view);
        setBottom(hint);
        getStyleClass().add("web-login");

        engine.load(login.url());
    }

    void close() {
        if (closed) {
            return;
        }
        closed = true;
        try {
            engine.getLoadWorker().cancel();
            engine.load(null);
        } catch (RuntimeException ignored) {
            // Engine may already be tearing down.
        }
        if (CookieHandler.getDefault() == cookies) {
            CookieHandler.setDefault(previous);
        }
        onClose.run();
    }

    private void onLocation(String url) {
        if (url == null || url.isBlank() || "about:blank".equals(url)) {
            return;
        }
        address.setText(url);
        if (!login.allowsNavigation(url)) {
            engine.getLoadWorker().cancel();
            showError("已阻止跳转到网盘登录域名之外。");
        }
    }

    private void save() {
        String url = engine.getLocation();
        if (!login.canRead(url)) {
            showError("请先完成登录并回到网盘主页。");
            return;
        }
        clearError();
        if ("token".equals(login.field())) {
            Object value;
            try {
                value = engine.executeScript(WebLogin.PAN123_TOKEN_SCRIPT);
            } catch (RuntimeException ex) {
                showError("尚未取得登录信息。请完成官网登录后重试。");
                return;
            }
            String token = WebLogin.pan123Token(value instanceof String ? (String) value : null);
            accept(token);
            return;
        }
        accept(readCookies(url));
    }

    private String readCookies(String url) {
        try {
            String header = WebLogin.cookieHeader(cookies.get(URI.create(url), Map.of()));
            return login.hasSession(header) ? header : null;
        } catch (IOException | IllegalArgumentException | IllegalStateException ex) {
            return null;
        }
    }

    private void accept(String credential) {
        if (credential == null || credential.isBlank()) {
            showError("尚未取得登录信息。请完成官网登录后重试。");
            return;
        }
        onCredential.accept(credential);
    }

    private void showError(String text) {
        error.setText(text);
        error.setVisible(true);
        error.setManaged(true);
    }

    private void clearError() {
        error.setText("");
        error.setVisible(false);
        error.setManaged(false);
    }
}
