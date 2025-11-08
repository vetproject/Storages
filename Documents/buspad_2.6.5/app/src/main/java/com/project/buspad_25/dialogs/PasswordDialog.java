package com.project.buspad_25.dialogs;

import android.app.AlertDialog;
import android.content.Context;
import android.text.InputType;
import android.widget.EditText;

public class PasswordDialog {
    private final Context context;
    private final String password;
    private final Runnable onSuccess;

    public PasswordDialog(Context context, String password, Runnable onSuccess) {
        this.context = context;
        this.password = password;
        this.onSuccess = onSuccess;
    }

    public void show() {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Enter Password");

        final EditText input = new EditText(context);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        builder.setView(input);

        builder.setPositiveButton("OK", (dialog, which) -> {
            if (input.getText().toString().equals(password)) {
                onSuccess.run();
            } else {
                dialog.dismiss();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }
}

