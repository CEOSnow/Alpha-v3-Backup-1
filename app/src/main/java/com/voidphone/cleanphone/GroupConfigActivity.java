package com.voidphone.cleanphone;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class GroupConfigActivity extends AppCompatActivity {

    private String groupName;
    private EditText etMaxOpens;
    private EditText etMaxMinutes;
    private EditText etLockDuration;
    private AppLimitManager limitManager;
    private Set<String> selectedApps = new HashSet<>();
    private Set<String> originalApps = new HashSet<>();
    private Set<String> selectedWebsites = new HashSet<>();

    // Essential apps that cannot be blocked
    private static final Set<String> ESSENTIAL_APPS = new HashSet<>(Arrays.asList(
            "com.android.dialer",
            "com.google.android.dialer",
            "com.samsung.android.dialer",
            "com.android.messaging",
            "com.google.android.apps.messaging",
            "com.samsung.android.messaging",
            "com.android.settings",
            "com.voidphone.cleanphone",
            "com.google.android.apps.bard",            // Gemini Standalone App
            "com.google.android.apps.googleassistant"  // Google Assistant
    ));

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_group_config);

        groupName = getIntent().getStringExtra("GROUP_NAME");
        if (groupName == null) groupName = "Unknown Group";

        limitManager = new AppLimitManager(this);

        initViews();
        loadSettings();
        setupBackPress();
    }

    private void initViews() {
        TextView tvGroupTitle = findViewById(R.id.tvGroupTitle);
        tvGroupTitle.setText(groupName);

        etMaxOpens = findViewById(R.id.etMaxOpens);
        etMaxMinutes = findViewById(R.id.etMaxMinutes);
        etLockDuration = findViewById(R.id.etLockDuration);

        findViewById(R.id.btnAddApps).setOnClickListener(v -> showAppSelectionDialog());
        findViewById(R.id.btnAddWebsites).setOnClickListener(v -> showWebsiteSelectionDialog());
        
        findViewById(R.id.btnDelete).setOnClickListener(v -> confirmDeleteGroup());
        findViewById(R.id.btnContinue).setOnClickListener(v -> validateAndSave());
    }

    private void setupBackPress() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // Just go back without saving? Or ask? 
                // Standard behavior is usually save or discard. 
                // For now, let's just go back to BlockgroupsActivity to avoid getting stuck.
                navigateBack();
            }
        });
    }

    private void loadSettings() {
        SharedPreferences prefs = getSharedPreferences("CleanphoneSettings", MODE_PRIVATE);
        
        String maxOpens = prefs.getString(groupName + "_maxOpensPerDay", "5");
        String maxMinutes = prefs.getString(groupName + "_maxMinutesPerDay", "30");
        String lockDays = prefs.getString(groupName + "_lockDays", "0");

        etMaxOpens.setText(maxOpens);
        etMaxMinutes.setText(maxMinutes);
        etLockDuration.setText(lockDays);

        // Load currently selected apps for this group
        String appsJson = prefs.getString(groupName + "_apps", "[]");
        try {
            JSONArray jsonArray = new JSONArray(appsJson);
            for (int i = 0; i < jsonArray.length(); i++) {
                String pkg = jsonArray.getString(i);
                selectedApps.add(pkg);
                originalApps.add(pkg);
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        // Load currently selected websites for this group
        String websitesJson = prefs.getString(groupName + "_websites", "[]");
        try {
            JSONArray jsonArray = new JSONArray(websitesJson);
            for (int i = 0; i < jsonArray.length(); i++) {
                selectedWebsites.add(jsonArray.getString(i));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void showAppSelectionDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_app_selector, null);
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();
        
        // Transparent background for the dialog window to let our custom background show
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        RecyclerView rvAppList = dialogView.findViewById(R.id.rvAppList);
        EditText etSearch = dialogView.findViewById(R.id.etSearchApps);
        
        rvAppList.setLayoutManager(new LinearLayoutManager(this));
        
        // Load apps asynchronously to prevent UI freeze
        new Thread(() -> {
            List<AppItem> apps = getInstalledApps();
            runOnUiThread(() -> {
                AppAdapter adapter = new AppAdapter(apps, selectedApps);
                rvAppList.setAdapter(adapter);
                
                etSearch.addTextChangedListener(new TextWatcher() {
                    @Override
                    public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                    @Override
                    public void onTextChanged(CharSequence s, int start, int before, int count) {
                        adapter.filter(s.toString());
                    }
                    @Override
                    public void afterTextChanged(Editable s) {}
                });
            });
        }).start();

        dialogView.findViewById(R.id.btnCancel).setOnClickListener(v -> dialog.dismiss());
        dialogView.findViewById(R.id.btnConfirm).setOnClickListener(v -> {
            // selectedApps is updated in real-time by the adapter
            saveSelectedApps();
            dialog.dismiss();
        });

        dialog.show();
    }

    private void showWebsiteSelectionDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_website_selector, null);
        builder.setView(dialogView);
        AlertDialog dialog = builder.create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        RecyclerView rvWebsiteList = dialogView.findViewById(R.id.rvWebsiteList);
        EditText etSearch = dialogView.findViewById(R.id.etSearchWebsites);
        android.widget.Button btnAddUrl = dialogView.findViewById(R.id.btnAddUrl);

        rvWebsiteList.setLayoutManager(new LinearLayoutManager(this));

        WebsiteAdapter adapter = new WebsiteAdapter(selectedWebsites);
        rvWebsiteList.setAdapter(adapter);

        // Search bar is ONLY for adding new websites, no filtering
        btnAddUrl.setOnClickListener(v -> {
            String url = etSearch.getText().toString().trim();
            if (!url.isEmpty()) {
                adapter.addWebsite(url);
                etSearch.setText("");
                rvWebsiteList.scrollToPosition(0);
            }
        });

        dialogView.findViewById(R.id.btnCancel).setOnClickListener(v -> dialog.dismiss());
        dialogView.findViewById(R.id.btnConfirm).setOnClickListener(v -> {
            // Auto-add any text remaining in the search box
            String pendingUrl = etSearch.getText().toString().trim();
            if (!pendingUrl.isEmpty()) {
                adapter.addWebsite(pendingUrl);
            }
            
            saveSelectedWebsites();
            dialog.dismiss();
        });

        dialog.show();
    }

    private List<AppItem> getInstalledApps() {
        PackageManager pm = getPackageManager();
        Intent intent = new Intent(Intent.ACTION_MAIN, null);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> apps = pm.queryIntentActivities(intent, 0);
        
        // Add default launcher to essential apps
        Intent launcherIntent = new Intent(Intent.ACTION_MAIN);
        launcherIntent.addCategory(Intent.CATEGORY_HOME);
        ResolveInfo defaultLauncher = pm.resolveActivity(launcherIntent, PackageManager.MATCH_DEFAULT_ONLY);
        if (defaultLauncher != null) {
            ESSENTIAL_APPS.add(defaultLauncher.activityInfo.packageName);
        }

        // Get apps already in OTHER groups
        Map<String, String> appsInOtherGroups = getAppsInOtherGroups();

        List<AppItem> appItems = new ArrayList<>();
        for (ResolveInfo app : apps) {
            String packageName = app.activityInfo.packageName;
            
            // Feature 1: Filter Essential Apps
            if (ESSENTIAL_APPS.contains(packageName)) continue;
            
            String name = app.loadLabel(pm).toString();
            Drawable icon = app.loadIcon(pm);
            
            // Feature 2: Check if app is in another group
            String otherGroup = appsInOtherGroups.get(packageName);
            boolean isDisabled = otherGroup != null;
            
            if (isDisabled) {
                name += " (" + otherGroup + ")";
            }

            appItems.add(new AppItem(name, packageName, icon, isDisabled));
        }
        
        Collections.sort(appItems, (a, b) -> a.name.compareToIgnoreCase(b.name));
        return appItems;
    }

    private Map<String, String> getAppsInOtherGroups() {
        Map<String, String> otherApps = new HashMap<>();
        SharedPreferences prefs = getSharedPreferences("CleanphoneSettings", MODE_PRIVATE);
        Map<String, ?> allEntries = prefs.getAll();

        for (Map.Entry<String, ?> entry : allEntries.entrySet()) {
            String key = entry.getKey();
            if (key.endsWith("_apps")) {
                String otherGroupName = key.substring(0, key.length() - 5);
                if (!otherGroupName.equals(groupName)) {
                    try {
                        JSONArray jsonArray = new JSONArray((String) entry.getValue());
                        for (int i = 0; i < jsonArray.length(); i++) {
                            otherApps.put(jsonArray.getString(i), otherGroupName);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
        return otherApps;
    }

    private void saveSelectedApps() {
        SharedPreferences prefs = getSharedPreferences("CleanphoneSettings", MODE_PRIVATE);
        JSONArray jsonArray = new JSONArray();
        for (String app : selectedApps) {
            jsonArray.put(app);
        }
        prefs.edit().putString(groupName + "_apps", jsonArray.toString()).apply();
        Toast.makeText(this, "Apps updated", Toast.LENGTH_SHORT).show();
    }

    private void saveSelectedWebsites() {
        SharedPreferences prefs = getSharedPreferences("CleanphoneSettings", MODE_PRIVATE);
        JSONArray jsonArray = new JSONArray();
        for (String site : selectedWebsites) {
            jsonArray.put(site);
        }
        prefs.edit().putString(groupName + "_websites", jsonArray.toString()).apply();
        Toast.makeText(this, "Websites updated", Toast.LENGTH_SHORT).show();
    }

    private void validateAndSave() {
        String maxOpensStr = etMaxOpens.getText().toString();
        String maxMinutesStr = etMaxMinutes.getText().toString();
        String lockDaysStr = etLockDuration.getText().toString();

        if (maxOpensStr.isEmpty() || maxMinutesStr.isEmpty() || lockDaysStr.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        int lockDays = 0;
        try {
            lockDays = Integer.parseInt(lockDaysStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid number for lock days", Toast.LENGTH_SHORT).show();
            return;
        }

        final int finalLockDays = lockDays;

        // Feature 3: Lock Confirmation
        if (lockDays > 0) {
            String warningMessage = "Are you sure you want to lock this group for " + lockDays + " days?<br><br>" +
                    "<font color='#FF0000'><b>WARNING: You will not be able to change these settings until the time expires.</b></font>";

            new AlertDialog.Builder(this)
                .setTitle("Confirm Lock")
                .setMessage(android.text.Html.fromHtml(warningMessage, android.text.Html.FROM_HTML_MODE_LEGACY))
                .setPositiveButton("Lock", (dialog, which) -> saveAndExit(maxOpensStr, maxMinutesStr, finalLockDays))
                .setNegativeButton("Cancel", null)
                .show();
        } else {
            saveAndExit(maxOpensStr, maxMinutesStr, 0);
        }
    }

    private void saveAndExit(String maxOpens, String maxMinutes, int lockDays) {
        SharedPreferences prefs = getSharedPreferences("CleanphoneSettings", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        editor.putString(groupName + "_maxOpensPerDay", maxOpens);
        editor.putString(groupName + "_maxMinutesPerDay", maxMinutes);
        editor.putString(groupName + "_lockDays", String.valueOf(lockDays));

        // Feature 4: Set Lock Timestamp (NTP Check)
        if (lockDays > 0) {
            long currentTime = TrustedTimeProvider.getCurrentTime();
            long lockUntil = currentTime + (lockDays * 24L * 60L * 60L * 1000L);
            editor.putLong(groupName + "_locked_until", lockUntil);
            
            if (!TrustedTimeProvider.isNTPAvailable()) {
                Toast.makeText(this, "Warning: Network time not available. Using device time.", Toast.LENGTH_LONG).show();
            }
        }

        editor.apply();
        
        // Identify removed apps and clear their limits
        Set<String> removedApps = new HashSet<>(originalApps);
        removedApps.removeAll(selectedApps);
        
        for (String pkg : removedApps) {
            limitManager.clearAppData(pkg);
        }

        // Apply limits to AppLimitManager
        for (String pkg : selectedApps) {
            limitManager.setAppLimits(pkg, Integer.parseInt(maxOpens), Integer.parseInt(maxMinutes));
        }
        
        AppGuardian.reload();
        navigateBack();
    }

    private void confirmDeleteGroup() {
        new AlertDialog.Builder(this)
            .setTitle("Delete Group")
            .setMessage("Are you sure you want to delete '" + groupName + "'?")
            .setPositiveButton("Delete", (dialog, which) -> deleteGroup())
            .setNegativeButton("Cancel", null)
            .show();
    }

    private void deleteGroup() {
        // Clear limits for all apps in this group before deleting
        for (String pkg : selectedApps) {
            limitManager.clearAppData(pkg);
        }

        SharedPreferences prefs = getSharedPreferences("CleanphoneSettings", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        // Remove group settings
        editor.remove(groupName + "_apps");
        editor.remove(groupName + "_websites");
        editor.remove(groupName + "_maxOpensPerDay");
        editor.remove(groupName + "_maxMinutesPerDay");
        editor.remove(groupName + "_lockDays");
        editor.remove(groupName + "_locked_until");

        // Remove from blockgroups list
        try {
            String blockgroupsJson = prefs.getString("blockgroups", "[]");
            JSONArray blockgroups = new JSONArray(blockgroupsJson);
            JSONArray newBlockgroups = new JSONArray();
            for (int i = 0; i < blockgroups.length(); i++) {
                String g = blockgroups.getString(i);
                if (!g.equals(groupName)) {
                    newBlockgroups.put(g);
                }
            }
            editor.putString("blockgroups", newBlockgroups.toString());
            
            // Remove from custom_groups
            String customGroupsJson = prefs.getString("custom_groups", "[]");
            JSONArray customGroups = new JSONArray(customGroupsJson);
            JSONArray newCustomGroups = new JSONArray();
            for (int i = 0; i < customGroups.length(); i++) {
                String g = customGroups.getString(i);
                if (!g.equals(groupName)) {
                    newCustomGroups.put(g);
                }
            }
            editor.putString("custom_groups", newCustomGroups.toString());

        } catch (JSONException e) {
            e.printStackTrace();
        }

        editor.apply();
        AppGuardian.reload();
        navigateBack();
    }

    private void navigateBack() {
        Intent intent = new Intent(this, BlockgroupsActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    // --- Adapter Classes ---

    private static class AppItem {
        String name;
        String packageName;
        Drawable icon;
        boolean isDisabled;

        AppItem(String name, String packageName, Drawable icon, boolean isDisabled) {
            this.name = name;
            this.packageName = packageName;
            this.icon = icon;
            this.isDisabled = isDisabled;
        }
    }

    private class AppAdapter extends RecyclerView.Adapter<AppAdapter.ViewHolder> {
        private List<AppItem> allApps;
        private List<AppItem> filteredApps;
        private Set<String> selectedApps;

        AppAdapter(List<AppItem> apps, Set<String> selectedApps) {
            this.allApps = apps;
            this.filteredApps = new ArrayList<>(apps);
            this.selectedApps = selectedApps;
        }

        void filter(String query) {
            filteredApps.clear();
            if (query.isEmpty()) {
                filteredApps.addAll(allApps);
            } else {
                String lowerQuery = query.toLowerCase();
                for (AppItem app : allApps) {
                    if (app.name.toLowerCase().contains(lowerQuery)) {
                        filteredApps.add(app);
                    }
                }
            }
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_app_selection, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            AppItem app = filteredApps.get(position);
            holder.tvAppName.setText(app.name);
            holder.ivAppIcon.setImageDrawable(app.icon);
            
            // Remove listener to prevent triggering while setting state
            holder.cbAppSelected.setOnCheckedChangeListener(null);
            
            if (app.isDisabled) {
                holder.tvAppName.setTextColor(Color.GRAY);
                holder.cbAppSelected.setEnabled(false);
                holder.cbAppSelected.setChecked(false);
                holder.itemView.setOnClickListener(null);
                holder.itemView.setAlpha(0.5f);
            } else {
                holder.tvAppName.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.text_white));
                holder.cbAppSelected.setEnabled(true);
                holder.cbAppSelected.setChecked(selectedApps.contains(app.packageName));
                holder.itemView.setAlpha(1.0f);
                
                holder.itemView.setOnClickListener(v -> {
                    holder.cbAppSelected.setChecked(!holder.cbAppSelected.isChecked());
                    toggleSelection(app.packageName, holder.cbAppSelected.isChecked());
                });

                holder.cbAppSelected.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    toggleSelection(app.packageName, isChecked);
                });
            }
        }

        private void toggleSelection(String packageName, boolean isSelected) {
            if (isSelected) {
                selectedApps.add(packageName);
            } else {
                selectedApps.remove(packageName);
            }
        }

        @Override
        public int getItemCount() {
            return filteredApps.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            ImageView ivAppIcon;
            TextView tvAppName;
            CheckBox cbAppSelected;

            ViewHolder(View itemView) {
                super(itemView);
                ivAppIcon = itemView.findViewById(R.id.ivAppIcon);
                tvAppName = itemView.findViewById(R.id.tvAppName);
                cbAppSelected = itemView.findViewById(R.id.cbAppSelected);
            }
        }
    }

    private class WebsiteAdapter extends RecyclerView.Adapter<WebsiteAdapter.ViewHolder> {
        private List<String> displayedWebsites;
        private Set<String> selectedWebsites;
        private Set<String> allWebsites;
        private String currentQuery = "";

        WebsiteAdapter(Set<String> selectedWebsites) {
            this.selectedWebsites = selectedWebsites;
            this.allWebsites = new HashSet<>(selectedWebsites);
            this.displayedWebsites = new ArrayList<>(this.allWebsites);
            Collections.sort(this.displayedWebsites);
        }

        void addWebsite(String url) {
            if (!allWebsites.contains(url)) {
                allWebsites.add(url);
                selectedWebsites.add(url);
                filter(currentQuery);
            } else {
                if (!selectedWebsites.contains(url)) {
                    selectedWebsites.add(url);
                    notifyDataSetChanged();
                }
            }
        }

        void filter(String query) {
            currentQuery = query.trim();
            displayedWebsites.clear();

            List<String> sortedAll = new ArrayList<>(allWebsites);
            Collections.sort(sortedAll);
            
            for (String site : sortedAll) {
                if (currentQuery.isEmpty() || site.contains(currentQuery)) {
                    displayedWebsites.add(site);
                }
            }
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_app_selection, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            String url = displayedWebsites.get(position);
            holder.tvAppName.setText(url);
            // Use a placeholder icon for websites
            holder.ivAppIcon.setImageResource(R.drawable.ic_cleanphone_placeholder); 
            
            holder.cbAppSelected.setOnCheckedChangeListener(null);
            holder.cbAppSelected.setChecked(selectedWebsites.contains(url));
            
            holder.itemView.setOnClickListener(v -> {
                holder.cbAppSelected.setChecked(!holder.cbAppSelected.isChecked());
                toggleSelection(url, holder.cbAppSelected.isChecked());
            });

            holder.cbAppSelected.setOnCheckedChangeListener((buttonView, isChecked) -> {
                toggleSelection(url, isChecked);
            });
        }

        private void toggleSelection(String url, boolean isSelected) {
            if (isSelected) {
                selectedWebsites.add(url);
            } else {
                selectedWebsites.remove(url);
            }
            // Refresh list to update the "candidate" status if needed (e.g. if I uncheck the query, it might become a candidate again)
            // But for smooth UX, maybe just keep it checked/unchecked.
            // If I type "google.com", it appears. I check it. It is now in selectedWebsites.
            // If I uncheck it, it is removed from selectedWebsites.
        }

        @Override
        public int getItemCount() {
            return displayedWebsites.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            ImageView ivAppIcon;
            TextView tvAppName;
            CheckBox cbAppSelected;

            ViewHolder(View itemView) {
                super(itemView);
                ivAppIcon = itemView.findViewById(R.id.ivAppIcon);
                tvAppName = itemView.findViewById(R.id.tvAppName);
                cbAppSelected = itemView.findViewById(R.id.cbAppSelected);
            }
        }
    }
}
