package com.voidphone.cleanphone;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.util.Log;
import com.instacart.library.truetime.TrueTime;
import java.util.Date;

/**
 * Provides trusted time using NTP servers to prevent time-cheating exploits.
 * 
 * Falls back to system time if NTP is unavailable (offline).
 * This ensures lock security while maintaining functionality when offline.
 */
public class TrustedTimeProvider {
    private static final String TAG = "TrustedTimeProvider";
    private static boolean isInitialized = false;
    private static boolean isInitializing = false;
    private static long lastSuccessfulSyncTime = 0;
    private static boolean lastSyncWasSuccessful = false; // Track if LAST attempt succeeded

    /**
     * Initialize TrueTime NTP client in background.
     * Should be called once during app startup.
     * Starts continuous sync every 30 seconds.
     */
    public static void initialize(Context context) {
        if (isInitialized || isInitializing) {
            Log.d(TAG, "TrueTime already initialized or initializing");
            return;
        }

        // Load last sync time from SharedPreferences
        android.content.SharedPreferences prefs = context.getSharedPreferences("CleanphoneSettings", Context.MODE_PRIVATE);
        lastSuccessfulSyncTime = prefs.getLong("ntp_last_sync_time", 0);
        
        Log.d(TAG, "📂 Loaded last NTP sync time from storage: " + new Date(lastSuccessfulSyncTime));

        isInitializing = true;
        
        // Start background thread with continuous sync every 30 seconds
        Context appContext = context.getApplicationContext();
        new Thread(() -> {
            Log.d(TAG, "🔄 Starting NTP background sync loop (every 30 seconds)");
            
            while (true) {
                try {
                    // Check network connectivity first
                    ConnectivityManager cm = (ConnectivityManager) appContext.getSystemService(Context.CONNECTIVITY_SERVICE);
                    NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
                    boolean isConnected = activeNetwork != null && activeNetwork.isConnected();
                    
                    if (!isConnected) {
                        Log.d(TAG, "❌ No network connection detected (Offline)");
                        lastSyncWasSuccessful = false;
                    } else {
                        Log.d(TAG, "🌐 Attempting NTP sync...");
                        TrueTime.build()
                                .withConnectionTimeout(5000)
                                .initialize();
                        
                        // Sync successful
                        lastSuccessfulSyncTime = System.currentTimeMillis();
                        lastSyncWasSuccessful = true; // Mark as online
                        prefs.edit().putLong("ntp_last_sync_time", lastSuccessfulSyncTime).apply();
                        
                        if (!isInitialized) {
                            Log.d(TAG, "✅ TrueTime initialized successfully - ONLINE");
                            isInitialized = true;
                            isInitializing = false;
                        } else {
                            Log.d(TAG, "✅ NTP synced at: " + new Date(lastSuccessfulSyncTime) + " - ONLINE");
                        }
                    }
                    
                } catch (Exception e) {
                    Log.w(TAG, "⚠️ NTP sync failed - OFFLINE: " + e.getMessage());
                    lastSyncWasSuccessful = false; // Mark as offline
                    isInitializing = false;
                }
                
                // Wait 30 seconds before next sync
                try {
                    Thread.sleep(30000);
                } catch (InterruptedException e) {
                    Log.e(TAG, "❌ Background sync interrupted");
                    break;
                }
            }
        }).start();
    }



    /**
     * Get current time from NTP if available, otherwise system time.
     * Used by other components that need current timestamp.
     */
    public static long getCurrentTime() {
        boolean ntpAvailable = TrueTime.isInitialized() && lastSyncWasSuccessful;
        
        if (ntpAvailable) {
            return TrueTime.now().getTime();
        }
        return System.currentTimeMillis();
    }

    /**
     * Check if NTP is currently available (last sync attempt was successful).
     */
    public static boolean isNTPAvailable() {
        return TrueTime.isInitialized() && lastSyncWasSuccessful;
    }

    /**
     * Check if a group lock has expired using trusted time.
     * Uses cached NTP time from background sync (updated every 30 seconds).
     * No blocking - instant response!
     * 
     * @param lockedUntil The timestamp when lock expires
     * @return LockStatus indicating if locked, unlocked, or needs verification
     */
    public static LockStatus checkLockStatus(long lockedUntil) {
        if (lockedUntil == 0) {
            // No lock set
            Log.d(TAG, "🔓 No lock set (lockedUntil = 0)");
            return new LockStatus(false, false, 0);
        }

        // Check if NTP is available (last sync attempt succeeded)
        boolean ntpAvailable = TrueTime.isInitialized() && lastSyncWasSuccessful;
        
        long currentTime;
        if (ntpAvailable) {
            // Use NTP time
            currentTime = TrueTime.now().getTime();
            Log.d(TAG, "⏰ Using NTP time (ONLINE): " + new Date(currentTime));
        } else {
            // Use system time (offline)
            currentTime = System.currentTimeMillis();
            Log.d(TAG, "📱 Using system time (OFFLINE): " + new Date(currentTime));
        }

        boolean isLocked = currentTime < lockedUntil;

        Log.d(TAG, String.format("🔒 Lock check: current=%d (%s), until=%d (%s), locked=%b, ntp=%b",
                currentTime, new Date(currentTime), lockedUntil, new Date(lockedUntil), isLocked, ntpAvailable));

        // If lock appears expired but we're offline, keep it locked and show warning
        if (!isLocked && !ntpAvailable) {
            long remainingMs = lockedUntil - currentTime;
            Log.d(TAG, "⚠️ Lock appears expired but offline - keeping locked for safety (remainingMs=" + remainingMs + ")");
            return new LockStatus(true, true, remainingMs); // Keep locked, show warning
        }

        // Normal case: Online or still locked
        Log.d(TAG, "✅ Normal lock status: isLocked=" + isLocked);
        return new LockStatus(isLocked, false, 0);
    }

    /**
     * Result of a lock status check.
     */
    public static class LockStatus {
        public final boolean isLocked;
        public final boolean needsOnlineVerification;
        public final long remainingTimeMs;

        public LockStatus(boolean isLocked, boolean needsOnlineVerification, long remainingTimeMs) {
            this.isLocked = isLocked;
            this.needsOnlineVerification = needsOnlineVerification;
            this.remainingTimeMs = remainingTimeMs;
        }

        /**
         * Get human-readable message for UI display.
         */
        public String getMessage() {
            if (needsOnlineVerification) {
                // remainingTimeMs is negative if local time suggests lock expired
                // Calculate absolute values for display
                long absRemainingMs = Math.abs(remainingTimeMs);
                long days = absRemainingMs / (1000 * 60 * 60 * 24);
                long hours = (absRemainingMs / (1000 * 60 * 60)) % 24;
                long minutes = (absRemainingMs / (1000 * 60)) % 60;
                
                String timeInfo;
                if (days > 0) {
                    timeInfo = String.format("Lock may have expired %d day%s ago (based on device time)", 
                        days, days > 1 ? "s" : "");
                } else if (hours > 0) {
                    timeInfo = String.format("Lock may have expired %d hour%s ago (based on device time)", 
                        hours, hours > 1 ? "s" : "");
                } else if (minutes > 0) {
                    timeInfo = String.format("Lock may have expired %d minute%s ago (based on device time)", 
                        minutes, minutes > 1 ? "s" : "");
                } else {
                    timeInfo = "Lock time recently expired (based on device time)";
                }
                
                return "Please connect to internet to unlock group.\n\n" + timeInfo + 
                       "\n\nConnect to internet for accurate time.";
            }
            return "";
        }
    }
}
