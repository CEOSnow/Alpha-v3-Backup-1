// Current active group
let currentGroup = '';

// Screen navigation
function nextScreen(screenId) {
    // Save current group settings before leaving
    if (document.querySelector('.screen.active')?.id === 'groupConfigScreen' && currentGroup) {
        saveGroupSettings(currentGroup);
    }
    
    // Hide all screens
    document.querySelectorAll('.screen').forEach(screen => {
        screen.classList.remove('active');
    });
    
    // Show target screen
    document.getElementById(screenId).classList.add('active');
}

// Open group configuration
function openGroup(groupName) {
    currentGroup = groupName;
    document.getElementById('groupTitle').textContent = groupName;
    
    // Clear and load values for this specific group
    loadGroupSettings(groupName);
    
    nextScreen('groupConfigScreen');
}

// Save and load group settings
function loadGroupSettings(groupName) {
    const settings = JSON.parse(localStorage.getItem('group_' + groupName) || '{}');
    
    // Clear inputs first
    document.getElementById('timesInput').value = '';
    document.getElementById('minutesInput').value = '';
    document.getElementById('daysInput').value = '';
    
    // Load saved values if they exist
    if (settings.times) document.getElementById('timesInput').value = settings.times;
    if (settings.minutes) document.getElementById('minutesInput').value = settings.minutes;
    if (settings.days) document.getElementById('daysInput').value = settings.days;
}

function saveGroupSettings(groupName) {
    const settings = {
        times: document.getElementById('timesInput').value,
        minutes: document.getElementById('minutesInput').value,
        days: document.getElementById('daysInput').value
    };
    
    localStorage.setItem('group_' + groupName, JSON.stringify(settings));
}

// Auto-save on input change
document.addEventListener('DOMContentLoaded', () => {
    // Load custom groups
    loadCustomGroups();
    
    const inputs = ['timesInput', 'minutesInput', 'daysInput'];
    inputs.forEach(id => {
        const input = document.getElementById(id);
        if (input) {
            input.addEventListener('input', () => {
                if (currentGroup) {
                    saveGroupSettings(currentGroup);
                }
            });
        }
    });
    
    // Add Enter key support for new group input
    const newGroupInput = document.getElementById('newGroupInput');
    if (newGroupInput) {
        newGroupInput.addEventListener('keypress', (e) => {
            if (e.key === 'Enter') {
                addNewGroup();
            }
        });
    }
});


// Show app selector dialog
function showAppSelector() {
    document.getElementById('appSelectorDialog').classList.add('active');
}

// Show website input dialog
function showWebsiteInput() {
    document.getElementById('websiteInputDialog').classList.add('active');
}

// Show add group dialog
function showAddGroupDialog() {
    document.getElementById('addGroupDialog').classList.add('active');
    document.getElementById('newGroupInput').value = '';
    document.getElementById('newGroupInput').focus();
}

// Add new group
function addNewGroup() {
    const groupName = document.getElementById('newGroupInput').value.trim();
    
    if (!groupName) {
        alert('Please enter a group name!');
        return;
    }
    
    // Check if group already exists
    const existingGroups = getCustomGroups();
    if (existingGroups.includes(groupName)) {
        alert('A group with this name already exists!');
        return;
    }
    
    // Add to custom groups
    existingGroups.push(groupName);
    localStorage.setItem('customGroups', JSON.stringify(existingGroups));
    
    // Create the card
    const container = document.getElementById('groupsContainer');
    const newCard = document.createElement('div');
    newCard.className = 'group-card';
    newCard.onclick = () => openGroup(groupName);
    newCard.innerHTML = `<p>${groupName}</p>`;
    
    container.appendChild(newCard);
    
    // Close dialog
    closeDialog('addGroupDialog');
    
    // Vibrate feedback
    if (navigator.vibrate) {
        navigator.vibrate(20);
    }
}

// Get custom groups from localStorage
function getCustomGroups() {
    return JSON.parse(localStorage.getItem('customGroups') || '[]');
}

// Load custom groups on page load
function loadCustomGroups() {
    const customGroups = getCustomGroups();
    const container = document.getElementById('groupsContainer');
    
    customGroups.forEach(groupName => {
        const newCard = document.createElement('div');
        newCard.className = 'group-card';
        newCard.onclick = () => openGroup(groupName);
        newCard.innerHTML = `<p>${groupName}</p>`;
        container.appendChild(newCard);
    });
}


// Close dialog
function closeDialog(dialogId) {
    document.getElementById(dialogId).classList.remove('active');
}

// Close dialogs when clicking outside
document.addEventListener('click', (e) => {
    if (e.target.classList.contains('dialog')) {
        e.target.classList.remove('active');
    }
});

// Prevent default touch behaviors for a more app-like feel
document.addEventListener('touchmove', (e) => {
    if (e.target.tagName !== 'INPUT' && e.target.tagName !== 'TEXTAREA') {
        // Allow scrolling in dialog content
        if (!e.target.closest('.dialog-content') && !e.target.closest('.groups-container')) {
            e.preventDefault();
        }
    }
}, { passive: false });

// Add haptic feedback simulation for buttons
const addHapticFeedback = (element) => {
    element.addEventListener('touchstart', () => {
        if (navigator.vibrate) {
            navigator.vibrate(10);
        }
    });
};

// Add haptic feedback to all interactive elements
document.querySelectorAll('.continue-btn, .group-card, .option-card, .add-group-btn, .save-btn').forEach(addHapticFeedback);

console.log('Cleanphone app loaded! 🎉');
