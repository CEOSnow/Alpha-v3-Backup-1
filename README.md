# 📱 Cleanphone - Focus on What Matters# Cleanphone - Android App Blocker



> *"This phone will help you live a happier and more focused life"*## 🌊 Über die App



A native Android app that helps users block distracting apps and websites with customizable rules.Cleanphone ist eine fokussierte Android-App, die dir hilft, ein glücklicheres und konzentrierteres Leben zu führen, indem sie Apps und Websites blockiert.



---## ✨ Features



## 🎯 Project Status- **Blockgroups erstellen**: Erstelle benutzerdefinierte Gruppen für verschiedene Kategorien

- **Flexible Regeln**: Setze Zeitlimits und Nutzungsbeschränkungen

| Component | Status | Description |- **Selbstverpflichtung**: Sperre Einstellungen für eine bestimmte Anzahl von Tagen

|-----------|--------|-------------|- **App-Blocker**: Wähle spezifische Apps zum Blockieren

| **UI/UX Design** | ✅ Complete | All screens designed and functional |- **Website-Blocker**: Blockiere ablenkende Websites

| **Web Prototype** | ✅ Complete | Fully working PWA in `web-app/` |

| **Native App Structure** | 🚧 In Progress | Java Activities & Layouts ready |## 📱 Vordefinierte Blockgruppen

| **App Blocking Logic** | ⏳ Planned | AccessibilityService implementation |

| **Website Blocking** | ⏳ Planned | VPN/DNS based blocking |1. **Everything except essential apps**

2. **Social Media**

---3. **Pornography**

4. **Social Media & Pornography**

## 🏗️ Project Structure

## 🚀 Installation & Build

```

Alpha v2/### Voraussetzungen

├── app/                          # Native Android App

│   ├── src/main/- Android Studio Arctic Fox oder neuer

│   │   ├── java/com/voidphone/cleanphone/  # Java Activities- Android SDK API Level 24+

│   │   ├── res/layout/           # XML Layouts- Gradle 8.0+

│   │   ├── res/drawable/         # Icons & Graphics

│   │   └── AndroidManifest.xml   # App Manifest### Build-Anleitung

│   └── build.gradle              # App Dependencies

│1. **Projekt in Android Studio öffnen**

├── web-app/                      # Web Prototype (Working!)   ```

│   ├── index.html                # Main HTML   File -> Open -> Alpha v2 Ordner auswählen

│   ├── app.js                    # JavaScript Logic   ```

│   └── style.css                 # Styling

│2. **Gradle Sync durchführen**

├── docs/                         # Documentation & Design Files   - Android Studio wird automatisch alle Dependencies laden

│   ├── *.png                     # UI Screenshots

│   └── Instructions kii.pdf      # Design Guidelines3. **App auf Emulator/Gerät ausführen**

│   - AVD Manager öffnen (Tools -> AVD Manager)

└── README.md                     # You are here!   - Virtuelles Gerät erstellen oder bestehendes auswählen

```   - Run-Button (grünes Dreieck) klicken



---### Über Terminal (PowerShell)



## 🚀 Quick Start```powershell

# Zum Projekt-Ordner navigieren

### **Option 1: Web Prototype (Fastest)**cd "c:\Users\noku\OneDrive\Desktop\Voidphone\Vs-Code Alpha\Alpha v2"



1. Start local server:# Gradle Build (Windows)

   ```powershell.\gradlew.bat build

   cd web-app

   python -m http.server 8000# App installieren und starten

   ```.\gradlew.bat installDebug

```

2. Open in Android Emulator browser:

   ```## 📐 Projekt-Struktur

   http://10.0.2.2:8000

   ``````

Alpha v2/

### **Option 2: Native Android App**├── app/

│   ├── src/

1. Open project in Android Studio│   │   └── main/

2. Sync Gradle│   │       ├── java/com/voidphone/cleanphone/

3. Create AVD (Pixel 7, API 34+)│   │       │   ├── WelcomeActivity.java

4. Run ▶️│   │       │   ├── TutorialActivity.java

│   │       │   ├── BlockgroupsActivity.java

See [SETUP_ANLEITUNG.md](SETUP_ANLEITUNG.md) for detailed instructions.│   │       │   └── GroupConfigActivity.java

│   │       ├── res/

---│   │       │   ├── layout/

│   │       │   ├── drawable/

## 🎨 Features│   │       │   ├── values/

│   │       │   └── mipmap/

### ✅ **Implemented (Web Prototype)**│   │       └── AndroidManifest.xml

- 🎨 Beautiful dark UI (Purple/Cyan theme)│   └── build.gradle

- 📱 4 Screens: Welcome, Tutorial, Blockgroups, Configuration├── gradle/

- ➕ Create custom blockgroups├── build.gradle

- 🔢 Set usage limits (times per day, minutes per session)└── settings.gradle

- 🔒 Lock settings for X days```

- 💾 Local storage persistence

- 📜 Scrollable group lists## 🎨 Design



### ⏳ **Planned (Native App)**- **Farbschema**: Dunkles Blau/Lila mit Cyan-Akzenten

- 📲 Display all installed apps- **Logo**: Wellen-Design (CLEANPHONE)

- 🚫 Actually block apps (AccessibilityService)- **UI-Stil**: Modern, minimalistisch, fokussiert

- 🌐 Block websites (VPN Service)

- ⏱️ Usage tracking & statistics## 🔧 Technologien

- 🔔 Notifications when limits reached

- 🏠 Custom home screen overlay- Java

- Android SDK

---- Material Design Components

- ConstraintLayout

## 🛠️ Tech Stack

## 📝 Hinweise

| Technology | Usage |

|-----------|-------|Die App ist aktuell in der UI-Phase. Die Blocker-Funktionalität (tatsächliches Blockieren von Apps/Websites) wird in der nächsten Phase implementiert.

| **Java** | Native Android Activities |

| **XML** | UI Layouts |## 🌟 Creator

| **Material Design** | UI Components |

| **HTML/CSS/JS** | Web Prototype |Mit Liebe entwickelt vom Cleanphone Founder 🌊

| **LocalStorage** | Web App Persistence |
| **Gradle** | Build System |

---

## 📋 Roadmap

### **Phase 1: UI/UX** ✅ DONE
- [x] Design all screens
- [x] Web prototype
- [x] Navigation flow
- [x] User input handling

### **Phase 2: Core Functionality** 🚧 CURRENT
- [ ] List installed apps (PackageManager)
- [ ] Basic app blocking (UsageStatsManager)
- [ ] Persistent storage (SharedPreferences/Room)
- [ ] Background service

### **Phase 3: Advanced Features** ⏳ NEXT
- [ ] AccessibilityService for blocking
- [ ] VPN Service for website blocking
- [ ] Admin permissions handling
- [ ] Lock mechanism (prevent uninstall)

### **Phase 4: Polish** ⏳ FUTURE
- [ ] Usage statistics & charts
- [ ] Motivational quotes
- [ ] Export/Import settings
- [ ] Multi-device sync (optional)

---

## 📱 Supported Devices

- **Minimum SDK:** Android 7.0 (API 24)
- **Target SDK:** Android 14 (API 34)
- **Tested On:** Samsung Galaxy A16 5G, Android Emulator

---

## 🤝 Development

### **Current Branch Structure**
- `main` - Stable releases
- `web-prototype` - Web app development
- `native-app` - Android native development

### **How to Contribute**
1. Test the web prototype
2. Report bugs or suggest features
3. Review code changes
4. Test on real devices

---

## 📄 License

Private project - All rights reserved.

---

## 💬 Contact

For questions or feedback, reach out to the development team.

---

**Built with 💙 by the Cleanphone Team**

*Making the world more focused, one phone at a time* 🌊
