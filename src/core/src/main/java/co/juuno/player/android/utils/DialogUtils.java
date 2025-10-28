package co.juuno.player.android.utils;

import android.app.AlertDialog;
import android.content.Context;

/**
 * Utility class for creating TV-friendly dialogs across the app
 */
public class DialogUtils {
    
    public interface DialogCallback {
        void onPositiveClick();
        default void onNegativeClick() {} // Optional callback
    }

    public static AlertDialog createTvDialog(Context context,
                                          String title,
                                          String message,
                                          String positiveButtonText,
                                          String negativeButtonText,
                                          boolean cancelable,
                                          DialogCallback callback) {
        if (context == null) {
            throw new IllegalArgumentException("Context cannot be null");
        }
        if (callback == null) {
            throw new IllegalArgumentException("Callback cannot be null");
        }
        
        AlertDialog.Builder builder = new AlertDialog.Builder(context)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton(positiveButtonText, (dialogInterface, which) -> {
                    callback.onPositiveClick();
                })
                .setCancelable(cancelable);

        if (negativeButtonText != null) {
            builder.setNegativeButton(negativeButtonText,
                (dialogInterface, which) -> callback.onNegativeClick());
        }

        return builder.create();
    }
} 