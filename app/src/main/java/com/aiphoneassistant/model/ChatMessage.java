package com.aiphoneassistant.model;

/**
 * Model class for chat messages in the UI
 */
public class ChatMessage {
    public static final int TYPE_USER = 1;
    public static final int TYPE_ASSISTANT = 2;
    
    private String message;
    private int type;
    private long timestamp;
    private boolean isProcessing;

    public ChatMessage() {
        this.timestamp = System.currentTimeMillis();
        this.isProcessing = false;
    }

    public ChatMessage(String message, int type) {
        this();
        this.message = message;
        this.type = type;
    }

    public ChatMessage(String message, int type, long timestamp) {
        this.message = message;
        this.type = type;
        this.timestamp = timestamp;
        this.isProcessing = false;
    }

    // Getters and setters
    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public boolean isProcessing() {
        return isProcessing;
    }

    public void setProcessing(boolean processing) {
        isProcessing = processing;
    }

    public boolean isUserMessage() {
        return type == TYPE_USER;
    }

    public boolean isAssistantMessage() {
        return type == TYPE_ASSISTANT;
    }
}