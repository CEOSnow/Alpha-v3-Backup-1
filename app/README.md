# 📱 Cleanphone Native Android App

## ✅ What's Ready

### **Features Implemented:**
- ✅ 4 Beautiful Screens (Welcome, Tutorial, Blockgroups, Config)
- ✅ Display ALL installed apps (PackageManager)
- ✅ Select apps to block per group
- ✅ Set usage limits (times/day, minutes/session)
- ✅ Lock settings for X days
- ✅ Persistent storage (SharedPreferences + Gson)
- ✅ Custom blockgroup creation
- ✅ Material Design dark theme

### **Code Structure:**
```
com.voidphone.cleanphone/
├── Activities (4)
│   ├── WelcomeActivity.java      ✅
│   ├── TutorialActivity.java     ✅
│   ├── BlockgroupsActivity.java  ✅
│   └── GroupConfigActivity.java  ✅
│
├── models/
│   ├── Blockgroup.java           ✅ NEW!
│   └── AppInfo.java              ✅ NEW!
│
└── utils/
    └── PreferencesManager.java   ✅ NEW!
```

---

## 🚀 How to Build & Run

### **Requirements:**
- Android Studio (latest version)
- Android SDK API 24+ (Android 7.0+)
- Java 8+

### **Steps:**

1. **Open Project**
   ```
   File → Open → Select "Alpha v2" folder
   ```

2. **Gradle Sync**
   - Wait for Android Studio to sync
   - If errors: `Build → Clean Project` then `Build → Rebuild Project`

3. **Create/Start Emulator**
   - Tools → Device Manager
   - Create Virtual Device (Pixel 7, API 34 recommended)
   - Start Emulator

4. **Run App**
   - Click green ▶️ button
   - Or: `Shift + F10`

---

## 📦 Dependencies

```gradle
implementation 'androidx.appcompat:appcompat:1.6.1'
implementation 'com.google.android.material:material:1.10.0'
implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
implementation 'androidx.cardview:cardview:1.0.0'
implementation 'androidx.recyclerview:recyclerview:1.3.2'
implementation 'com.google.code.gson:gson:2.10.1'  // ← NEW!
```

---

## 🎨 Key Features

### **1. App Selection**
- Uses `PackageManager` to query all installed apps
- Filters out system apps
- Shows app name & icon
- Multi-select with checkboxes
- Saves selections per blockgroup

### **2. Persistent Storage**
- `PreferencesManager` class handles all storage
- Uses `SharedPreferences` + Gson for JSON serialization
- Saves:
  - Blockgroup settings (times, minutes, lock days)
  - Selected app packages per group
  - Custom group names

### **3. Settings Lock**
- User sets lock period (X days)
- Cannot change settings for that period
- Encourages self-discipline

---

## 🔧 Technical Details

### **Permissions Required:**
```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.QUERY_ALL_PACKAGES" />
```

### **Minimum SDK:** API 24 (Android 7.0)
### **Target SDK:** API 34 (Android 14)

---

## ⏳ Not Yet Implemented

### **Phase 3 - Actual Blocking:**
- [ ] AccessibilityService to detect app launches
- [ ] Force close blocked apps
- [ ] Show motivational overlay
- [ ] Usage statistics tracking
- [ ] Background service

### **Phase 4 - Website Blocking:**
- [ ] VPN Service implementation
- [ ] DNS filtering
- [ ] Browser integration

---

## 🐛 Known Issues

1. **Gradle Wrapper:** JAR file missing - use Android Studio for now
2. **No Real Blocking Yet:** This is UI + storage only, blocking logic comes next

---

## 📚 Code Examples

### **Loading Blockgroup Settings:**
```java
PreferencesManager prefsManager = new PreferencesManager(context);
Blockgroup blockgroup = prefsManager.loadBlockgroup("Social Media");

int times = blockgroup.getTimesPerDay();
int minutes = blockgroup.getMinutesPerSession();
int lockDays = blockgroup.getLockDays();
```

### **Saving Blocked Apps:**
```java
Set<String> packageNames = new HashSet<>();
packageNames.add("com.instagram.android");
packageNames.add("com.whatsapp");

prefsManager.saveBlockedApps("Social Media", packageNames);
```

### **Getting Installed Apps:**
```java
PackageManager pm = getPackageManager();
List<ApplicationInfo> apps = pm.getInstalledApplications(0);

for (ApplicationInfo app : apps) {
    if ((app.flags & ApplicationInfo.FLAG_SYSTEM) == 0) {
        String name = app.loadLabel(pm).toString();
        String packageName = app.packageName;
        Drawable icon = app.loadIcon(pm);
        // Use app info...
    }
}
```

---

## 🚀 Next Steps

1. **Build & Test** this version
2. **Implement AccessibilityService** for blocking
3. **Add Background Service** for monitoring
4. **Implement VPN Service** for website blocking
5. **Polish UI** with animations
6. **Add usage statistics**

---

**Ready to build! 🎉**

See [TODO.md](../TODO.md) for full roadmap.
