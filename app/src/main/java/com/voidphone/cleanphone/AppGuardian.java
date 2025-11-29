package com.voidphone.cleanphone;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.app.usage.UsageEvents;
import android.app.usage.UsageStatsManager;
import android.content.Intent;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;
import java.util.HashMap;
import java.util.Map;

/**
 * APP GUARDIAN - Simple & Reliable
 * 
 * Uses UsageStatsManager to detect app launches.
 * No logcat, no accessibility service, just simple polling.
 */
public class AppGuardian extends Service {
    private static final String TAG = "AppGuardian";
    private static final int CHECK_INTERVAL = 500; // Check every 0.5 seconds for faster response
    private static final int NOTIFICATION_ID = 1337;
    private static final String CHANNEL_ID = "cleanphone_guardian";
    private static final long BLOCK_DEBOUNCE_MS = 2000; // Max 1 block per 2 seconds per app
    
    private static AppGuardian instance;

    private UsageStatsManager usageStatsManager;
    private AppLimitManager limitManager;
    private Handler handler;
    private String lastForegroundApp = null;
    private String launcherPackageName = null;
    private long lastCheckTime = 0;
    
    // Aggressive polling mode for boot
    private boolean isAggressiveMode = false;
    private int aggressiveChecksCount = 0;
    private static final int AGGRESSIVE_CHECK_INTERVAL = 200; // 200ms
    private static final int MAX_AGGRESSIVE_CHECKS = 300; // Run aggressively for ~1 minute (300 * 200ms = 60s)
    private final Map<String, Runnable> activeLimitRunnables = new HashMap<>();
    
    // Debouncing: Track last block time per app
    private final Map<String, Long> lastBlockTime = new HashMap<>();
    
    // PID Tracking: Track last known PID for each app to detect fresh starts
    private final Map<String, Integer> lastKnownPids = new HashMap<>();

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;
        
        startForegroundService();
        
        usageStatsManager = (UsageStatsManager) getSystemService(USAGE_STATS_SERVICE);
        handler = new Handler(Looper.getMainLooper());
        
        // Direct Boot: Initialize immediately using Device Protected Storage
        // No need to wait for user unlock anymore
        initLimitManager();
        
        // Detect Launcher Package
        detectLauncherPackage();
    }

    private void detectLauncherPackage() {
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_HOME);
        android.content.pm.ResolveInfo resolveInfo = getPackageManager().resolveActivity(intent, android.content.pm.PackageManager.MATCH_DEFAULT_ONLY);
        if (resolveInfo != null && resolveInfo.activityInfo != null) {
            launcherPackageName = resolveInfo.activityInfo.packageName;
            Log.i(TAG, "🏠 Launcher detected: " + launcherPackageName);
        }
    }

    private void initLimitManager() {
        if (limitManager == null) {
            limitManager = new AppLimitManager(this);
            lastCheckTime = System.currentTimeMillis();
            Log.i(TAG, "🛡️ APP GUARDIAN STARTED (FOREGROUND)");
            
            // Start in aggressive mode on boot
            isAggressiveMode = true;
            aggressiveChecksCount = 0;
            startMonitoring();
        }
    }
    
    private void startForegroundService() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                CHANNEL_ID,
                "Cleanphone Protection",
                NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("Monitoring app usage");
            NotificationManager manager = getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
        
        Notification.Builder builder = (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) ?
            new Notification.Builder(this, CHANNEL_ID) :
            new Notification.Builder(this);
        
        Notification notification = builder
            .setContentTitle("Cleanphone Active")
            .setContentText("Protecting your screen time")
            .setSmallIcon(android.R.drawable.ic_lock_idle_lock)
            .build();

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIFICATION_ID, notification, 
                android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE);
        } else {
            startForeground(NOTIFICATION_ID, notification);
        }
    }

    private void startMonitoring() {
        handler.post(new Runnable() {
            @Override
            public void run() {
                checkForegroundApp();
                
                long delay = CHECK_INTERVAL;
                if (isAggressiveMode) {
                    delay = AGGRESSIVE_CHECK_INTERVAL;
                    aggressiveChecksCount++;
                    if (aggressiveChecksCount > MAX_AGGRESSIVE_CHECKS) {
                        isAggressiveMode = false;
                        Log.i(TAG, "🐢 Switching to normal polling mode");
                    }
                }
                
                handler.postDelayed(this, delay);
            }
        });
    }

    private void checkForegroundApp() {
        String currentApp = getForegroundApp();
        
        if (currentApp != null && !currentApp.equals(lastForegroundApp)) {
            Log.d(TAG, "📱 NEW APP DETECTED: " + currentApp);
            
            handleAppLaunch(currentApp);
            lastForegroundApp = currentApp;
        }
    }

    private String getForegroundApp() {
        long now = System.currentTimeMillis();
        UsageEvents events = usageStatsManager.queryEvents(lastCheckTime, now);
        lastCheckTime = now;
        
        String foreground = null;
        UsageEvents.Event event = new UsageEvents.Event();
        
        while (events.hasNextEvent()) {
            events.getNextEvent(event);
            if (event.getEventType() == UsageEvents.Event.MOVE_TO_FOREGROUND) {
                foreground = event.getPackageName();
            }
        }
        return foreground;
    }

    private void handleAppLaunch(String packageName) {
        if (limitManager == null) return; // Not initialized yet

        AppLimitManager.AppLimits limits = limitManager.getAppLimits(packageName);
        
        if (limits == null) {
            return;
        }
        
        // PID Check: Only count if it's a fresh process (new PID)
        int currentPid = getPidForPackage(packageName);
        Integer lastPid = lastKnownPids.get(packageName);
        boolean isFreshStart = false;

        if (currentPid != -1) {
            if (lastPid == null || currentPid != lastPid) {
                Log.i(TAG, "🌱 Fresh start detected for " + packageName + " (PID: " + currentPid + ")");
                lastKnownPids.put(packageName, currentPid);
                isFreshStart = true;
            } else {
                // Check if we came from Launcher - if so, treat as new open even if PID is same
                // This handles "Sticky" apps like Instagram that keep process alive
                if (lastForegroundApp != null && launcherPackageName != null && lastForegroundApp.equals(launcherPackageName)) {
                    Log.i(TAG, "🏠 App opened from Launcher -> Treating as Fresh Start (PID: " + currentPid + ")");
                    isFreshStart = true;
                } else {
                    Log.d(TAG, "🔄 Resume detected for " + packageName + " (PID: " + currentPid + " unchanged)");
                }
            }
        } else {
            // Fallback if we can't get PID (shouldn't happen with root)
            Log.w(TAG, "⚠️ Could not get PID for " + packageName + ", assuming fresh start");
            isFreshStart = true;
        }

        if (isFreshStart) {
            if (limitManager.shouldBlockApp(packageName)) {
                Log.i(TAG, "🔴 " + packageName + " LIMIT REACHED - BLOCKING!");
                blockApp(packageName);
                return;
            }

            limitManager.recordAppOpen(packageName);
            
            if (limits.maxMinutesPerOpening > 0) {
                startTimeLimit(packageName, limits.maxMinutesPerOpening);
            }
        } else {
            Log.d(TAG, "🔄 Resuming " + packageName + " (Session valid)");
        }

        int remaining = limitManager.getRemainingOpens(packageName);
        
        if (remaining >= 0) {
            showRemainingOpensOverlay(packageName, remaining, limits.maxOpensPerDay);
        }
    }

    /**
     * Get PID for a package using root command
     */
    private int getPidForPackage(String packageName) {
        try {
            // Use pidof to get the PID of the package
            String output = RootChecker.executeRootCommandWithOutput("pidof " + packageName);
            if (output != null && !output.isEmpty()) {
                // pidof might return multiple PIDs separated by space, take the first one
                String[] pids = output.split("\\s+");
                if (pids.length > 0) {
                    return Integer.parseInt(pids[0]);
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error getting PID for " + packageName, e);
        }
        return -1;
    }

    private void showRemainingOpensOverlay(String packageName, int remaining, int maxOpens) {
        Intent overlayIntent = new Intent(this, AppLimitOverlayService.class);
        overlayIntent.putExtra("packageName", packageName);
        overlayIntent.putExtra("remaining", remaining);
        overlayIntent.putExtra("maxOpens", maxOpens);
        startService(overlayIntent);
    }

    private void blockApp(String packageName) {
        // Removed debounce to ensure immediate and persistent blocking
        // If the user tries to open it again immediately, we must kill it again immediately.
        
        Log.i(TAG, "💀 BLOCKING: " + packageName);
        
        // Immediate block
        RootChecker.executeRootCommand("am force-stop " + packageName);
        lastBlockTime.put(packageName, System.currentTimeMillis());
        
        // Delayed block to prevent spamming/ensure it dies
        handler.postDelayed(() -> {
            // Only run delayed block if it's still the foreground app or we want to be sure
            // But checking foreground here might be tricky if we are on a background thread or if state changed
            // Just firing it is safer for enforcement
            RootChecker.executeRootCommand("am force-stop " + packageName);
        }, 4000);
    }

    private void startTimeLimit(String packageName, int minutes) {
        if (activeLimitRunnables.containsKey(packageName)) {
            handler.removeCallbacks(activeLimitRunnables.get(packageName));
        }
        
        Runnable limitRunnable = () -> {
            Log.i(TAG, "⏰ TIME LIMIT EXPIRED for " + packageName);
            RootChecker.executeRootCommand("am force-stop " + packageName);
            
            // Only go to home if the expired app is currently visible
            if (packageName.equals(lastForegroundApp)) {
                Intent homeIntent = new Intent(Intent.ACTION_MAIN);
                homeIntent.addCategory(Intent.CATEGORY_HOME);
                homeIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(homeIntent);
            }
            
            activeLimitRunnables.remove(packageName);
        };
        
        activeLimitRunnables.put(packageName, limitRunnable);
        handler.postDelayed(limitRunnable, minutes * 60 * 1000L);
        
        Log.i(TAG, "⏱️ Timer started: " + minutes + " min for " + packageName);
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        // Ensure monitoring is active even if service was restarted
        if (handler == null) {
            handler = new Handler(Looper.getMainLooper());
            startMonitoring();
        }
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        instance = null;
        handler.removeCallbacksAndMessages(null);
        activeLimitRunnables.clear();
        Log.i(TAG, "🛑 APP GUARDIAN STOPPED");
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    public static void reload() {
        if (instance != null) {
            instance.performReload();
        }
    }

    private void performReload() {
        Log.d(TAG, "🔄 Reloading AppGuardian settings...");
        // Clear all active timers - if limits were removed, we shouldn't kill apps
        // If limits still exist, they will be re-applied on next app open detection
        for (Runnable r : activeLimitRunnables.values()) {
            handler.removeCallbacks(r);
        }
        activeLimitRunnables.clear();
        
        // Clear state to force re-evaluation of all apps
        // This ensures that if an app was running and limits changed, it gets re-checked
        lastKnownPids.clear();
        lastForegroundApp = null; 
        
        // Force immediate check
        checkForegroundApp();
    }
}
