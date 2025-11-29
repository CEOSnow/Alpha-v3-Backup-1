package com.voidphone.cleanphone;

import android.util.Log;
import java.io.DataOutputStream;
import java.io.File;

public class RootChecker {
    private static final String TAG = "RootChecker";
    private static Boolean isRootedCache = null;

    /**
     * Check if device has root access
     */
    public static boolean isRooted() {
        if (isRootedCache != null) {
            return isRootedCache;
        }

        // Method 1: Check for su binary
        String[] paths = {
            "/system/app/Superuser.apk",
            "/sbin/su",
            "/system/bin/su",
            "/system/xbin/su",
            "/data/local/xbin/su",
            "/data/local/bin/su",
            "/system/sd/xbin/su",
            "/system/bin/failsafe/su",
            "/data/local/su",
            "/su/bin/su"
        };
        
        for (String path : paths) {
            if (new File(path).exists()) {
                Log.e(TAG, "🔓 Root detected: " + path);
                return true;
            }
        }

        // Method 2: Try to execute su
        try {
            Process process = Runtime.getRuntime().exec("su -c id");
            process.waitFor();
            if (process.exitValue() == 0) {
                Log.e(TAG, "🔓 Root detected via su execution");
                isRootedCache = true;
                return true;
            }
        } catch (Exception e) {
            // No root
        }

        Log.e(TAG, "❌ No root access detected");
        isRootedCache = false;
        return false;
    }

    /**
     * Execute a command with root privileges and return the output
     */
    public static String executeRootCommandWithOutput(String command) {
        try {
            Process process = Runtime.getRuntime().exec("su");
            DataOutputStream os = new DataOutputStream(process.getOutputStream());
            
            os.writeBytes(command + "\n");
            os.writeBytes("exit\n");
            os.flush();
            os.close();

            java.io.BufferedReader reader = new java.io.BufferedReader(
                new java.io.InputStreamReader(process.getInputStream()));
            StringBuilder output = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                output.append(line).append("\n");
            }
            
            process.waitFor();
            
            if (process.exitValue() == 0) {
                return output.toString().trim();
            } else {
                return null;
            }
        } catch (Exception e) {
            Log.e(TAG, "❌ Root command error: " + command, e);
            return null;
        }
    }

    /**
     * Execute a command with root privileges
     * Returns command output or null on failure
     */
    public static String executeRootCommand(String command) {
        try {
            Process process = Runtime.getRuntime().exec("su");
            DataOutputStream os = new DataOutputStream(process.getOutputStream());
            
            os.writeBytes(command + "\n");
            os.writeBytes("exit\n");
            os.flush();
            os.close();

            process.waitFor();
            
            if (process.exitValue() == 0) {
                Log.e(TAG, "✅ Root command executed: " + command);
                return "success";
            } else {
                Log.e(TAG, "❌ Root command failed: " + command);
                return null;
            }
        } catch (Exception e) {
            Log.e(TAG, "❌ Root command error: " + command, e);
            return null;
        }
    }
}
