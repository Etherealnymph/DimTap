package com.etherealnymph.dimtap;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.os.Bundle;

/** Opened from the launcher shortcut. This activity never requests administrator access. */
public class DisplayActivity extends Activity {
    private AlertDialog dialog;

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        DisplayOptions.apply(this);
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        dialog = open(state);
        dialog.setOnDismissListener(d -> finish());
    }

    AlertDialog open(Bundle state) {
        return DisplayOptions.show(this);
    }

    @Override
    protected void onDestroy() {
        if (dialog != null) {
            dialog.setOnDismissListener(null);
            dialog.dismiss();
        }
        super.onDestroy();
    }

    /** Only the app can open this class or supply diagnostic text. */
    public static final class Failure extends DisplayActivity {
        private String detail;
        private boolean expanded;

        @Override
        AlertDialog open(Bundle state) {
            boolean crashed = !getIntent().hasExtra("reason");
            if (state != null) {
                detail = state.getString("detail", "");
                expanded = state.getBoolean("expanded");
            } else {
                detail = crashed ? ((DimApp) getApplication()).readReport()
                        : getIntent().getStringExtra("reason");
            }
            AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.DisplayDialog);
            builder.setIcon(R.drawable.app_mark)
                    .setTitle(crashed ? R.string.crash_title : R.string.error_title)
                    .setMessage(expanded ? detail : getString(R.string.error_hint))
                    .setPositiveButton(R.string.display_close, null);
            if (detail != null && !detail.isEmpty() && !expanded) {
                builder.setNeutralButton(R.string.display_details, null);
            }
            AlertDialog result = builder.show();
            result.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v -> {
                expanded = true;
                v.setVisibility(android.view.View.GONE);
                result.setMessage(detail);
            });
            DisplayOptions.size(this, result);
            return result;
        }

        @Override
        protected void onSaveInstanceState(Bundle out) {
            out.putString("detail", detail);
            out.putBoolean("expanded", expanded);
            super.onSaveInstanceState(out);
        }
    }
}
