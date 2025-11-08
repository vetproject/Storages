package com.project.buspad_25.activities;

import android.Manifest;
import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import com.project.buspad_25.utils.PermissionHelper;
import com.project.buspad_25.R;

import androidx.appcompat.app.AppCompatActivity;

public class GameActivity extends AppCompatActivity {

    private WebView gameWebView;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        gameWebView = findViewById(R.id.webView);

        // Check Storage permission before loading game
        if (!PermissionHelper.checkAndRequest(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
            // Permission requested, wait for onRequestPermissionsResult
            return;
        }

        initWebView();
        loadGame();
    }

    private void initWebView() {
        WebSettings webSettings = gameWebView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setAllowFileAccess(true);
        webSettings.setAllowContentAccess(true);
        webSettings.setAllowFileAccessFromFileURLs(true);
        webSettings.setAllowUniversalAccessFromFileURLs(true);
        webSettings.setUseWideViewPort(true);
        webSettings.setLoadWithOverviewMode(true);
        webSettings.setJavaScriptCanOpenWindowsAutomatically(true);

        gameWebView.requestFocusFromTouch();
        gameWebView.setLayerType(WebView.LAYER_TYPE_HARDWARE, null);

        gameWebView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                Log.d("GameActivity", "Finished loading: " + url);
            }
        });
    }

    private void loadGame() {
        String gamePath = getIntent().getStringExtra("gamePath");
        if (gamePath != null && !gamePath.startsWith("http")) {
            gamePath = "http://192.168.8.222/Games/" + gamePath;
        }

        Log.d("GameActivity", "Loading game: " + gamePath);

        if (gamePath != null) {
            gameWebView.loadUrl(gamePath);
        } else {
            gameWebView.loadUrl("http://192.168.8.222/Games/Stick-Hero/index.html");
        }
    }

    @Override
    public void onBackPressed() {
        if (gameWebView != null && gameWebView.canGoBack()) {
            gameWebView.goBack();
        } else {
            finish();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions,
                                           int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (PermissionHelper.handlePermissionResult(requestCode, permissions, grantResults)) {
            // Permission granted, now initialize WebView
            initWebView();
            loadGame();
        } else {
            Toast.makeText(this, "Storage permission denied!", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    @Override
    protected void onDestroy() {
        if (gameWebView != null) {
            gameWebView.loadUrl("about:blank");
            gameWebView.stopLoading();
            gameWebView.setWebViewClient(null);
            gameWebView.destroy();
            gameWebView = null;
        }
        super.onDestroy();
    }
}
