package com.etherealnymph.dimtap;

import android.app.Activity;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

/**
 * 没有界面的入口。
 *
 * <p>点击桌面图标 → 如果已经激活设备管理员，立即锁屏并退出；
 * 否则打开系统自带的激活页，等用户激活回来后直接锁屏。
 *
 * <p>这里不使用 Theme.NoDisplay：部分机型上无窗口的 Activity 会在系统页面
 * 打开前就被结束，看起来像闪退。透明窗口则始终存在。
 */
public class LockActivity extends Activity {

    private static final int REQUEST_ADMIN = 1;

    private ComponentName admin;
    private DevicePolicyManager dpm;
    private boolean awaitingGrant;
    private Handler retry;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (((DimApp) getApplication()).hasCrashReport()) {
            showError(null);
            return;
        }
        admin = new ComponentName(this, AdminReceiver.class);
        dpm = getSystemService(DevicePolicyManager.class);
        awaitingGrant = state != null && state.getBoolean("awaitingGrant");
        if (!awaitingGrant) run();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        out.putBoolean("awaitingGrant", awaitingGrant);
        super.onSaveInstanceState(out);
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (!awaitingGrant && retry == null && !isFinishing()) run();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_ADMIN) return;
        awaitingGrant = false;
        if (resultCode != RESULT_OK) {
            finish();
            return;
        }
        confirmGrant(true);
    }

    // Only wait if Android confirmed the grant but has not published it yet.
    private void confirmGrant(boolean allowRetry) {
        if (isFinishing() || isDestroyed()) return;
        try {
            if (isAdminActive()) {
                lockNow();
            } else if (allowRetry) {
                retry = new Handler(Looper.getMainLooper());
                retry.postDelayed(() -> confirmGrant(false), 250L);
            } else {
                finish();
            }
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    @Override
    protected void onDestroy() {
        if (retry != null) retry.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    private void run() {
        try {
            if (dpm == null) {
                showError(new UnsupportedOperationException(getString(R.string.no_admin)));
            } else if (isAdminActive()) {
                lockNow();
            } else {
                awaitingGrant = true;
                requestAdmin();
            }
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private boolean isAdminActive() {
        return dpm != null && dpm.isAdminActive(admin);
    }

    @SuppressWarnings("deprecation")
    private void lockNow() {
        dpm.lockNow();
        finishAndRemoveTask();
        overridePendingTransition(0, 0);
    }

    private void requestAdmin() {
        Intent intent = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
        intent.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, admin);
        intent.putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                getString(R.string.admin_explanation));
        startActivityForResult(intent, REQUEST_ADMIN);
    }

    // Keep preference loading and UI inflation out of the regular lock path.
    private void showError(RuntimeException error) {
        Intent intent = new Intent(this, DisplayActivity.Failure.class);
        if (error != null) intent.putExtra("reason", error.toString());
        startActivity(intent);
        finish();
    }
}
