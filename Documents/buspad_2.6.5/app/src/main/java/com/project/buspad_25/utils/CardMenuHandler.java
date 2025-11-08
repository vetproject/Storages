package com.project.buspad_25.utils;

import android.app.Activity;
import android.content.Intent;

import com.project.buspad_25.R;
import com.project.buspad_25.activities.GameListActivity;
import com.project.buspad_25.activities.InternetActivity;
import com.project.buspad_25.activities.MusicActivity;
import com.project.buspad_25.activities.TicketActivity;
import com.project.buspad_25.activities.VideosActivity;
import com.project.buspad_25.activities.YoutubeActivity;

public class CardMenuHandler {
    private final Activity activity;

    public CardMenuHandler(Activity activity) {
        this.activity = activity;
    }

    public void init() {
        activity.findViewById(R.id.ticket_view).setOnClickListener(v ->
                activity.startActivity(new Intent(activity, TicketActivity.class)));
        activity.findViewById(R.id.youtube_view).setOnClickListener(v ->
                activity.startActivity(new Intent(activity, YoutubeActivity.class)));
        activity.findViewById(R.id.music_view).setOnClickListener(v ->
                activity.startActivity(new Intent(activity, MusicActivity.class)));
        activity.findViewById(R.id.video_view).setOnClickListener(v ->
                activity.startActivity(new Intent(activity, VideosActivity.class)));
        activity.findViewById(R.id.internet_view).setOnClickListener(v ->
                activity.startActivity(new Intent(activity, InternetActivity.class)));
        activity.findViewById(R.id.game_view).setOnClickListener(v ->
                activity.startActivity(new Intent(activity, GameListActivity.class)));

    }
}