package com.voidphone.cleanphone.models;

import android.graphics.drawable.Drawable;

/**
 * Model class representing an installed app
 */
public class AppInfo {
    private String name;
    private String packageName;
    private Drawable icon;
    private boolean isSystemApp;
    private boolean isSelected;
    
    public AppInfo() {
        this.isSelected = false;
    }
    
    public AppInfo(String name, String packageName) {
        this.name = name;
        this.packageName = packageName;
        this.isSelected = false;
    }
    
    public AppInfo(String name, String packageName, Drawable icon, boolean isSystemApp) {
        this.name = name;
        this.packageName = packageName;
        this.icon = icon;
        this.isSystemApp = isSystemApp;
        this.isSelected = false;
    }
    
    // Getters
    public String getName() {
        return name;
    }
    
    public String getPackageName() {
        return packageName;
    }
    
    public Drawable getIcon() {
        return icon;
    }
    
    public boolean isSystemApp() {
        return isSystemApp;
    }
    
    public boolean isSelected() {
        return isSelected;
    }
    
    // Setters
    public void setName(String name) {
        this.name = name;
    }
    
    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }
    
    public void setIcon(Drawable icon) {
        this.icon = icon;
    }
    
    public void setSystemApp(boolean systemApp) {
        this.isSystemApp = systemApp;
    }
    
    public void setSelected(boolean selected) {
        this.isSelected = selected;
    }
    
    @Override
    public String toString() {
        return "AppInfo{" +
                "name='" + name + '\'' +
                ", packageName='" + packageName + '\'' +
                ", isSystemApp=" + isSystemApp +
                ", isSelected=" + isSelected +
                '}';
    }
}
