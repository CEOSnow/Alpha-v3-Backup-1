package com.voidphone.cleanphone;

import android.content.Intent;
import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebChromeClient;
import android.webkit.WebViewClient;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

public class GroupConfigActivity extends AppCompatActivity {

    private WebView webView;
    private AppLimitManager limitManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_group_config);

        // Create single instance of AppLimitManager for efficiency
        limitManager = new AppLimitManager(this);

        // Handle back button using modern API
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (webView != null && webView.canGoBack()) {
                    webView.goBack();
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });

        webView = findViewById(R.id.webView);
        if (webView == null) {
            android.util.Log.e("GroupConfigActivity", "WebView not found in layout");
            finish();
            return;
        }
        
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setDomStorageEnabled(true);
        webSettings.setAllowFileAccess(true);
        // Disable cross-origin access for security - only allow same-origin requests
        webSettings.setAllowFileAccessFromFileURLs(false);
        webSettings.setAllowUniversalAccessFromFileURLs(false);
        webSettings.setAllowContentAccess(true);
        // Only allow HTTPS content, not mixed HTTP/HTTPS
        webSettings.setMixedContentMode(android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW);

        webView.addJavascriptInterface(new Object() {
            @android.webkit.JavascriptInterface
            public void log(String message) {
                android.util.Log.d("WebView", message);
                runOnUiThread(() -> android.widget.Toast.makeText(GroupConfigActivity.this, "LOG: " + message, android.widget.Toast.LENGTH_SHORT).show());
            }

            @android.webkit.JavascriptInterface
            public void saveSetting(String groupName, String key, String value) {
                android.content.SharedPreferences prefs = getSharedPreferences("CleanphoneSettings", MODE_PRIVATE);
                android.content.SharedPreferences.Editor editor = prefs.edit();
                editor.putString(groupName + "_" + key, value);
                editor.apply();
                android.util.Log.d("WebView", "Saved: " + groupName + "_" + key + " = " + value);
            }

            @android.webkit.JavascriptInterface
            public String loadSetting(String groupName, String key, String defaultValue) {
                android.content.SharedPreferences prefs = getSharedPreferences("CleanphoneSettings", MODE_PRIVATE);
                String value = prefs.getString(groupName + "_" + key, defaultValue);
                android.util.Log.d("WebView", "Loaded: " + groupName + "_" + key + " = " + value);
                return value;
            }

            @android.webkit.JavascriptInterface
            public String getInstalledApps() {
                try {
                    android.content.pm.PackageManager pm = getPackageManager();
                    java.util.List<android.content.pm.ApplicationInfo> apps = pm.getInstalledApplications(android.content.pm.PackageManager.GET_META_DATA);
                    org.json.JSONArray jsonArray = new org.json.JSONArray();
                    for (android.content.pm.ApplicationInfo app : apps) {
                        // Include all apps (system and user apps)
                        org.json.JSONObject obj = new org.json.JSONObject();
                        obj.put("name", pm.getApplicationLabel(app).toString());
                        obj.put("package", app.packageName);
                        jsonArray.put(obj);
                    }
                    return jsonArray.toString();
                } catch (Exception e) {
                    android.util.Log.e("WebView", "Error getting installed apps: " + e.getMessage());
                    return "[]";
                }
            }

            @android.webkit.JavascriptInterface
            public void setGroupLimits(String groupName, String packageName, int maxOpensPerDay, int maxMinutesPerDay) {
                try {
                    // Validate packageName
                    if (packageName == null || packageName.trim().isEmpty()) {
                        android.util.Log.e("WebView", "Invalid packageName: null or empty");
                        return;
                    }
                    
                    // Use the shared instance instead of creating a new one
                    limitManager.setAppLimits(packageName, maxOpensPerDay, maxMinutesPerDay);
                    android.util.Log.d("WebView", "Set group limits for " + packageName + " in group " + groupName + ": " + maxOpensPerDay + " opens, " + maxMinutesPerDay + " minutes");
                } catch (Exception e) {
                    android.util.Log.e("WebView", "Error setting limits for " + packageName, e);
                }
            }

            @android.webkit.JavascriptInterface
            public void goToNextGroup(String currentGroupName) {
                runOnUiThread(() -> {
                    // Get lock duration for THIS specific group and set lock timestamp
                    android.content.SharedPreferences prefs = getSharedPreferences("CleanphoneSettings", MODE_PRIVATE);
                    String lockDaysStr = prefs.getString(currentGroupName + "_lockDays", "0");
                    
                    try {
                        int lockDays = Integer.parseInt(lockDaysStr);
                        if (lockDays > 0) {
                            long lockUntil = System.currentTimeMillis() + (lockDays * 24L * 60L * 60L * 1000L);
                            android.content.SharedPreferences.Editor editor = prefs.edit();
                            // Store lock timestamp PER GROUP using group name as key
                            editor.putLong(currentGroupName + "_locked_until", lockUntil);
                            editor.apply();
                            android.util.Log.d("GroupConfig", "Group '" + currentGroupName + "' locked until: " + new java.util.Date(lockUntil));
                        }
                    } catch (NumberFormatException e) {
                        android.util.Log.e("GroupConfig", "Error parsing lock days for " + currentGroupName + ": " + lockDaysStr, e);
                    }
                    
                    // Reload accessibility service settings
                    CleanphoneAccessibilityService.reloadSettingsStatic();

                    // Always go back to blockgroups management screen
                    Intent intent = new Intent(GroupConfigActivity.this, BlockgroupsActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                });
            }

            @android.webkit.JavascriptInterface
            public void deleteGroup(String groupName) {
                runOnUiThread(() -> {
                    try {
                        android.util.Log.d("GroupConfig", "deleteGroup called for: " + groupName);
                        android.widget.Toast.makeText(GroupConfigActivity.this, "Deleting group: " + groupName, android.widget.Toast.LENGTH_SHORT).show();
                        android.content.SharedPreferences prefs = getSharedPreferences("CleanphoneSettings", MODE_PRIVATE);
                        android.content.SharedPreferences.Editor editor = prefs.edit();
                        
                        // Remove all settings for this group
                        editor.remove(groupName + "_apps");
                        editor.remove(groupName + "_maxOpensPerDay");
                        editor.remove(groupName + "_maxMinutesPerDay");
                        editor.remove(groupName + "_lockDays");
                        editor.remove(groupName + "_locked_until");
                        
                        // Remove from blockgroups list (active groups)
                        String blockgroupsJson = prefs.getString("blockgroups", "[]");
                        android.util.Log.d("GroupConfig", "Current blockgroups before delete: " + blockgroupsJson);
                        
                        // If blockgroups is empty, initialize it with defaults + custom (excluding the deleted group)
                        org.json.JSONArray blockgroups;
                        if (blockgroupsJson.isEmpty() || blockgroupsJson.equals("[]")) {
                            android.util.Log.d("GroupConfig", "blockgroups is empty, initializing with defaults");
                            blockgroups = new org.json.JSONArray();
                            String[] defaults = {"Everything except essential apps", "Social Media", "Pornography", "Social Media & Pornography"};
                            for (String def : defaults) {
                                if (!def.equals(groupName)) {
                                    blockgroups.put(def);
                                }
                            }
                            // Add custom groups
                            String customGroupsJson = prefs.getString("custom_groups", "[]");
                            try {
                                org.json.JSONArray customGroups = new org.json.JSONArray(customGroupsJson);
                                for (int i = 0; i < customGroups.length(); i++) {
                                    blockgroups.put(customGroups.getString(i));
                                }
                            } catch (org.json.JSONException e) {
                                android.util.Log.e("GroupConfig", "Error parsing custom_groups", e);
                            }
                        } else {
                            // Parse existing blockgroups and remove the group
                            blockgroups = new org.json.JSONArray(blockgroupsJson);
                            org.json.JSONArray newBlockgroups = new org.json.JSONArray();
                            for (int i = 0; i < blockgroups.length(); i++) {
                                String group = blockgroups.getString(i);
                                if (!group.equals(groupName)) {
                                    newBlockgroups.put(group);
                                }
                            }
                            blockgroups = newBlockgroups;
                        }
                        
                        editor.putString("blockgroups", blockgroups.toString());
                        android.util.Log.d("GroupConfig", "Updated blockgroups after delete: " + blockgroups.toString());
                        
                        // Also remove from custom_groups if it's there
                        String customGroupsJson = prefs.getString("custom_groups", "[]");
                        try {
                            org.json.JSONArray customGroups = new org.json.JSONArray(customGroupsJson);
                            org.json.JSONArray newCustomGroups = new org.json.JSONArray();
                            for (int i = 0; i < customGroups.length(); i++) {
                                String group = customGroups.getString(i);
                                if (!group.equals(groupName)) {
                                    newCustomGroups.put(group);
                                }
                            }
                            editor.putString("custom_groups", newCustomGroups.toString());
                        } catch (org.json.JSONException e) {
                            android.util.Log.e("GroupConfig", "Error parsing custom_groups", e);
                        }
                        
                        editor.apply();
                        android.util.Log.d("GroupConfig", "Deleted group: " + groupName);
                        
                        // Reload accessibility service settings
                        CleanphoneAccessibilityService.reloadSettingsStatic();
                        
                        // Go back to blockgroups screen
                        Intent intent = new Intent(GroupConfigActivity.this, BlockgroupsActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                        startActivity(intent);
                        finish();
                    } catch (Exception e) {
                        android.util.Log.e("GroupConfig", "Error deleting group", e);
                        android.widget.Toast.makeText(GroupConfigActivity.this, "Error deleting group: " + e.getMessage(), android.widget.Toast.LENGTH_SHORT).show();
                    }
                });
            }
        }, "Android");

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                // Set the group name from intent
                String groupName = getIntent().getStringExtra("GROUP_NAME");
                if (groupName == null) groupName = "Social Media";

                // Escape groupName to prevent XSS injection
                String escapedGroupName = groupName.replace("\\", "\\\\")
                                                    .replace("'", "\\'")
                                                    .replace("\"", "\\\"")
                                                    .replace("\n", "\\n")
                                                    .replace("\r", "\\r");

                // Set group name and update title, then load settings
                webView.evaluateJavascript("window.groupName = '" + escapedGroupName + "'; " +
                    "document.getElementById('groupTitle').innerText = '" + escapedGroupName + "'; " +
                    "loadSettings(); " +
                    "Android.log('Group config loaded for: " + escapedGroupName + "');", null);
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onJsAlert(WebView view, String url, String message, android.webkit.JsResult result) {
                android.util.Log.d("WebView", "JavaScript Alert: " + message);
                android.widget.Toast.makeText(GroupConfigActivity.this, "ALERT: " + message, android.widget.Toast.LENGTH_LONG).show();
                result.confirm();
                return true;
            }
        });

        // Load the simple group config page
        webView.loadUrl("file:///android_asset/groupconfig.html");
    }
}
