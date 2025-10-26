package com.voidphone.cleanphone;

import android.content.Intent;
import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

public class BlockgroupsActivity extends AppCompatActivity {

    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_blockgroups);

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
            android.util.Log.e("BlockgroupsActivity", "WebView not found in layout");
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

        webView.addJavascriptInterface(new Object() {
            @android.webkit.JavascriptInterface
            public void log(String message) {
                android.util.Log.d("WebView", message);
            }

            @android.webkit.JavascriptInterface
            public void openGroupConfig(String groupName) {
                runOnUiThread(() -> {
                    Intent intent = new Intent(BlockgroupsActivity.this, GroupConfigActivity.class);
                    intent.putExtra("GROUP_NAME", groupName);
                    startActivity(intent);
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                });
            }

            @android.webkit.JavascriptInterface
            public void closeApp() {
                runOnUiThread(() -> {
                    moveTaskToBack(true);
                });
            }

            @android.webkit.JavascriptInterface
            public boolean isAccessibilityEnabled() {
                android.content.Context context = BlockgroupsActivity.this;
                android.view.accessibility.AccessibilityManager am = (android.view.accessibility.AccessibilityManager) context.getSystemService(android.content.Context.ACCESSIBILITY_SERVICE);
                if (am == null) {
                    android.util.Log.e("WebView", "AccessibilityManager is null");
                    return false;
                }
                
                java.util.List<android.accessibilityservice.AccessibilityServiceInfo> enabledServices = am.getEnabledAccessibilityServiceList(android.accessibilityservice.AccessibilityServiceInfo.FEEDBACK_GENERIC);
                if (enabledServices == null) {
                    return false;
                }

                for (android.accessibilityservice.AccessibilityServiceInfo service : enabledServices) {
                    if (service.getId().contains("CleanphoneAccessibilityService")) {
                        return true;
                    }
                }
                return false;
            }

            @android.webkit.JavascriptInterface
            public void openAccessibilitySettings() {
                runOnUiThread(() -> {
                    try {
                        android.content.Intent intent = new android.content.Intent(android.provider.Settings.ACTION_ACCESSIBILITY_SETTINGS);
                        startActivity(intent);
                    } catch (Exception e) {
                        android.util.Log.e("WebView", "Error opening accessibility settings", e);
                    }
                });
            }

            @android.webkit.JavascriptInterface
            public boolean hasUsageStatsPermission() {
                android.app.usage.UsageStatsManager usm = (android.app.usage.UsageStatsManager) getSystemService(android.content.Context.USAGE_STATS_SERVICE);
                if (usm == null) {
                    android.util.Log.e("WebView", "UsageStatsManager is null");
                    return false;
                }
                
                long time = System.currentTimeMillis();
                java.util.List<android.app.usage.UsageStats> stats = usm.queryUsageStats(android.app.usage.UsageStatsManager.INTERVAL_DAILY, time - 1000 * 60 * 60, time);
                return stats != null && !stats.isEmpty();
            }

            @android.webkit.JavascriptInterface
            public void openUsageStatsSettings() {
                runOnUiThread(() -> {
                    try {
                        android.content.Intent intent = new android.content.Intent(android.provider.Settings.ACTION_USAGE_ACCESS_SETTINGS);
                        startActivity(intent);
                    } catch (Exception e) {
                        android.util.Log.e("WebView", "Error opening usage stats settings", e);
                    }
                });
            }

            @android.webkit.JavascriptInterface
            public void addCustomGroup() {
                runOnUiThread(() -> {
                    // Create dialog to input group name
                    android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(BlockgroupsActivity.this, android.R.style.Theme_DeviceDefault_Light_Dialog);
                    builder.setTitle("Add New Group");

                    final android.widget.EditText input = new android.widget.EditText(BlockgroupsActivity.this);
                    input.setHint("Enter group name");
                    input.setTextColor(android.graphics.Color.BLACK);
                    input.setHintTextColor(android.graphics.Color.GRAY);
                    input.setBackgroundColor(android.graphics.Color.WHITE);
                    input.setPadding(20, 20, 20, 20);
                    builder.setView(input);

                    builder.setPositiveButton("Add", (dialog, which) -> {
                        String groupName = input.getText().toString().trim();
                        if (!groupName.isEmpty()) {
                            addGroupToStorage(groupName);
                            // Reload the page to show new group
                            webView.reload();
                        }
                    });

                    builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

                    android.app.AlertDialog dialog = builder.create();
                    dialog.show();
                    
                    // Style the buttons for better visibility
                    dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setTextColor(android.graphics.Color.parseColor("#333333"));
                    dialog.getButton(android.app.AlertDialog.BUTTON_NEGATIVE).setTextColor(android.graphics.Color.parseColor("#333333"));
                });
            }

            @android.webkit.JavascriptInterface
            public String getCustomGroups() {
                android.content.SharedPreferences prefs = getSharedPreferences("CleanphoneSettings", MODE_PRIVATE);
                String groupsJson = prefs.getString("custom_groups", "[]");
                return groupsJson;
            }

            @android.webkit.JavascriptInterface
            public boolean isGroupLocked(String groupName) {
                android.content.SharedPreferences prefs = getSharedPreferences("CleanphoneSettings", MODE_PRIVATE);
                long lockedUntil = prefs.getLong(groupName + "_locked_until", 0);
                boolean isLocked = System.currentTimeMillis() < lockedUntil;
                android.util.Log.d("BlockgroupsActivity", "Group '" + groupName + "' locked: " + isLocked + " until " + new java.util.Date(lockedUntil));
                return isLocked;
            }

            @android.webkit.JavascriptInterface
            public String getGroupLockedUntilDate(String groupName) {
                android.content.SharedPreferences prefs = getSharedPreferences("CleanphoneSettings", MODE_PRIVATE);
                long lockedUntil = prefs.getLong(groupName + "_locked_until", 0);
                if (lockedUntil == 0) return "";
                
                // Format date nicely
                java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd.MM.yyyy HH:mm", java.util.Locale.getDefault());
                return sdf.format(new java.util.Date(lockedUntil));
            }

            private void addGroupToStorage(String groupName) {
                try {
                    android.content.SharedPreferences prefs = getSharedPreferences("CleanphoneSettings", MODE_PRIVATE);
                    String existingGroupsJson = prefs.getString("custom_groups", "[]");
                    org.json.JSONArray groupsArray;

                    if (existingGroupsJson.isEmpty() || existingGroupsJson.equals("[]")) {
                        groupsArray = new org.json.JSONArray();
                    } else {
                        groupsArray = new org.json.JSONArray(existingGroupsJson);
                    }

                    // Check if group already exists
                    for (int i = 0; i < groupsArray.length(); i++) {
                        if (groupsArray.getString(i).equals(groupName)) {
                            android.widget.Toast.makeText(BlockgroupsActivity.this, "Group '" + groupName + "' already exists!", android.widget.Toast.LENGTH_SHORT).show();
                            return;
                        }
                    }

                    groupsArray.put(groupName);
                    android.content.SharedPreferences.Editor editor = prefs.edit();
                    editor.putString("custom_groups", groupsArray.toString());

                    // Also add to blockgroups
                    String blockgroupsJson = prefs.getString("blockgroups", "[]");
                    org.json.JSONArray blockgroupsArray;
                    if (blockgroupsJson.isEmpty() || blockgroupsJson.equals("[]")) {
                        blockgroupsArray = new org.json.JSONArray();
                        // Initialize with default groups if empty
                        blockgroupsArray.put("Everything except essential apps");
                        blockgroupsArray.put("Social Media");
                        blockgroupsArray.put("Pornography");
                        blockgroupsArray.put("Social Media & Pornography");
                    } else {
                        blockgroupsArray = new org.json.JSONArray(blockgroupsJson);
                    }
                    // Check if already in blockgroups
                    boolean alreadyIn = false;
                    for (int i = 0; i < blockgroupsArray.length(); i++) {
                        if (blockgroupsArray.getString(i).equals(groupName)) {
                            alreadyIn = true;
                            break;
                        }
                    }
                    if (!alreadyIn) {
                        blockgroupsArray.put(groupName);
                        editor.putString("blockgroups", blockgroupsArray.toString());
                    }

                    editor.apply();

                    android.util.Log.d("BlockgroupsActivity", "Added custom group: " + groupName);
                    android.widget.Toast.makeText(BlockgroupsActivity.this, "Group '" + groupName + "' added!", android.widget.Toast.LENGTH_SHORT).show();

                } catch (Exception e) {
                    android.util.Log.e("BlockgroupsActivity", "Error adding group: " + e.getMessage());
                    android.widget.Toast.makeText(BlockgroupsActivity.this, "Error adding group", android.widget.Toast.LENGTH_SHORT).show();
                }
            }

            @android.webkit.JavascriptInterface
            public void deleteCustomGroup(String groupName) {
                runOnUiThread(() -> {
                    try {
                        android.content.SharedPreferences prefs = getSharedPreferences("CleanphoneSettings", MODE_PRIVATE);
                        android.content.SharedPreferences.Editor editor = prefs.edit();
                        
                        // Remove all settings for this group (same as in GroupConfigActivity)
                        editor.remove(groupName + "_apps");
                        editor.remove(groupName + "_maxOpensPerDay");
                        editor.remove(groupName + "_maxMinutesPerDay");
                        editor.remove(groupName + "_lockDays");
                        editor.remove(groupName + "_locked_until");
                        
                        // Remove from custom_groups list
                        String existingGroupsJson = prefs.getString("custom_groups", "[]");
                        org.json.JSONArray groupsArray;

                        if (existingGroupsJson.isEmpty() || existingGroupsJson.equals("[]")) {
                            groupsArray = new org.json.JSONArray();
                        } else {
                            groupsArray = new org.json.JSONArray(existingGroupsJson);
                        }

                        // Find and remove the group
                        org.json.JSONArray newGroupsArray = new org.json.JSONArray();
                        boolean found = false;
                        for (int i = 0; i < groupsArray.length(); i++) {
                            String group = groupsArray.getString(i);
                            if (!group.equals(groupName)) {
                                newGroupsArray.put(group);
                            } else {
                                found = true;
                            }
                        }

                        if (found) {
                            editor.putString("custom_groups", newGroupsArray.toString());

                            // Also remove from blockgroups
                            String blockgroupsJson = prefs.getString("blockgroups", "[]");
                            try {
                                org.json.JSONArray blockgroupsArray = new org.json.JSONArray(blockgroupsJson);
                                org.json.JSONArray newBlockgroupsArray = new org.json.JSONArray();
                                for (int i = 0; i < blockgroupsArray.length(); i++) {
                                    String group = blockgroupsArray.getString(i);
                                    if (!group.equals(groupName)) {
                                        newBlockgroupsArray.put(group);
                                    }
                                }
                                editor.putString("blockgroups", newBlockgroupsArray.toString());
                            } catch (org.json.JSONException e) {
                                android.util.Log.e("BlockgroupsActivity", "Error parsing blockgroups", e);
                            }

                            editor.apply();

                            android.util.Log.d("BlockgroupsActivity", "Deleted custom group: " + groupName);
                            android.widget.Toast.makeText(BlockgroupsActivity.this, "Group '" + groupName + "' deleted!", android.widget.Toast.LENGTH_SHORT).show();

                            // Reload groups instead of full page reload
                            webView.evaluateJavascript("loadGroups();", null);
                        } else {
                            android.widget.Toast.makeText(BlockgroupsActivity.this, "Group not found!", android.widget.Toast.LENGTH_SHORT).show();
                        }

                    } catch (Exception e) {
                        android.util.Log.e("BlockgroupsActivity", "Error deleting group: " + e.getMessage());
                        android.widget.Toast.makeText(BlockgroupsActivity.this, "Error deleting group", android.widget.Toast.LENGTH_SHORT).show();
                    }
                });
            }

            @android.webkit.JavascriptInterface
            public String getDisabledGroups() {
                android.content.SharedPreferences prefs = getSharedPreferences("CleanphoneSettings", MODE_PRIVATE);
                String disabledGroupsJson = prefs.getString("disabled_groups", "[]");
                return disabledGroupsJson;
            }

            @android.webkit.JavascriptInterface
            public String getBlockgroups() {
                android.content.SharedPreferences prefs = getSharedPreferences("CleanphoneSettings", MODE_PRIVATE);
                String blockgroupsJson = prefs.getString("blockgroups", "[]");
                return blockgroupsJson;
            }
        }, "Android");

        // Load the simple blockgroups page
        webView.loadUrl("file:///android_asset/blockgroups.html");

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                // Just log that page loaded
                webView.evaluateJavascript("Android.log('Blockgroups page loaded successfully!');", null);
                // Load groups dynamically
                webView.evaluateJavascript("loadGroups();", null);
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                // Handle navigation within the app
                // Removed groupconfig handling to avoid starting activity without GROUP_NAME
                return false;
            }

            @Override
            public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
                android.util.Log.e("WebView", "Error loading page: " + description);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Reload groups when returning to this activity (e.g., after deleting a group)
        if (webView != null) {
            webView.evaluateJavascript("loadGroups();", null);
        }
    }
}
