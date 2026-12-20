package jp.convly.earphonemuse;

/** Android非依存のIntent仕様。actionとpackage指定の有無だけを持つ。 */
public final class IntentSpec {
    public static final String MUSE_PACKAGE = "com.facebook.aura";
    public static final String ACTION_ASSIST = "android.intent.action.ASSIST";
    public static final String ACTION_VOICE_COMMAND = "android.intent.action.VOICE_COMMAND";

    private final String action;
    private final String packageName; // nullならパッケージ指定なし

    private IntentSpec(String action, String packageName) {
        this.action = action;
        this.packageName = packageName;
    }

    public static IntentSpec assistToMuse() {
        return new IntentSpec(ACTION_ASSIST, MUSE_PACKAGE);
    }

    public static IntentSpec voiceCommandToMuse() {
        return new IntentSpec(ACTION_VOICE_COMMAND, MUSE_PACKAGE);
    }

    public static IntentSpec assistAnyPackage() {
        return new IntentSpec(ACTION_ASSIST, null);
    }

    public static IntentSpec voiceCommandAnyPackage() {
        return new IntentSpec(ACTION_VOICE_COMMAND, null);
    }

    public String getAction() {
        return action;
    }

    /** パッケージ指定なしならnull。 */
    public String getPackageName() {
        return packageName;
    }

    public boolean hasPackage() {
        return packageName != null;
    }

    @Override
    public String toString() {
        return action + (hasPackage() ? " pkg=" + packageName : " (パッケージ指定なし)");
    }
}
