package com.voidphone.cleanphone;

import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

public class AppLimitOverlayService extends Service {
    private static final String TAG = "AppLimitOverlayService";
    private WindowManager windowManager;
    private View overlayView;
    private Handler handler;

    @Override
    public void onCreate() {
        super.onCreate();
        Log.i(TAG, "🎯 App Limit Overlay Service created");
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        handler = new Handler(Looper.getMainLooper());
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.i(TAG, "🎯 onStartCommand called!");
        if (intent != null && intent.hasExtra("packageName")) {
            String packageName = intent.getStringExtra("packageName");
            int maxOpens = intent.getIntExtra("maxOpens", 0);
            int remaining = intent.getIntExtra("remaining", 0);
            
            Log.i(TAG, "🎯 Received: package=" + packageName + " remaining=" + remaining + " max=" + maxOpens);
            showLimitOverlay(packageName, maxOpens, remaining);
        } else {
            Log.e(TAG, "❌ Intent is null or missing packageName!");
        }
        return START_NOT_STICKY;
    }

    private void showLimitOverlay(String packageName, int maxOpens, int remaining) {
        // Remove existing overlay if any
        if (overlayView != null) {
            try {
                windowManager.removeView(overlayView);
            } catch (Exception e) {
                // Ignore if already removed
            }
        }

        // Create new overlay
        overlayView = LayoutInflater.from(this).inflate(R.layout.overlay_app_limit, null);

        // Get app name
        String appName = getAppName(packageName);
        if (appName == null) appName = packageName;

        // Set text
        TextView appNameView = overlayView.findViewById(R.id.app_name);
        TextView limitView = overlayView.findViewById(R.id.limit_info);

        appNameView.setText(appName);
        limitView.setText(remaining + " openings remaining");

        // Configure window parameters
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE |
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL |
            WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        );

        // Position in center of screen
        params.gravity = Gravity.CENTER;
        params.x = 0;
        params.y = 0;

        try {
            Log.i(TAG, "🎯 Attempting to add overlay view...");
            windowManager.addView(overlayView, params);
            Log.i(TAG, "✅ Overlay view added successfully!");
            Log.i(TAG, "🎯 Showing limit overlay for " + appName + ": " + remaining + " openings remaining");

            // Auto-hide after 3 seconds
            final String finalAppName = appName;
            handler.postDelayed(() -> {
                if (overlayView != null) {
                    try {
                        windowManager.removeView(overlayView);
                        overlayView = null;
                        Log.i(TAG, "🎯 Limit overlay hidden for " + finalAppName);
                    } catch (Exception e) {
                        Log.e(TAG, "Error removing overlay", e);
                    }
                }
            }, 3000);

        } catch (Exception e) {
            Log.e(TAG, "❌ ERROR showing overlay: " + e.getMessage(), e);
        }
    }

    private String getAppName(String packageName) {
        try {
            return getPackageManager().getApplicationLabel(
                getPackageManager().getApplicationInfo(packageName, 0)).toString();
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (overlayView != null) {
            try {
                windowManager.removeView(overlayView);
            } catch (Exception e) {
                // Ignore
            }
            overlayView = null;
        }
        Log.i(TAG, "🎯 App Limit Overlay Service destroyed");
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}