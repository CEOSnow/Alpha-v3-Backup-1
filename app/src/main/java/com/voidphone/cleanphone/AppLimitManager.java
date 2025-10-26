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
    private static final String KEY_MAX_MINUTES_PREFIX = "_maxMinutes";
    private static final String KEY_LAST_RESET_PREFIX = "_lastReset";
    private static final String KEY_OPENS_TODAY_PREFIX = "_opensToday";
    private static final String KEY_MINUTES_TODAY_PREFIX = "_minutesToday";
    private static final String KEY_LAST_OPEN_PREFIX = "_lastOpen";

    private final SharedPreferences prefs;

    public AppLimitManager(Context context) {
        this.prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    /**
     * Data class for app limits
     */
    public static class AppLimits {
        public final String packageName;
        public final int maxOpensPerDay;
        public final int maxMinutesPerDay;

        public AppLimits(String packageName, int maxOpensPerDay, int maxMinutesPerDay) {
            this.packageName = packageName;
            this.maxOpensPerDay = maxOpensPerDay;
            this.maxMinutesPerDay = maxMinutesPerDay;
        }
    }

    /**
     * Data class for current usage tracking
     */
    public static class UsageData {
        public final String packageName;
        public int opensToday;
        public long minutesToday;
        public long lastOpenTime;
        public long dayStartTime;

        public UsageData(String packageName) {
            this.packageName = packageName;
            this.opensToday = 0;
            this.minutesToday = 0;
            this.lastOpenTime = 0;
            this.dayStartTime = getTodayStartTime();
        }
    }
    
    /**
     * Get start of today (00:00:00)
     */
    private static long getTodayStartTime() {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0);
        cal.set(java.util.Calendar.MINUTE, 0);
        cal.set(java.util.Calendar.SECOND, 0);
        cal.set(java.util.Calendar.MILLISECOND, 0);
        return cal.getTimeInMillis();
    }

    /**
     * Set limits for an app
     */
    public synchronized void setAppLimits(String packageName, int maxOpensPerDay, int maxMinutesPerDay) {
        if (packageName == null || packageName.trim().isEmpty()) {
            throw new IllegalArgumentException("packageName must not be null or empty");
        }
        
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt(packageName + KEY_MAX_OPENS_PREFIX, maxOpensPerDay);
        editor.putInt(packageName + KEY_MAX_MINUTES_PREFIX, maxMinutesPerDay);
        editor.apply();

        Log.i(TAG, "⚙️ Set limits for " + packageName + ": " + maxOpensPerDay + " opens, " + maxMinutesPerDay + " minutes");
    }

    /**
     * Get limits for an app
     */
    public AppLimits getAppLimits(String packageName) {
        int maxOpens = prefs.getInt(packageName + KEY_MAX_OPENS_PREFIX, -1); // -1 means no limit
        int maxMinutes = prefs.getInt(packageName + KEY_MAX_MINUTES_PREFIX, -1);

        if (maxOpens == -1 && maxMinutes == -1) {
            return null; // No limits set
        }

        return new AppLimits(packageName, maxOpens, maxMinutes);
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
            data.minutesToday = prefs.getLong(packageName + KEY_MINUTES_TODAY_PREFIX, 0);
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
        editor.putLong(packageName + KEY_MINUTES_TODAY_PREFIX, 0);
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
        if (limits != null && limits.maxOpensPerDay > 0) {
            int remaining = Math.max(0, limits.maxOpensPerDay - data.opensToday);
            Log.i(TAG, "📱 Recorded open for " + packageName + ": " + (data.opensToday - 1) + " → " + data.opensToday + 
                  " (Limit: " + limits.maxOpensPerDay + ", Remaining: " + remaining + ")");
        }
    }

    /**
     * Update usage time for an app (in minutes) - Not yet implemented
     */
    public synchronized void updateUsageTime(String packageName, long additionalMinutes) {
        if (additionalMinutes <= 0) return;

        UsageData data = getUsageData(packageName);
        data.minutesToday += additionalMinutes;

        prefs.edit()
            .putLong(packageName + KEY_MINUTES_TODAY_PREFIX, data.minutesToday)
            .apply();
    }

    /**
     * Check if app should be blocked
     * Uses >= because we check BEFORE incrementing counter in recordAppOpen()
     */
    public synchronized boolean shouldBlockApp(String packageName) {
        AppLimits limits = getAppLimits(packageName);
        if (limits == null) return false;

        UsageData usage = getUsageData(packageName);
        
        boolean blockByOpens = limits.maxOpensPerDay > 0 && usage.opensToday >= limits.maxOpensPerDay;
        boolean blockByTime = limits.maxMinutesPerDay > 0 && usage.minutesToday >= limits.maxMinutesPerDay;

        if (blockByOpens || blockByTime) {
            Log.w(TAG, "🚫 BLOCKING " + packageName + " - Opens: " + usage.opensToday + "/" + limits.maxOpensPerDay +
                  " (" + (blockByOpens ? "LIMIT REACHED" : "OK") + "), Time: " + usage.minutesToday + "/" + limits.maxMinutesPerDay + " min" +
                  " (" + (blockByTime ? "LIMIT REACHED" : "OK") + ")");
            return true;
        }

        Log.d(TAG, "✅ Allowing " + packageName + " - Opens: " + usage.opensToday + "/" + limits.maxOpensPerDay +
              ", Time: " + usage.minutesToday + "/" + limits.maxMinutesPerDay + " min");
        return false;
    }

    /**
     * Get remaining opens for an app today
     */
    public int getRemainingOpens(String packageName) {
        AppLimits limits = getAppLimits(packageName);
        if (limits == null || limits.maxOpensPerDay <= 0) {
            return -1; // Unlimited (no limit set or limit is 0)
        }

        UsageData usage = getUsageData(packageName);
        return Math.max(0, limits.maxOpensPerDay - usage.opensToday);
    }

    /**
     * Get remaining minutes for an app today
     */
    public long getRemainingMinutes(String packageName) {
        AppLimits limits = getAppLimits(packageName);
        if (limits == null || limits.maxMinutesPerDay <= 0) {
            return -1; // Unlimited (no limit set or limit is 0)
        }

        UsageData usage = getUsageData(packageName);
        return Math.max(0, limits.maxMinutesPerDay - usage.minutesToday);
    }

    /**
     * Clear all data for an app
     */
    public synchronized void clearAppData(String packageName) {
        prefs.edit()
            .remove(packageName + KEY_MAX_OPENS_PREFIX)
            .remove(packageName + KEY_MAX_MINUTES_PREFIX)
            .remove(packageName + KEY_LAST_RESET_PREFIX)
            .remove(packageName + KEY_OPENS_TODAY_PREFIX)
            .remove(packageName + KEY_MINUTES_TODAY_PREFIX)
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