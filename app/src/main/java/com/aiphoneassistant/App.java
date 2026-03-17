package com.aiphoneassistant;

import android.app.Application;
import androidx.room.Room;

import com.aiphoneassistant.data.AppDatabase;
import com.aiphoneassistant.data.PrefsManager;

/**
 * Main Application class for AI Phone Assistant
 * Initializes global components like database and preferences
 */
public class App extends Application {
    private static App instance;
    private AppDatabase database;
    private PrefsManager prefsManager;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        
        // Initialize Room database
        database = Room.databaseBuilder(getApplicationContext(),
                AppDatabase.class, "assistant_database")
                .allowMainThreadQueries() // For simplicity, in production use background thread
                .fallbackToDestructiveMigration()
                .build();
        
        // Initialize preferences manager
        prefsManager = new PrefsManager(this);
    }

    /**
     * Get singleton instance of the Application
     * @return App instance
     */
    public static App getInstance() {
        return instance;
    }

    /**
     * Get the Room database instance
     * @return AppDatabase instance
     */
    public AppDatabase getDatabase() {
        return database;
    }

    /**
     * Get the preferences manager
     * @return PrefsManager instance
     */
    public PrefsManager getPrefsManager() {
        return prefsManager;
    }
}