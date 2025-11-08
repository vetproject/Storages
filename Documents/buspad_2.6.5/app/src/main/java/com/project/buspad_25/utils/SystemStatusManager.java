package com.project.buspad_25.utils;

import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.widget.ImageView;

import com.project.buspad_25.R;

public class SystemStatusManager {
    private final Context context;
    private final ImageView internetIcon, bluetoothIcon;
    private final BroadcastReceiver bluetoothReceiver, networkReceiver;

    public SystemStatusManager(Activity activity) {
        this.context = activity;
        internetIcon = activity.findViewById(R.id.internet_icon);
        bluetoothIcon = activity.findViewById(R.id.bluetooth_icon);

        bluetoothReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                int state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR);
                bluetoothIcon.setImageResource(state == BluetoothAdapter.STATE_ON
                        ? R.drawable.bluetooth_connect
                        : R.drawable.bluetooth);
            }
        };

        networkReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                updateInternetStatus();
            }
        };
    }

    public void init() {
        updateBluetoothStatus();
        updateInternetStatus();

        context.registerReceiver(bluetoothReceiver, new IntentFilter(BluetoothAdapter.ACTION_STATE_CHANGED));
        context.registerReceiver(networkReceiver, new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION));

    }

    public void unregister() {
        context.unregisterReceiver(bluetoothReceiver);
        context.unregisterReceiver(networkReceiver);
    }

    private void updateInternetStatus() {
        ConnectivityManager cm = (ConnectivityManager)
                context.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo info = cm.getActiveNetworkInfo();
        internetIcon.setImageResource(info != null && info.isConnected()
                ? R.drawable.internet_connect
                : R.drawable.internet_dis);
    }

    private void updateBluetoothStatus() {
        BluetoothAdapter adapter = BluetoothAdapter.getDefaultAdapter();
        bluetoothIcon.setImageResource(adapter != null && adapter.isEnabled()
                ? R.drawable.bluetooth_connect
                : R.drawable.bluetooth);
    }
}
