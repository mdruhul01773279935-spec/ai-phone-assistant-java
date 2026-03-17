package com.aiphoneassistant.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.aiphoneassistant.util.Constants;

/**
 * Manages SharedPreferences for the app
 */
public class PrefsManager {
    private static final String PREF_NAME = "ai_assistant_prefs";
    
    private final SharedPreferences sharedPreferences;
    private final SharedPreferences.Editor editor;

    public PrefsManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = sharedPreferences.edit();
    }

    /**
     * Save Gemini API key
     * @param apiKey The API key to save
     */
    public void saveGeminiApiKey(String apiKey) {
        editor.putString(Constants.PREF_GEMINI_API_KEY, apiKey);
        editor.apply();
    }

    /**
     * Get saved Gemini API key
     * @return API key or empty string if not set
     */
    public String getGeminiApiKey() {
        return sharedPreferences.getString(Constants.PREF_GEMINI_API_KEY, "");
    }

    /**
     * Check if API key is configured
     * @return true if API key exists and is not empty
     */
    public boolean hasApiKey() {
        String key = getGeminiApiKey();
        return key != null && !key.trim().isEmpty();
    }

    /**
     * Save preferred language
     * @param language Language code (en, bn-BD, auto)
     */
    public void setLanguage(String language) {
        editor.putString(Constants.PREF_LANGUAGE, language);
        editor.apply();
    }

    /**
     * Get preferred language
     * @return Language code, defaults to auto
     */
    public String getLanguage() {
        return sharedPreferences.getString(Constants.PREF_LANGUAGE, Constants.LANG_AUTO);
    }

    /**
     * Set dark mode preference
     * @param enabled true to enable dark mode
     */
    public void setDarkMode(boolean enabled) {
        editor.putBoolean(Constants.PREF_DARK_MODE, enabled);
        editor.apply();
    }

    /**
     * Check if dark mode is enabled
     * @return true if dark mode is enabled
     */
    public boolean isDarkMode() {
        return sharedPreferences.getBoolean(Constants.PREF_DARK_MODE, false);
    }

    /**
     * Set first run flag
     * @param isFirstRun true if this is first run
     */
    public void setFirstRun(boolean isFirstRun) {
        editor.putBoolean(Constants.PREF_FIRST_RUN, isFirstRun);
        editor.apply();
    }

    /**
     * Check if this is first run
     * @return true if first run
     */
    public boolean isFirstRun() {
        return sharedPreferences.getBoolean(Constants.PREF_FIRST_RUN, true);
    }

    /**
     * Set accessibility service enabled flag
     * @param enabled true if accessibility service is enabled
     */
    public void setAccessibilityEnabled(boolean enabled) {
        editor.putBoolean(Constants.PREF_ACCESSIBILITY_ENABLED, enabled);
        editor.apply();
    }

    /**
     * Check if accessibility service is enabled
     * @return true if enabled
     */
    public boolean isAccessibilityEnabled() {
        return sharedPreferences.getBoolean(Constants.PREF_ACCESSIBILITY_ENABLED, false);
    }

    /**
     * Set overlay permission enabled flag
     * @param enabled true if overlay permission is granted
     */
    public void setOverlayEnabled(boolean enabled) {
        editor.putBoolean(Constants.PREF_OVERLAY_ENABLED, enabled);
        editor.apply();
    }

    /**
     * Check if overlay permission is granted
     * @return true if granted
     */
    public boolean isOverlayEnabled() {
        return sharedPreferences.getBoolean(Constants.PREF_OVERLAY_ENABLED, false);
    }

    /**
     * Clear all preferences (for settings reset)
     */
    public void clearAll() {
        editor.clear();
        editor.apply();
    }
}