package com.voidphone.cleanphone;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import java.util.Set;

/**
 * Manages app usage limits and tracking data.
 * Handles storage, retrieval, and updates of limit settings and usage statistics.
 */
public class AppLimitManager {

    private static final String TAG = "AppLimitManager";
    private static final String PREFS_NAME = "app_limits_prefs";

    // Keys for limit settings
    private static final String KEY_MAX_OPENS_PREFIX = "_maxOpens";
    private static final String KEY_MAX_MINUTES_PER_OPENING_PREFIX = "_maxMinutes"; // Reuse existing key from UI
    private static final String KEY_LAST_RESET_PREFIX = "_lastReset";
    private static final String KEY_OPENS_TODAY_PREFIX = "_opensToday";
    private static final String KEY_LAST_OPEN_PREFIX = "_lastOpen";

    private final SharedPreferences prefs;

    public AppLimitManager(Context context) {
        // Use Device Protected Storage to allow access before user unlock (Direct Boot)
        Context storageContext;
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N) {
            storageContext = context.createDeviceProtectedStorageContext();
        } else {
            storageContext = context;
        }
        this.prefs = storageContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    /**
     * Data class for app limits
     */
    public static class AppLimits {
        public final String packageName;
        public final int maxOpensPerDay;
        public final int maxMinutesPerOpening;  // Time limit per opening (session)

        public AppLimits(String packageName, int maxOpensPerDay, int maxMinutesPerOpening) {
            this.packageName = packageName;
            this.maxOpensPerDay = maxOpensPerDay;
            this.maxMinutesPerOpening = maxMinutesPerOpening;
        }
    }

    /**
     * Data class for current usage tracking
     */
    public static class UsageData {
        public final String packageName;
        public int opensToday;
        public long lastOpenTime;
        public long dayStartTime;

        public UsageData(String packageName) {
            this.packageName = packageName;
            this.opensToday = 0;
            this.lastOpenTime = 0;
            this.dayStartTime = getTodayStartTime();
        }
    }
    
    /**
     * Get start of today (00:00:00) based on Trusted Time (NTP) if available.
     */
    private static long getTodayStartTime() {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        // Use Trusted Time instead of System Time to prevent time manipulation
        cal.setTimeInMillis(TrustedTimeProvider.getCurrentTime());
        
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0);
        cal.set(java.util.Calendar.MINUTE, 0);
        cal.set(java.util.Calendar.SECOND, 0);
        cal.set(java.util.Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    /**
     * Set limits for an app
     */
    public synchronized void setAppLimits(String packageName, int maxOpensPerDay, int maxMinutesPerOpening) {
        if (packageName == null || packageName.trim().isEmpty()) {
            throw new IllegalArgumentException("packageName must not be null or empty");
        }
        
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt(packageName + KEY_MAX_OPENS_PREFIX, maxOpensPerDay);
        editor.putInt(packageName + KEY_MAX_MINUTES_PER_OPENING_PREFIX, maxMinutesPerOpening);
        editor.apply();

        Log.i(TAG, "⚙️ Set limits for " + packageName + ": " + maxOpensPerDay + " opens, " + maxMinutesPerOpening + " min/opening");
    }

    /**
     * Get limits for an app
     */
    public AppLimits getAppLimits(String packageName) {
        int maxOpens = prefs.getInt(packageName + KEY_MAX_OPENS_PREFIX, -1); // -1 means no limit
        int maxMinutesPerOpening = prefs.getInt(packageName + KEY_MAX_MINUTES_PER_OPENING_PREFIX, -1);

        if (maxOpens == -1 && maxMinutesPerOpening == -1) {
            return null; // No limits set
        }

        return new AppLimits(packageName, maxOpens, maxMinutesPerOpening);
    }

    /**
     * Check if app has any limits set
     */
    public boolean hasLimits(String packageName) {
        return getAppLimits(packageName) != null;
    }

    /**
     * Get current usage data for an app
     */
    public UsageData getUsageData(String packageName) {
        return loadUsageData(packageName);
    }

    /**
     * Load usage data from SharedPreferences
     */
    private UsageData loadUsageData(String packageName) {
        UsageData data = new UsageData(packageName);
        long lastResetTime = prefs.getLong(packageName + KEY_LAST_RESET_PREFIX, 0);
        
        // First time setup
        if (lastResetTime == 0) {
            lastResetTime = getTodayStartTime();
            prefs.edit().putLong(packageName + KEY_LAST_RESET_PREFIX, lastResetTime).apply();
        }
        
        // Reset if new day
        if (shouldReset(lastResetTime)) {
            resetUsageData(packageName);
            data.dayStartTime = getTodayStartTime();
        } else {
            data.opensToday = prefs.getInt(packageName + KEY_OPENS_TODAY_PREFIX, 0);
            data.lastOpenTime = prefs.getLong(packageName + KEY_LAST_OPEN_PREFIX, 0);
            data.dayStartTime = lastResetTime;
        }

        return data;
    }

    /**
     * Check if usage data should be reset (new day)
     */
    private boolean shouldReset(long lastResetTime) {
        return lastResetTime < getTodayStartTime();
    }

    /**
     * Reset usage data for a new day
     */
    private void resetUsageData(String packageName) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt(packageName + KEY_OPENS_TODAY_PREFIX, 0);
        editor.putLong(packageName + KEY_LAST_RESET_PREFIX, getTodayStartTime());
        editor.apply();
    }

    /**
     * Record an app open event
     */
    public synchronized void recordAppOpen(String packageName) {
        UsageData data = getUsageData(packageName);
        data.opensToday++;
        data.lastOpenTime = System.currentTimeMillis();

        prefs.edit()
            .putInt(packageName + KEY_OPENS_TODAY_PREFIX, data.opensToday)
            .putLong(packageName + KEY_LAST_OPEN_PREFIX, data.lastOpenTime)
            .apply();

        AppLimits limits = getAppLimits(packageName);
        if (limits != null && limits.maxOpensPerDay >= 0) {
            int remaining = Math.max(0, limits.maxOpensPerDay - data.opensToday);
            Log.i(TAG, "📱 Recorded open for " + packageName + ": " + (data.opensToday - 1) + " → " + data.opensToday + 
                  " (Limit: " + limits.maxOpensPerDay + ", Remaining: " + remaining + ")");
        }
    }

    /**
     * Check if app should be blocked (based on opens per day only)
     */
    public synchronized boolean shouldBlockApp(String packageName) {
        AppLimits limits = getAppLimits(packageName);
        if (limits == null) return false;

        UsageData usage = getUsageData(packageName);
        
        // Check if limit is reached. 
        // If maxOpensPerDay is 0, it means 0 allowed opens -> always block.
        // If maxOpensPerDay is -1, it means unlimited -> never block.
        boolean blockByOpens = limits.maxOpensPerDay >= 0 && usage.opensToday >= limits.maxOpensPerDay;

        if (blockByOpens) {
            Log.w(TAG, "🚫 BLOCKING " + packageName + " - Opens: " + usage.opensToday + "/" + limits.maxOpensPerDay + " (LIMIT REACHED)");
            return true;
        }

        Log.d(TAG, "✅ Allowing " + packageName + " - Opens: " + usage.opensToday + "/" + limits.maxOpensPerDay);
        return false;
    }

    /**
     * Get remaining opens for an app today
     */
    public int getRemainingOpens(String packageName) {
        AppLimits limits = getAppLimits(packageName);
        if (limits == null || limits.maxOpensPerDay < 0) {
            return -1; // Unlimited (no limit set)
        }

        UsageData usage = getUsageData(packageName);
        return Math.max(0, limits.maxOpensPerDay - usage.opensToday);
    }

    /**
     * Clear all data for an app
     */
    public synchronized void clearAppData(String packageName) {
        prefs.edit()
            .remove(packageName + KEY_MAX_OPENS_PREFIX)
            .remove(packageName + KEY_MAX_MINUTES_PER_OPENING_PREFIX)
            .remove(packageName + KEY_LAST_RESET_PREFIX)
            .remove(packageName + KEY_OPENS_TODAY_PREFIX)
            .remove(packageName + KEY_LAST_OPEN_PREFIX)
            .apply();
    }

    /**
     * Get all apps that have limits set
     */
    public Set<String> getLimitedApps() {
        return prefs.getAll().keySet().stream()
                .filter(key -> key.endsWith(KEY_MAX_OPENS_PREFIX))
                .map(key -> key.substring(0, key.length() - KEY_MAX_OPENS_PREFIX.length()))
                .collect(java.util.stream.Collectors.toSet());
    }
}