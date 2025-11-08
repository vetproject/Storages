package com.project.buspad_25.activities;

import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.MotionEvent;

import com.project.buspad_25.dialogs.AdVideoDialog;
import com.project.buspad_25.utils.CardMenuHandler;
import com.project.buspad_25.utils.InactivityHandler;
import com.project.buspad_25.utils.LanguageManager;
import com.project.buspad_25.dialogs.PasswordDialog;
import com.project.buspad_25.R;
import com.project.buspad_25.utils.SystemStatusManager;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private InactivityHandler inactivityHandler;
    private SystemStatusManager statusManager;
    private AdVideoDialog adVideoDialog;
    private static final String PASSWORD = "vet666888";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Init ads and inactivity handler
        adVideoDialog = new AdVideoDialog(this);
        inactivityHandler = new InactivityHandler(this, adVideoDialog);
        inactivityHandler.start();

        // Setup System status (Bluetooth/WiFi)
        statusManager = new SystemStatusManager(this);
        statusManager.init();

        // Setup menu card views
        new CardMenuHandler(this).init();

        // Version password click
        findViewById(R.id.version_text).setOnClickListener(v -> showPasswordDialog());

        // WiFi card
        findViewById(R.id.internet_icon).setOnClickListener(v -> new PasswordDialog(this, PASSWORD, this::openWiFiSettings).show());

        // Bluetooth card
        findViewById(R.id.bluetooth_icon).setOnClickListener(v -> new PasswordDialog(this, PASSWORD, this::openBluetoothSettings).show());

        // Language buttons
        new LanguageManager(this).setupLanguageButtons();
    }

    private void openWiFiSettings() {
        startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS));
    }

    private void openBluetoothSettings() {
        startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS));
    }

    private void showPasswordDialog() {
        new PasswordDialog(this, PASSWORD, this::openSettings).show();
    }

    private void openSettings() {
        startActivity(new Intent(Settings.ACTION_SETTINGS));
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        inactivityHandler.reset();
        return super.dispatchTouchEvent(ev);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        inactivityHandler.stop();
        statusManager.unregister();
        adVideoDialog.destroy();
    }

    @Override
    public void onBackPressed() {
        // Disable back button completely
        // Do nothing here
    }
}