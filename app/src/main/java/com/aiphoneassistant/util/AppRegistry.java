package com.aiphoneassistant.util;

import android.content.Context;
import android.util.Log;

import com.aiphoneassistant.model.AppInfo;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Utility class for loading and managing app registry
 */
public class AppRegistry {
    private static final String TAG = "AppRegistry";
    private static final String REGISTRY_FILE = "app_registry.json";
    
    private static AppRegistry instance;
    private Map<String, AppInfo> appMap;
    private List<AppInfo> allApps;

    private AppRegistry() {
        appMap = new HashMap<>();
        allApps = new ArrayList<>();
    }

    /**
     * Get singleton instance
     * @return AppRegistry instance
     */
    public static synchronized AppRegistry getInstance() {
        if (instance == null) {
            instance = new AppRegistry();
        }
        return instance;
    }

    /**
     * Load app registry from assets
     * @param context Application context
     * @return true if loaded successfully
     */
    public boolean loadRegistry(Context context) {
        try {
            InputStream is = context.getAssets().open(REGISTRY_FILE);
            InputStreamReader reader = new InputStreamReader(is);
            
            Gson gson = new Gson();
            Type type = new TypeToken<Map<String, Object>>() {}.getType();
            Map<String, Object> data = gson.fromJson(reader, type);
            
            Map<String, Object> apps = (Map<String, Object>) data.get("apps");
            if (apps != null) {
                parseApps(apps);
            }
            
            reader.close();
            is.close();
            
            Log.i(TAG, "Loaded " + appMap.size() + " apps from registry");
            return true;
            
        } catch (IOException e) {
            Log.e(TAG, "Failed to load app registry", e);
            return false;
        } catch (Exception e) {
            Log.e(TAG, "Failed to parse app registry", e);
            return false;
        }
    }

    /**
     * Parse apps data from JSON
     * @param apps Apps data from JSON
     */
    @SuppressWarnings("unchecked")
    private void parseApps(Map<String, Object> apps) {
        appMap.clear();
        allApps.clear();
        
        for (Map.Entry<String, Object> entry : apps.entrySet()) {
            String appName = entry.getKey();
            Map<String, Object> appData = (Map<String, Object>) entry.getValue();
            
            String packageName = (String) appData.get("package");
            List<String> aliases = (List<String>) appData.get("aliases");
            
            if (packageName != null) {
                AppInfo appInfo = new AppInfo(appName, packageName, aliases);
                appMap.put(appName, appInfo);
                allApps.add(appInfo);
                
                // Also map by package name for reverse lookup
                appMap.put(packageName, appInfo);
            }
        }
    }

    /**
     * Find app by name or alias
     * @param query App name or alias to search for
     * @return AppInfo if found, null otherwise
     */
    public AppInfo findApp(String query) {
        if (query == null || query.trim().isEmpty()) {
            return null;
        }
        
        String lowerQuery = query.toLowerCase().trim();
        
        // Direct lookup by app name
        AppInfo app = appMap.get(lowerQuery);
        if (app != null) {
            return app;
        }
        
        // Search through all apps
        for (AppInfo appInfo : allApps) {
            if (appInfo.matches(lowerQuery)) {
                return appInfo;
            }
        }
        
        return null;
    }

    /**
     * Find app by exact package name
     * @param packageName Package name to search for
     * @return AppInfo if found, null otherwise
     */
    public AppInfo findAppByPackage(String packageName) {
        return appMap.get(packageName);
    }

    /**
     * Get all registered apps
     * @return List of all AppInfo objects
     */
    public List<AppInfo> getAllApps() {
        return new ArrayList<>(allApps);
    }

    /**
     * Search apps by partial name/alias match
     * @param query Search query
     * @return List of matching apps
     */
    public List<AppInfo> searchApps(String query) {
        List<AppInfo> results = new ArrayList<>();
        
        if (query == null || query.trim().isEmpty()) {
            return results;
        }
        
        String lowerQuery = query.toLowerCase().trim();
        
        for (AppInfo appInfo : allApps) {
            if (appInfo.matches(lowerQuery)) {
                results.add(appInfo);
            }
        }
        
        return results;
    }

    /**
     * Check if registry is loaded
     * @return true if apps are loaded
     */
    public boolean isLoaded() {
        return !appMap.isEmpty();
    }

    /**
     * Get count of loaded apps
     * @return Number of apps in registry
     */
    public int getAppCount() {
        return allApps.size();
    }
}