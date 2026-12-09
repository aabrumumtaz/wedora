package com.example.wedora;

import android.app.AlertDialog;
import android.content.Context;

public class ConfirmDialogHelper {

    public interface OnConfirmDelete {
        void onConfirmed();
    }

    public static void showDeleteConfirm(Context context, String title, String message, OnConfirmDelete callback) {
        new AlertDialog.Builder(context)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (callback != null) callback.onConfirmed();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}