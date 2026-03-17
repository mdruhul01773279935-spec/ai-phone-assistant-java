package com.aiphoneassistant.voice;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.util.Log;

import com.aiphoneassistant.util.Constants;

import java.util.ArrayList;
import java.util.Locale;

/**
 * Manages voice recognition for the AI assistant
 */
public class VoiceRecognitionManager {
    private static final String TAG = "VoiceRecognitionManager";
    
    private final Context context;
    private SpeechRecognizer speechRecognizer;
    private VoiceRecognitionListener listener;
    private String currentLanguage;
    private boolean isListening = false;

    /**
     * Interface for voice recognition callbacks
     */
    public interface VoiceRecognitionListener {
        void onListeningStarted();
        void onVoiceDetected();
        void onSpeechRecognized(String text);
        void onError(String error);
        void onListeningStopped();
    }

    public VoiceRecognitionManager(Context context) {
        this.context = context.getApplicationContext();
        this.currentLanguage = Constants.LANG_AUTO;
        initializeSpeechRecognizer();
    }

    /**
     * Initialize speech recognizer
     */
    private void initializeSpeechRecognizer() {
        if (speechRecognizer != null) {
            speechRecognizer.destroy();
        }
        
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            Log.e(TAG, "Speech recognition not available on this device");
            return;
        }

        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(context);
        speechRecognizer.setRecognitionListener(new RecognitionListener() {
            @Override
            public void onReadyForSpeech(Bundle params) {
                Log.d(TAG, "Ready for speech");
                isListening = true;
                if (listener != null) {
                    listener.onListeningStarted();
                }
            }

            @Override
            public void onBeginningOfSpeech() {
                Log.d(TAG, "Beginning of speech detected");
                if (listener != null) {
                    listener.onVoiceDetected();
                }
            }

            @Override
            public void onRmsChanged(float rmsdB) {
                // Audio level changed - could be used for visual feedback
            }

            @Override
            public void onBufferReceived(byte[] buffer) {
                // Audio buffer received
            }

            @Override
            public void onEndOfSpeech() {
                Log.d(TAG, "End of speech");
                isListening = false;
            }

            @Override
            public void onError(int error) {
                String errorMessage = getErrorMessage(error);
                Log.e(TAG, "Speech recognition error: " + errorMessage);
                isListening = false;
                
                if (listener != null) {
                    listener.onError(errorMessage);
                }
            }

            @Override
            public void onResults(Bundle results) {
                ArrayList<String> matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (matches != null && !matches.isEmpty()) {
                    String recognizedText = matches.get(0);
                    Log.d(TAG, "Speech recognized: " + recognizedText);
                    
                    if (listener != null) {
                        listener.onSpeechRecognized(recognizedText);
                    }
                } else {
                    if (listener != null) {
                        listener.onError("No speech recognized");
                    }
                }
                isListening = false;
                if (listener != null) {
                    listener.onListeningStopped();
                }
            }

            @Override
            public void onPartialResults(Bundle partialResults) {
                // Partial results - could be used for real-time feedback
                ArrayList<String> matches = partialResults.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (matches != null && !matches.isEmpty()) {
                    Log.d(TAG, "Partial result: " + matches.get(0));
                }
            }

            @Override
            public void onEvent(int eventType, Bundle params) {
                // Additional events
            }
        });
    }

    /**
     * Start voice recognition
     * @param language Language code (en, bn-BD, or auto)
     * @param listener Callback listener
     */
    public void startListening(String language, VoiceRecognitionListener listener) {
        this.listener = listener;
        
        if (speechRecognizer == null) {
            initializeSpeechRecognizer();
            if (speechRecognizer == null) {
                if (listener != null) {
                    listener.onError("Speech recognition not available");
                }
                return;
            }
        }

        if (isListening) {
            Log.w(TAG, "Already listening, stopping current session");
            stopListening();
        }

        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        
        // Set language
        String languageCode = getLanguageCode(language);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, languageCode);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, languageCode);
        
        // Additional settings
        intent.putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.getPackageName());
        intent.putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true);
        intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1);
        
        // Set speech timeout
        intent.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 2000);
        intent.putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 2000);

        try {
            speechRecognizer.startListening(intent);
            this.currentLanguage = language;
            Log.d(TAG, "Started listening in language: " + languageCode);
        } catch (Exception e) {
            Log.e(TAG, "Error starting speech recognition", e);
            if (listener != null) {
                listener.onError("Failed to start voice recognition: " + e.getMessage());
            }
        }
    }

    /**
     * Stop voice recognition
     */
    public void stopListening() {
        if (speechRecognizer != null && isListening) {
            try {
                speechRecognizer.stopListening();
                Log.d(TAG, "Stopped listening");
            } catch (Exception e) {
                Log.e(TAG, "Error stopping speech recognition", e);
            }
        }
        isListening = false;
        if (listener != null) {
            listener.onListeningStopped();
        }
    }

    /**
     * Cancel voice recognition
     */
    public void cancelListening() {
        if (speechRecognizer != null && isListening) {
            try {
                speechRecognizer.cancel();
                Log.d(TAG, "Cancelled listening");
            } catch (Exception e) {
                Log.e(TAG, "Error cancelling speech recognition", e);
            }
        }
        isListening = false;
        if (listener != null) {
            listener.onListeningStopped();
        }
    }

    /**
     * Check if currently listening
     * @return true if listening
     */
    public boolean isListening() {
        return isListening;
    }

    /**
     * Get language code for speech recognition
     * @param language Language preference
     * @return Language code for SpeechRecognizer
     */
    private String getLanguageCode(String language) {
        switch (language) {
            case Constants.LANG_ENGLISH:
                return "en-US";
            case Constants.LANG_BANGLA:
                return "bn-BD";
            case Constants.LANG_AUTO:
            default:
                // Try to detect system language, fallback to English
                Locale systemLocale = Locale.getDefault();
                String systemLang = systemLocale.getLanguage();
                
                if ("bn".equals(systemLang)) {
                    return "bn-BD";
                } else {
                    return "en-US";
                }
        }
    }

    /**
     * Get error message for recognition error code
     * @param error Error code
     * @return Human-readable error message
     */
    private String getErrorMessage(int error) {
        switch (error) {
            case SpeechRecognizer.ERROR_AUDIO:
                return "Audio recording error";
            case SpeechRecognizer.ERROR_CLIENT:
                return "Client side error";
            case SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS:
                return "Insufficient permissions";
            case SpeechRecognizer.ERROR_NETWORK:
                return "Network error";
            case SpeechRecognizer.ERROR_NETWORK_TIMEOUT:
                return "Network timeout";
            case SpeechRecognizer.ERROR_NO_MATCH:
                return "No speech input detected";
            case SpeechRecognizer.ERROR_RECOGNIZER_BUSY:
                return "Recognition service busy";
            case SpeechRecognizer.ERROR_SERVER:
                return "Server error";
            case SpeechRecognizer.ERROR_SPEECH_TIMEOUT:
                return "No speech input timeout";
            default:
                return "Unknown recognition error";
        }
    }

    /**
     * Check if speech recognition is available
     * @return true if available
     */
    public boolean isAvailable() {
        return SpeechRecognizer.isRecognitionAvailable(context);
    }

    /**
     * Set current language preference
     * @param language Language code
     */
    public void setLanguage(String language) {
        this.currentLanguage = language;
    }

    /**
     * Get current language preference
     * @return Current language code
     */
    public String getCurrentLanguage() {
        return currentLanguage;
    }

    /**
     * Cleanup resources
     */
    public void destroy() {
        if (speechRecognizer != null) {
            try {
                if (isListening) {
                    speechRecognizer.cancel();
                }
                speechRecognizer.destroy();
            } catch (Exception e) {
                Log.e(TAG, "Error destroying speech recognizer", e);
            }
            speechRecognizer = null;
        }
        isListening = false;
        listener = null;
    }
}