package com.project.buspad_25.utils;

import android.app.Activity;
import android.content.res.Configuration;
import android.widget.TextView;

import com.project.buspad_25.R;

import java.util.Locale;

public class LanguageManager {
    private final Activity activity;

    public LanguageManager(Activity activity) {
        this.activity = activity;
    }

    public void setupLanguageButtons() {
        activity.findViewById(R.id.english_view).setOnClickListener(v -> setLocale("en"));
        activity.findViewById(R.id.khmer_view).setOnClickListener(v -> setLocale("km"));
        activity.findViewById(R.id.chinese_view).setOnClickListener(v -> setLocale("zh"));
//        activity.findViewById(R.id.vietnamese_view).setOnClickListener(v -> setLocale("vi"));
    }

    private void setLocale(String langCode) {
        Locale locale = new Locale(langCode);
        Locale.setDefault(locale);

        Configuration config = activity.getResources().getConfiguration();
        config.setLocale(locale);
        activity.getResources().updateConfiguration(config, activity.getResources().getDisplayMetrics());

        updateUI();
    }

    private void updateUI() {
        ((TextView) activity.findViewById(R.id.ticket_text)).setText(activity.getString(R.string.booking_ticket));
        ((TextView) activity.findViewById(R.id.youtube_text)).setText(activity.getString(R.string.youtube));
        ((TextView) activity.findViewById(R.id.music_text)).setText(activity.getString(R.string.music));
        ((TextView) activity.findViewById(R.id.video_text)).setText(activity.getString(R.string.movie));
        ((TextView) activity.findViewById(R.id.internet_text)).setText(activity.getString(R.string.internet));
        ((TextView) activity.findViewById(R.id.game_text)).setText(activity.getString(R.string.game));
    }
}

