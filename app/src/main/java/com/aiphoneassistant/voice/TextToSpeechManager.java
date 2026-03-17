package com.aiphoneassistant.voice;

import android.content.Context;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.util.Log;

import com.aiphoneassistant.util.Constants;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Manages Text-to-Speech functionality for the AI assistant
 */
public class TextToSpeechManager {
    private static final String TAG = "TextToSpeechManager";
    
    private final Context context;
    private TextToSpeech tts;
    private boolean isInitialized = false;
    private boolean isSpeaking = false;
    private String currentLanguage;
    private TTSListener listener;
    
    // Queue for pending speech requests
    private String pendingText = null;
    private String pendingLanguage = null;

    /**
     * Interface for TTS callbacks
     */
    public interface TTSListener {
        void onInitialized(boolean success);
        void onSpeechStarted();
        void onSpeechCompleted();
        void onSpeechError(String error);
    }

    public TextToSpeechManager(Context context) {
        this.context = context.getApplicationContext();
        this.currentLanguage = Constants.LANG_AUTO;
        initializeTTS();
    }

    /**
     * Initialize Text-to-Speech engine
     */
    private void initializeTTS() {
        try {
            tts = new TextToSpeech(context, new TextToSpeech.OnInitListener() {
                @Override
                public void onInit(int status) {
                    if (status == TextToSpeech.SUCCESS) {
                        Log.d(TAG, "TTS initialized successfully");
                        isInitialized = true;
                        
                        // Set default language
                        setLanguageInternal(currentLanguage);
                        
                        // Configure TTS settings
                        tts.setSpeechRate(Constants.TTS_SPEECH_RATE);
                        tts.setPitch(Constants.TTS_PITCH);
                        
                        // Set utterance progress listener
                        tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
                            @Override
                            public void onStart(String utteranceId) {
                                Log.d(TAG, "Speech started: " + utteranceId);
                                isSpeaking = true;
                                if (listener != null) {
                                    listener.onSpeechStarted();
                                }
                            }

                            @Override
                            public void onDone(String utteranceId) {
                                Log.d(TAG, "Speech completed: " + utteranceId);
                                isSpeaking = false;
                                if (listener != null) {
                                    listener.onSpeechCompleted();
                                }
                            }

                            @Override
                            public void onError(String utteranceId) {
                                Log.e(TAG, "Speech error: " + utteranceId);
                                isSpeaking = false;
                                if (listener != null) {
                                    listener.onSpeechError("Speech synthesis error");
                                }
                            }
                        });
                        
                        // Process pending speech if any
                        if (pendingText != null) {
                            speak(pendingText, pendingLanguage);
                            pendingText = null;
                            pendingLanguage = null;
                        }
                        
                        if (listener != null) {
                            listener.onInitialized(true);
                        }
                        
                    } else {
                        Log.e(TAG, "TTS initialization failed");
                        isInitialized = false;
                        if (listener != null) {
                            listener.onInitialized(false);
                        }
                    }
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Error initializing TTS", e);
            if (listener != null) {
                listener.onInitialized(false);
            }
        }
    }

    /**
     * Speak text using TTS
     * @param text Text to speak
     * @param language Language preference
     */
    public void speak(String text, String language) {
        speak(text, language, null);
    }

    /**
     * Speak text using TTS with listener
     * @param text Text to speak
     * @param language Language preference
     * @param ttsListener Callback listener
     */
    public void speak(String text, String language, TTSListener ttsListener) {
        if (text == null || text.trim().isEmpty()) {
            Log.w(TAG, "Empty text provided for speech");
            if (ttsListener != null) {
                ttsListener.onSpeechError("Empty text");
            }
            return;
        }

        this.listener = ttsListener;

        if (!isInitialized || tts == null) {
            Log.w(TAG, "TTS not initialized, queuing speech request");
            pendingText = text;
            pendingLanguage = language;
            return;
        }

        try {
            // Set language if different
            if (language != null && !language.equals(currentLanguage)) {
                setLanguageInternal(language);
            }

            // Stop current speech if any
            if (isSpeaking) {
                stop();
            }

            // Create utterance parameters
            Map<String, String> params = new HashMap<>();
            params.put(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, "utterance_" + System.currentTimeMillis());
            
            // Speak the text
            int result = tts.speak(text, TextToSpeech.QUEUE_FLUSH, params);
            
            if (result == TextToSpeech.ERROR) {
                Log.e(TAG, "Error starting speech synthesis");
                if (listener != null) {
                    listener.onSpeechError("Failed to start speech");
                }
            } else {
                Log.d(TAG, "Speaking: " + text);
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error during speech synthesis", e);
            if (listener != null) {
                listener.onSpeechError("Speech error: " + e.getMessage());
            }
        }
    }

    /**
     * Speak text in current language
     * @param text Text to speak
     */
    public void speak(String text) {
        speak(text, currentLanguage);
    }

    /**
     * Stop current speech
     */
    public void stop() {
        if (tts != null && isSpeaking) {
            try {
                tts.stop();
                Log.d(TAG, "Speech stopped");
            } catch (Exception e) {
                Log.e(TAG, "Error stopping speech", e);
            }
        }
        isSpeaking = false;
    }

    /**
     * Check if TTS is currently speaking
     * @return true if speaking
     */
    public boolean isSpeaking() {
        return isSpeaking && tts != null && tts.isSpeaking();
    }

    /**
     * Set language for TTS
     * @param language Language code
     */
    public void setLanguage(String language) {
        this.currentLanguage = language;
        if (isInitialized) {
            setLanguageInternal(language);
        }
    }

    /**
     * Internal method to set TTS language
     * @param language Language code
     */
    private void setLanguageInternal(String language) {
        if (tts == null) {
            return;
        }

        try {
            Locale locale = getLocaleForLanguage(language);
            int result = tts.setLanguage(locale);
            
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.w(TAG, "Language not supported: " + language + ", falling back to English");
                tts.setLanguage(Locale.ENGLISH);
                currentLanguage = Constants.LANG_ENGLISH;
            } else {
                Log.d(TAG, "Language set to: " + locale.toString());
                currentLanguage = language;
            }
        } catch (Exception e) {
            Log.e(TAG, "Error setting TTS language", e);
        }
    }

    /**
     * Get Locale for language code
     * @param language Language code
     * @return Appropriate Locale
     */
    private Locale getLocaleForLanguage(String language) {
        switch (language) {
            case Constants.LANG_ENGLISH:
                return Locale.ENGLISH;
            case Constants.LANG_BANGLA:
                return new Locale("bn", "BD");
            case Constants.LANG_AUTO:
            default:
                // Use system default or English
                Locale systemLocale = Locale.getDefault();
                if ("bn".equals(systemLocale.getLanguage())) {
                    return new Locale("bn", "BD");
                } else {
                    return Locale.ENGLISH;
                }
        }
    }

    /**
     * Check if TTS is available and initialized
     * @return true if ready to use
     */
    public boolean isAvailable() {
        return isInitialized && tts != null;
    }

    /**
     * Get current language
     * @return Current language code
     */
    public String getCurrentLanguage() {
        return currentLanguage;
    }

    /**
     * Set speech rate
     * @param rate Speech rate (0.5 to 2.0)
     */
    public void setSpeechRate(float rate) {
        if (tts != null) {
            tts.setSpeechRate(rate);
        }
    }

    /**
     * Set speech pitch
     * @param pitch Pitch (0.5 to 2.0)
     */
    public void setPitch(float pitch) {
        if (tts != null) {
            tts.setPitch(pitch);
        }
    }

    /**
     * Check if a language is supported
     * @param language Language code
     * @return true if supported
     */
    public boolean isLanguageSupported(String language) {
        if (tts == null) {
            return false;
        }

        try {
            Locale locale = getLocaleForLanguage(language);
            int result = tts.isLanguageAvailable(locale);
            return result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED;
        } catch (Exception e) {
            Log.e(TAG, "Error checking language support", e);
            return false;
        }
    }

    /**
     * Get available languages
     * @return Array of supported language codes
     */
    public String[] getAvailableLanguages() {
        // Return languages we support
        return new String[]{Constants.LANG_ENGLISH, Constants.LANG_BANGLA};
    }

    /**
     * Set TTS listener
     * @param listener Callback listener
     */
    public void setListener(TTSListener listener) {
        this.listener = listener;
    }

    /**
     * Cleanup TTS resources
     */
    public void shutdown() {
        if (tts != null) {
            try {
                tts.stop();
                tts.shutdown();
                Log.d(TAG, "TTS shutdown complete");
            } catch (Exception e) {
                Log.e(TAG, "Error shutting down TTS", e);
            }
            tts = null;
        }
        isInitialized = false;
        isSpeaking = false;
        listener = null;
    }
}