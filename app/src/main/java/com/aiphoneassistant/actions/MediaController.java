package com.aiphoneassistant.actions;

import android.content.Context;
import android.content.Intent;
import android.media.AudioManager;
import android.util.Log;
import android.view.KeyEvent;

import com.aiphoneassistant.util.Constants;

/**
 * Handles media playback controls
 */
public class MediaController {
    private static final String TAG = "MediaController";
    
    private final Context context;
    private final AudioManager audioManager;

    public MediaController(Context context) {
        this.context = context;
        this.audioManager = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
    }

    /**
     * Execute media control command
     * @param command Media command (play_pause, next, previous, stop)
     * @return true if successful
     */
    public boolean executeMediaControl(String command) {
        if (command == null || command.trim().isEmpty()) {
            Log.w(TAG, "Invalid media command");
            return false;
        }

        switch (command.toLowerCase().trim()) {
            case Constants.MEDIA_PLAY_PAUSE:
                return playPause();
            case Constants.MEDIA_NEXT:
                return nextTrack();
            case Constants.MEDIA_PREVIOUS:
                return previousTrack();
            case Constants.MEDIA_STOP:
                return stopPlayback();
            default:
                Log.w(TAG, "Unknown media command: " + command);
                return false;
        }
    }

    /**
     * Toggle play/pause
     * @return true if successful
     */
    public boolean playPause() {
        try {
            sendMediaKeyEvent(KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE);
            Log.d(TAG, "Play/Pause command sent");
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Error sending play/pause command", e);
            return false;
        }
    }

    /**
     * Skip to next track
     * @return true if successful
     */
    public boolean nextTrack() {
        try {
            sendMediaKeyEvent(KeyEvent.KEYCODE_MEDIA_NEXT);
            Log.d(TAG, "Next track command sent");
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Error sending next track command", e);
            return false;
        }
    }

    /**
     * Go to previous track
     * @return true if successful
     */
    public boolean previousTrack() {
        try {
            sendMediaKeyEvent(KeyEvent.KEYCODE_MEDIA_PREVIOUS);
            Log.d(TAG, "Previous track command sent");
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Error sending previous track command", e);
            return false;
        }
    }

    /**
     * Stop playback
     * @return true if successful
     */
    public boolean stopPlayback() {
        try {
            sendMediaKeyEvent(KeyEvent.KEYCODE_MEDIA_STOP);
            Log.d(TAG, "Stop playback command sent");
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Error sending stop command", e);
            return false;
        }
    }

    /**
     * Start playback
     * @return true if successful
     */
    public boolean startPlayback() {
        try {
            sendMediaKeyEvent(KeyEvent.KEYCODE_MEDIA_PLAY);
            Log.d(TAG, "Play command sent");
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Error sending play command", e);
            return false;
        }
    }

    /**
     * Pause playback
     * @return true if successful
     */
    public boolean pausePlayback() {
        try {
            sendMediaKeyEvent(KeyEvent.KEYCODE_MEDIA_PAUSE);
            Log.d(TAG, "Pause command sent");
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Error sending pause command", e);
            return false;
        }
    }

    /**
     * Send media key event
     * @param keyCode Key code for media action
     */
    private void sendMediaKeyEvent(int keyCode) {
        if (audioManager != null) {
            KeyEvent downEvent = new KeyEvent(KeyEvent.ACTION_DOWN, keyCode);
            KeyEvent upEvent = new KeyEvent(KeyEvent.ACTION_UP, keyCode);
            
            audioManager.dispatchMediaKeyEvent(downEvent);
            audioManager.dispatchMediaKeyEvent(upEvent);
        }
    }

    /**
     * Open music/media app
     * @param appName Preferred music app (spotify, youtube music, etc.)
     * @return true if successful
     */
    public boolean openMusicApp(String appName) {
        try {
            AppLauncher appLauncher = new AppLauncher(context);
            
            if (appName != null && !appName.trim().isEmpty()) {
                // Try to open specific music app
                String lowerApp = appName.toLowerCase().trim();
                
                if (lowerApp.contains("spotify")) {
                    return appLauncher.openApp("spotify");
                } else if (lowerApp.contains("youtube") && lowerApp.contains("music")) {
                    return appLauncher.openApp("com.google.android.apps.youtube.music");
                } else if (lowerApp.contains("youtube")) {
                    return appLauncher.openYouTube(null);
                } else {
                    return appLauncher.openApp(appName);
                }
            } else {
                // Open default music app
                return openDefaultMusicApp();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error opening music app", e);
            return false;
        }
    }

    /**
     * Open default music app
     * @return true if successful
     */
    private boolean openDefaultMusicApp() {
        try {
            Intent musicIntent = new Intent(Intent.ACTION_MAIN);
            musicIntent.addCategory(Intent.CATEGORY_APP_MUSIC);
            musicIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            
            context.startActivity(musicIntent);
            Log.d(TAG, "Default music app opened");
            return true;
            
        } catch (Exception e) {
            Log.e(TAG, "Error opening default music app", e);
            
            // Fallback to well-known music apps
            AppLauncher appLauncher = new AppLauncher(context);
            if (appLauncher.openApp("spotify")) {
                return true;
            } else if (appLauncher.openApp("youtube")) {
                return true;
            } else if (appLauncher.openApp("com.google.android.music")) {
                return true;
            }
            
            return false;
        }
    }

    /**
     * Check if music is currently playing
     * @return true if music is playing
     */
    public boolean isMusicPlaying() {
        try {
            return audioManager != null && audioManager.isMusicActive();
        } catch (Exception e) {
            Log.e(TAG, "Error checking music status", e);
            return false;
        }
    }

    /**
     * Get volume level for music
     * @return Volume level (0-100) or -1 if error
     */
    public int getMusicVolume() {
        try {
            if (audioManager == null) {
                return -1;
            }

            int currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
            int maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            
            return (int) ((currentVolume / (float) maxVolume) * 100);
            
        } catch (Exception e) {
            Log.e(TAG, "Error getting music volume", e);
            return -1;
        }
    }

    /**
     * Set music volume
     * @param level Volume level (0-100)
     * @return true if successful
     */
    public boolean setMusicVolume(int level) {
        try {
            if (audioManager == null) {
                return false;
            }

            // Clamp level to valid range
            level = Math.max(0, Math.min(100, level));
            
            int maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            int volumeLevel = (int) ((level / 100.0) * maxVolume);
            
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, volumeLevel, AudioManager.FLAG_SHOW_UI);
            Log.d(TAG, "Music volume set to " + level + "%");
            return true;
            
        } catch (Exception e) {
            Log.e(TAG, "Error setting music volume", e);
            return false;
        }
    }

    /**
     * Fast forward (if supported by current app)
     * @return true if successful
     */
    public boolean fastForward() {
        try {
            sendMediaKeyEvent(KeyEvent.KEYCODE_MEDIA_FAST_FORWARD);
            Log.d(TAG, "Fast forward command sent");
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Error sending fast forward command", e);
            return false;
        }
    }

    /**
     * Rewind (if supported by current app)
     * @return true if successful
     */
    public boolean rewind() {
        try {
            sendMediaKeyEvent(KeyEvent.KEYCODE_MEDIA_REWIND);
            Log.d(TAG, "Rewind command sent");
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Error sending rewind command", e);
            return false;
        }
    }

    /**
     * Get human-readable description of media command
     * @param command Command string
     * @return Description
     */
    public static String getCommandDescription(String command) {
        if (command == null) {
            return "Unknown";
        }

        switch (command.toLowerCase().trim()) {
            case Constants.MEDIA_PLAY_PAUSE: return "Play/Pause";
            case Constants.MEDIA_NEXT: return "Next Track";
            case Constants.MEDIA_PREVIOUS: return "Previous Track";
            case Constants.MEDIA_STOP: return "Stop";
            default: return "Media Control";
        }
    }
}