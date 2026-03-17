package com.aiphoneassistant.actions;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraManager;
import android.media.AudioManager;
import android.os.BatteryManager;
import android.provider.Settings;
import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Handles system-level controls and information
 */
public class SystemController {
    private static final String TAG = "SystemController";
    
    private final Context context;
    private CameraManager cameraManager;
    private AudioManager audioManager;
    private boolean flashlightOn = false;

    public SystemController(Context context) {
        this.context = context;
        this.cameraManager = (CameraManager) context.getSystemService(Context.CAMERA_SERVICE);
        this.audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
    }

    /**
     * Toggle flashlight on/off
     * @return true if successful
     */
    public boolean toggleFlashlight() {
        try {
            if (cameraManager == null) {
                Log.e(TAG, "Camera manager not available");
                return false;
            }

            String[] cameraIds = cameraManager.getCameraIdList();
            if (cameraIds.length == 0) {
                Log.e(TAG, "No cameras available");
                return false;
            }

            String cameraId = cameraIds[0]; // Usually back camera
            flashlightOn = !flashlightOn;
            cameraManager.setTorchMode(cameraId, flashlightOn);
            
            Log.d(TAG, "Flashlight turned " + (flashlightOn ? "ON" : "OFF"));
            return true;
            
        } catch (CameraAccessException e) {
            Log.e(TAG, "Camera access error", e);
            return false;
        } catch (Exception e) {
            Log.e(TAG, "Error toggling flashlight", e);
            return false;
        }
    }

    /**
     * Set flashlight state
     * @param on true to turn on, false to turn off
     * @return true if successful
     */
    public boolean setFlashlight(boolean on) {
        try {
            if (cameraManager == null) {
                return false;
            }

            String[] cameraIds = cameraManager.getCameraIdList();
            if (cameraIds.length == 0) {
                return false;
            }

            String cameraId = cameraIds[0];
            cameraManager.setTorchMode(cameraId, on);
            flashlightOn = on;
            
            Log.d(TAG, "Flashlight set to " + (on ? "ON" : "OFF"));
            return true;
            
        } catch (Exception e) {
            Log.e(TAG, "Error setting flashlight", e);
            return false;
        }
    }

    /**
     * Set system volume level
     * @param level Volume level (0-100)
     * @return true if successful
     */
    public boolean setVolume(int level) {
        try {
            if (audioManager == null) {
                Log.e(TAG, "Audio manager not available");
                return false;
            }

            // Clamp level to valid range
            level = Math.max(0, Math.min(100, level));
            
            int maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            int volumeLevel = (int) ((level / 100.0) * maxVolume);
            
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, volumeLevel, AudioManager.FLAG_SHOW_UI);
            Log.d(TAG, "Volume set to " + level + "%");
            return true;
            
        } catch (Exception e) {
            Log.e(TAG, "Error setting volume", e);
            return false;
        }
    }

    /**
     * Get current volume level
     * @return Volume level (0-100) or -1 if error
     */
    public int getCurrentVolume() {
        try {
            if (audioManager == null) {
                return -1;
            }

            int currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
            int maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            
            return (int) ((currentVolume / (float) maxVolume) * 100);
            
        } catch (Exception e) {
            Log.e(TAG, "Error getting volume", e);
            return -1;
        }
    }

    /**
     * Set screen brightness (requires WRITE_SETTINGS permission)
     * @param level Brightness level (0-100)
     * @return true if successful
     */
    public boolean setBrightness(int level) {
        try {
            // Check if we can write system settings
            if (!Settings.System.canWrite(context)) {
                Log.w(TAG, "Cannot write system settings - brightness permission required");
                openBrightnessSettings();
                return false;
            }

            // Clamp level to valid range
            level = Math.max(0, Math.min(100, level));
            
            // Convert percentage to system brightness value (0-255)
            int brightnessValue = (int) ((level / 100.0) * 255);
            
            Settings.System.putInt(context.getContentResolver(), 
                Settings.System.SCREEN_BRIGHTNESS, brightnessValue);
            Settings.System.putInt(context.getContentResolver(), 
                Settings.System.SCREEN_BRIGHTNESS_MODE, Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL);
            
            Log.d(TAG, "Brightness set to " + level + "%");
            return true;
            
        } catch (Exception e) {
            Log.e(TAG, "Error setting brightness", e);
            return false;
        }
    }

    /**
     * Open brightness settings page
     */
    public void openBrightnessSettings() {
        try {
            Intent intent = new Intent(Settings.ACTION_DISPLAY_SETTINGS);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Exception e) {
            Log.e(TAG, "Error opening brightness settings", e);
        }
    }

    /**
     * Get battery level
     * @return Battery percentage (0-100) or -1 if error
     */
    public int getBatteryLevel() {
        try {
            BatteryManager batteryManager = (BatteryManager) context.getSystemService(Context.BATTERY_SERVICE);
            if (batteryManager != null) {
                return batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY);
            }
            return -1;
        } catch (Exception e) {
            Log.e(TAG, "Error getting battery level", e);
            return -1;
        }
    }

    /**
     * Check if device is charging
     * @return true if charging
     */
    public boolean isCharging() {
        try {
            BatteryManager batteryManager = (BatteryManager) context.getSystemService(Context.BATTERY_SERVICE);
            if (batteryManager != null) {
                int status = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_STATUS);
                return status == BatteryManager.BATTERY_STATUS_CHARGING;
            }
            return false;
        } catch (Exception e) {
            Log.e(TAG, "Error checking charging status", e);
            return false;
        }
    }

    /**
     * Get current time
     * @return Formatted time string
     */
    public String getCurrentTime() {
        try {
            SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
            return timeFormat.format(new Date());
        } catch (Exception e) {
            Log.e(TAG, "Error getting current time", e);
            return "";
        }
    }

    /**
     * Get current date
     * @return Formatted date string
     */
    public String getCurrentDate() {
        try {
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            return dateFormat.format(new Date());
        } catch (Exception e) {
            Log.e(TAG, "Error getting current date", e);
            return "";
        }
    }

    /**
     * Get current day of week
     * @return Day name
     */
    public String getCurrentDay() {
        try {
            SimpleDateFormat dayFormat = new SimpleDateFormat("EEEE", Locale.getDefault());
            return dayFormat.format(new Date());
        } catch (Exception e) {
            Log.e(TAG, "Error getting current day", e);
            return "";
        }
    }

    /**
     * Set alarm
     * @param hour Hour (0-23)
     * @param minute Minute (0-59)
     * @param label Alarm label
     * @return true if alarm was set successfully
     */
    public boolean setAlarm(int hour, int minute, String label) {
        try {
            // Create alarm intent
            Intent alarmIntent = new Intent(AlarmManager.ACTION_SET_ALARM);
            alarmIntent.putExtra(AlarmManager.EXTRA_HOUR, hour);
            alarmIntent.putExtra(AlarmManager.EXTRA_MINUTES, minute);
            alarmIntent.putExtra(AlarmManager.EXTRA_SKIP_UI, true);
            
            if (label != null && !label.trim().isEmpty()) {
                alarmIntent.putExtra(AlarmManager.EXTRA_MESSAGE, label);
            }
            
            alarmIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(alarmIntent);
            
            Log.d(TAG, "Alarm set for " + hour + ":" + String.format("%02d", minute));
            return true;
            
        } catch (Exception e) {
            Log.e(TAG, "Error setting alarm", e);
            return false;
        }
    }

    /**
     * Set timer
     * @param seconds Timer duration in seconds
     * @param label Timer label
     * @return true if timer was set successfully
     */
    public boolean setTimer(int seconds, String label) {
        try {
            Intent timerIntent = new Intent(AlarmManager.ACTION_SET_TIMER);
            timerIntent.putExtra(AlarmManager.EXTRA_LENGTH, seconds);
            timerIntent.putExtra(AlarmManager.EXTRA_SKIP_UI, true);
            
            if (label != null && !label.trim().isEmpty()) {
                timerIntent.putExtra(AlarmManager.EXTRA_MESSAGE, label);
            }
            
            timerIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(timerIntent);
            
            Log.d(TAG, "Timer set for " + seconds + " seconds");
            return true;
            
        } catch (Exception e) {
            Log.e(TAG, "Error setting timer", e);
            return false;
        }
    }

    /**
     * Take screenshot (requires system permission or accessibility service)
     * @return true if screenshot was taken
     */
    public boolean takeScreenshot() {
        try {
            // This would require either root access or accessibility service
            // For now, we'll open the screenshot gesture info
            Log.w(TAG, "Screenshot requires accessibility service or system permissions");
            return false;
        } catch (Exception e) {
            Log.e(TAG, "Error taking screenshot", e);
            return false;
        }
    }

    /**
     * Open WiFi settings
     * @return true if successful
     */
    public boolean openWiFiSettings() {
        try {
            Intent intent = new Intent(Settings.ACTION_WIFI_SETTINGS);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Error opening WiFi settings", e);
            return false;
        }
    }

    /**
     * Open Bluetooth settings
     * @return true if successful
     */
    public boolean openBluetoothSettings() {
        try {
            Intent intent = new Intent(Settings.ACTION_BLUETOOTH_SETTINGS);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Error opening Bluetooth settings", e);
            return false;
        }
    }

    /**
     * Open device settings
     * @return true if successful
     */
    public boolean openSettings() {
        try {
            Intent intent = new Intent(Settings.ACTION_SETTINGS);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Error opening settings", e);
            return false;
        }
    }

    /**
     * Get system information summary
     * @return Information string
     */
    public String getSystemInfo() {
        StringBuilder info = new StringBuilder();
        
        info.append("Time: ").append(getCurrentTime()).append("\n");
        info.append("Date: ").append(getCurrentDate()).append("\n");
        info.append("Day: ").append(getCurrentDay()).append("\n");
        info.append("Battery: ").append(getBatteryLevel()).append("%");
        
        if (isCharging()) {
            info.append(" (Charging)");
        }
        
        info.append("\n");
        info.append("Volume: ").append(getCurrentVolume()).append("%");
        
        return info.toString();
    }

    /**
     * Check if flashlight is currently on
     * @return true if flashlight is on
     */
    public boolean isFlashlightOn() {
        return flashlightOn;
    }
}