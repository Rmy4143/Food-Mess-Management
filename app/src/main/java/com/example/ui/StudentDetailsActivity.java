package com.example.ui;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.R;
import com.example.adapter.PaymentAdapter;
import com.example.db.DatabaseHelper;
import com.example.model.Payment;
import com.example.model.Student;
import com.example.util.CloudBackupManager;
import com.example.util.ImageUtils;
import com.example.util.MpinAuthHelper;
import com.example.util.PaymentDialogHelper;
import com.example.util.SessionManager;
import com.example.util.SmsModalHelper;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class StudentDetailsActivity extends AppCompatActivity {

    public static final String EXTRA_STUDENT_ID = "extra_student_id";

    private long studentId = -1;
    private Student currentStudent = null;

    private View layoutDetailsRoot;
    private View vBlurOverlay;

    private ImageButton btnBack;
    private ImageButton btnEdit;
    private ImageButton btnDelete;

    private ImageView ivPhoto;
    private TextView tvName;
    private TextView tvStudentId;
    private TextView tvCollege;
    private TextView tvStatus;

    private MaterialButton btnCall;
    private MaterialButton btnWhatsApp;
    private MaterialButton btnSms;

    private View btnViewReceipt;
    private TextView tvMonthlyFee;
    private TextView tvAmountPaid;
    private LinearLayout containerBalance;
    private TextView tvBalanceLabel;
    private TextView tvBalanceVal;
    private MaterialButton btnRecordFee;
    private MaterialButton btnDuesReminder;

    private TextView tvMobile;
    private TextView tvJoiningDate;
    private TextView tvEndDate;

    private TextView tvNoPayments;
    private RecyclerView rvPaymentHistory;
    private PaymentAdapter paymentAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_details);

        studentId = getIntent().getLongExtra(EXTRA_STUDENT_ID, -1);
        if (studentId <= 0) {
            Toast.makeText(this, "Student record not found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        initViews();
        setupListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStudentDetails();
    }

    private void initViews() {
        layoutDetailsRoot = findViewById(R.id.layout_details_root);
        vBlurOverlay = findViewById(R.id.v_details_blur_overlay);

        btnBack = findViewById(R.id.btn_back_details);
        btnEdit = findViewById(R.id.btn_edit_details);
        btnDelete = findViewById(R.id.btn_delete_details);

        ivPhoto = findViewById(R.id.iv_details_photo);
        tvName = findViewById(R.id.tv_details_name);
        tvStudentId = findViewById(R.id.tv_details_id);
        tvCollege = findViewById(R.id.tv_details_college);
        tvStatus = findViewById(R.id.tv_details_status);

        btnCall = findViewById(R.id.btn_details_call);
        btnWhatsApp = findViewById(R.id.btn_details_whatsapp);
        btnSms = findViewById(R.id.btn_details_sms);

        btnViewReceipt = findViewById(R.id.btn_details_view_receipt);
        tvMonthlyFee = findViewById(R.id.tv_details_monthly_fee);
        tvAmountPaid = findViewById(R.id.tv_details_amount);
        containerBalance = findViewById(R.id.container_details_balance);
        tvBalanceLabel = findViewById(R.id.tv_details_balance_label);
        tvBalanceVal = findViewById(R.id.tv_details_balance_val);
        btnRecordFee = findViewById(R.id.btn_details_record_fee);
        btnDuesReminder = findViewById(R.id.btn_details_dues_reminder);

        tvMobile = findViewById(R.id.tv_details_mobile);
        tvJoiningDate = findViewById(R.id.tv_details_joining_date);
        tvEndDate = findViewById(R.id.tv_details_end_date);

        tvNoPayments = findViewById(R.id.tv_no_student_payments);
        rvPaymentHistory = findViewById(R.id.rv_student_payment_history);

        rvPaymentHistory.setLayoutManager(new LinearLayoutManager(this));
        paymentAdapter = new PaymentAdapter(this, new ArrayList<>(), payment -> {
            Toast.makeText(StudentDetailsActivity.this, "Payment of " + ImageUtils.formatCurrency(payment.getAmount()) + " on " + payment.getMonthPeriod(), Toast.LENGTH_SHORT).show();
        });
        rvPaymentHistory.setAdapter(paymentAdapter);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        // Edit
        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEditStudentActivity.class);
            intent.putExtra(AddEditStudentActivity.EXTRA_EDIT_STUDENT_ID, studentId);
            startActivity(intent);
        });

        // Delete (MPIN protected)
        btnDelete.setOnClickListener(v -> {
            String userEmail = SessionManager.getInstance(this).getUserEmail();
            MpinAuthHelper.promptMpin(
                    this,
                    userEmail,
                    "Delete Student Authorization",
                    "Enter your 4-digit MPIN to delete " + (currentStudent != null ? currentStudent.getName() : "this student") + "'s profile.",
                    () -> {
                        new AlertDialog.Builder(this)
                                .setTitle("Confirm Delete")
                                .setMessage("Are you sure you want to permanently delete this student record?")
                                .setPositiveButton("Delete", (dialog, which) -> {
                                    DatabaseHelper.getInstance(this).deleteStudent(studentId);
                                    CloudBackupManager.getInstance().autoSyncIfEnabled(this);
                                    Toast.makeText(this, "Student record deleted successfully.", Toast.LENGTH_SHORT).show();
                                    finish();
                                })
                                .setNegativeButton("Cancel", null)
                                .show();
                    }
            );
        });

        // Call Action
        btnCall.setOnClickListener(v -> {
            if (currentStudent != null && currentStudent.getMobile() != null && !currentStudent.getMobile().trim().isEmpty()) {
                try {
                    Intent dialIntent = new Intent(Intent.ACTION_DIAL);
                    dialIntent.setData(Uri.parse("tel:" + currentStudent.getMobile().trim()));
                    startActivity(dialIntent);
                } catch (Exception e) {
                    Toast.makeText(this, "Unable to launch phone dialer.", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "No mobile number available for this student.", Toast.LENGTH_SHORT).show();
            }
        });

        // WhatsApp Action
        btnWhatsApp.setOnClickListener(v -> {
            if (currentStudent != null && currentStudent.getMobile() != null && !currentStudent.getMobile().trim().isEmpty()) {
                String cleanNumber = currentStudent.getMobile().replaceAll("[^0-9]", "");
                if (cleanNumber.length() == 10) {
                    cleanNumber = "91" + cleanNumber; // Default to India country code if 10 digits
                }
                String msg = "Hello " + currentStudent.getName() + ", greeting from KumKum Mess.";
                try {
                    Intent waIntent = new Intent(Intent.ACTION_VIEW);
                    waIntent.setData(Uri.parse("https://api.whatsapp.com/send?phone=" + cleanNumber + "&text=" + Uri.encode(msg)));
                    startActivity(waIntent);
                } catch (Exception e) {
                    Toast.makeText(this, "WhatsApp is not installed on this device.", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "No mobile number available for this student.", Toast.LENGTH_SHORT).show();
            }
        });

        // SMS Button -> Opens SMS Modal
        btnSms.setOnClickListener(v -> openSmsModal(SmsModalHelper.SmsTemplateType.WELCOME));

        // Dues Reminder Button -> Opens SMS Modal with Fee Reminder Template
        btnDuesReminder.setOnClickListener(v -> openSmsModal(SmsModalHelper.SmsTemplateType.FEE_REMINDER));

        // View Receipt
        btnViewReceipt.setOnClickListener(v -> {
            if (currentStudent != null) {
                List<Payment> payments = DatabaseHelper.getInstance(this).getPaymentsForStudent(studentId);
                if (!payments.isEmpty()) {
                    Payment latest = payments.get(0);
                    new AlertDialog.Builder(this)
                            .setTitle("Payment Receipt")
                            .setMessage("Student: " + currentStudent.getName() + "\n"
                                    + "Receipt No: #" + latest.getId() + "\n"
                                    + "Amount Paid: " + ImageUtils.formatCurrency(latest.getAmount()) + "\n"
                                    + "Period: " + latest.getMonthPeriod() + "\n"
                                    + "Mode: " + latest.getPaymentMode() + "\n"
                                    + "Notes: " + (latest.getNotes() != null && !latest.getNotes().isEmpty() ? latest.getNotes() : "Mess monthly fee"))
                            .setPositiveButton("OK", null)
                            .show();
                } else {
                    Toast.makeText(this, "No payments recorded yet to view receipt.", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Record Fee Button
        btnRecordFee.setOnClickListener(v -> {
            if (currentStudent != null) {
                String userEmail = SessionManager.getInstance(this).getUserEmail();
                PaymentDialogHelper.showRecordPaymentDialog(this, currentStudent, userEmail, payment -> loadStudentDetails());
            }
        });
    }

    private void openSmsModal(SmsModalHelper.SmsTemplateType templateType) {
        if (currentStudent == null) return;

        // Apply Blur / Defocus Effect
        applyBackgroundBlur(true);

        SmsModalHelper.showSmsDialog(this, currentStudent, templateType, () -> {
            // Remove Blur / Defocus Effect on dismiss
            applyBackgroundBlur(false);
        });
    }

    private void applyBackgroundBlur(boolean enable) {
        if (vBlurOverlay != null) {
            vBlurOverlay.setVisibility(enable ? View.VISIBLE : View.GONE);
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && layoutDetailsRoot != null) {
            if (enable) {
                layoutDetailsRoot.setRenderEffect(RenderEffect.createBlurEffect(18f, 18f, Shader.TileMode.CLAMP));
            } else {
                layoutDetailsRoot.setRenderEffect(null);
            }
        }
    }

    private void loadStudentDetails() {
        DatabaseHelper db = DatabaseHelper.getInstance(this);
        currentStudent = db.getStudentById(studentId);

        if (currentStudent == null) {
            Toast.makeText(this, "Student record no longer exists.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvName.setText(currentStudent.getName());

        // ID badge formatting e.g. KKM-2026-001
        String formattedId = String.format(Locale.US, "KKM-2026-%03d", currentStudent.getId());
        tvStudentId.setText(formattedId);

        tvCollege.setText(currentStudent.getCollege() != null && !currentStudent.getCollege().trim().isEmpty()
                ? currentStudent.getCollege().trim() : "N/A");

        double totalMonthly = currentStudent.getMonthlyAmount();
        double totalPaid = currentStudent.getAmountPaid();
        double remaining = currentStudent.getRemainingAmount();

        if (remaining <= 0) {
            tvStatus.setText("● Fully Paid");
            tvStatus.setBackgroundResource(R.drawable.bg_badge_paid);
            tvStatus.setTextColor(getColor(R.color.status_active_text));

            tvBalanceVal.setText("₹0");
            containerBalance.setBackgroundResource(R.drawable.bg_metric_green_card);
            tvBalanceVal.setTextColor(getColor(R.color.status_active_text));
            tvBalanceLabel.setTextColor(getColor(R.color.status_active_text));
        } else {
            tvStatus.setText("● Partial Payment");
            tvStatus.setBackgroundResource(R.drawable.bg_badge_pending);
            tvStatus.setTextColor(getColor(R.color.amber_dark));

            tvBalanceVal.setText(ImageUtils.formatCurrency(remaining));
            containerBalance.setBackgroundResource(R.drawable.bg_metric_red_card);
            tvBalanceVal.setTextColor(getColor(R.color.danger_red));
            tvBalanceLabel.setTextColor(getColor(R.color.danger_red));
        }

        tvMonthlyFee.setText(ImageUtils.formatCurrency(totalMonthly));
        tvAmountPaid.setText(ImageUtils.formatCurrency(totalPaid));

        tvMobile.setText(currentStudent.getMobile() != null && !currentStudent.getMobile().trim().isEmpty()
                ? currentStudent.getMobile().trim() : "N/A");

        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
        long joinTs = currentStudent.getEnrollmentDate() > 0 ? currentStudent.getEnrollmentDate() : currentStudent.getCreatedAt();
        long endTs = currentStudent.getEndDate() > 0 ? currentStudent.getEndDate() : (joinTs + 30L * 24 * 60 * 60 * 1000);

        tvJoiningDate.setText(sdf.format(new Date(joinTs)));
        tvEndDate.setText(sdf.format(new Date(endTs)));

        if (currentStudent.getPhotoPath() != null && !currentStudent.getPhotoPath().isEmpty()) {
            ivPhoto.setImageBitmap(ImageUtils.loadScaledBitmap(currentStudent.getPhotoPath(), 250, 250));
        } else {
            ivPhoto.setImageResource(R.drawable.ic_person);
        }

        // Load Student's Payments
        List<Payment> studentPayments = db.getPaymentsForStudent(studentId);
        if (studentPayments.isEmpty()) {
            tvNoPayments.setVisibility(View.VISIBLE);
            rvPaymentHistory.setVisibility(View.GONE);
            paymentAdapter.updateList(new ArrayList<>());
        } else {
            tvNoPayments.setVisibility(View.GONE);
            rvPaymentHistory.setVisibility(View.VISIBLE);
            paymentAdapter.updateList(studentPayments);
        }
    }
}
