# 📱 Cleanphone - OEM System Blocker

> *"This phone will help you live a happier and more focused life"*

**Cleanphone** is not just an app; it is a **System-Level Digital Wellbeing Tool** designed for OEM integration. It uses advanced Android privileges (Root/System) to enforce strict app and website blocking that cannot be easily bypassed.

---

## ✨ Key Features

### 🛡️ Unbreakable App Blocking
- **PID-Based Detection**: Distinguishes between "Fresh Starts" (opening an app) and "Resumes" (switching back).
- **Strict Enforcement**: Uses `am force-stop` at the system level to kill apps immediately when limits are reached.
- **Direct Boot Support**: Protection starts **immediately** when the phone turns on, even before you enter your PIN.

### 🌐 Advanced Website Blocking
- **DNS Sinkhole**: Blocks websites at the system level (`/etc/hosts`).
- **Smart Variations**: Automatically blocks `www.`, `m.`, `touch.`, `api.`, and country codes (`de.`, `fr.`) for any domain.
- **IPv6 Support**: Blocks both IPv4 and IPv6 traffic to prevent leaks.
- **Anti-Bypass**: Automatically disables "Private DNS" (DoT) and kills browsers to flush their cache.

### 🔒 Secure Locking
- **Time-Based Locks**: Lock your settings for days or weeks.
- **Offline Protection**: Prevents "offline hacks" where users turn off Wi-Fi to bypass time checks.
- **NTP Verification**: Uses Network Time Protocol to prevent changing the system clock to cheat.

---

## 🚀 Installation & Setup

### Prerequisites
- **Rooted Android Device** (Required for current prototype phase)
- **Android 10+** (API Level 29+)
- **Magisk / KernelSU** (Recommended for global mount namespace support)

### Build & Install
```powershell
# 1. Navigate to project folder
cd "c:\Users\noku\OneDrive\Desktop\Voidphone\Vs-Code Alpha\Alpha v2 Backup"

# 2. Build and Install (Debug)
.\gradlew.bat installDebug
```

---

## 🏗️ Architecture

### Core Components
| Component | Description |
|-----------|-------------|
| **AppGuardian** | Background service that monitors usage and enforces app limits. |
| **WebsiteBlocker** | Manages system hosts file, mounts, and DNS flushing. |
| **AppLimitManager** | Handles storage and logic for usage limits (Device Protected). |
| **RootChecker** | Interface for executing shell commands with `su`. |

### Storage Strategy
- **Device Protected Storage**: Critical settings are stored here so they are accessible before the user unlocks the device (Direct Boot).
- **SharedPreferences**: Used for lightweight, fast access to block rules.

---

## 📋 Project Status (Phase 4)

We are currently in **Phase 4: OEM Integration**.

- ✅ **App Blocking**: Complete & Stable.
- ✅ **Website Blocking**: Implemented (Hosts File method).
- ✅ **Direct Boot**: Complete.
- 🚧 **OEM Transition**: Preparing to replace Root commands with System APIs (`DevicePolicyManager`).

See [TODO.md](TODO.md) for the detailed roadmap.

---

## ⚠️ Technical Notes

- **Root Access**: This app currently requires Root to function. It modifies `/system/etc/hosts` and uses `am force-stop`.
- **Private DNS**: The app will automatically disable "Private DNS" in Android settings to ensure the hosts file is respected.
- **Browser Killing**: When updating website blocks, all major browsers (Chrome, Firefox, Samsung Internet) are force-stopped to clear their DNS cache.

---

**Built with 💙 by the Cleanphone Team**
*Making the world more focused, one phone at a time* 🌊
