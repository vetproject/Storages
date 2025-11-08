package com.project.buspad_25.utils;

import android.content.Context;
import android.os.Handler;

import com.project.buspad_25.dialogs.AdVideoDialog;

public class InactivityHandler {
    private final Handler handler = new Handler();
    private final Runnable playAdRunnable;
    private static final long INACTIVITY_DELAY = 50000;
    private final Context context;

    public InactivityHandler(Context context, AdVideoDialog adDialog) {
        this.context = context;
        playAdRunnable = adDialog::show;
        adDialog.setOnDismissCallback(this::reset);
    }

    public void start() {
        handler.postDelayed(playAdRunnable, INACTIVITY_DELAY);
    }

    public void reset() {
        handler.removeCallbacks(playAdRunnable);
        handler.postDelayed(playAdRunnable, INACTIVITY_DELAY);
    }

    public void stop() {
        handler.removeCallbacks(playAdRunnable);
    }
}
