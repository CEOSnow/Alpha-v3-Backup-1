# Cleanphone - OEM Integration & Permission Requirements

**Target App:** `com.voidphone.cleanphone`
**Target Android Version:** Android 14+ (API 34+)

## Executive Summary for OEM Integration Team

The "Cleanphone" application is a critical system component designed to manage digital wellbeing by enforcing app usage limits. To function correctly without user intervention or root access, it must be integrated as a **Privileged System App** with specific signature-level permissions and configuration overrides.

---

## 1. Installation Location & Type

*   **Path:** `/system/priv-app/Cleanphone/`
*   **Type:** Privileged System App (Uninstalls/Disabling must be blocked)
*   **Persistence:** The app manifest declares `android:persistent="true"`. The OS kernel must respect this flag to ensure the app process is started at boot and kept alive permanently.

---

## 2. Critical Signature Permissions (Must be granted)

The following permissions are critical for the core functionality (blocking apps) and must be granted to the app via the system signature or priv-app whitelist:

| Permission | Purpose | Criticality |
| :--- | :--- | :--- |
| `android.permission.FORCE_STOP_PACKAGES` | Allows Cleanphone to terminate other apps when time limits are reached. **Replaces the need for Root access.** | **CRITICAL** |
| `android.permission.REAL_GET_TASKS` | (Optional) Improves accuracy of foreground app detection. | HIGH |
| `android.permission.MANAGE_USERS` | (Optional) Required if multi-user support is planned. | MEDIUM |

---

## 3. Pre-Granted Runtime & Special Permissions

These permissions must be pre-granted in the ROM configuration (e.g., `default-permissions.xml`) so the user is never prompted:

### 3.1 Special App Ops
*   **Usage Access:** `android.permission.PACKAGE_USAGE_STATS`
    *   AppOp: `OP_GET_USAGE_STATS` -> **ALLOW**
*   **Display Over Other Apps:** `android.permission.SYSTEM_ALERT_WINDOW`
    *   AppOp: `OP_SYSTEM_ALERT_WINDOW` -> **ALLOW**

### 3.2 Standard Runtime Permissions
*   `android.permission.POST_NOTIFICATIONS` -> **GRANTED**

---

## 4. System Configuration Requirements

### 4.1 Battery Optimization Whitelist (Doze Mode)
The package `com.voidphone.cleanphone` **MUST** be added to the system's power save whitelist to prevent it from being suspended or killed by the OS.
*   **Action:** Add to `sysconfig` whitelist (device idle whitelist).

### 4.2 Autostart & Memory Management
*   Ensure the app is excluded from any OEM-specific "Memory Cleaners", "App Killers", or "Battery Savers".
*   Ensure the app is allowed to auto-start on boot (`BOOT_COMPLETED` and `LOCKED_BOOT_COMPLETED`).

---

## 5. Verification Checklist for QA

1.  [ ] **Persistence:** Reboot the device. Does `com.voidphone.cleanphone` start automatically before unlock?
2.  [ ] **Unkillable:** Can the app be force-stopped by the user in Settings? (Should be NO or auto-restart).
3.  [ ] **Blocking:** Open a restricted app. Does Cleanphone close it immediately? (Verifies `FORCE_STOP_PACKAGES`).
4.  [ ] **Permissions:** Check `App Info`. Are "Usage Access" and "Display over other apps" allowed by default?

---

## 6. Technical Reference (ADB Commands for Testing)

If testing on a non-final ROM, these commands simulate the required state:

```bash
# 1. Grant Special Permissions
adb shell pm grant com.voidphone.cleanphone android.permission.SYSTEM_ALERT_WINDOW
adb shell appops set com.voidphone.cleanphone GET_USAGE_STATS allow

# 2. Whitelist from Battery Optimization
adb shell dumpsys deviceidle whitelist +com.voidphone.cleanphone

# 3. Verify Permissions
adb shell dumpsys package com.voidphone.cleanphone | grep permission
```

**Note:** The `FORCE_STOP_PACKAGES` permission cannot be simulated via ADB on non-rooted production builds; it requires the app to be in `/system/priv-app/`.

---

**Contact:** Development Team
**Last Updated:** November 2025
