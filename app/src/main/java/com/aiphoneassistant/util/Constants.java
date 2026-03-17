package com.aiphoneassistant.util;

/**
 * Application constants
 */
public class Constants {
    
    // Gemini API
    public static final String GEMINI_BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent";
    public static final String GEMINI_API_KEY_URL = "https://aistudio.google.com/apikey";
    
    // Preferences keys
    public static final String PREF_GEMINI_API_KEY = "gemini_api_key";
    public static final String PREF_LANGUAGE = "language";
    public static final String PREF_DARK_MODE = "dark_mode";
    public static final String PREF_FIRST_RUN = "first_run";
    public static final String PREF_ACCESSIBILITY_ENABLED = "accessibility_enabled";
    public static final String PREF_OVERLAY_ENABLED = "overlay_enabled";
    
    // Language codes
    public static final String LANG_ENGLISH = "en";
    public static final String LANG_BANGLA = "bn-BD";
    public static final String LANG_AUTO = "auto";
    
    // Service IDs
    public static final int FOREGROUND_SERVICE_ID = 1001;
    public static final int FLOATING_BUBBLE_ID = 1002;
    
    // Action types for intent classification
    public static final String ACTION_OPEN_APP = "open_app";
    public static final String ACTION_MAKE_CALL = "make_call";
    public static final String ACTION_SEND_SMS = "send_sms";
    public static final String ACTION_SEND_EMAIL = "send_email";
    public static final String ACTION_SET_ALARM = "set_alarm";
    public static final String ACTION_SET_TIMER = "set_timer";
    public static final String ACTION_SEARCH_WEB = "search_web";
    public static final String ACTION_TAKE_SCREENSHOT = "take_screenshot";
    public static final String ACTION_TOGGLE_FLASHLIGHT = "toggle_flashlight";
    public static final String ACTION_SET_BRIGHTNESS = "set_brightness";
    public static final String ACTION_SET_VOLUME = "set_volume";
    public static final String ACTION_MEDIA_CONTROL = "media_control";
    public static final String ACTION_NAVIGATION = "navigation";
    public static final String ACTION_SYSTEM_SETTING = "system_setting";
    public static final String ACTION_GET_INFO = "get_info";
    public static final String ACTION_UNKNOWN = "unknown";
    
    // Media control commands
    public static final String MEDIA_PLAY_PAUSE = "play_pause";
    public static final String MEDIA_NEXT = "next";
    public static final String MEDIA_PREVIOUS = "previous";
    public static final String MEDIA_STOP = "stop";
    
    // System navigation
    public static final String NAV_BACK = "back";
    public static final String NAV_HOME = "home";
    public static final String NAV_RECENTS = "recents";
    public static final String NAV_NOTIFICATIONS = "notifications";
    public static final String NAV_QUICK_SETTINGS = "quick_settings";
    
    // Conversation limits
    public static final int MAX_CONVERSATION_HISTORY = 50;
    public static final int GEMINI_CONTEXT_MESSAGES = 10;
    
    // API limits
    public static final int GEMINI_MAX_OUTPUT_TOKENS = 500;
    public static final float GEMINI_TEMPERATURE = 0.3f;
    
    // Bubble settings
    public static final int BUBBLE_SIZE_DP = 64;
    public static final int BUBBLE_MARGIN_DP = 16;
    
    // TTS and STT settings
    public static final String TTS_ENGINE_GOOGLE = "com.google.android.tts";
    public static final float TTS_SPEECH_RATE = 1.0f;
    public static final float TTS_PITCH = 1.0f;
    
    // Request codes
    public static final int REQUEST_MICROPHONE = 1001;
    public static final int REQUEST_PHONE = 1002;
    public static final int REQUEST_SMS = 1003;
    public static final int REQUEST_CONTACTS = 1004;
    public static final int REQUEST_CAMERA = 1005;
    public static final int REQUEST_OVERLAY = 1006;
    public static final int REQUEST_ACCESSIBILITY = 1007;
    
    private Constants() {
        // Private constructor to prevent instantiation
    }
}