# 📋 Schlachtplan: User-App-Blockierung implementieren

**Datum:** October 19, 2025  
**Ziel:** Apps automatisch blockieren, wenn sie gestartet werden (basierend auf unseren gespeicherten Regeln)

---

## 📱 Technische Umsetzung (High-Level):

### **1. AccessibilityService erstellen (Kern-Komponente)**
- **Was:** Neue Klasse `CleanphoneAccessibilityService` in `com.voidphone.cleanphone`
- **Funktion:** Android's "Aufpasser" – bekommt Benachrichtigung, wenn irgendeine App gestartet wird
- **Event-Handling:** `onAccessibilityEvent()` für `TYPE_WINDOW_STATE_CHANGED` (App-Wechsel)
- **Code-Skizze:**
  ```java
  public class CleanphoneAccessibilityService extends AccessibilityService {
      @Override
      public void onAccessibilityEvent(AccessibilityEvent event) {
          String packageName = event.getPackageName().toString();
          if (isAppBlocked(packageName)) {
              blockApp(packageName);
          }
      }
  }
  ```

### **2. AndroidManifest.xml anpassen**
- **Service registrieren:** `<service>` mit `BIND_ACCESSIBILITY_SERVICE` Permission
- **Intent-Filter:** Damit Android den Service erkennt
- **Meta-Data:** Konfiguration für Accessibility (Feedback-Typ, etc.)
- **Permissions:** `android.permission.BIND_ACCESSIBILITY_SERVICE` hinzufügen

### **3. Blockierungslogik implementieren**
- **Settings laden:** Aus SharedPreferences die blockierten Apps pro Gruppe holen
- **Prüfung:** Ist die gestartete App in der Block-Liste?
- **Zeitlimits:** Anzahl Öffnungen/Minuten prüfen (UsageStats API?)
- **Aktion:** App schließen (`performGlobalAction(GLOBAL_ACTION_BACK)`) oder Overlay zeigen

### **4. Blockierungs-Overlay erstellen**
- **Neue Activity:** `BlockOverlayActivity` (transparent, über allen Apps)
- **UI:** Motivationsnachricht ("Bleib fokussiert!") + "Überschreiben"-Button (für Notfälle)
- **System-Overlay:** `TYPE_APPLICATION_OVERLAY` Permission für echte Overlay-Fenster
- **Auto-Close:** Nach X Sekunden oder User-Interaktion

### **5. Settings-Integration**
- **Verbindung:** Service liest aus denselben SharedPreferences wie unsere WebView
- **Gruppen-Logik:** Blockierte Apps = Vereinigung aller Apps aus allen aktiven Gruppen
- **Updates:** Service neu laden, wenn Settings geändert werden

### **6. User-Onboarding**
- **Einstellungen führen:** User zu Accessibility-Einstellungen leiten
- **Permission-Check:** Bei App-Start prüfen, ob Service aktiviert ist
- **Fallback:** Ohne Service: Warnung anzeigen

---

## 🛠️ Technische Details:
- **APIs:** AccessibilityService, SharedPreferences, UsageStatsManager (für Zeit-Tracking)
- **Permissions:** BIND_ACCESSIBILITY_SERVICE, SYSTEM_ALERT_WINDOW
- **Android-Versionen:** API 24+ (unsere Min-SDK)
- **Risiken:** Accessibility kann von Android eingeschränkt werden, aber für User-Apps zuverlässig

---

## ⏱️ Zeitplan (geschätzt):
- **Tag 1:** AccessibilityService Grundgerüst + Manifest (2-3h)
- **Tag 2:** Blockierungslogik + Overlay (3-4h)
- **Tag 3:** Settings-Integration + Testing (2-3h)
- **Total:** 1-2 Tage für funktionierendes MVP

---

## ✅ Erfolgskriterien:
- App startet blockierte App → Overlay erscheint
- Zeitlimits werden eingehalten
- Settings-Änderungen wirken sich aus
- Keine Abstürze oder Performance-Probleme

---

**Das ist der Plan – jetzt legen wir los!** 🚀