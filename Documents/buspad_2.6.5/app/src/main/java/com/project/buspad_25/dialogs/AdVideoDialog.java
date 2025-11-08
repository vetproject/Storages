package com.project.buspad_25.dialogs;

import android.annotation.SuppressLint;
import android.app.Dialog;
import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.view.Window;
import android.widget.VideoView;

import com.project.buspad_25.R;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class AdVideoDialog {

    private final Context context;
    private Dialog adDialog;
    private Runnable onDismissCallback;

    // Store list of videos from JSON
    private final List<String> videoList = new ArrayList<>();
    private int currentIndex = 0;

    public AdVideoDialog(Context context) {
        this.context = context;
    }

    public void setOnDismissCallback(Runnable callback) {
        this.onDismissCallback = callback;
    }

    @SuppressLint("ClickableViewAccessibility")
    public void show() {
        if (adDialog != null && adDialog.isShowing()) return;

        adDialog = new Dialog(context, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        adDialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        adDialog.setContentView(R.layout.dialog_video);
        adDialog.setCancelable(false);

        adDialog.getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        );

        VideoView adVideoView = adDialog.findViewById(R.id.adVideoView);

        adVideoView.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                dismiss();
                return true;
            }
            return false;
        });

        adVideoView.setOnCompletionListener(mp -> dismiss());
        adVideoView.setOnErrorListener((mp, what, extra) -> {
            dismiss();
            return true;
        });

        // If already have videos, play next one
        if (!videoList.isEmpty()) {
            playVideo(adVideoView);
        } else {
            // Otherwise fetch list from server first
            fetchVideoList(adVideoView);
        }
    }

    private void fetchVideoList(VideoView adVideoView) {
        new Thread(() -> {
            try {
                URL url = new URL("http://192.168.8.222/managerfile/advs.php");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                InputStream in = conn.getInputStream();
                BufferedReader reader = new BufferedReader(new InputStreamReader(in));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) response.append(line);

                JSONObject json = new JSONObject(response.toString());
                JSONArray arr = json.optJSONArray("videos");

                videoList.clear();
                if (arr != null) {
                    for (int i = 0; i < arr.length(); i++) {
                        String filename = arr.optString(i, "");
                        if (!filename.isEmpty()) {
                            videoList.add("http://192.168.8.222/advs/" + filename);
                        }
                    }
                }

                new Handler(Looper.getMainLooper()).post(() -> {
                    if (!videoList.isEmpty()) {
                        playVideo(adVideoView);
                    } else {
                        destroy();
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
                destroy();
            }
        }).start();
    }

    private void playVideo(VideoView adVideoView) {
        if (videoList.isEmpty()) return;

        // Pick next video
        String videoUrl = videoList.get(currentIndex);
        currentIndex = (currentIndex + 1) % videoList.size();

        Uri videoUri = Uri.parse(videoUrl);

        adVideoView.setVideoURI(videoUri);
        adVideoView.setOnPreparedListener(mp -> {
            mp.setLooping(false);
            mp.setVolume(1f, 1f);
            adVideoView.start();
        });

        if (!adDialog.isShowing()) {
            adDialog.show();
        }
    }

    public void dismiss() {
        if (adDialog != null && adDialog.isShowing()) {
            adDialog.dismiss();
            if (onDismissCallback != null) {
                onDismissCallback.run();
            }
        }
    }

    public void destroy() {
        if (adDialog != null && adDialog.isShowing()) {
            adDialog.dismiss();
        }
    }
}
