# 🚀 CLEANPHONE - EMULATOR SETUP & START ANLEITUNG

## ✅ Schritt 1: Android Studio öffnen

1. **Android Studio starten**
2. Wähle: **File → Open**
3. Navigiere zu:
   ```
   c:\Users\noku\OneDrive\Desktop\Voidphone\Vs-Code Alpha\Alpha v2
   ```
4. Klicke auf **OK**

## ⚙️ Schritt 2: Gradle Sync

1. Warte bis Android Studio das Projekt geladen hat
2. Wenn Gradle Sync startet → Warte bis es fertig ist (siehe Statusleiste unten)
3. Falls Fehler auftreten:
   - Klicke auf **File → Sync Project with Gradle Files**

## 📱 Schritt 3: Virtuelles Gerät (AVD) erstellen

### Option A: Über AVD Manager (Empfohlen)

1. Klicke auf das **Device Manager** Icon (Handy-Symbol) in der Toolbar
   - Oder: **Tools → Device Manager**

2. Klicke auf **Create Device**

3. **Hardware auswählen:**
   - Wähle **Phone** Kategorie
   - Empfohlen: **Pixel 7** oder **Pixel 6**
   - Klicke **Next**

4. **System Image auswählen:**
   - Tab: **Recommended**
   - Wähle: **API Level 34** (UpsideDownCake) oder **API Level 33** (Tiramisu)
   - Falls noch nicht heruntergeladen: Klicke auf **Download** neben dem System Image
   - Warte bis Download fertig ist
   - Klicke **Next**

5. **AVD verifizieren:**
   - Name: Kann so bleiben (z.B. "Pixel 7 API 34")
   - Klicke **Finish**

### Option B: Physisches Android-Gerät verwenden

1. **USB-Debugging aktivieren:**
   - Öffne Einstellungen auf deinem Android-Handy
   - Gehe zu: **Über das Telefon**
   - Tippe 7x auf **Build-Nummer** → Developer Options aktiviert
   - Zurück zu Einstellungen → **Entwickleroptionen**
   - Aktiviere **USB-Debugging**

2. **Gerät verbinden:**
   - Verbinde dein Handy per USB mit dem PC
   - Erlaube USB-Debugging wenn gefragt
   - Gerät sollte nun in Android Studio erscheinen

## ▶️ Schritt 4: App starten

1. **Target Device auswählen:**
   - Oben in der Toolbar siehst du ein Dropdown-Menü
   - Wähle dein erstelltes AVD oder verbundenes Gerät

2. **Run Button klicken:**
   - Klicke auf den grünen **Play/Run Button** (▶️) in der Toolbar
   - Oder drücke: **Shift + F10**

3. **Warten:**
   - Emulator startet (kann beim ersten Mal 1-3 Minuten dauern)
   - App wird gebaut und installiert
   - App startet automatisch!

## 🎉 Fertig!

Die Cleanphone App sollte jetzt auf dem Emulator laufen!

Du siehst:
1. ✅ **Welcome Screen** - "Dear Friend" Nachricht mit Cleanphone Logo
2. ✅ **Tutorial Screen** - 3 Schritte erklärt
3. ✅ **Blockgroups Screen** - Liste der Gruppen
4. ✅ **Group Config Screen** - Apps/Websites hinzufügen, Regeln setzen

---

## 🔧 Troubleshooting

### Problem: Gradle Build Failed

**Lösung:**
```powershell
# Im Terminal (in VS Code oder PowerShell):
cd "c:\Users\noku\OneDrive\Desktop\Voidphone\Vs-Code Alpha\Alpha v2"
.\gradlew.bat clean build
```

### Problem: Emulator startet nicht

**Lösung:**
1. Stelle sicher, dass Virtualisierung im BIOS aktiviert ist
2. Intel HAXM oder Hyper-V muss installiert sein
3. Starte Android Studio neu

### Problem: "SDK not found"

**Lösung:**
1. **File → Project Structure**
2. Unter **SDK Location** → Android SDK Path überprüfen
3. Standard ist: `C:\Users\<username>\AppData\Local\Android\Sdk`

### Problem: App stürzt sofort ab

**Lösung:**
1. Überprüfe Logcat (unten in Android Studio)
2. Stelle sicher, dass minSDK 24 (Android 7.0) oder höher ist

---

## 📊 Was funktioniert (Phase 1 - UI):

✅ Alle 4 Screens sind vollständig implementiert
✅ Navigation zwischen Screens funktioniert
✅ Design entspricht den Screenshots
✅ Dialogs für App/Website-Auswahl
✅ Input-Felder für Regeln

## 🚧 Was noch kommt (Phase 2 - Funktionalität):

⏳ Tatsächliches Blockieren von Apps
⏳ Website-Blocking (DNS/VPN)
⏳ Zeitlimit-Enforcement
⏳ Settings-Lock Mechanismus
⏳ Persistent Storage (Datenbank)
⏳ Background Service für Monitoring

---

**Viel Erfolg! 🌊**

Bei Fragen oder Problemen, lass es mich wissen!
