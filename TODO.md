# 📋 TODO List

## 🔥 High Priority

### Phase 2: Native Android App (Current Focus)

- [ ] **Display installed apps**
  - [ ] Add `QUERY_ALL_PACKAGES` permission to manifest
  - [ ] Implement PackageManager query
  - [ ] Create AppInfo model class
  - [ ] Build RecyclerView adapter for app list
  - [ ] Add app icons and names
  - [ ] Filter system apps option

- [ ] **Persistent Storage**
  - [ ] Design Room database schema
  - [ ] Create Entity classes (Blockgroup, BlockedApp, Settings)
  - [ ] Implement DAO interfaces
  - [ ] Migration from web-app localStorage to Room
  - [ ] Settings export/import functionality

- [ ] **App closing on Continue**
  - [ ] Implement finish() on final Continue button
  - [ ] Return to Android home screen
  - [ ] Save state before closing

---

## 🎯 Medium Priority

### Phase 3: Blocking Logic

- [ ] **Basic App Blocking**
  - [ ] Request Usage Stats permission
  - [ ] Implement UsageStatsManager
  - [ ] Detect app launches
  - [ ] Show block overlay when limit reached
  - [ ] Track daily usage counters

- [ ] **AccessibilityService**
  - [ ] Create AccessibilityService class
  - [ ] Request Accessibility permission
  - [ ] Detect blocked app launch events
  - [ ] Force close blocked apps
  - [ ] Show motivational message overlay

- [ ] **Website Blocking**
  - [ ] Research VPN Service implementation
  - [ ] Create VPN Service class
  - [ ] DNS filtering for blocked domains
  - [ ] Localhost filtering fallback
  - [ ] Browser integration

---

## 📌 Low Priority

### Phase 4: Polish & Features

- [ ] **UI Enhancements**
  - [ ] App usage statistics charts
  - [ ] Daily/weekly reports
  - [ ] Achievement badges
  - [ ] Custom themes
  - [ ] Animations & transitions

- [ ] **Advanced Features**
  - [ ] Schedule-based blocking (work hours, sleep time)
  - [ ] Emergency bypass with delay
  - [ ] Friend accountability feature
  - [ ] Motivational quotes rotation
  - [ ] Widgets for home screen

- [ ] **Admin Features**
  - [ ] Device Admin API integration
  - [ ] Prevent uninstall
  - [ ] Password protection
  - [ ] Hide from app drawer option

---

## 🐛 Known Issues

- [ ] Web app: Cache issues require version parameter updates
- [ ] Native app: No Gradle wrapper JAR included
- [ ] Native app: Package name inconsistency (manifest vs Java files)

---

## 💡 Future Ideas

- [ ] Multi-device sync via cloud
- [ ] Parent/Guardian mode
- [ ] Focus mode integration with DND
- [ ] Integration with Digital Wellbeing API
- [ ] iOS version (Swift)
- [ ] Chrome extension for desktop blocking

---

## ✅ Recently Completed

- [x] Web prototype fully functional
- [x] Custom blockgroup creation
- [x] Number inputs for limits
- [x] Scrollable list with custom scrollbar
- [x] Per-group settings persistence
- [x] Project structure cleanup
- [x] Documentation organization
- [x] Comprehensive README

---

**Last Updated:** 2025-10-19
