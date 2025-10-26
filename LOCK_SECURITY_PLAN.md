# 🔒 Lock Security Implementation Plan

## 📋 Übersicht

Dieses Dokument beschreibt geplante Security-Features für Blockgroup-Locks und Website-Blocking.

**Status:** 📝 Geplant (noch nicht implementiert)  
**Priorität:** Mittel  
**Geschätzte Implementierungszeit:** Lock Security ~1h, Website Blocking ~2h

---

## 🌐 Website Blocking (für Production mit Root)

### **Geplante Lösung: Hosts File Manipulation**

**Kontext:** Funktioniert nur auf eigenen Phones mit Root-Access (Production)

**Methode:**
```
/system/etc/hosts editieren:
127.0.0.1 pornhub.com
127.0.0.1 facebook.com
127.0.0.1 instagram.com
```

**Vorteile:**
- ✅ System-weit (alle Browser, alle Apps)
- ✅ Zero Battery Impact
- ✅ Instant Block (DNS-Level)
- ✅ Sehr einfach (~150 Zeilen Code, 1-2h)
- ✅ Unumgehbar ohne Root
- ✅ 100% zuverlässig

**Implementation:**
1. Root Permission checken
2. /system/etc/hosts.backup erstellen
3. Blockierte Domains aus Blockgroups sammeln
4. Hosts file neu schreiben (mit su -c)
5. /system remount ro

**Backup für DNS over HTTPS:**
- Private DNS mode = "off" setzen (kein Root nötig)
- Verhindert Bypass via DoH

**Status:** Wartet auf eigene Phones mit Root
**Priorität:** Hoch (für Production)

---

## 🔒 Lock Security (NTP + Boot-Time)



## 🎯 Problem

**Aktuell:** User kann Lock umgehen durch:
- Zeit im Phone-System vorstellen
- Zeit zurückstellen
- Phone ausschalten/neustarten
- **Factory Reset** (alle App-Daten werden gelöscht)

**Ziel:** Lock soll nur durch **echte verstrichene Zeit** entsperrbar sein.

### ⚠️ Factory Reset Problem
**Factory Reset umgeht alle Locks komplett!**
- Alle SharedPreferences werden gelöscht
- App-Neuinstallation = keine Locks mehr
- **Lösung:** Cloud Backup-System nötig (Locks auf Server speichern)
- **Status:** Muss implementiert werden für vollständigen Schutz

---

## 💡 Lösung: Hybrid NTP + Boot-Time System

### Komponenten:

1. **NTP (Network Time Protocol)**
   - Holt echte Zeit von Internet-Server
   - User kann diese nicht manipulieren
   - Funktioniert nur wenn Internet verfügbar

2. **Boot-Time Tracking**
   - Android's `SystemClock.elapsedRealtime()`
   - Zählt Zeit seit Phone eingeschaltet
   - Fallback wenn offline

3. **Kombinierte Logik**
   - Online: Nutze NTP (100% zuverlässig)
   - Offline: Nutze Kalender UND Boot-Time (beide müssen stimmen)

---

## 📊 Alle 5 möglichen Fälle

| # | NTP erreichbar? | NTP sagt Lock abgelaufen? | Boot-Time abgelaufen? | UI Output |
|---|-----------------|---------------------------|----------------------|-----------|
| **1** | ✅ Online | ❌ Noch gesperrt | egal (ignoriert) | 🔒 **Standard gesperrt** |
| **2** | ✅ Online | ✅ Abgelaufen | egal (ignoriert) | ✅ **Standard entsperrt** |
| **3** | ❌ Offline | (kein NTP) → Kalender noch gesperrt | egal (ignoriert) | 🔒 **Standard gesperrt** |
| **4** | ❌ Offline | (kein NTP) → Kalender abgelaufen | ❌ Noch gesperrt | ⚠️ **Pop-up anzeigen** |
| **5** | ❌ Offline | (kein NTP) → Kalender abgelaufen | ✅ Abgelaufen | ✅ **Standard entsperrt** |

---

## 📱 UI Messages

### Fall 1, 2, 3, 5: Standard UI
- Gesperrte Gruppen zeigen: `🔒 Gruppenname` + `Until DD.MM.YYYY HH:MM`
- Entsperrte Gruppen: Normal klickbar

### Fall 4: Spezial Pop-up
```
⚠️ Settings locked for X more days
   (calculated from phone uptime)
   
   For accurate time connect to internet.
```

---

## 🛠️ Technische Implementation

### Benötigte Dependency:
```gradle
// TrueTime Library von Instacart
implementation 'com.github.instacart:truetime-android:3.5'
```

### Code-Änderungen:

**1. GroupConfigActivity.java**
```java
// Beim Lock setzen:
- NTP-Zeit holen
- Boot-Time speichern
- Beide Timestamps in SharedPreferences
```

**2. BlockgroupsActivity.java**
```java
// Beim Lock-Check:
- Versuche NTP-Zeit zu holen
- Falls online: Nutze NTP
- Falls offline: Checke Kalender UND Boot-Time
- Zeige entsprechende UI
```

**3. Neue Klasse: TrustedTimeProvider.java**
```java
// Wrapper für NTP + Fallback-Logik
- queryNTP()
- getTrustedTime()
- isLockExpired(groupName)
```

---

## ✅ Vorteile

- ✅ **Online (99% der Zeit):** Perfekt, cheat-proof, pünktlich
- ✅ **Offline:** Funktioniert mit Fallback
- ✅ **User Experience:** Transparent kommuniziert
- ✅ **Sicherheit:** ~95% (nur root/ADB können umgehen)
- ✅ **Keine Penalties:** Fair für ehrliche User

---

## 🎯 Cheat-Schutz

| Cheat-Versuch | Wird blockiert? |
|---------------|-----------------|
| Zeit vorstellen (online) | ✅ Ja (NTP ignoriert lokale Zeit) |
| Zeit vorstellen (offline) | ✅ Ja (Boot-Time läuft normal) |
| Zeit zurückstellen | ✅ Ja (beide Systeme) |
| Phone neu starten | ✅ Ja (Boot-Time reset = Lock bleibt) |
| Phone ausschalten | ✅ Teilweise (Lock pausiert, aber das ist OK) |
| Root/ADB Zugriff | ❌ Nein (unmöglich zu verhindern) |

---

## 📅 Next Steps

1. TrueTime Library in `build.gradle` hinzufügen
2. `TrustedTimeProvider.java` erstellen
3. Lock-Logik in `GroupConfigActivity` updaten
4. Check-Logik in `BlockgroupsActivity` updaten
5. UI Pop-up für Fall 4 erstellen
6. Testing mit verschiedenen Szenarien
7. Edge-Case-Handling (kein Internet, etc.)

---

## 📝 Notizen

- Diese Implementierung ist **geplant aber noch nicht umgesetzt**
- Aktuelles System nutzt nur lokale Kalender-Zeit
- Wird implementiert wenn Lock-Feature produktionsreif ist
- Geschätzte Implementierungszeit: ~1 Stunde

---

**Erstellt am:** 23.10.2025  
**Status:** 📝 Planung abgeschlossen, Implementation ausstehend
