package com.aiphoneassistant.data;

import androidx.room.Database;
import androidx.room.RoomDatabase;

/**
 * Main Room database for AI Phone Assistant
 */
@Database(
    entities = {ConversationEntity.class},
    version = 1,
    exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {
    
    /**
     * Get DAO for conversation operations
     * @return ConversationDao instance
     */
    public abstract ConversationDao conversationDao();
}