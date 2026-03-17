package com.aiphoneassistant.actions;

import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.util.Log;

import com.aiphoneassistant.model.AppInfo;
import com.aiphoneassistant.util.AppRegistry;

/**
 * Handles launching apps and opening URLs
 */
public class AppLauncher {
    private static final String TAG = "AppLauncher";
    
    private final Context context;
    private final AppRegistry appRegistry;

    public AppLauncher(Context context) {
        this.context = context;
        this.appRegistry = AppRegistry.getInstance();
        
        // Ensure app registry is loaded
        if (!appRegistry.isLoaded()) {
            appRegistry.loadRegistry(context);
        }
    }

    /**
     * Launch an app by name or alias
     * @param appName App name or alias
     * @return true if app was launched successfully
     */
    public boolean openApp(String appName) {
        if (appName == null || appName.trim().isEmpty()) {
            Log.w(TAG, "Invalid app name");
            return false;
        }

        // Find app in registry
        AppInfo appInfo = appRegistry.findApp(appName.trim());
        if (appInfo != null) {
            return launchAppByPackage(appInfo.getPackageName());
        }

        // Try to launch by searching installed apps
        return searchAndLaunchApp(appName.trim());
    }

    /**
     * Launch app by package name
     * @param packageName Package name of the app
     * @return true if launched successfully
     */
    public boolean launchAppByPackage(String packageName) {
        if (packageName == null || packageName.trim().isEmpty()) {
            Log.w(TAG, "Invalid package name");
            return false;
        }

        try {
            PackageManager pm = context.getPackageManager();
            Intent launchIntent = pm.getLaunchIntentForPackage(packageName);
            
            if (launchIntent != null) {
                launchIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(launchIntent);
                Log.d(TAG, "Launched app: " + packageName);
                return true;
            } else {
                Log.w(TAG, "No launch intent found for package: " + packageName);
                return false;
            }
            
        } catch (Exception e) {
            Log.e(TAG, "Error launching app: " + packageName, e);
            return false;
        }
    }

    /**
     * Search for and launch app by partial name match
     * @param appName App name to search for
     * @return true if found and launched
     */
    private boolean searchAndLaunchApp(String appName) {
        try {
            PackageManager pm = context.getPackageManager();
            Intent mainIntent = new Intent(Intent.ACTION_MAIN, null);
            mainIntent.addCategory(Intent.CATEGORY_LAUNCHER);
            
            var apps = pm.queryIntentActivities(mainIntent, 0);
            String searchTerm = appName.toLowerCase();
            
            for (var resolveInfo : apps) {
                String label = resolveInfo.loadLabel(pm).toString().toLowerCase();
                String packageName = resolveInfo.activityInfo.packageName;
                
                if (label.contains(searchTerm) || packageName.toLowerCase().contains(searchTerm)) {
                    return launchAppByPackage(packageName);
                }
            }
            
            Log.w(TAG, "App not found: " + appName);
            return false;
            
        } catch (Exception e) {
            Log.e(TAG, "Error searching for app: " + appName, e);
            return false;
        }
    }

    /**
     * Open browser with URL
     * @param url URL to open
     * @return true if browser was opened successfully
     */
    public boolean openBrowser(String url) {
        if (url == null || url.trim().isEmpty()) {
            Log.w(TAG, "Invalid URL");
            return false;
        }

        try {
            String formattedUrl = formatUrl(url.trim());
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(formattedUrl));
            browserIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            
            context.startActivity(browserIntent);
            Log.d(TAG, "Browser opened with URL: " + formattedUrl);
            return true;
            
        } catch (Exception e) {
            Log.e(TAG, "Error opening browser", e);
            return false;
        }
    }

    /**
     * Search Google
     * @param query Search query
     * @return true if search was launched successfully
     */
    public boolean searchGoogle(String query) {
        if (query == null || query.trim().isEmpty()) {
            Log.w(TAG, "Invalid search query");
            return false;
        }

        try {
            String searchUrl = "https://www.google.com/search?q=" + Uri.encode(query.trim());
            return openBrowser(searchUrl);
        } catch (Exception e) {
            Log.e(TAG, "Error performing Google search", e);
            return false;
        }
    }

    /**
     * Open YouTube with search query
     * @param query Search query or video name
     * @return true if YouTube was opened successfully
     */
    public boolean openYouTube(String query) {
        try {
            if (query != null && !query.trim().isEmpty()) {
                // Try YouTube app with search
                Intent youtubeIntent = new Intent(Intent.ACTION_SEARCH);
                youtubeIntent.setPackage("com.google.android.youtube");
                youtubeIntent.putExtra("query", query.trim());
                youtubeIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                
                context.startActivity(youtubeIntent);
                Log.d(TAG, "YouTube opened with search: " + query);
                return true;
            } else {
                // Just open YouTube app
                return openApp("youtube");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error opening YouTube app, trying web version", e);
            
            // Fallback to web version
            try {
                String url = "https://www.youtube.com";
                if (query != null && !query.trim().isEmpty()) {
                    url += "/results?search_query=" + Uri.encode(query.trim());
                }
                return openBrowser(url);
            } catch (Exception e2) {
                Log.e(TAG, "Error opening YouTube web version", e2);
                return false;
            }
        }
    }

    /**
     * Open Maps with location or search
     * @param location Location name or address
     * @return true if Maps was opened successfully
     */
    public boolean openMaps(String location) {
        try {
            String uri;
            if (location != null && !location.trim().isEmpty()) {
                uri = "geo:0,0?q=" + Uri.encode(location.trim());
            } else {
                uri = "geo:0,0";
            }
            
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
            mapIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            
            context.startActivity(mapIntent);
            Log.d(TAG, "Maps opened with location: " + location);
            return true;
            
        } catch (Exception e) {
            Log.e(TAG, "Error opening Maps", e);
            return false;
        }
    }

    /**
     * Open Play Store
     * @param searchQuery Optional search query
     * @return true if Play Store was opened successfully
     */
    public boolean openPlayStore(String searchQuery) {
        try {
            String uri;
            if (searchQuery != null && !searchQuery.trim().isEmpty()) {
                uri = "market://search?q=" + Uri.encode(searchQuery.trim());
            } else {
                uri = "market://";
            }
            
            Intent playStoreIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
            playStoreIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            
            context.startActivity(playStoreIntent);
            Log.d(TAG, "Play Store opened");
            return true;
            
        } catch (Exception e) {
            Log.e(TAG, "Error opening Play Store", e);
            return false;
        }
    }

    /**
     * Check if an app is installed
     * @param packageName Package name to check
     * @return true if app is installed
     */
    public boolean isAppInstalled(String packageName) {
        if (packageName == null || packageName.trim().isEmpty()) {
            return false;
        }

        try {
            context.getPackageManager().getPackageInfo(packageName, PackageManager.GET_ACTIVITIES);
            return true;
        } catch (PackageManager.NameNotFoundException e) {
            return false;
        }
    }

    /**
     * Get app name from package name
     * @param packageName Package name
     * @return App name or package name if not found
     */
    public String getAppName(String packageName) {
        if (packageName == null || packageName.trim().isEmpty()) {
            return "";
        }

        try {
            PackageManager pm = context.getPackageManager();
            return pm.getApplicationLabel(pm.getApplicationInfo(packageName, 0)).toString();
        } catch (Exception e) {
            return packageName;
        }
    }

    /**
     * Format URL to ensure it has proper protocol
     * @param url Raw URL
     * @return Formatted URL with protocol
     */
    private String formatUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            return "https://www.google.com";
        }
        
        String trimmed = url.trim();
        
        // If it already has a protocol, return as is
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) {
            return trimmed;
        }
        
        // If it looks like a domain, add https
        if (trimmed.contains(".") && !trimmed.contains(" ")) {
            return "https://" + trimmed;
        }
        
        // Otherwise, treat as search query
        return "https://www.google.com/search?q=" + Uri.encode(trimmed);
    }

    /**
     * Open contacts app
     * @return true if successful
     */
    public boolean openContacts() {
        return openApp("contacts");
    }

    /**
     * Open camera app
     * @return true if successful
     */
    public boolean openCamera() {
        try {
            Intent cameraIntent = new Intent("android.media.action.IMAGE_CAPTURE");
            cameraIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(cameraIntent);
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Error opening camera via intent, trying app launch", e);
            return openApp("camera");
        }
    }

    /**
     * Open gallery app
     * @return true if successful
     */
    public boolean openGallery() {
        try {
            Intent galleryIntent = new Intent(Intent.ACTION_VIEW);
            galleryIntent.setType("image/*");
            galleryIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(galleryIntent);
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Error opening gallery via intent, trying app launch", e);
            return openApp("gallery");
        }
    }

    /**
     * Open settings app
     * @return true if successful
     */
    public boolean openSettings() {
        try {
            Intent settingsIntent = new Intent(android.provider.Settings.ACTION_SETTINGS);
            settingsIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(settingsIntent);
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Error opening settings", e);
            return false;
        }
    }
}