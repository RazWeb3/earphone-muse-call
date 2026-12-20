package jp.convly.earphonemuse;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.TextView;

/**
 * イヤホン長押し（ACTION_VOICE_COMMAND）の受け口。
 * showAssist は呼び出し元が表示中（visible）でないと失敗するため、
 * 不透明な画面を表示してフォーカス取得後に呼ぶ。
 */
public class RelayActivity extends Activity {
    private static final String TAG = "AssistRelayProbe";
    private boolean fired;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setShowWhenLocked(true);
        // 起動には画面表示が要るため一瞬点ける。設定オフなら通話開始後に消す。
        setTurnScreenOn(true);
        Log.i(TAG, "RelayActivity keepScreenOn=" + RelayPrefs.turnScreenOn(this));
        TextView tv = new TextView(this);
        tv.setText(R.string.relay_calling);
        tv.setTextSize(20);
        tv.setPadding(48, 48, 48, 48);
        setContentView(tv);
        Log.i(TAG, "RelayActivity onCreate action=" + getIntent().getAction());
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (!hasFocus || fired) {
            return;
        }
        fired = true;
        new Handler(Looper.getMainLooper()).postDelayed(this::fire, 300);
    }

    private void fire() {
        RelayState.arm(System.currentTimeMillis(), 15000, !RelayPrefs.turnScreenOn(this));
        boolean ok = false;
        try {
            ok = showAssist(null);
        } catch (Exception e) {
            Log.e(TAG, "showAssist exception", e);
        }
        Log.i(TAG, "showAssist result=" + ok);
        if (!ok) {
            Intent launch = getPackageManager().getLaunchIntentForPackage(IntentSpec.MUSE_PACKAGE);
            if (launch != null) {
                startActivity(launch);
            }
        }
        finish();
    }
}
