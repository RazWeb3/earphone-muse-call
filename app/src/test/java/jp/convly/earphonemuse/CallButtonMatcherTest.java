package jp.convly.earphonemuse;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class CallButtonMatcherTest {
    @Test
    public void matchesJapaneseLabel() {
        assertTrue(CallButtonMatcher.isCallButton(null, "音声通話を開始"));
        assertTrue(CallButtonMatcher.isCallButton("音声通話を開始", null));
    }

    @Test
    public void matchesEnglishLabel() {
        assertTrue(CallButtonMatcher.isCallButton(null, "Start voice call"));
    }

    @Test
    public void rejectsOtherLabels() {
        assertFalse(CallButtonMatcher.isCallButton("音声入力をキャンセル", null));
        assertFalse(CallButtonMatcher.isCallButton(null, "End voice call"));
        assertFalse(CallButtonMatcher.isCallButton(null, null));
    }

    @Test
    public void relayStateWindow() {
        RelayState.arm(1000, 15000);
        assertTrue(RelayState.isArmed(1000));
        assertTrue(RelayState.isArmed(16000));
        assertFalse(RelayState.isArmed(16001));
        RelayState.disarm();
        assertFalse(RelayState.isArmed(1000));
    }
}
