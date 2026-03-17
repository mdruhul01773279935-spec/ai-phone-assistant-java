package com.aiphoneassistant.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Room entity for storing conversation history
 */
@Entity(tableName = "conversations")
public class ConversationEntity {
    @PrimaryKey(autoGenerate = true)
    public long id;
    
    public String message;
    public int type; // 1 for user, 2 for assistant
    public long timestamp;
    public String action; // Intent action type
    public String params; // JSON string of parameters

    public ConversationEntity() {}

    public ConversationEntity(String message, int type, long timestamp) {
        this.message = message;
        this.type = type;
        this.timestamp = timestamp;
    }

    public ConversationEntity(String message, int type, long timestamp, String action, String params) {
        this.message = message;
        this.type = type;
        this.timestamp = timestamp;
        this.action = action;
        this.params = params;
    }

    // Getters and setters
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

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

    public String getAction() {
        return action;
    }

    public void setAction(String action) {
        this.action = action;
    }

    public String getParams() {
        return params;
    }

    public void setParams(String params) {
        this.params = params;
    }
}