# 📋 Step-by-Step Plan: Intelligente App-Limits implementieren

**Datum:** October 19, 2025  
**Ziel:** Regeln wie "3x pro Tag öffnen" tatsächlich durchsetzen  
**Scope:** UsageStats API + Limit-Tracking + Zeitbasierte Resets

---

## 🎯 **Übersicht der Funktionalität**

### **Was implementiert wird:**
- **Öffnungs-Limits:** App erlaubt X Öffnungen pro Zeitraum, dann blockiert
- **Zeitbasierte Resets:** Limits täglich/stündlich zurücksetzen
- **Intelligente Blockierung:** Vergleicht aktuelle Nutzung mit eingestellten Limits
- **Fallback:** Wenn Limits nicht verfügbar, normale Blockierung

### **User-Flow:**
1. User setzt Regel: "Instagram 3x pro Tag"
2. Tag 1: Öffnung 1,2,3 → erlaubt
3. Öffnung 4+ → Blockiert mit Overlay
4. Nächster Tag: Zähler = 0 → wieder 3 Öffnungen

---

## 🛠️ **Technische Architektur**

### **APIs & Permissions:**
- **UsageStatsManager:** System-API für App-Nutzungsdaten
- **Permission:** `android.permission.PACKAGE_USAGE_STATS`
- **Settings Intent:** Führt User zu Usage-Stats-Berechtigung

### **Datenmodell:**
```java
// Pro App gespeicherte Limits
class AppLimits {
    String packageName;
    int maxOpensPerDay;
    int maxMinutesPerDay;
    long lastResetTime;
    int opensToday;
    long minutesToday;
}

// Tracking-Daten
class UsageData {
    String packageName;
    int opensToday;
    long minutesToday;
    long lastOpenTime;
    long dayStartTime;
}
```

### **Storage:**
- **SharedPreferences:** Limits pro Gruppe/App
- **In-Memory Cache:** Aktuelle Nutzungsdaten (für Performance)

---

## 📋 **Step-by-Step Implementierung**

### **Schritt 1: UsageStats Permission & Setup**
**Ziel:** Zugriff auf System-Nutzungsdaten bekommen

**Technische Details:**
- Permission `PACKAGE_USAGE_STATS` zum Manifest hinzufügen
- Intent zu Usage-Stats-Einstellungen (`ACTION_USAGE_ACCESS_SETTINGS`)
- Permission-Check: `UsageStatsManager.isAppInactive()` als Proxy-Test
- User-Onboarding: Warnung wenn Permission fehlt

**Code-Änderungen:**
- `AndroidManifest.xml`: Permission hinzufügen
- `BlockgroupsActivity.java`: `checkUsageStatsPermission()` Methode
- `blockgroups.html`: Permission-Warnung hinzufügen

**Zeit:** 1-2 Stunden

---

### **Schritt 2: Limit-Datenmodell & Storage**
**Ziel:** Limits pro App/Gruppe speichern und laden

**Technische Details:**
- Erweitere SharedPreferences-Struktur:
  ```
  groupName_apps: ["com.instagram.android", "com.snapchat.android"]
  com.instagram.android_maxOpens: 3
  com.instagram.android_maxMinutes: 30
  com.instagram.android_opensToday: 2
  com.instagram.android_lastReset: 1697673600000
  ```
- Helper-Klasse für Limit-Management
- Automatisches Laden beim Service-Start

**Code-Änderungen:**
- Neue Klasse: `AppLimitManager.java`
- Erweitere `CleanphoneAccessibilityService.java`: Limit-Loading
- Update `GroupConfigActivity.java`: Limits beim Speichern setzen

**Zeit:** 2-3 Stunden

---

### **Schritt 3: Öffnungs-Tracking implementieren**
**Ziel:** Zähle App-Öffnungen und tracke Zeit

**Technische Details:**
- **Öffnungen zählen:** Bei jedem `TYPE_WINDOW_STATE_CHANGED` Event
- **Zeit-Tracking:** UsageStats für genaue Nutzungszeit
- **Tägliche Resets:** Vergleiche aktuelles Datum mit `lastResetTime`
- **Thread-Safe:** AtomicInteger für Zähler

**Code-Änderungen:**
- `CleanphoneAccessibilityService.java`: `trackAppUsage()` Methode
- `AppLimitManager.java`: `incrementOpens()`, `getOpensToday()`
- Reset-Logik in `onCreate()` und `onAccessibilityEvent()`

**Zeit:** 3-4 Stunden

---

### **Schritt 4: Intelligente Blockierungslogik**
**Ziel:** Blockierung basierend auf Limits statt immer

**Technische Details:**
- **Limit-Check:** `opensToday < maxOpensPerDay && minutesToday < maxMinutesPerDay`
- **Fallback:** Wenn keine Limits gesetzt → normale Blockierung
- **Overlay-Trigger:** Bei Überschreitung → Overlay statt nur zurück
- **Logging:** Detaillierte Logs für Debugging

**Code-Änderungen:**
- `CleanphoneAccessibilityService.java`: `shouldBlockApp()` Methode
- Ersetze einfache Blockierung mit intelligenter Logik
- Integration mit Overlay-System (nächster Schritt)

**Zeit:** 2-3 Stunden

---

### **Schritt 5: Overlay-System für Limits**
**Ziel:** Schönes Overlay mit Limit-Info statt harte Blockierung

**Technische Details:**
- **Neue Activity:** `LimitExceededActivity` (transparent Overlay)
- **UI:** "Limit erreicht! 3/3 Öffnungen heute verwendet"
- **Buttons:** "Überschreiben" (temporär erlauben) + "Später versuchen"
- **Auto-Close:** Nach 10 Sekunden
- **System-Overlay:** `TYPE_APPLICATION_OVERLAY` Permission

**Code-Änderungen:**
- Neue Activity: `LimitExceededActivity.java`
- Layout: `activity_limit_exceeded.xml`
- `CleanphoneAccessibilityService.java`: Overlay starten statt zurück
- Permission zum Manifest

**Zeit:** 3-4 Stunden

---

### **Schritt 6: Zeitbasierte Resets & Edge Cases**
**Ziel:** Automatische Resets und robuste Fehlerbehandlung

**Technische Details:**
- **Tägliche Resets:** Bei Mitternacht Zähler zurücksetzen
- **Stündliche Option:** Für intensive Limits
- **App-Neustarts:** Daten persistent speichern
- **Fehlerbehandlung:** Fallback bei UsageStats-Fehlern

**Code-Änderungen:**
- `AppLimitManager.java`: `resetIfNeeded()` Methode
- Background-Task für regelmäßige Checks
- Error-Handling in allen Methoden

**Zeit:** 2-3 Stunden

---

### **Schritt 7: Testing & Integration**
**Ziel:** Vollständige Funktionalität testen

**Technische Details:**
- **Unit Tests:** Für Limit-Logik
- **Integration Tests:** Vollständiger Flow
- **Edge Cases:** Geräte-Neustarts, Datum-Wechsel, Permission-Verlust
- **Performance:** Keine Verzögerungen bei App-Starts

**Code-Änderungen:**
- Test-Klasse hinzufügen
- Debug-Logs für Monitoring
- User-Feedback in UI

**Zeit:** 2-3 Stunden

---

## ⏱️ **Gesamt-Zeitplan: 15-22 Stunden**

### **Tag 1 (4-6h):** Permission Setup + Datenmodell
### **Tag 2 (5-7h):** Tracking + Grundlogik  
### **Tag 3 (6-9h):** Overlay + Resets + Testing

---

## ✅ **Erfolgskriterien**
- ✅ User kann Limits setzen (3x pro Tag)
- ✅ App zählt Öffnungen korrekt
- ✅ Bei Limit-Überschreitung: Overlay statt harte Blockierung
- ✅ Tägliche Resets funktionieren
- ✅ Fallback bei fehlenden Permissions
- ✅ Keine Performance-Einbußen

---

## 🚧 **Risiken & Fallbacks**
- **UsageStats nicht verfügbar:** Fallback zu einfacher Blockierung
- **Permission verweigert:** Warnung + reduzierte Funktionalität
- **Performance-Probleme:** Caching + Optimierungen
- **Android-Versionen:** API-Checks für Kompatibilität

---

## 🔄 **Integration mit bestehendem Code**
- **Settings:** Erweitere `saveSettings()` um Limit-Felder
- **UI:** Neue Input-Felder für Limits in `groupconfig.html`
- **Service:** Erweitere `CleanphoneAccessibilityService.java`
- **Storage:** Nutze bestehende SharedPreferences-Struktur

---

**Das ist der detaillierte Plan – jetzt legen wir los!** 🚀