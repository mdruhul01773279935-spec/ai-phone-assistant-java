package com.aiphoneassistant.ai;

import android.util.Log;

import com.aiphoneassistant.data.ConversationEntity;
import com.aiphoneassistant.model.IntentResult;
import com.aiphoneassistant.util.Constants;
import com.google.gson.Gson;
import com.google.gson.JsonSyntaxException;

import java.util.List;
import java.util.Map;

/**
 * Classifies user intents using Gemini AI
 */
public class IntentClassifier {
    private static final String TAG = "IntentClassifier";
    
    private final GeminiClient geminiClient;
    private final Gson gson;

    public IntentClassifier() {
        this.geminiClient = new GeminiClient();
        this.gson = new Gson();
    }

    /**
     * Interface for intent classification callbacks
     */
    public interface ClassificationCallback {
        void onIntentClassified(IntentResult result);
        void onError(String error);
    }

    /**
     * Classify user intent using Gemini AI
     * @param userMessage User's message
     * @param apiKey Gemini API key
     * @param conversationHistory Recent conversation for context
     * @param callback Result callback
     */
    public void classifyIntent(String userMessage, String apiKey, List<ConversationEntity> conversationHistory, ClassificationCallback callback) {
        if (userMessage == null || userMessage.trim().isEmpty()) {
            callback.onError("Message cannot be empty");
            return;
        }

        if (apiKey == null || apiKey.trim().isEmpty()) {
            callback.onError("API key not configured");
            return;
        }

        try {
            // Build system prompt
            String basePrompt = PromptBuilder.buildIntentClassificationPrompt();
            String systemPrompt = PromptBuilder.addConversationContext(basePrompt, conversationHistory);

            Log.d(TAG, "Classifying intent for: " + userMessage);

            geminiClient.classifyIntent(userMessage, systemPrompt, apiKey, new GeminiClient.GeminiCallback() {
                @Override
                public void onSuccess(String response) {
                    try {
                        IntentResult result = parseGeminiResponse(response);
                        if (result != null) {
                            Log.d(TAG, "Intent classified: " + result.getAction());
                            callback.onIntentClassified(result);
                        } else {
                            Log.e(TAG, "Failed to parse Gemini response: " + response);
                            callback.onError("Failed to understand the request");
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error processing classification result", e);
                        callback.onError("Error processing AI response: " + e.getMessage());
                    }
                }

                @Override
                public void onError(String error) {
                    Log.e(TAG, "Gemini API error: " + error);
                    callback.onError("AI service error: " + error);
                }
            });

        } catch (Exception e) {
            Log.e(TAG, "Error in intent classification", e);
            callback.onError("Classification error: " + e.getMessage());
        }
    }

    /**
     * Parse Gemini response into IntentResult
     * @param response Raw response from Gemini
     * @return Parsed IntentResult or null if failed
     */
    @SuppressWarnings("unchecked")
    private IntentResult parseGeminiResponse(String response) {
        if (response == null || response.trim().isEmpty()) {
            return null;
        }

        try {
            // Clean up response - remove any markdown formatting or extra text
            String cleanResponse = cleanJsonResponse(response);
            
            // Parse JSON response
            Map<String, Object> responseMap = gson.fromJson(cleanResponse, Map.class);
            
            IntentResult result = new IntentResult();
            
            // Extract action
            String action = (String) responseMap.get("action");
            if (action == null || action.trim().isEmpty()) {
                action = Constants.ACTION_UNKNOWN;
            }
            result.setAction(action);

            // Extract parameters
            Object paramsObj = responseMap.get("params");
            if (paramsObj instanceof Map) {
                result.setParams((Map<String, Object>) paramsObj);
            }

            // Extract replies
            String reply = (String) responseMap.get("reply");
            String replyBn = (String) responseMap.get("reply_bn");
            result.setReply(reply != null ? reply : "");
            result.setReplyBn(replyBn != null ? replyBn : "");

            // Extract accessibility requirement
            Object requiresAccessibilityObj = responseMap.get("requires_accessibility");
            boolean requiresAccessibility = false;
            if (requiresAccessibilityObj instanceof Boolean) {
                requiresAccessibility = (Boolean) requiresAccessibilityObj;
            } else if (requiresAccessibilityObj instanceof String) {
                requiresAccessibility = Boolean.parseBoolean((String) requiresAccessibilityObj);
            }
            result.setRequiresAccessibility(requiresAccessibility);

            result.setSuccess(true);
            return result;

        } catch (JsonSyntaxException e) {
            Log.e(TAG, "JSON parsing error: " + e.getMessage());
            Log.e(TAG, "Raw response: " + response);
            return createFallbackResult("Failed to parse AI response");
        } catch (Exception e) {
            Log.e(TAG, "Error parsing Gemini response", e);
            return createFallbackResult("Error understanding request");
        }
    }

    /**
     * Clean JSON response by removing markdown formatting and extracting JSON
     * @param response Raw response
     * @return Cleaned JSON string
     */
    private String cleanJsonResponse(String response) {
        if (response == null) {
            return "{}";
        }

        String cleaned = response.trim();
        
        // Remove markdown code block formatting
        if (cleaned.startsWith("```json")) {
            cleaned = cleaned.substring(7);
        } else if (cleaned.startsWith("```")) {
            cleaned = cleaned.substring(3);
        }
        
        if (cleaned.endsWith("```")) {
            cleaned = cleaned.substring(0, cleaned.length() - 3);
        }
        
        cleaned = cleaned.trim();
        
        // Find JSON object boundaries
        int startIndex = cleaned.indexOf('{');
        int endIndex = cleaned.lastIndexOf('}');
        
        if (startIndex >= 0 && endIndex >= 0 && endIndex > startIndex) {
            cleaned = cleaned.substring(startIndex, endIndex + 1);
        }
        
        return cleaned;
    }

    /**
     * Create fallback result for errors
     * @param errorMessage Error message
     * @return IntentResult with unknown action
     */
    private IntentResult createFallbackResult(String errorMessage) {
        IntentResult result = new IntentResult();
        result.setAction(Constants.ACTION_UNKNOWN);
        result.setReply("I'm sorry, I couldn't understand your request. Please try again.");
        result.setReplyBn("দুঃখিত, আমি আপনার অনুরোধ বুঝতে পারিনি। অনুগ্রহ করে আবার চেষ্টা করুন।");
        result.setError(errorMessage);
        return result;
    }

    /**
     * Validate intent result
     * @param result IntentResult to validate
     * @return true if valid
     */
    public static boolean isValidIntentResult(IntentResult result) {
        if (result == null) {
            return false;
        }

        String action = result.getAction();
        if (action == null || action.trim().isEmpty()) {
            return false;
        }

        // Check if it's a known action
        switch (action) {
            case Constants.ACTION_OPEN_APP:
            case Constants.ACTION_MAKE_CALL:
            case Constants.ACTION_SEND_SMS:
            case Constants.ACTION_SEND_EMAIL:
            case Constants.ACTION_SET_ALARM:
            case Constants.ACTION_SET_TIMER:
            case Constants.ACTION_SEARCH_WEB:
            case Constants.ACTION_TAKE_SCREENSHOT:
            case Constants.ACTION_TOGGLE_FLASHLIGHT:
            case Constants.ACTION_SET_BRIGHTNESS:
            case Constants.ACTION_SET_VOLUME:
            case Constants.ACTION_MEDIA_CONTROL:
            case Constants.ACTION_NAVIGATION:
            case Constants.ACTION_SYSTEM_SETTING:
            case Constants.ACTION_GET_INFO:
            case Constants.ACTION_UNKNOWN:
                return true;
            default:
                return false;
        }
    }

    /**
     * Get human-readable action description
     * @param action Action constant
     * @return Description string
     */
    public static String getActionDescription(String action) {
        if (action == null) {
            return "Unknown";
        }

        switch (action) {
            case Constants.ACTION_OPEN_APP: return "Open App";
            case Constants.ACTION_MAKE_CALL: return "Make Call";
            case Constants.ACTION_SEND_SMS: return "Send SMS";
            case Constants.ACTION_SEND_EMAIL: return "Send Email";
            case Constants.ACTION_SET_ALARM: return "Set Alarm";
            case Constants.ACTION_SET_TIMER: return "Set Timer";
            case Constants.ACTION_SEARCH_WEB: return "Search Web";
            case Constants.ACTION_TAKE_SCREENSHOT: return "Take Screenshot";
            case Constants.ACTION_TOGGLE_FLASHLIGHT: return "Toggle Flashlight";
            case Constants.ACTION_SET_BRIGHTNESS: return "Set Brightness";
            case Constants.ACTION_SET_VOLUME: return "Set Volume";
            case Constants.ACTION_MEDIA_CONTROL: return "Media Control";
            case Constants.ACTION_NAVIGATION: return "Navigation";
            case Constants.ACTION_SYSTEM_SETTING: return "System Setting";
            case Constants.ACTION_GET_INFO: return "Get Information";
            default: return "Unknown Action";
        }
    }
}