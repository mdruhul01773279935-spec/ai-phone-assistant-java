package com.aiphoneassistant.model;

import java.util.List;

/**
 * Model class for app information from registry
 */
public class AppInfo {
    private String name;
    private String packageName;
    private List<String> aliases;

    public AppInfo() {}

    public AppInfo(String name, String packageName, List<String> aliases) {
        this.name = name;
        this.packageName = packageName;
        this.aliases = aliases;
    }

    // Getters and setters
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPackageName() {
        return packageName;
    }

    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }

    public List<String> getAliases() {
        return aliases;
    }

    public void setAliases(List<String> aliases) {
        this.aliases = aliases;
    }

    /**
     * Check if this app matches the given query
     * @param query Search query (app name or alias)
     * @return true if matches
     */
    public boolean matches(String query) {
        if (query == null || query.trim().isEmpty()) {
            return false;
        }
        
        String lowerQuery = query.toLowerCase().trim();
        
        // Check app name
        if (name != null && name.toLowerCase().contains(lowerQuery)) {
            return true;
        }
        
        // Check aliases
        if (aliases != null) {
            for (String alias : aliases) {
                if (alias != null && alias.toLowerCase().contains(lowerQuery)) {
                    return true;
                }
            }
        }
        
        return false;
    }

    @Override
    public String toString() {
        return "AppInfo{" +
                "name='" + name + '\'' +
                ", packageName='" + packageName + '\'' +
                ", aliases=" + aliases +
                '}';
    }
}