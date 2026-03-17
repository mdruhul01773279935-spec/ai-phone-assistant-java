package com.aiphoneassistant.ai;

import android.util.Log;

import com.aiphoneassistant.util.Constants;
import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

/**
 * Client for Google Gemini API integration
 */
public class GeminiClient {
    private static final String TAG = "GeminiClient";
    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    
    private final OkHttpClient client;
    private final Gson gson;

    public GeminiClient() {
        this.client = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
        this.gson = new Gson();
    }

    /**
     * Interface for Gemini API response callbacks
     */
    public interface GeminiCallback {
        void onSuccess(String response);
        void onError(String error);
    }

    /**
     * Send message to Gemini API for intent classification
     * @param userMessage User's message
     * @param systemPrompt System instruction for intent classification
     * @param apiKey Gemini API key
     * @param callback Response callback
     */
    public void classifyIntent(String userMessage, String systemPrompt, String apiKey, GeminiCallback callback) {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            callback.onError("API key not configured");
            return;
        }

        if (userMessage == null || userMessage.trim().isEmpty()) {
            callback.onError("Message cannot be empty");
            return;
        }

        try {
            JsonObject requestBody = createRequestBody(userMessage, systemPrompt);
            String url = Constants.GEMINI_BASE_URL + "?key=" + apiKey.trim();
            
            RequestBody body = RequestBody.create(JSON, requestBody.toString());
            Request request = new Request.Builder()
                    .url(url)
                    .post(body)
                    .addHeader("Content-Type", "application/json")
                    .build();

            Log.d(TAG, "Sending request to Gemini API: " + userMessage);
            
            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    Log.e(TAG, "Gemini API call failed", e);
                    callback.onError("Network error: " + e.getMessage());
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    String responseBody = null;
                    try {
                        if (response.body() != null) {
                            responseBody = response.body().string();
                        }
                        
                        if (!response.isSuccessful()) {
                            Log.e(TAG, "Gemini API error: " + response.code() + " " + responseBody);
                            callback.onError("API error: " + response.code() + " " + response.message());
                            return;
                        }

                        if (responseBody == null || responseBody.isEmpty()) {
                            callback.onError("Empty response from API");
                            return;
                        }

                        String extractedText = extractTextFromResponse(responseBody);
                        if (extractedText != null) {
                            Log.d(TAG, "Gemini response: " + extractedText);
                            callback.onSuccess(extractedText);
                        } else {
                            Log.e(TAG, "Failed to extract text from response: " + responseBody);
                            callback.onError("Failed to parse API response");
                        }
                        
                    } catch (Exception e) {
                        Log.e(TAG, "Error processing Gemini response", e);
                        callback.onError("Error processing response: " + e.getMessage());
                    } finally {
                        if (response.body() != null) {
                            response.body().close();
                        }
                    }
                }
            });
            
        } catch (Exception e) {
            Log.e(TAG, "Error creating Gemini request", e);
            callback.onError("Error creating request: " + e.getMessage());
        }
    }

    /**
     * Create request body for Gemini API
     * @param userMessage User's message
     * @param systemPrompt System instruction
     * @return JsonObject request body
     */
    private JsonObject createRequestBody(String userMessage, String systemPrompt) {
        JsonObject requestBody = new JsonObject();
        
        // Contents array
        JsonArray contents = new JsonArray();
        JsonObject content = new JsonObject();
        content.addProperty("role", "user");
        
        JsonArray parts = new JsonArray();
        JsonObject part = new JsonObject();
        part.addProperty("text", userMessage);
        parts.add(part);
        
        content.add("parts", parts);
        contents.add(content);
        requestBody.add("contents", contents);
        
        // System instruction
        if (systemPrompt != null && !systemPrompt.trim().isEmpty()) {
            JsonObject systemInstruction = new JsonObject();
            JsonArray systemParts = new JsonArray();
            JsonObject systemPart = new JsonObject();
            systemPart.addProperty("text", systemPrompt);
            systemParts.add(systemPart);
            systemInstruction.add("parts", systemParts);
            requestBody.add("systemInstruction", systemInstruction);
        }
        
        // Generation config
        JsonObject generationConfig = new JsonObject();
        generationConfig.addProperty("temperature", Constants.GEMINI_TEMPERATURE);
        generationConfig.addProperty("maxOutputTokens", Constants.GEMINI_MAX_OUTPUT_TOKENS);
        requestBody.add("generationConfig", generationConfig);
        
        return requestBody;
    }

    /**
     * Extract text content from Gemini API response
     * @param responseBody Raw response body
     * @return Extracted text or null if failed
     */
    private String extractTextFromResponse(String responseBody) {
        try {
            JsonObject response = gson.fromJson(responseBody, JsonObject.class);
            
            if (response.has("candidates")) {
                JsonArray candidates = response.getAsJsonArray("candidates");
                if (candidates.size() > 0) {
                    JsonObject candidate = candidates.get(0).getAsJsonObject();
                    if (candidate.has("content")) {
                        JsonObject content = candidate.getAsJsonObject("content");
                        if (content.has("parts")) {
                            JsonArray parts = content.getAsJsonArray("parts");
                            if (parts.size() > 0) {
                                JsonObject part = parts.get(0).getAsJsonObject();
                                if (part.has("text")) {
                                    return part.get("text").getAsString();
                                }
                            }
                        }
                    }
                }
            }
            
            // Check for error in response
            if (response.has("error")) {
                JsonObject error = response.getAsJsonObject("error");
                String message = error.has("message") ? error.get("message").getAsString() : "Unknown API error";
                Log.e(TAG, "API returned error: " + message);
                return null;
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error parsing Gemini response", e);
        }
        
        return null;
    }

    /**
     * Send a simple text request to Gemini (for general conversation)
     * @param message User message
     * @param apiKey API key
     * @param callback Response callback
     */
    public void sendMessage(String message, String apiKey, GeminiCallback callback) {
        classifyIntent(message, null, apiKey, callback);
    }

    /**
     * Test API key by sending a simple request
     * @param apiKey API key to test
     * @param callback Test result callback
     */
    public void testApiKey(String apiKey, GeminiCallback callback) {
        sendMessage("Hello", apiKey, new GeminiCallback() {
            @Override
            public void onSuccess(String response) {
                callback.onSuccess("API key is valid");
            }

            @Override
            public void onError(String error) {
                callback.onError("API key test failed: " + error);
            }
        });
    }
}