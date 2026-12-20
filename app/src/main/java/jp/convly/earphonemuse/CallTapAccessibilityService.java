package jp.convly.earphonemuse;

import android.accessibilityservice.AccessibilityService;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;

/**
 * Museアプリ内だけを見て、イヤホン長押し直後の有効窓の間だけ
 * 「音声通話を開始」ボタンを1回押す。
 */
public class CallTapAccessibilityService extends AccessibilityService {
    private static final String TAG = "AssistRelayProbe";

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (!RelayState.isArmed(System.currentTimeMillis())) {
            return;
        }
        CharSequence pkg = event.getPackageName();
        if (pkg == null || !IntentSpec.MUSE_PACKAGE.equals(pkg.toString())) {
            return;
        }
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) {
            return;
        }
        AccessibilityNodeInfo target = findCallButton(root);
        if (target == null) {
            return;
        }
        AccessibilityNodeInfo clickable = target;
        while (clickable != null && !clickable.isClickable()) {
            clickable = clickable.getParent();
        }
        if (clickable == null) {
            Log.i(TAG, "call button found but no clickable parent");
            return;
        }
        boolean ok = clickable.performAction(AccessibilityNodeInfo.ACTION_CLICK);
        Log.i(TAG, "call button click result=" + ok);
        if (ok) {
            boolean lockAfter = RelayState.lockAfterCall();
            RelayState.disarm();
            if (lockAfter) {
                // 通話が立ち上がるのを待って画面を消す。
                new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                    boolean locked = performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN);
                    Log.i(TAG, "lock screen after call result=" + locked);
                }, 3000);
            }
        }
    }

    private AccessibilityNodeInfo findCallButton(AccessibilityNodeInfo node) {
        if (CallButtonMatcher.isCallButton(node.getText(), node.getContentDescription())) {
            return node;
        }
        for (int i = 0; i < node.getChildCount(); i++) {
            AccessibilityNodeInfo child = node.getChild(i);
            if (child == null) {
                continue;
            }
            AccessibilityNodeInfo found = findCallButton(child);
            if (found != null) {
                return found;
            }
        }
        return null;
    }

    @Override
    public void onInterrupt() {
    }

    @Override
    protected void onServiceConnected() {
        Log.i(TAG, "CallTapAccessibilityService connected");
    }
}
