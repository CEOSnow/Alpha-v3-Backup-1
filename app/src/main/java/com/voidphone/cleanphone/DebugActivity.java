package com.voidphone.cleanphone;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.Map;

/**
 * Debug Activity um zu sehen welche Limits und Zählungen gespeichert sind
 */
public class DebugActivity extends Activity {
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        ScrollView scrollView = new ScrollView(this);
        TextView textView = new TextView(this);
        textView.setTextSize(12);
        textView.setPadding(20, 20, 20, 20);
        
        StringBuilder debug = new StringBuilder();
        debug.append("=== APP LIMITS DEBUG ===\n\n");
        
        // Zeige alle gespeicherten SharedPreferences
        SharedPreferences prefs = getSharedPreferences("app_limits_prefs", MODE_PRIVATE);
        Map<String, ?> allPrefs = prefs.getAll();
        
        debug.append("Gespeicherte Einträge: ").append(allPrefs.size()).append("\n\n");
        
        AppLimitManager limitManager = new AppLimitManager(this);
        
        // Show current time for reference
        debug.append("Aktuelle Zeit: ").append(new java.util.Date()).append("\n\n");
        
        for (Map.Entry<String, ?> entry : allPrefs.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            
            // Format timestamps as readable dates
            if (key.endsWith("_lastReset") || key.endsWith("_lastOpen")) {
                try {
                    long timestamp = (Long) value;
                    debug.append(key).append(" = ").append(new java.util.Date(timestamp)).append("\n");
                } catch (ClassCastException e) {
                    debug.append(key).append(" = ").append(value).append(" (invalid type)\n");
                }
            } else {
                debug.append(key).append(" = ").append(value).append("\n");
            }
            
            // Wenn es ein maxOpens Key ist, zeige Details
            if (key.endsWith("_maxOpens")) {
                String packageName = key.replace("_maxOpens", "");
                AppLimitManager.AppLimits limits = limitManager.getAppLimits(packageName);
                AppLimitManager.UsageData usage = limitManager.getUsageData(packageName);
                
                if (limits != null) {
                    debug.append("  ↳ Package: ").append(packageName).append("\n");
                    debug.append("  ↳ Öffnungs-Limit: ").append(limits.maxOpensPerDay).append(" mal/Tag\n");
                    debug.append("  ↳ Zeit-Limit: ").append(limits.maxMinutesPerDay).append(" min/Tag\n");
                    debug.append("  ↳ Heute geöffnet: ").append(usage.opensToday).append(" mal\n");
                    debug.append("  ↳ Heute genutzt: ").append(usage.minutesToday).append(" min\n");
                    debug.append("  ↳ Öffnungen verbleibend: ").append(Math.max(0, limits.maxOpensPerDay - usage.opensToday)).append("\n");
                    debug.append("  ↳ Reset-Zeit: ").append(new java.util.Date(usage.dayStartTime)).append("\n");
                    debug.append("  ↳ Blockiert? ").append(limitManager.shouldBlockApp(packageName) ? "JA ❌" : "NEIN ✅").append("\n");
                }
                debug.append("\n");
            }
        }
        
        // Zeige auch CleanphoneSettings
        debug.append("\n=== CLEANPHONE SETTINGS ===\n\n");
        SharedPreferences cleanphonePrefs = getSharedPreferences("CleanphoneSettings", MODE_PRIVATE);
        Map<String, ?> cleanphoneAll = cleanphonePrefs.getAll();
        
        for (Map.Entry<String, ?> entry : cleanphoneAll.entrySet()) {
            debug.append(entry.getKey()).append(" = ").append(entry.getValue()).append("\n");
        }
        
        textView.setText(debug.toString());
        scrollView.addView(textView);
        setContentView(scrollView);
    }
}
