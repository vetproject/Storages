package com.project.buspad_25.utils;

import android.app.Activity;
import android.content.pm.PackageManager;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class PermissionHelper {

    public static final int REQUEST_CODE = 100;

    /**
     * Check if a permission is granted
     */
    public static boolean isPermissionGranted(Activity activity, String permission) {
        return ContextCompat.checkSelfPermission(activity, permission)
                == PackageManager.PERMISSION_GRANTED;
    }

    /**
     * Request permissions (multiple at once)
     */
    public static void requestPermissions(Activity activity, String[] permissions) {
        ActivityCompat.requestPermissions(activity, permissions, REQUEST_CODE);
    }

    /**
     * Helper method to check & request a single permission
     */
    public static boolean checkAndRequest(Activity activity, String permission) {
        if (!isPermissionGranted(activity, permission)) {
            requestPermissions(activity, new String[]{permission});
            return false;
        }
        return true;
    }

    /**
     * Handle permission result in your Activity
     */
    public static boolean handlePermissionResult(int requestCode,
                                                 String[] permissions,
                                                 int[] grantResults) {
        if (requestCode == REQUEST_CODE) {
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    return false;
                }
            }
            return true;
        }
        return false;
    }
}
