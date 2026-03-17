package com.aiphoneassistant.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Delete;

import java.util.List;

/**
 * DAO for conversation history operations
 */
@Dao
public interface ConversationDao {
    
    /**
     * Insert a new conversation message
     * @param conversation Message to insert
     * @return ID of inserted row
     */
    @Insert
    long insert(ConversationEntity conversation);
    
    /**
     * Get all conversations ordered by timestamp (newest first)
     * @return List of all conversations
     */
    @Query("SELECT * FROM conversations ORDER BY timestamp DESC")
    List<ConversationEntity> getAllConversations();
    
    /**
     * Get recent conversations (limited count)
     * @param limit Maximum number of conversations to return
     * @return List of recent conversations
     */
    @Query("SELECT * FROM conversations ORDER BY timestamp DESC LIMIT :limit")
    List<ConversationEntity> getRecentConversations(int limit);
    
    /**
     * Get conversations for Gemini context (chronological order)
     * @param limit Maximum number of conversations
     * @return List of conversations in chronological order
     */
    @Query("SELECT * FROM (SELECT * FROM conversations ORDER BY timestamp DESC LIMIT :limit) ORDER BY timestamp ASC")
    List<ConversationEntity> getConversationsForContext(int limit);
    
    /**
     * Delete all conversations
     */
    @Query("DELETE FROM conversations")
    void deleteAll();
    
    /**
     * Delete old conversations, keeping only the most recent ones
     * @param keepCount Number of recent conversations to keep
     */
    @Query("DELETE FROM conversations WHERE id NOT IN (SELECT id FROM conversations ORDER BY timestamp DESC LIMIT :keepCount)")
    void deleteOldConversations(int keepCount);
    
    /**
     * Delete conversations older than specified timestamp
     * @param timestamp Timestamp threshold
     */
    @Query("DELETE FROM conversations WHERE timestamp < :timestamp")
    void deleteConversationsOlderThan(long timestamp);
    
    /**
     * Get count of all conversations
     * @return Total count
     */
    @Query("SELECT COUNT(*) FROM conversations")
    int getConversationCount();
    
    /**
     * Search conversations containing specific text
     * @param searchQuery Text to search for
     * @return List of matching conversations
     */
    @Query("SELECT * FROM conversations WHERE message LIKE '%' || :searchQuery || '%' ORDER BY timestamp DESC")
    List<ConversationEntity> searchConversations(String searchQuery);
}