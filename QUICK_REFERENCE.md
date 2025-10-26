# 🚀 Quick Reference - Common Commands

Quick commands for Cleanphone development.

---

## 🌐 Web App

### Start Local Server
```powershell
cd web-app
python -m http.server 8000
```

### Access in Emulator
```
http://10.0.2.2:8000
```

### Clear Browser Cache
- Close and reopen browser in emulator
- Or increment version params in `index.html`

---

## 📱 Native Android App

### Build APK (Debug)
```powershell
.\gradlew.bat assembleDebug
```

### Install on Device/Emulator
```powershell
.\gradlew.bat installDebug
```

### Clean Build
```powershell
.\gradlew.bat clean
.\gradlew.bat build
```

### Run Tests
```powershell
.\gradlew.bat test
```

---

## 🛠️ Project Management

### Check Project Structure
```powershell
tree /F /A
```

### Find Files
```powershell
Get-ChildItem -Recurse -Filter "*.java"
```

### Line Count (PowerShell)
```powershell
Get-ChildItem -Recurse -Include *.java,*.xml | 
    Get-Content | 
    Measure-Object -Line
```

---

## 📝 Git Commands (Future)

### Initial Setup
```bash
git init
git add .
git commit -m "Initial commit"
```

### Daily Workflow
```bash
git status
git add .
git commit -m "feat: your message"
git push
```

### Branch Management
```bash
git checkout -b feature-name
git merge main
```

---

## 🐛 Debugging

### Android Logcat
```powershell
adb logcat -s "Cleanphone"
```

### Check Connected Devices
```powershell
adb devices
```

### Clear App Data
```powershell
adb shell pm clear com.voidphone.cleanphone
```

### Screenshot
```powershell
adb shell screencap -p /sdcard/screen.png
adb pull /sdcard/screen.png
```

---

## 📦 Dependencies

### Update Gradle Wrapper
```powershell
.\gradlew.bat wrapper --gradle-version=8.0
```

### List Dependencies
```powershell
.\gradlew.bat dependencies
```

---

## 🔍 Code Search

### Find TODO comments
```powershell
Get-ChildItem -Recurse -Include *.java,*.xml | 
    Select-String "TODO"
```

### Find specific text
```powershell
Get-ChildItem -Recurse | 
    Select-String "searchterm"
```

---

## 📊 Stats

### Count Files by Type
```powershell
Get-ChildItem -Recurse | 
    Group-Object Extension | 
    Sort-Object Count -Descending
```

### Project Size
```powershell
Get-ChildItem -Recurse | 
    Measure-Object -Property Length -Sum | 
    Select-Object @{Name="Size(MB)"; Expression={[math]::Round($_.Sum / 1MB, 2)}}
```

---

## 🎯 Quick File Paths

### Important Files
- Main README: `README.md`
- Setup Guide: `SETUP_ANLEITUNG.md`
- Todo List: `TODO.md`
- Project Status: `PROJECT_STATUS.md`
- Changelog: `CHANGELOG.md`

### Key Directories
- Java Source: `app/src/main/java/com/voidphone/cleanphone/`
- Layouts: `app/src/main/res/layout/`
- Drawables: `app/src/main/res/drawable/`
- Web App: `web-app/`
- Documentation: `docs/`

---

## 💡 Pro Tips

### Fast Iteration (Web)
1. Keep server running
2. Edit files
3. Reload browser (or increment version)
4. Repeat!

### Fast Iteration (Native)
1. Use Android Studio
2. Enable Instant Run
3. Hot reload after small changes

### Productivity
- Keep TODO.md open
- Update CHANGELOG.md after features
- Commit often (when using git)
- Test on real device early

---

**Bookmark this file for quick access! 📌**
