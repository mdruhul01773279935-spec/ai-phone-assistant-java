package com.aiphoneassistant.service;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.util.Log;

import com.aiphoneassistant.data.PrefsManager;

/**
 * BootReceiver - Starts the assistant automatically when the phone boots up.
 * Only starts if the user has enabled auto-start in settings.
 */
public class BootReceiver extends BroadcastReceiver {

    private static final String TAG = "BootReceiver";

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent.getAction();

        if (Intent.ACTION_BOOT_COMPLETED.equals(action) ||
            Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)) {

            Log.d(TAG, "Boot completed or package replaced");

            PrefsManager prefs = new PrefsManager(context);

            // Only auto-start if user has set up the app and enabled auto-start
            if (prefs.getGeminiApiKey() != null && !prefs.getGeminiApiKey().isEmpty()) {
                Log.d(TAG, "Starting assistant services...");

                // Start foreground service
                Intent fgIntent = new Intent(context, AssistantForegroundService.class);
                context.startForegroundService(fgIntent);

                // Start floating bubble
                Intent bubbleIntent = new Intent(context, FloatingBubbleService.class);
                context.startForegroundService(bubbleIntent);
            } else {
                Log.d(TAG, "API key not set, skipping auto-start");
            }
        }
    }
}
