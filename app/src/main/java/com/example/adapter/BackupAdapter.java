package com.example.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.R;
import com.example.model.BackupRecord;
import com.example.util.ImageUtils;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BackupAdapter extends RecyclerView.Adapter<BackupAdapter.BackupViewHolder> {

    public interface OnBackupRestoreClickListener {
        void onRestoreClick(BackupRecord record);
    }

    private final Context context;
    private List<BackupRecord> backupList;
    private final OnBackupRestoreClickListener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());

    public BackupAdapter(Context context, List<BackupRecord> backupList, OnBackupRestoreClickListener listener) {
        this.context = context;
        this.backupList = (backupList != null) ? backupList : new ArrayList<>();
        this.listener = listener;
    }

    public void updateList(List<BackupRecord> newList) {
        this.backupList = (newList != null) ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BackupViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_backup_version, parent, false);
        return new BackupViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BackupViewHolder holder, int position) {
        BackupRecord backup = backupList.get(position);

        String dateStr = dateFormat.format(new Date(backup.getTimestamp()));
        holder.tvTitle.setText(backup.getBackupName() + " (" + dateStr + ")");
        holder.tvStats.setText(backup.getStudentCount() + " Students • " + backup.getPaymentCount() + " Payments • " + ImageUtils.formatCurrency(backup.getTotalAmount()));

        holder.btnRestore.setOnClickListener(v -> {
            if (listener != null) listener.onRestoreClick(backup);
        });
    }

    @Override
    public int getItemCount() {
        return backupList.size();
    }

    public static class BackupViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle;
        TextView tvStats;
        MaterialButton btnRestore;

        public BackupViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_backup_title);
            tvStats = itemView.findViewById(R.id.tv_backup_stats);
            btnRestore = itemView.findViewById(R.id.btn_restore_this);
        }
    }
}
