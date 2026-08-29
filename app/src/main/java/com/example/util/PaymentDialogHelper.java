package com.example.util;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.example.R;
import com.example.db.DatabaseHelper;
import com.example.model.Payment;
import com.example.model.Student;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class PaymentDialogHelper {

    public interface OnPaymentSavedListener {
        void onPaymentSaved(Payment payment);
    }

    public static void showRecordPaymentDialog(
            final Context context,
            final Student student,
            final String userEmail,
            final OnPaymentSavedListener listener
    ) {
        if (context == null || student == null) return;

        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_record_payment, null);
        dialog.setContentView(view);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(
                    (int) (context.getResources().getDisplayMetrics().widthPixels * 0.92),
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }

        TextView tvStudentName = view.findViewById(R.id.tv_dialog_student_name);
        TextView tvRemainingBalance = view.findViewById(R.id.tv_dialog_remaining_balance);
        EditText etAmount = view.findViewById(R.id.et_payment_amount);
        EditText etMonth = view.findViewById(R.id.et_payment_month);
        RadioGroup rgMode = view.findViewById(R.id.rg_payment_mode);
        EditText etNote = view.findViewById(R.id.et_payment_note);
        MaterialButton btnCancel = view.findViewById(R.id.btn_cancel_payment);
        MaterialButton btnConfirm = view.findViewById(R.id.btn_confirm_payment);

        tvStudentName.setText("Student: " + student.getName());
        tvRemainingBalance.setText(ImageUtils.formatCurrency(student.getRemainingAmount()));

        // Pre-fill current month
        SimpleDateFormat monthFormat = new SimpleDateFormat("MMMM yyyy", Locale.getDefault());
        etMonth.setText(monthFormat.format(new Date()));

        // Suggest remaining balance if > 0
        if (student.getRemainingAmount() > 0) {
            etAmount.setText(String.format(Locale.US, "%.2f", student.getRemainingAmount()));
        } else {
            etAmount.setText(String.format(Locale.US, "%.2f", student.getMonthlyAmount()));
        }

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnConfirm.setOnClickListener(v -> {
            String amountStr = etAmount.getText().toString().trim();
            String monthYear = etMonth.getText().toString().trim();
            String note = etNote.getText().toString().trim();

            if (amountStr.isEmpty()) {
                etAmount.setError("Enter payment amount");
                etAmount.requestFocus();
                return;
            }

            double amount;
            try {
                amount = Double.parseDouble(amountStr);
                if (amount <= 0) {
                    etAmount.setError("Amount must be greater than 0");
                    return;
                }
            } catch (NumberFormatException e) {
                etAmount.setError("Invalid numeric format");
                return;
            }

            if (monthYear.isEmpty()) {
                etMonth.setError("Month period is required");
                etMonth.requestFocus();
                return;
            }

            String paymentMode = "Cash";
            int checkedId = rgMode.getCheckedRadioButtonId();
            if (checkedId == R.id.rb_upi) {
                paymentMode = "UPI";
            } else if (checkedId == R.id.rb_bank) {
                paymentMode = "Bank / Online";
            }

            Payment payment = new Payment(
                    userEmail,
                    student.getId(),
                    student.getName(),
                    amount,
                    System.currentTimeMillis(),
                    monthYear,
                    paymentMode,
                    note
            );

            DatabaseHelper db = DatabaseHelper.getInstance(context);
            long paymentId = db.recordPayment(payment);

            if (paymentId > 0) {
                payment.setId(paymentId);
                NotificationHelper.notifyPaymentRecorded(context, student.getName(), amount);
                Toast.makeText(context, "Payment of " + ImageUtils.formatCurrency(amount) + " recorded!", Toast.LENGTH_SHORT).show();

                // Trigger auto-backup
                CloudBackupManager.getInstance().autoSyncIfEnabled(context);

                if (listener != null) {
                    listener.onPaymentSaved(payment);
                }
                dialog.dismiss();
            } else {
                Toast.makeText(context, "Failed to save payment record.", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }
}
