package jp.convly.earphonemuse;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Switch;
import android.widget.TextView;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Switch keepScreenOn = findViewById(R.id.switchTurnScreenOn);
        keepScreenOn.setChecked(RelayPrefs.turnScreenOn(this));
        keepScreenOn.setOnCheckedChangeListener((button, isChecked) ->
                RelayPrefs.setTurnScreenOn(this, isChecked));

        findViewById(R.id.btnDefaultApps).setOnClickListener(v -> openSettings(
                "android.settings.MANAGE_DEFAULT_APPS_SETTINGS"));
        findViewById(R.id.btnAccessibility).setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle(R.string.disclosure_title)
                        .setMessage(R.string.disclosure)
                        .setPositiveButton(R.string.consent_agree, (d, w) ->
                                openSettings(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                        .setNegativeButton(R.string.consent_cancel, null)
                        .show());
        findViewById(R.id.btnSecurity).setOnClickListener(v -> openSettings(
                Settings.ACTION_SECURITY_SETTINGS));
        findViewById(R.id.btnTest).setOnClickListener(v ->
                startActivity(new Intent(this, RelayActivity.class)));
        findViewById(R.id.btnGuide).setOnClickListener(v -> openUrl(R.string.url_guide));
        findViewById(R.id.btnPrivacy).setOnClickListener(v -> openUrl(R.string.url_privacy));
        findViewById(R.id.btnTerms).setOnClickListener(v -> openUrl(R.string.url_terms));
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshStatus();
    }

    private void openUrl(int urlRes) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(getString(urlRes))));
        } catch (Exception e) {
            // ブラウザがない端末では何もしない
        }
    }

    private void openSettings(String action) {
        try {
            startActivity(new Intent(action));
        } catch (Exception e) {
            startActivity(new Intent(Settings.ACTION_SETTINGS));
        }
    }

    private void refreshStatus() {
        setStatus(1, R.id.status1, R.string.step1, isMuseInstalled());
        setStatus(2, R.id.status2, R.string.step2, isMuseDefaultAssistant());
        setStatus(3, R.id.status3, R.string.step3, isVoiceCommandPreferred());
        setStatus(4, R.id.status4, R.string.step4, isAccessibilityOn());
        TextView title5 = findViewById(R.id.status5);
        title5.setText(getString(R.string.step5));
        TextView badge5 = findViewById(R.id.badge5);
        badge5.setText(getString(R.string.optional));
    }

    private void setStatus(int n, int viewId, int labelRes, boolean done) {
        TextView tv = findViewById(viewId);
        tv.setText(getString(labelRes));
        int badgeId = getResources().getIdentifier("badge" + n, "id", getPackageName());
        TextView badge = findViewById(badgeId);
        badge.setText(getString(done ? R.string.done : R.string.not_done));
        badge.setBackgroundResource(done ? R.drawable.badge_done_bg : R.drawable.badge_todo_bg);
        int cardId = getResources().getIdentifier("card" + n, "id", getPackageName());
        findViewById(cardId).setBackgroundResource(
                done ? R.drawable.card_done_bg : R.drawable.card_bg);
    }

    private boolean isMuseInstalled() {
        try {
            getPackageManager().getPackageInfo(IntentSpec.MUSE_PACKAGE, 0);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    private boolean isMuseDefaultAssistant() {
        String assistant = Settings.Secure.getString(
                getContentResolver(), "assistant");
        return assistant != null && assistant.contains(IntentSpec.MUSE_PACKAGE);
    }

    private boolean isVoiceCommandPreferred() {
        ComponentName preferred = new Intent(Intent.ACTION_VOICE_COMMAND)
                .resolveActivity(getPackageManager());
        return preferred != null && getPackageName().equals(preferred.getPackageName());
    }

    private boolean isAccessibilityOn() {
        String enabled = Settings.Secure.getString(getContentResolver(),
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        return enabled != null && enabled.contains(getPackageName());
    }
}
