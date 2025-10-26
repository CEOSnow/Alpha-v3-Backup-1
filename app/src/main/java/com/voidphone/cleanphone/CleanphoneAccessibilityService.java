package com.voidphone.cleanphone;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.content.Intent;
import android.util.Log;
import android.view.accessibility.AccessibilityEvent;
import java.util.Set;

public class CleanphoneAccessibilityService extends AccessibilityService {

    private static final String TAG = "CleanphoneService";
    private static CleanphoneAccessibilityService instance;
    private AppLimitManager limitManager;
    
    // Debouncing to prevent double-counting multi-activity apps (3 seconds)
    private volatile String lastHandledPackage = null;
    private volatile long lastHandledTime = 0;
    private static final long DEBOUNCE_DELAY_MS = 3000;
    private final Object debounceLock = new Object();
    
    // Track foreground app to ignore in-app navigation
    private volatile String currentForegroundApp = null;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        limitManager = new AppLimitManager(this);
        Log.i(TAG, "� Service created - tracking " + limitManager.getLimitedApps().size() + " apps");
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event.getEventType() != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return;
        if (event.getPackageName() == null) return;
        
        String packageName = event.getPackageName().toString();
        
        // Ignore system apps and launcher
        if (packageName.equals("com.voidphone.cleanphone") || 
            packageName.equals("android") || 
            packageName.contains("systemui") ||
            packageName.contains("launcher")) {
            if (packageName.contains("launcher")) {
                currentForegroundApp = null;
            }
            return;
        }
        
        long currentTime = System.currentTimeMillis();
        boolean isAlreadyRunning = packageName.equals(currentForegroundApp);
        
        // Debouncing with spam protection
        synchronized (debounceLock) {
            // Ignore in-app navigation FIRST (before debounce check)
            if (isAlreadyRunning) return;
            
            if (packageName.equals(lastHandledPackage) && 
                (currentTime - lastHandledTime) < DEBOUNCE_DELAY_MS) {
                // Still block spam clicks on already-blocked apps
                if (shouldBlockApp(packageName)) {
                    blockApp(packageName);
                }
                return;
            }
            
            lastHandledPackage = packageName;
            lastHandledTime = currentTime;
        }
        
        Log.i(TAG, "📱 App launched: " + packageName);

        // CRITICAL: Set foreground app IMMEDIATELY to prevent race conditions
        // Must happen BEFORE any checks, so subsequent activities see app as "already running"
        currentForegroundApp = packageName;

        if (shouldBlockApp(packageName)) {
            blockApp(packageName);
            currentForegroundApp = null;
        } else {
            trackAppUsage(packageName);
        }
    }

    @Override
    public void onInterrupt() {}

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        AccessibilityServiceInfo info = new AccessibilityServiceInfo();
        info.eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED;
        info.feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC;
        info.notificationTimeout = 100;
        setServiceInfo(info);
    }

    private void trackAppUsage(String packageName) {
        AppLimitManager.AppLimits limits = limitManager.getAppLimits(packageName);
        int opensBefore = limitManager.getUsageData(packageName).opensToday;
        
        limitManager.recordAppOpen(packageName);
        int opensAfter = limitManager.getUsageData(packageName).opensToday;
        
        if (limits != null && limits.maxOpensPerDay > 0) {
            int remaining = Math.max(0, limits.maxOpensPerDay - opensAfter);
            
            // Show overlay with limit info
            showLimitOverlay(packageName, limits.maxOpensPerDay, remaining);
            
            Log.i(TAG, "✅ Tracked open: " + packageName + " | Count: " + opensBefore + " → " + opensAfter + 
                  " | Limit: " + limits.maxOpensPerDay + " | Remaining: " + remaining);
            
            if (remaining == 1) {
                showWarningToast(packageName);
            } else if (remaining == 0) {
                Log.w(TAG, "⚠️ Warning: " + packageName + " will be blocked on next open!");
            }
        }
    }

    private boolean shouldBlockApp(String packageName) {
        return limitManager.shouldBlockApp(packageName);
    }

    private void blockApp(String packageName) {
        AppLimitManager.AppLimits limits = limitManager.getAppLimits(packageName);
        AppLimitManager.UsageData usage = limitManager.getUsageData(packageName);
        
        try {
            android.content.pm.PackageManager pm = getPackageManager();
            String appName = pm.getApplicationLabel(pm.getApplicationInfo(packageName, 0)).toString();
            
            String message = "🚫 " + appName + " is blocked!\n";
            if (limits != null) {
                if (limits.maxOpensPerDay > 0 && usage.opensToday >= limits.maxOpensPerDay) {
                    message += "Limit reached: " + usage.opensToday + "/" + limits.maxOpensPerDay + " opens";
                } else if (limits.maxMinutesPerDay > 0 && usage.minutesToday >= limits.maxMinutesPerDay) {
                    message += "Time limit: " + usage.minutesToday + "/" + limits.maxMinutesPerDay + " min";
                }
            }

            final String finalMessage = message;
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> 
                android.widget.Toast.makeText(this, finalMessage, android.widget.Toast.LENGTH_LONG).show());
            performGlobalAction(GLOBAL_ACTION_HOME);

        } catch (Exception e) {
            Log.e(TAG, "Error blocking " + packageName, e);
        }
    }
    
    private void showWarningToast(String packageName) {
        try {
            String appName = getPackageManager().getApplicationLabel(
                getPackageManager().getApplicationInfo(packageName, 0)).toString();
            new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> 
                android.widget.Toast.makeText(this, 
                    "⚠️ " + appName + ": 1 open remaining!", 
                    android.widget.Toast.LENGTH_SHORT).show());
        } catch (Exception e) {
            Log.e(TAG, "Error showing warning for " + packageName, e);
        }
    }
    
    private void showLimitOverlay(String packageName, int maxOpens, int remaining) {
        try {
            Intent overlayIntent = new Intent(this, AppLimitOverlayService.class);
            overlayIntent.putExtra("packageName", packageName);
            overlayIntent.putExtra("maxOpens", maxOpens);
            overlayIntent.putExtra("remaining", remaining);
            startService(overlayIntent);
        } catch (Exception e) {
            Log.e(TAG, "Error showing limit overlay for " + packageName, e);
        }
    }

    public void reloadSettings() {
        limitManager = new AppLimitManager(this);
        Log.i(TAG, "🔄 Settings reloaded - " + limitManager.getLimitedApps().size() + " apps");
    }

    public static void reloadSettingsStatic() {
        if (instance != null) {
            instance.reloadSettings();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        instance = null;
        limitManager = null;
        Log.i(TAG, "🛑 Service destroyed");
    }
}