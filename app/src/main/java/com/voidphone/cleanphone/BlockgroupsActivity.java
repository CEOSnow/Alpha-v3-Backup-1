package com.voidphone.cleanphone;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.voidphone.cleanphone.adapters.BlockGroupAdapter;
import org.json.JSONArray;
import org.json.JSONException;
import java.util.ArrayList;
import java.util.List;

public class BlockgroupsActivity extends AppCompatActivity {

    private RecyclerView rvGroupsList;
    private BlockGroupAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_blockgroups);
        
        // Initialize TrueTime for NTP-based lock security
        TrustedTimeProvider.initialize(this);
        
        // Start SimpleAppTracker service if root available
        startTrackingService();

        // Handle back button
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                moveTaskToBack(true);
            }
        });

        rvGroupsList = findViewById(R.id.rvGroupsList);
        View btnAddGroup = findViewById(R.id.btnAddGroup);
        View btnContinue = findViewById(R.id.btnContinue);

        if (rvGroupsList == null || btnAddGroup == null || btnContinue == null) {
            android.util.Log.e("BlockgroupsActivity", "Views not found in layout");
            finish();
            return;
        }

        setupRecyclerView();

        btnAddGroup.setOnClickListener(v -> showAddGroupDialog());
        
        btnContinue.setOnClickListener(v -> {
            moveTaskToBack(true);
        });

        loadGroups();
    }

    private void setupRecyclerView() {
        rvGroupsList.setLayoutManager(new LinearLayoutManager(this));
        adapter = new BlockGroupAdapter(this, this::handleGroupClick);
        rvGroupsList.setAdapter(adapter);
    }

    private void handleGroupClick(String groupName) {
        SharedPreferences prefs = getSharedPreferences("CleanphoneSettings", MODE_PRIVATE);
        long lockedUntil = prefs.getLong(groupName + "_locked_until", 0);
        TrustedTimeProvider.LockStatus status = TrustedTimeProvider.checkLockStatus(lockedUntil);

        if (status.isLocked) {
            if (status.needsOnlineVerification) {
                showOfflineWarning(status.getMessage());
            } else {
                showLockMessage("Locked until " + getFormattedDate(lockedUntil));
            }
        } else {
            // If lock is expired and verified (or no lock existed), clear the lock settings
            // so it behaves like a fresh group (and doesn't lock up when offline later).
            if (lockedUntil > 0 && !status.needsOnlineVerification) {
                prefs.edit()
                    .remove(groupName + "_locked_until")
                    .remove(groupName + "_lockDays")
                    .apply();
            }

            if (status.needsOnlineVerification) {
                new AlertDialog.Builder(this)
                    .setTitle("Verification Required")
                    .setMessage(status.getMessage() + "\n\nProceed to settings anyway?")
                    .setPositiveButton("Yes", (dialog, which) -> openGroupConfig(groupName))
                    .setNegativeButton("No", null)
                    .show();
            } else {
                openGroupConfig(groupName);
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadGroups();
    }

    private void loadGroups() {
        List<String> groups = getGroups();
        adapter.setGroups(groups);
    }

    private List<String> getGroups() {
        List<String> groups = new ArrayList<>();
        SharedPreferences prefs = getSharedPreferences("CleanphoneSettings", MODE_PRIVATE);
        String blockgroupsJson = prefs.getString("blockgroups", "[]");
        
        try {
            JSONArray jsonArray = new JSONArray(blockgroupsJson);
            if (jsonArray.length() == 0) {
                // Default groups
                groups.add("Everything except essential apps");
                groups.add("Social Media");
                groups.add("Pornography");
                groups.add("Social Media & Pornography");
                
                // Save defaults
                JSONArray defaults = new JSONArray(groups);
                prefs.edit().putString("blockgroups", defaults.toString()).apply();
            } else {
                for (int i = 0; i < jsonArray.length(); i++) {
                    groups.add(jsonArray.getString(i));
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        
        // Also check custom groups and merge if needed (legacy support)
        String customGroupsJson = prefs.getString("custom_groups", "[]");
        try {
            JSONArray customArray = new JSONArray(customGroupsJson);
            for (int i = 0; i < customArray.length(); i++) {
                String customGroup = customArray.getString(i);
                if (!groups.contains(customGroup)) {
                    groups.add(customGroup);
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        return groups;
    }

    private void showAddGroupDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Light_Dialog);
        builder.setTitle("Add New Group");

        final android.widget.EditText input = new android.widget.EditText(this);
        input.setHint("Enter group name");
        input.setTextColor(Color.BLACK);
        input.setHintTextColor(Color.GRAY);
        input.setBackgroundColor(Color.WHITE);
        input.setPadding(32, 32, 32, 32);
        builder.setView(input);

        builder.setPositiveButton("Add", (dialog, which) -> {
            String groupName = input.getText().toString().trim();
            if (!groupName.isEmpty()) {
                addGroupToStorage(groupName);
                loadGroups();
            }
        });

        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void addGroupToStorage(String groupName) {
        SharedPreferences prefs = getSharedPreferences("CleanphoneSettings", MODE_PRIVATE);
        List<String> groups = getGroups();
        
        if (groups.contains(groupName)) {
            Toast.makeText(this, "Group already exists!", Toast.LENGTH_SHORT).show();
            return;
        }

        groups.add(groupName);
        JSONArray jsonArray = new JSONArray(groups);
        prefs.edit().putString("blockgroups", jsonArray.toString()).apply();
        
        // Also add to custom_groups for consistency
        try {
            String customJson = prefs.getString("custom_groups", "[]");
            JSONArray customArray = new JSONArray(customJson);
            customArray.put(groupName);
            prefs.edit().putString("custom_groups", customArray.toString()).apply();
        } catch (JSONException e) {
            e.printStackTrace();
        }
        
        Toast.makeText(this, "Group added!", Toast.LENGTH_SHORT).show();
    }

    private void openGroupConfig(String groupName) {
        Intent intent = new Intent(this, GroupConfigActivity.class);
        intent.putExtra("GROUP_NAME", groupName);
        startActivity(intent);
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    private void showLockMessage(String message) {
        new AlertDialog.Builder(this)
            .setTitle("Group Locked")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show();
    }

    private void showOfflineWarning(String message) {
        new AlertDialog.Builder(this)
            .setTitle("Internet Required")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show();
    }

    private String getFormattedDate(long timestamp) {
        java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd.MM.yyyy HH:mm", java.util.Locale.getDefault());
        return sdf.format(new java.util.Date(timestamp));
    }

    private void startTrackingService() {
        if (!RootChecker.isRooted()) {
            // Toast.makeText(this, "⚠️ Root required for Cleanphone", Toast.LENGTH_LONG).show();
            return;
        }
        
        // Request root permission early to ensure it's granted
        new Thread(() -> {
            RootChecker.executeRootCommand("id");
        }).start();

        Intent serviceIntent = new Intent(this, AppGuardian.class);
        startService(serviceIntent);
    }
}
