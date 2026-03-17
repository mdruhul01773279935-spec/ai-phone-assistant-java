package com.aiphoneassistant.model;

import java.util.HashMap;
import java.util.Map;

/**
 * Model class for Gemini AI intent classification results
 */
public class IntentResult {
    private String action;
    private Map<String, Object> params;
    private String reply;
    private String replyBn;
    private boolean requiresAccessibility;
    private boolean success;
    private String error;

    public IntentResult() {
        this.params = new HashMap<>();
        this.requiresAccessibility = false;
        this.success = true;
    }

    public IntentResult(String action) {
        this();
        this.action = action;
    }

    // Getters and setters
    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public Map<String, Object> getParams() {
        return params;
    }

    public void setParams(Map<String, Object> params) {
        this.params = params != null ? params : new HashMap<>();
    }

    public String getReply() {
        return reply;
    }

    public void setReply(String reply) {
        this.reply = reply;
    }

    public String getReplyBn() {
        return replyBn;
    }

    public void setReplyBn(String replyBn) {
        this.replyBn = replyBn;
    }

    public boolean isRequiresAccessibility() {
        return requiresAccessibility;
    }

    public void setRequiresAccessibility(boolean requiresAccessibility) {
        this.requiresAccessibility = requiresAccessibility;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
        this.success = false;
    }

    /**
     * Get parameter value as string
     * @param key Parameter key
     * @return Parameter value or null
     */
    public String getStringParam(String key) {
        Object value = params.get(key);
        return value != null ? value.toString() : null;
    }

    /**
     * Get parameter value as integer
     * @param key Parameter key
     * @param defaultValue Default value if not found or invalid
     * @return Parameter value as integer
     */
    public int getIntParam(String key, int defaultValue) {
        Object value = params.get(key);
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        if (value instanceof String) {
            try {
                return Integer.parseInt((String) value);
            } catch (NumberFormatException e) {
                return defaultValue;
            }
        }
        return defaultValue;
    }

    /**
     * Get parameter value as boolean
     * @param key Parameter key
     * @param defaultValue Default value if not found
     * @return Parameter value as boolean
     */
    public boolean getBooleanParam(String key, boolean defaultValue) {
        Object value = params.get(key);
        if (value instanceof Boolean) {
            return (Boolean) value;
        }
        if (value instanceof String) {
            return Boolean.parseBoolean((String) value);
        }
        return defaultValue;
    }

    /**
     * Add a parameter
     * @param key Parameter key
     * @param value Parameter value
     */
    public void addParam(String key, Object value) {
        params.put(key, value);
    }

    /**
     * Get localized reply based on language preference
     * @param preferBangla true to prefer Bangla response
     * @return Localized reply
     */
    public String getLocalizedReply(boolean preferBangla) {
        if (preferBangla && replyBn != null && !replyBn.trim().isEmpty()) {
            return replyBn;
        }
        return reply != null ? reply : "";
    }
}