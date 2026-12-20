package jp.convly.earphonemuse;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import org.junit.Test;

public class RelayPrefsTest {
    @Test
    public void defaultIsScreenOff() {
        assertFalse(RelayPrefs.DEFAULT_TURN_SCREEN_ON);
    }

    @Test
    public void keysAreStable() {
        assertEquals("relay_prefs", RelayPrefs.PREFS_NAME);
        assertEquals("turn_screen_on", RelayPrefs.KEY_TURN_SCREEN_ON);
    }
}
