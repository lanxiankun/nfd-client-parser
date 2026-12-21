package cn.qaiu.nfd.desktop;

import atlantafx.base.theme.PrimerDark;
import atlantafx.base.theme.PrimerLight;
import javafx.application.Application;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;

import java.nio.file.Path;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;

/** User settings in {@link Preferences} (registry on Windows, plist on macOS, ~/.java on Linux). */
final class Settings {

    enum Appearance {
        LIGHT("浅色", new PrimerLight().getUserAgentStylesheet()),
        DARK("深色", new PrimerDark().getUserAgentStylesheet());

        private final String label;
        private final String stylesheet;

        Appearance(String label, String stylesheet) {
            this.label = label;
            this.stylesheet = stylesheet;
        }

        void apply() {
            Application.setUserAgentStylesheet(stylesheet);
            Ui.APPEARANCE.set(this);
        }

        @Override
        public String toString() {
            return label;
        }
    }

    /** Where share links are parsed; the header pill and the settings page both switch it. */
    enum ParseMode {
        LOCAL("本机解析", "链接在本机解析，不会提交给任何服务；支持网盘账号登录"),
        ONLINE("在线解析", "通过 189.qaiu.top 接口解析，需要自己的 API Key");

        final String label;
        final String description;

        ParseMode(String label, String description) {
            this.label = label;
            this.description = description;
        }
    }

    /** Outcome of {@link #switchParseMode}. */
    enum SwitchResult {
        SWITCHED, UNCHANGED, NEEDS_API_KEY
    }

    private final Preferences prefs;
    private final ReadOnlyObjectWrapper<ParseMode> parseMode = new ReadOnlyObjectWrapper<>();

    Settings(Preferences prefs) {
        this.prefs = prefs;
        parseMode.set(currentParseMode());
    }

    static Settings load() {
        return new Settings(Preferences.userRoot().node("cn/qaiu/nfd-client"));
    }

    Path downloadDir() {
        String value = prefs.get("downloadDir", "");
        return value.isBlank() ? AppPaths.defaultDownloadDir() : Path.of(value);
    }

    void downloadDir(Path dir) {
        prefs.put("downloadDir", dir.toAbsolutePath().toString());
        flush();
    }

    int maxConcurrent() {
        return clamp(prefs.getInt("maxConcurrent", 3), 1, 8);
    }

    int connections() {
        return clamp(prefs.getInt("connections", 4), 1, 16);
    }

    void downloads(int maxConcurrent, int connections) {
        prefs.putInt("maxConcurrent", clamp(maxConcurrent, 1, 8));
        prefs.putInt("connections", clamp(connections, 1, 16));
        flush();
    }

    boolean apiMode() {
        return prefs.getBoolean("apiMode", false);
    }

    String apiKey() {
        return prefs.get("apiKey", "");
    }

    void api(boolean mode, String key) {
        prefs.putBoolean("apiMode", mode);
        prefs.put("apiKey", key == null ? "" : key.trim());
        flush();
        parseMode.set(currentParseMode());
    }

    /** Online only counts once a key is saved, matching {@link #effectiveApiKey()}. */
    ReadOnlyObjectProperty<ParseMode> parseModeProperty() {
        return parseMode.getReadOnlyProperty();
    }

    ParseMode parseMode() {
        return parseMode.get();
    }

    /** Keeps the saved key; online without a key is refused so parsing never fails silently. */
    SwitchResult switchParseMode(ParseMode target) {
        if (target == parseMode()) {
            return SwitchResult.UNCHANGED;
        }
        if (target == ParseMode.ONLINE && apiKey().isBlank()) {
            return SwitchResult.NEEDS_API_KEY;
        }
        api(target == ParseMode.ONLINE, apiKey());
        return SwitchResult.SWITCHED;
    }

    private ParseMode currentParseMode() {
        return effectiveApiKey().isBlank() ? ParseMode.LOCAL : ParseMode.ONLINE;
    }

    /** Key handed to the hosted parser, or empty when the hosted API is switched off. */
    String effectiveApiKey() {
        return apiMode() ? apiKey() : "";
    }

    String lastLink() {
        return prefs.get("lastLink", "");
    }

    void lastLink(String link) {
        prefs.put("lastLink", link == null ? "" : link);
    }

    /** Dark unless the user picked light. */
    Appearance appearance() {
        return "light".equals(prefs.get("appearance", "")) ? Appearance.LIGHT : Appearance.DARK;
    }

    void appearance(Appearance appearance) {
        prefs.put("appearance", appearance == Appearance.DARK ? "dark" : "light");
        flush();
    }

    boolean navCollapsed() {
        return prefs.getBoolean("navCollapsed", false);
    }

    void navCollapsed(boolean collapsed) {
        prefs.putBoolean("navCollapsed", collapsed);
        flush();
    }

    double[] window() {
        return new double[] {prefs.getDouble("width", Double.NaN), prefs.getDouble("height", Double.NaN)};
    }

    void window(double width, double height) {
        prefs.putDouble("width", width);
        prefs.putDouble("height", height);
        flush();
    }

    private void flush() {
        try {
            prefs.flush();
        } catch (BackingStoreException ignored) {
            // Settings are a convenience; a read-only preference store must not break downloads.
        }
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
