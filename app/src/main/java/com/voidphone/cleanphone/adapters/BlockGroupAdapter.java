package com.voidphone.cleanphone.adapters;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.voidphone.cleanphone.R;
import com.voidphone.cleanphone.TrustedTimeProvider;
import java.util.ArrayList;
import java.util.List;

public class BlockGroupAdapter extends RecyclerView.Adapter<BlockGroupAdapter.ViewHolder> {

    private List<String> groups = new ArrayList<>();
    private final OnGroupClickListener listener;
    private final Context context;

    public interface OnGroupClickListener {
        void onGroupClick(String groupName);
    }

    public BlockGroupAdapter(Context context, OnGroupClickListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setGroups(List<String> groups) {
        this.groups = groups;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_block_group, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        String groupName = groups.get(position);
        holder.bind(groupName, listener, context);
    }

    @Override
    public int getItemCount() {
        return groups.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvGroupName;
        private final TextView tvLockStatus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvGroupName = itemView.findViewById(R.id.tvGroupName);
            tvLockStatus = itemView.findViewById(R.id.tvLockStatus);
        }

        public void bind(String groupName, OnGroupClickListener listener, Context context) {
            // Check lock status
            SharedPreferences prefs = context.getSharedPreferences("CleanphoneSettings", Context.MODE_PRIVATE);
            long lockedUntil = prefs.getLong(groupName + "_locked_until", 0);
            TrustedTimeProvider.LockStatus status = TrustedTimeProvider.checkLockStatus(lockedUntil);

            if (status.isLocked) {
                tvGroupName.setText("🔒 " + groupName);
                itemView.setAlpha(0.5f);
                
                tvLockStatus.setVisibility(View.VISIBLE);
                tvLockStatus.setText("Locked until " + getFormattedDate(lockedUntil));
            } else {
                tvGroupName.setText(groupName);
                itemView.setAlpha(1.0f);
                tvLockStatus.setVisibility(View.GONE);
            }
            
            itemView.setOnClickListener(v -> listener.onGroupClick(groupName));
        }

        private String getFormattedDate(long timestamp) {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd.MM.yyyy HH:mm", java.util.Locale.getDefault());
            return sdf.format(new java.util.Date(timestamp));
        }
    }
}
