package jp.convly.earphonemuse;

import android.content.Context;
import android.content.SharedPreferences;

/** 中継画面の設定。画面を点けるかどうかを保持する。 */
public final class RelayPrefs {
    static final String PREFS_NAME = "relay_prefs";
    static final String KEY_TURN_SCREEN_ON = "turn_screen_on";
    /** 既定は点けない（画面オフのまま使えるか試すため）。 */
    static final boolean DEFAULT_TURN_SCREEN_ON = false;

    private RelayPrefs() {
    }

    public static boolean turnScreenOn(Context context) {
        return prefs(context).getBoolean(KEY_TURN_SCREEN_ON, DEFAULT_TURN_SCREEN_ON);
    }

    public static void setTurnScreenOn(Context context, boolean value) {
        prefs(context).edit().putBoolean(KEY_TURN_SCREEN_ON, value).apply();
    }

    private static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
}
