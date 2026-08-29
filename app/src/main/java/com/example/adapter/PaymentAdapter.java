package com.example.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.R;
import com.example.model.Payment;
import com.example.util.ImageUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class PaymentAdapter extends RecyclerView.Adapter<PaymentAdapter.PaymentViewHolder> {

    public interface OnPaymentClickListener {
        void onPaymentClick(Payment payment);
    }

    private final Context context;
    private List<Payment> paymentList;
    private final OnPaymentClickListener listener;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());

    public PaymentAdapter(Context context, List<Payment> paymentList, OnPaymentClickListener listener) {
        this.context = context;
        this.paymentList = (paymentList != null) ? paymentList : new ArrayList<>();
        this.listener = listener;
    }

    public void updateList(List<Payment> newList) {
        this.paymentList = (newList != null) ? newList : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PaymentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_payment_record, parent, false);
        return new PaymentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PaymentViewHolder holder, int position) {
        Payment payment = paymentList.get(position);

        holder.tvStudentName.setText(payment.getStudentName());
        
        String dateStr = dateFormat.format(new Date(payment.getPaymentDate()));
        String durationStr = payment.getMonths() > 0 ? (" • " + payment.getMonths() + (payment.getMonths() == 1 ? " Mo" : " Mos")) : "";
        holder.tvMonthDate.setText(payment.getMonthYear() + durationStr + " • " + dateStr);

        String note = (payment.getNotes() != null && !payment.getNotes().trim().isEmpty()) ? (" • " + payment.getNotes().trim()) : "";
        String verifiedStr = (payment.getVerifiedBy() != null && !payment.getVerifiedBy().isEmpty()) ? (" • Verified by " + payment.getVerifiedBy()) : "";
        holder.tvModeNote.setText("Via " + payment.getPaymentMode() + verifiedStr + note);

        holder.tvAmount.setText("+" + ImageUtils.formatCurrency(payment.getAmount()));

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onPaymentClick(payment);
        });
    }

    @Override
    public int getItemCount() {
        return paymentList.size();
    }

    public static class PaymentViewHolder extends RecyclerView.ViewHolder {
        TextView tvStudentName;
        TextView tvMonthDate;
        TextView tvModeNote;
        TextView tvAmount;

        public PaymentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvStudentName = itemView.findViewById(R.id.tv_payment_student_name);
            tvMonthDate = itemView.findViewById(R.id.tv_payment_month_date);
            tvModeNote = itemView.findViewById(R.id.tv_payment_mode_note);
            tvAmount = itemView.findViewById(R.id.tv_payment_amount);
        }
    }
}
