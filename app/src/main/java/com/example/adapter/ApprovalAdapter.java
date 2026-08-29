package com.example.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.R;
import com.example.model.Registration;
import com.google.android.material.button.MaterialButton;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ApprovalAdapter extends RecyclerView.Adapter<ApprovalAdapter.ApprovalViewHolder> {

    public interface OnApprovalActionListener {
        void onVerifyPayment(Registration registration);
        void onReject(Registration registration);
    }

    private final Context context;
    private List<Registration> registrationList;
    private final OnApprovalActionListener listener;
    private final NumberFormat currencyFormat;

    public ApprovalAdapter(Context context, List<Registration> registrationList, OnApprovalActionListener listener) {
        this.context = context;
        this.registrationList = (registrationList != null) ? registrationList : new ArrayList<>();
        this.listener = listener;
        this.currencyFormat = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));
    }

    public void updateList(List<Registration> newList) {
        this.registrationList = (newList != null) ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ApprovalViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_approval_card, parent, false);
        return new ApprovalViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ApprovalViewHolder holder, int position) {
        Registration reg = registrationList.get(position);

        // Name and initials
        holder.tvStudentName.setText(reg.getName());
        holder.tvAvatarInitials.setText(getInitials(reg.getName()));

        // Submission ID
        if (reg.getGoogleFormSubmissionId() != null && !reg.getGoogleFormSubmissionId().isEmpty()) {
            holder.tvSubmissionId.setText("Form ID: " + reg.getGoogleFormSubmissionId());
        } else {
            holder.tvSubmissionId.setText("Google Form Response");
        }

        // Status badge
        holder.tvStatusBadge.setText(reg.getStatus());

        // College
        String college = reg.getCollege();
        holder.tvCollege.setText(college != null && !college.isEmpty() ? college : "Student");

        // Mobile
        holder.tvMobile.setText(reg.getMobile());

        // Duration / Months
        int months = reg.getMonths();
        holder.tvMonths.setText(months + (months == 1 ? " Month" : " Months"));

        // Mess Tag
        String tag = reg.getMessTag();
        holder.tvMessTag.setText("Tag: " + (tag != null && !tag.isEmpty() ? tag : "KUMKUM"));

        // Declared Amount
        holder.tvAmount.setText(formatCurrency(reg.getDeclaredAmount()));

        // Action Buttons
        holder.btnVerifyPayment.setOnClickListener(v -> {
            if (listener != null) {
                listener.onVerifyPayment(reg);
            }
        });

        holder.btnReject.setOnClickListener(v -> {
            if (listener != null) {
                listener.onReject(reg);
            }
        });
    }

    @Override
    public int getItemCount() {
        return registrationList != null ? registrationList.size() : 0;
    }

    private String getInitials(String name) {
        if (name == null || name.trim().isEmpty()) return "ST";
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        } else {
            return ("" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
        }
    }

    private String formatCurrency(double amount) {
        try {
            return currencyFormat.format(amount);
        } catch (Exception e) {
            return "₹" + String.format(Locale.getDefault(), "%,.0f", amount);
        }
    }

    static class ApprovalViewHolder extends RecyclerView.ViewHolder {
        final TextView tvAvatarInitials;
        final TextView tvStudentName;
        final TextView tvSubmissionId;
        final TextView tvStatusBadge;
        final TextView tvCollege;
        final TextView tvMobile;
        final TextView tvMonths;
        final TextView tvMessTag;
        final TextView tvAmount;
        final MaterialButton btnReject;
        final MaterialButton btnVerifyPayment;

        public ApprovalViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAvatarInitials = itemView.findViewById(R.id.text_approval_avatar_initials);
            tvStudentName = itemView.findViewById(R.id.text_approval_student_name);
            tvSubmissionId = itemView.findViewById(R.id.text_approval_submission_id);
            tvStatusBadge = itemView.findViewById(R.id.text_approval_status_badge);
            tvCollege = itemView.findViewById(R.id.text_approval_college);
            tvMobile = itemView.findViewById(R.id.text_approval_mobile);
            tvMonths = itemView.findViewById(R.id.text_approval_months);
            tvMessTag = itemView.findViewById(R.id.text_approval_mess_tag);
            tvAmount = itemView.findViewById(R.id.text_approval_amount);
            btnReject = itemView.findViewById(R.id.button_approval_reject);
            btnVerifyPayment = itemView.findViewById(R.id.button_approval_verify_payment);
        }
    }
}
