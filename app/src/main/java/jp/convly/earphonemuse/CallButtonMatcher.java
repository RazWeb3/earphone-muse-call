package jp.convly.earphonemuse;

/** Museアシスト画面の「音声通話を開始」ボタン判定（Android非依存）。 */
public final class CallButtonMatcher {
    private CallButtonMatcher() {
    }

    public static boolean isCallButton(CharSequence text, CharSequence contentDescription) {
        return matches(text) || matches(contentDescription);
    }

    private static boolean matches(CharSequence s) {
        if (s == null) {
            return false;
        }
        String v = s.toString().trim();
        return v.equals("音声通話を開始") || v.equalsIgnoreCase("Start voice call");
    }
}
