package com.aiphoneassistant.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;

import androidx.annotation.Nullable;
import androidx.core.app.NotificationCompat;

import com.aiphoneassistant.R;
import com.aiphoneassistant.ui.MainActivity;

/**
 * FloatingBubbleService - Shows a draggable floating bubble on screen.
 * Tap the bubble to start voice recognition.
 * Long press to open the main app.
 */
public class FloatingBubbleService extends Service {

    private static final String TAG = "FloatingBubbleService";
    private static final String CHANNEL_ID = "bubble_channel";
    private static final int NOTIFICATION_ID = 2001;

    private WindowManager windowManager;
    private View bubbleView;
    private WindowManager.LayoutParams params;

    // For tracking drag movement
    private int initialX, initialY;
    private float initialTouchX, initialTouchY;
    private boolean isMoving = false;

    // Status: idle, listening, processing
    private String currentStatus = "idle";

    // Callback for voice activation
    private static BubbleCallback callback;

    public interface BubbleCallback {
        void onBubbleTapped();
        void onBubbleLongPressed();
    }

    public static void setCallback(BubbleCallback cb) {
        callback = cb;
    }

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "FloatingBubbleService created");

        createNotificationChannel();
        startForeground(NOTIFICATION_ID, buildNotification());

        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        createBubble();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null) {
            String status = intent.getStringExtra("status");
            if (status != null) {
                updateStatus(status);
            }
        }
        return START_STICKY;
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (bubbleView != null && windowManager != null) {
            try {
                windowManager.removeView(bubbleView);
            } catch (Exception e) {
                Log.e(TAG, "Error removing bubble", e);
            }
        }
    }

    /**
     * Create the floating bubble view
     */
    private void createBubble() {
        // Inflate the bubble layout
        bubbleView = LayoutInflater.from(this).inflate(R.layout.floating_bubble, null);

        // Set up window params
        int layoutType = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;

        params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                layoutType,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
        );

        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 0;
        params.y = 200;

        // Set up touch listener for drag and tap
        ImageView bubbleIcon = bubbleView.findViewById(R.id.bubble_icon);
        bubbleView.setOnTouchListener(new View.OnTouchListener() {
            private long touchStartTime;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        initialX = params.x;
                        initialY = params.y;
                        initialTouchX = event.getRawX();
                        initialTouchY = event.getRawY();
                        touchStartTime = System.currentTimeMillis();
                        isMoving = false;
                        return true;

                    case MotionEvent.ACTION_MOVE:
                        int deltaX = (int) (event.getRawX() - initialTouchX);
                        int deltaY = (int) (event.getRawY() - initialTouchY);

                        // Only count as moving if dragged more than 10px
                        if (Math.abs(deltaX) > 10 || Math.abs(deltaY) > 10) {
                            isMoving = true;
                        }

                        params.x = initialX + deltaX;
                        params.y = initialY + deltaY;

                        try {
                            windowManager.updateViewLayout(bubbleView, params);
                        } catch (Exception e) {
                            Log.e(TAG, "Error updating bubble position", e);
                        }
                        return true;

                    case MotionEvent.ACTION_UP:
                        long touchDuration = System.currentTimeMillis() - touchStartTime;

                        if (!isMoving) {
                            if (touchDuration > 500) {
                                // Long press - open main app
                                onLongPress();
                            } else {
                                // Short tap - activate voice
                                onTap();
                            }
                        }
                        return true;
                }
                return false;
            }
        });

        // Add to window
        try {
            windowManager.addView(bubbleView, params);
        } catch (Exception e) {
            Log.e(TAG, "Error adding bubble to window", e);
        }
    }

    /**
     * Handle tap on bubble - start voice recognition
     */
    private void onTap() {
        Log.d(TAG, "Bubble tapped");
        if (callback != null) {
            callback.onBubbleTapped();
        }
        updateStatus("listening");
    }

    /**
     * Handle long press - open main app
     */
    private void onLongPress() {
        Log.d(TAG, "Bubble long pressed");
        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);

        if (callback != null) {
            callback.onBubbleLongPressed();
        }
    }

    /**
     * Update the bubble visual status
     */
    public void updateStatus(String status) {
        currentStatus = status;

        if (bubbleView == null) return;

        ImageView bubbleIcon = bubbleView.findViewById(R.id.bubble_icon);
        if (bubbleIcon == null) return;

        try {
            switch (status) {
                case "listening":
                    bubbleIcon.setImageResource(R.drawable.ic_mic);
                    bubbleIcon.setColorFilter(getResources().getColor(R.color.mic_active, getTheme()));
                    // Start pulse animation
                    bubbleView.setAlpha(1.0f);
                    break;

                case "processing":
                    bubbleIcon.setImageResource(R.drawable.ic_assistant);
                    bubbleIcon.setColorFilter(getResources().getColor(R.color.processing, getTheme()));
                    bubbleView.setAlpha(0.8f);
                    break;

                case "idle":
                default:
                    bubbleIcon.setImageResource(R.drawable.ic_mic);
                    bubbleIcon.setColorFilter(getResources().getColor(R.color.bubble_idle, getTheme()));
                    bubbleView.setAlpha(0.7f);
                    break;
            }
        } catch (Exception e) {
            Log.e(TAG, "Error updating status", e);
        }
    }

    /**
     * Update bubble status from outside the service
     */
    public static void updateBubbleStatus(Context context, String status) {
        Intent intent = new Intent(context, FloatingBubbleService.class);
        intent.putExtra("status", status);
        context.startService(intent);
    }

    private void createNotificationChannel() {
        NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "AI Assistant Bubble",
                NotificationManager.IMPORTANCE_LOW
        );
        channel.setDescription("Shows when the floating assistant bubble is active");
        channel.setShowBadge(false);

        NotificationManager manager = getSystemService(NotificationManager.class);
        if (manager != null) {
            manager.createNotificationChannel(channel);
        }
    }

    private Notification buildNotification() {
        Intent intent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, 0, intent, PendingIntent.FLAG_IMMUTABLE
        );

        return new NotificationCompat.Builder(this, CHANNEL_ID)
                .setContentTitle("AI Assistant")
                .setContentText("Tap the bubble to give a command")
                .setSmallIcon(R.drawable.ic_assistant)
                .setContentIntent(pendingIntent)
                .setOngoing(true)
                .setSilent(true)
                .build();
    }
}
