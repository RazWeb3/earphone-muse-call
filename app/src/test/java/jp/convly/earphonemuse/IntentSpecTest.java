package jp.convly.earphonemuse;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class IntentSpecTest {
    @Test
    public void assistToMuse_hasAssistActionAndMusePackage() {
        IntentSpec s = IntentSpec.assistToMuse();
        assertEquals("android.intent.action.ASSIST", s.getAction());
        assertEquals("com.facebook.aura", s.getPackageName());
        assertTrue(s.hasPackage());
    }

    @Test
    public void voiceCommandToMuse_hasVoiceCommandActionAndMusePackage() {
        IntentSpec s = IntentSpec.voiceCommandToMuse();
        assertEquals("android.intent.action.VOICE_COMMAND", s.getAction());
        assertEquals("com.facebook.aura", s.getPackageName());
        assertTrue(s.hasPackage());
    }

    @Test
    public void assistAnyPackage_hasNoPackage() {
        IntentSpec s = IntentSpec.assistAnyPackage();
        assertEquals("android.intent.action.ASSIST", s.getAction());
        assertNull(s.getPackageName());
        assertFalse(s.hasPackage());
    }

    @Test
    public void voiceCommandAnyPackage_hasNoPackage() {
        IntentSpec s = IntentSpec.voiceCommandAnyPackage();
        assertEquals("android.intent.action.VOICE_COMMAND", s.getAction());
        assertNull(s.getPackageName());
        assertFalse(s.hasPackage());
    }

    @Test
    public void toString_mentionsPackageOnlyWhenSpecified() {
        assertTrue(IntentSpec.assistToMuse().toString().contains("com.facebook.aura"));
        assertFalse(IntentSpec.assistAnyPackage().toString().contains("com.facebook.aura"));
    }
}
