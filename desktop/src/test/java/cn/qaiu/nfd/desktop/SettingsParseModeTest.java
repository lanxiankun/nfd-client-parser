package cn.qaiu.nfd.desktop;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cn.qaiu.nfd.desktop.Settings.ParseMode;
import cn.qaiu.nfd.desktop.Settings.SwitchResult;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.prefs.AbstractPreferences;
import java.util.prefs.Preferences;
import org.junit.jupiter.api.Test;

class SettingsParseModeTest {

    @Test
    void startsLocalWithoutAKey() {
        Settings settings = new Settings(new MemoryPreferences());
        assertEquals(ParseMode.LOCAL, settings.parseMode());
        assertEquals("", settings.effectiveApiKey());
    }

    @Test
    void onlineFlagWithoutAKeyStillMeansLocal() {
        Preferences prefs = new MemoryPreferences();
        prefs.putBoolean("apiMode", true);
        assertEquals(ParseMode.LOCAL, new Settings(prefs).parseMode());
    }

    @Test
    void refusesOnlineUntilAKeyIsSaved() {
        Settings settings = new Settings(new MemoryPreferences());
        assertEquals(SwitchResult.NEEDS_API_KEY, settings.switchParseMode(ParseMode.ONLINE));
        assertEquals(ParseMode.LOCAL, settings.parseMode());
        assertFalse(settings.apiMode());
    }

    @Test
    void switchesBothWaysAndKeepsTheKey() {
        Preferences prefs = new MemoryPreferences();
        Settings settings = new Settings(prefs);
        settings.api(false, " secret ");
        List<ParseMode> seen = new ArrayList<>();
        settings.parseModeProperty().addListener((observable, before, after) -> seen.add(after));

        assertEquals(SwitchResult.SWITCHED, settings.switchParseMode(ParseMode.ONLINE));
        assertEquals(ParseMode.ONLINE, settings.parseMode());
        assertEquals("secret", settings.effectiveApiKey());
        assertEquals(SwitchResult.UNCHANGED, settings.switchParseMode(ParseMode.ONLINE));

        assertEquals(SwitchResult.SWITCHED, settings.switchParseMode(ParseMode.LOCAL));
        assertEquals(ParseMode.LOCAL, settings.parseMode());
        assertEquals("", settings.effectiveApiKey());
        assertEquals("secret", settings.apiKey());
        assertEquals(List.of(ParseMode.ONLINE, ParseMode.LOCAL), seen);
    }

    @Test
    void persistsTheChoice() {
        Preferences prefs = new MemoryPreferences();
        Settings settings = new Settings(prefs);
        settings.api(false, "secret");
        settings.switchParseMode(ParseMode.ONLINE);
        assertTrue(prefs.getBoolean("apiMode", false));
        assertEquals(ParseMode.ONLINE, new Settings(prefs).parseMode());
    }

    @Test
    void settingsPageChangesReachTheProperty() {
        Settings settings = new Settings(new MemoryPreferences());
        settings.api(true, "secret");
        assertEquals(ParseMode.ONLINE, settings.parseModeProperty().get());
        settings.api(false, "");
        assertEquals(ParseMode.LOCAL, settings.parseModeProperty().get());
    }

    /** Preferences kept in memory, so tests never touch the user's real settings. */
    private static final class MemoryPreferences extends AbstractPreferences {
        private final Map<String, String> values = new HashMap<>();

        MemoryPreferences() {
            super(null, "");
        }

        @Override
        protected void putSpi(String key, String value) {
            values.put(key, value);
        }

        @Override
        protected String getSpi(String key) {
            return values.get(key);
        }

        @Override
        protected void removeSpi(String key) {
            values.remove(key);
        }

        @Override
        protected void removeNodeSpi() {
            values.clear();
        }

        @Override
        protected String[] keysSpi() {
            return values.keySet().toArray(String[]::new);
        }

        @Override
        protected String[] childrenNamesSpi() {
            return new String[0];
        }

        @Override
        protected AbstractPreferences childSpi(String name) {
            throw new UnsupportedOperationException();
        }

        @Override
        protected void syncSpi() {
        }

        @Override
        protected void flushSpi() {
        }
    }
}
