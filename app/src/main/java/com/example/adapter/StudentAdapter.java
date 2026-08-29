package com.example.adapter;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.R;
import com.example.model.Student;
import com.example.util.ImageUtils;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.StudentViewHolder> {

    public interface OnStudentClickListener {
        void onStudentClick(Student student);
        void onRecordPaymentClick(Student student);
    }

    private final Context context;
    private List<Student> studentList;
    private final OnStudentClickListener listener;

    public StudentAdapter(Context context, List<Student> studentList, OnStudentClickListener listener) {
        this.context = context;
        this.studentList = (studentList != null) ? studentList : new ArrayList<>();
        this.listener = listener;
    }

    public void updateList(List<Student> newList) {
        this.studentList = (newList != null) ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_student_card, parent, false);
        return new StudentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        Student student = studentList.get(position);

        holder.tvName.setText(student.getName());
        String collegeBase = student.getCollege() != null && !student.getCollege().isEmpty() ? student.getCollege() : "Student";
        String tagSuffix = (student.getMessTag() != null && !student.getMessTag().isEmpty()) ? (" • " + student.getMessTag()) : "";
        String monthsSuffix = student.getMonths() > 0 ? (" • " + student.getMonths() + (student.getMonths() == 1 ? " Mo" : " Mos")) : "";
        holder.tvCollege.setText(collegeBase + tagSuffix + monthsSuffix);
        
        if (student.getMobile() != null && !student.getMobile().trim().isEmpty()) {
            holder.tvMobile.setVisibility(View.VISIBLE);
            holder.tvMobile.setText(student.getMobile());
            holder.btnCall.setVisibility(View.VISIBLE);
            holder.btnCall.setOnClickListener(v -> {
                try {
                    Intent callIntent = new Intent(Intent.ACTION_DIAL);
                    callIntent.setData(Uri.parse("tel:" + student.getMobile().trim()));
                    context.startActivity(callIntent);
                } catch (Exception e) {
                    Toast.makeText(context, "Unable to initiate call: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        } else {
            holder.tvMobile.setVisibility(View.GONE);
            holder.btnCall.setVisibility(View.GONE);
        }

        // Status badge
        boolean isActive = student.isActive();
        holder.tvStatus.setText(student.getStatus().toUpperCase());
        if (isActive) {
            holder.tvStatus.setBackgroundResource(R.drawable.bg_chip_active);
            holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_active_text));
        } else {
            holder.tvStatus.setBackgroundResource(R.drawable.bg_chip_inactive);
            holder.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.status_inactive_text));
        }

        // Financial fields
        holder.tvMonthlyFee.setText(ImageUtils.formatCurrency(student.getMonthlyAmount()));
        holder.tvAmountPaid.setText(ImageUtils.formatCurrency(student.getAmountPaid()));

        if (student.isFullyPaid()) {
            holder.containerBalance.setBackgroundResource(R.drawable.bg_badge_paid);
            holder.tvBalanceLabel.setText("Cleared");
            holder.tvBalanceLabel.setTextColor(ContextCompat.getColor(context, R.color.green_dark));
            holder.tvBalanceAmount.setText("PAID");
            holder.tvBalanceAmount.setTextColor(ContextCompat.getColor(context, R.color.green_dark));
        } else {
            holder.containerBalance.setBackgroundResource(R.drawable.bg_badge_pending);
            holder.tvBalanceLabel.setText("Due");
            holder.tvBalanceLabel.setTextColor(ContextCompat.getColor(context, R.color.amber_dark));
            holder.tvBalanceAmount.setText(ImageUtils.formatCurrency(student.getRemainingAmount()));
            holder.tvBalanceAmount.setTextColor(ContextCompat.getColor(context, R.color.amber_dark));
        }

        // Photo
        ImageUtils.loadPhotoIntoImageView(holder.ivPhoto, student.getPhotoPath());

        // Clicks
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onStudentClick(student);
        });

        holder.btnViewEdit.setOnClickListener(v -> {
            if (listener != null) listener.onStudentClick(student);
        });

        holder.btnRecordPayment.setOnClickListener(v -> {
            if (listener != null) listener.onRecordPaymentClick(student);
        });
    }

    @Override
    public int getItemCount() {
        return studentList.size();
    }

    public static class StudentViewHolder extends RecyclerView.ViewHolder {
        ImageView ivPhoto;
        TextView tvName;
        TextView tvCollege;
        TextView tvMobile;
        TextView tvStatus;
        TextView tvMonthlyFee;
        TextView tvAmountPaid;
        TextView tvBalanceLabel;
        TextView tvBalanceAmount;
        View containerBalance;
        MaterialButton btnCall;
        MaterialButton btnRecordPayment;
        MaterialButton btnViewEdit;

        public StudentViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPhoto = itemView.findViewById(R.id.iv_student_photo);
            tvName = itemView.findViewById(R.id.tv_student_name);
            tvCollege = itemView.findViewById(R.id.tv_student_college);
            tvMobile = itemView.findViewById(R.id.tv_student_mobile);
            tvStatus = itemView.findViewById(R.id.tv_status_badge);
            tvMonthlyFee = itemView.findViewById(R.id.tv_monthly_fee);
            tvAmountPaid = itemView.findViewById(R.id.tv_student_amount);
            tvBalanceLabel = itemView.findViewById(R.id.tv_balance_label);
            tvBalanceAmount = itemView.findViewById(R.id.tv_balance_amount);
            containerBalance = itemView.findViewById(R.id.container_balance);
            btnCall = itemView.findViewById(R.id.btn_call_student);
            btnRecordPayment = itemView.findViewById(R.id.btn_record_payment);
            btnViewEdit = itemView.findViewById(R.id.btn_view_edit);
        }
    }
}
