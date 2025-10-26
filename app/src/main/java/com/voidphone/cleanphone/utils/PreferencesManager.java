package com.voidphone.cleanphone.utils;

import android.content.Context;
import android.content.SharedPreferences;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.voidphone.cleanphone.models.Blockgroup;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Utility class for saving and loading app settings using SharedPreferences
 */
public class PreferencesManager {
    
    private static final String PREF_NAME = "CleanphonePrefs";
    private static final String KEY_BLOCKED_APPS = "blocked_apps_";
    private static final String KEY_CUSTOM_GROUPS = "custom_groups";
    
    private final SharedPreferences prefs;
    private final Gson gson;
    
    public PreferencesManager(Context context) {
        this.prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        this.gson = new Gson();
    }
    
    public void saveBlockgroup(Blockgroup blockgroup) {
        String json = gson.toJson(blockgroup);
        prefs.edit().putString("group_" + blockgroup.getName(), json).apply();
    }
    
    public Blockgroup loadBlockgroup(String groupName) {
        String json = prefs.getString("group_" + groupName, null);
        return json == null ? new Blockgroup(groupName) : gson.fromJson(json, Blockgroup.class);
    }
    
    public void saveBlockedApps(String groupName, Set<String> packageNames) {
        prefs.edit().putStringSet(KEY_BLOCKED_APPS + groupName, packageNames).apply();
    }
    
    public Set<String> loadBlockedApps(String groupName) {
        return new HashSet<>(prefs.getStringSet(KEY_BLOCKED_APPS + groupName, new HashSet<>()));
    }
    
    public void saveCustomGroups(List<String> customGroupNames) {
        prefs.edit().putStringSet(KEY_CUSTOM_GROUPS, new HashSet<>(customGroupNames)).apply();
    }
    
    public List<String> loadCustomGroups() {
        return new ArrayList<>(prefs.getStringSet(KEY_CUSTOM_GROUPS, new HashSet<>()));
    }
    
    public void addCustomGroup(String groupName) {
        List<String> groups = loadCustomGroups();
        if (!groups.contains(groupName)) {
            groups.add(groupName);
            saveCustomGroups(groups);
        }
    }
    
    public void deleteGroup(String groupName) {
        prefs.edit()
            .remove("group_" + groupName)
            .remove(KEY_BLOCKED_APPS + groupName)
            .apply();
        List<String> groups = loadCustomGroups();
        groups.remove(groupName);
        saveCustomGroups(groups);
    }
}
