# 📋 TODO List

## 🔥 High Priority (Phase 4: OEM Integration)

- [ ] **Stability & Resilience**
  - [ ] Verify `mount -o bind` persistence across deep sleep/doze mode.
  - [ ] Test behavior when battery optimization kills the background service (should auto-restart).
  - [ ] Implement a "Watchdog" service to re-apply blocks if they are lost.

- [ ] **Website Blocking Refinement**
  - [ ] Monitor Chrome/Browser behavior for potential bypasses (QUIC, Secure DNS).
  - [ ] Add a "Whitelist" mode (Block everything EXCEPT specific sites) - *Future Feature*.

- [ ] **System Integration (OEM Prep)**
  - [ ] **Uninstall Protection**: Prevent the app from being removed by the user (simulating System App).
  - [ ] **Boot Loop Protection**: Safety mechanism to disable blocking if the device crashes repeatedly on boot.
  - [ ] **Factory Reset Protection (FRP)**: Investigate how to survive factory resets (requires true OEM signing).

---

## 🎯 Medium Priority

- [ ] **UI/UX Improvements**
  - [ ] **Search Bar**: Clarify "Add Websites" UI (maybe add a "+" button inside the text field).
  - [ ] **Block Screen**: Create a custom "Blocked" page for websites (currently just connection error).
    - *Note: This requires a local HTTP server, which is complex.*

- [ ] **Advanced Features**
  - [ ] **Schedule Blocking**: Allow blocks only during specific times (e.g., 9 AM - 5 PM).
  - [ ] **Strict Mode**: Disable "Unblock" button entirely for a set duration.

---

## 📌 Low Priority / Future

- [ ] **Analytics (Local Only)**
  - [ ] Show how many times an app was blocked today.
  - [ ] Show time saved.

- [ ] **True OEM Migration**
  - [ ] Replace `su` commands with `DevicePolicyManager` APIs.
  - [ ] Replace `mount` commands with Knox SDK / Android Enterprise firewall rules.

---

## ✅ Recently Completed

- [x] **Website Blocking**: Implemented DNS Sinkhole via `/etc/hosts` (Root).
- [x] **IPv6 Support**: Added `::1` blocking to prevent IPv6 bypass.
- [x] **Bypass Prevention**: Auto-disable Private DNS and kill browsers on update.
- [x] **Direct Boot**: App starts before PIN entry (Device Protected Storage).
- [x] **Offline Logic**: Fixed bug where expired locks re-activated offline.
- [x] **App Blocking**: PID-based detection (Fresh Start vs. Resume).
- [x] **False Positives**: Fixed "Resume" counting as new open.

---

**Last Updated:** November 27, 2025
