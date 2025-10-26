# 🤝 Contributing to Cleanphone

Thank you for your interest in contributing to Cleanphone!

---

## 📋 Development Workflow

### 1. **Before Starting**
- Check [TODO.md](TODO.md) for open tasks
- Review [CHANGELOG.md](CHANGELOG.md) for recent changes
- Read the [README.md](README.md) for project overview

### 2. **Setting Up**
```bash
# Clone the repo (if using git)
git clone <repo-url>

# Test web prototype
cd web-app
python -m http.server 8000

# Test native app
# Open in Android Studio and run
```

### 3. **Making Changes**

#### For Web App (`web-app/`)
- Edit HTML/CSS/JS files
- Test in Android Emulator browser
- Update version parameters after CSS/JS changes
- Document changes in CHANGELOG.md

#### For Native App (`app/`)
- Follow Java naming conventions
- Use consistent indentation (4 spaces)
- Update AndroidManifest.xml for new components
- Test on multiple Android versions if possible

---

## 📝 Coding Standards

### Java Code
```java
// ✅ Good
public class WelcomeActivity extends AppCompatActivity {
    private Button continueButton;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_welcome);
        setupUI();
    }
    
    private void setupUI() {
        // Implementation
    }
}

// ❌ Bad - no structure
public class WelcomeActivity extends AppCompatActivity {
protected void onCreate(Bundle savedInstanceState) {
super.onCreate(savedInstanceState);
Button b = findViewById(R.id.btn);
b.setOnClickListener(v -> startActivity(new Intent(this, TutorialActivity.class)));
}
}
```

### XML Layouts
```xml
<!-- ✅ Good - organized attributes -->
<Button
    android:id="@+id/continueBtn"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content"
    android:text="@string/continue_text"
    android:background="@drawable/button_white_rounded"
    android:padding="16dp" />

<!-- ❌ Bad - messy -->
<Button android:id="@+id/continueBtn" android:layout_width="wrap_content" android:layout_height="wrap_content" android:text="Continue" />
```

### JavaScript
```javascript
// ✅ Good - descriptive names, comments
function saveGroupSettings(groupName) {
    const settings = {
        times: document.getElementById('timesInput').value,
        minutes: document.getElementById('minutesInput').value,
        days: document.getElementById('daysInput').value
    };
    
    localStorage.setItem('group_' + groupName, JSON.stringify(settings));
}

// ❌ Bad
function s(g){let s={t:document.getElementById('t').value};localStorage.setItem(g,JSON.stringify(s));}
```

---

## 🎨 UI/UX Guidelines

### Colors
- **Primary:** `#1A0F5C` (Dark Blue)
- **Secondary:** `#2D1B69` (Purple)
- **Accent:** `#00D4FF` (Cyan)
- **Text:** `#FFFFFF` (White)
- **Background:** `#000000` (Black)

### Typography
- **Headings:** Bold, 24-32sp
- **Body:** Regular, 16-18sp
- **Buttons:** Semi-bold, 16sp

### Spacing
- **Standard padding:** 16dp
- **Large padding:** 24dp
- **Card margin:** 8-12dp

---

## 🧪 Testing

### Web App
- Test in Chrome on Android Emulator
- Check responsiveness
- Test localStorage persistence
- Clear cache when testing updates

### Native App
- Test on API 24 (minimum) and 34 (target)
- Check portrait & landscape modes
- Test on different screen sizes
- Verify all permissions work

---

## 📦 Commit Guidelines

### Commit Message Format
```
<type>: <short summary>

<detailed description>

<issue references>
```

### Types
- `feat:` New feature
- `fix:` Bug fix
- `docs:` Documentation changes
- `style:` Code style changes (formatting)
- `refactor:` Code refactoring
- `test:` Adding tests
- `chore:` Build/config changes

### Examples
```bash
feat: Add custom blockgroup creation dialog

- Implemented showAddGroupDialog() function
- Added input validation
- Connected to localStorage
- Updated UI to show new groups dynamically

Closes #12
```

---

## 🐛 Reporting Issues

### Bug Reports
Include:
- Device/Emulator info
- Android version
- Steps to reproduce
- Expected vs actual behavior
- Screenshots/logs if possible

### Feature Requests
Include:
- Clear description
- Use case / why needed
- Proposed UI changes (if applicable)
- Priority level

---

## 📚 Resources

- [Android Developer Docs](https://developer.android.com/docs)
- [Material Design Guidelines](https://material.io/design)
- [Java Style Guide](https://google.github.io/styleguide/javaguide.html)

---

## ❓ Questions?

Feel free to ask! We're here to help.

---

**Happy Coding! 🌊**
