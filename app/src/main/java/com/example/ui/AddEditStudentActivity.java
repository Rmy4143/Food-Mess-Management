package com.example.ui;

import android.Manifest;
import android.app.DatePickerDialog;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.R;
import com.example.db.DatabaseHelper;
import com.example.model.Payment;
import com.example.model.Student;
import com.example.util.CloudBackupManager;
import com.example.util.ImageUtils;
import com.example.util.NotificationHelper;
import com.example.util.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class AddEditStudentActivity extends AppCompatActivity {

    public static final String EXTRA_EDIT_STUDENT_ID = "extra_edit_student_id";

    private long editStudentId = -1;
    private Student editingStudent = null;
    private String currentPhotoPath = null;
    private Uri tempCameraUri = null;

    private ImageButton btnBack;
    private TextView tvTitle;
    private FrameLayout layoutPhotoContainer;
    private ImageView ivPhoto;
    private MaterialButton btnTakePhotoUpload;
    private TextView tvRemovePhoto;

    private TextInputEditText etName;
    private TextInputEditText etMobile;
    private TextInputEditText etCollege;
    private TextInputEditText etJoiningDate;
    private TextInputEditText etTotalFees;
    private TextInputEditText etFeesPaid;

    private TextView tvBalanceFormula;
    private TextView tvRemainingBalanceValue;
    private View dotPaymentStatus;
    private TextView tvPaymentStatusLabel;

    private MaterialButton btnCancel;
    private MaterialButton btnSave;

    private final Calendar joiningCalendar = Calendar.getInstance();
    private final Calendar endCalendar = Calendar.getInstance();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy", Locale.getDefault());

    private final ActivityResultLauncher<Uri> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.TakePicture(),
            result -> {
                if (result && tempCameraUri != null) {
                    try {
                        String savedPath = ImageUtils.saveImageFromUri(this, tempCameraUri);
                        if (savedPath != null) {
                            currentPhotoPath = savedPath;
                            ivPhoto.setPadding(0, 0, 0, 0);
                            ivPhoto.setScaleType(ImageView.ScaleType.CENTER_CROP);
                            ivPhoto.setImageBitmap(ImageUtils.loadScaledBitmap(savedPath, 250, 250));
                            tvRemovePhoto.setVisibility(View.VISIBLE);
                        }
                    } catch (Exception e) {
                        Toast.makeText(this, "Error processing camera photo.", Toast.LENGTH_SHORT).show();
                    }
                }
            }
    );

    private final ActivityResultLauncher<String> galleryLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    try {
                        String savedPath = ImageUtils.saveImageFromUri(this, uri);
                        if (savedPath != null) {
                            currentPhotoPath = savedPath;
                            ivPhoto.setPadding(0, 0, 0, 0);
                            ivPhoto.setScaleType(ImageView.ScaleType.CENTER_CROP);
                            ivPhoto.setImageBitmap(ImageUtils.loadScaledBitmap(savedPath, 250, 250));
                            tvRemovePhoto.setVisibility(View.VISIBLE);
                        }
                    } catch (Exception e) {
                        Toast.makeText(this, "Error processing gallery photo.", Toast.LENGTH_SHORT).show();
                    }
                }
            }
    );

    private final ActivityResultLauncher<String> cameraPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            isGranted -> {
                if (isGranted) {
                    launchCamera();
                } else {
                    galleryLauncher.launch("image/*");
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_student);

        editStudentId = getIntent().getLongExtra(EXTRA_EDIT_STUDENT_ID, -1);

        initViews();
        setupListeners();

        // Default end date is 1 month ahead
        endCalendar.add(Calendar.MONTH, 1);
        updateDateLabels();

        if (editStudentId > 0) {
            loadStudentForEditing();
        } else {
            // Default fee from session
            SessionManager session = SessionManager.getInstance(this);
            double defaultFee = session.getDefaultFee() > 0 ? session.getDefaultFee() : 4500.0;
            etTotalFees.setText(String.format(Locale.US, "%.0f", defaultFee));
            etFeesPaid.setText("0");
            updateRemainingBalance();
        }
    }

    private void initViews() {
        btnBack = findViewById(R.id.btn_back_form);
        tvTitle = findViewById(R.id.tv_form_title);
        layoutPhotoContainer = findViewById(R.id.layout_photo_container);
        ivPhoto = findViewById(R.id.iv_form_photo);
        btnTakePhotoUpload = findViewById(R.id.btn_take_photo_upload);
        tvRemovePhoto = findViewById(R.id.tv_remove_photo);

        etName = findViewById(R.id.et_student_name);
        etMobile = findViewById(R.id.et_student_mobile);
        etCollege = findViewById(R.id.et_student_college);
        etJoiningDate = findViewById(R.id.et_joining_date);
        etTotalFees = findViewById(R.id.et_total_fees);
        etFeesPaid = findViewById(R.id.et_fees_paid);

        tvBalanceFormula = findViewById(R.id.tv_balance_formula);
        tvRemainingBalanceValue = findViewById(R.id.tv_remaining_balance_value);
        dotPaymentStatus = findViewById(R.id.dot_payment_status);
        tvPaymentStatusLabel = findViewById(R.id.tv_payment_status_label);

        btnCancel = findViewById(R.id.btn_cancel_student_action);
        btnSave = findViewById(R.id.btn_save_student);
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());
        btnCancel.setOnClickListener(v -> finish());

        layoutPhotoContainer.setOnClickListener(v -> promptPhotoChoice());
        btnTakePhotoUpload.setOnClickListener(v -> promptPhotoChoice());

        tvRemovePhoto.setOnClickListener(v -> {
            currentPhotoPath = null;
            ivPhoto.setImageResource(R.drawable.ic_camera);
            ivPhoto.setPadding(22, 22, 22, 22);
            ivPhoto.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
            tvRemovePhoto.setVisibility(View.GONE);
        });

        // Date Picker
        etJoiningDate.setOnClickListener(v -> showJoiningDatePicker());

        // Balance Calculator Watcher
        TextWatcher feeWatcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateRemainingBalance();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };

        etTotalFees.addTextChangedListener(feeWatcher);
        etFeesPaid.addTextChangedListener(feeWatcher);

        btnSave.setOnClickListener(v -> saveStudent());
    }

    private void promptPhotoChoice() {
        String[] options = {"Take Photo with Camera", "Choose from Gallery"};
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Upload Customer Photo")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        checkCameraPermissionAndLaunch();
                    } else {
                        galleryLauncher.launch("image/*");
                    }
                })
                .show();
    }

    private void showJoiningDatePicker() {
        DatePickerDialog picker = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    joiningCalendar.set(Calendar.YEAR, year);
                    joiningCalendar.set(Calendar.MONTH, month);
                    joiningCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    endCalendar.setTimeInMillis(joiningCalendar.getTimeInMillis());
                    endCalendar.add(Calendar.MONTH, 1);
                    updateDateLabels();
                },
                joiningCalendar.get(Calendar.YEAR),
                joiningCalendar.get(Calendar.MONTH),
                joiningCalendar.get(Calendar.DAY_OF_MONTH)
        );
        picker.show();
    }

    private void updateDateLabels() {
        etJoiningDate.setText(dateFormat.format(joiningCalendar.getTime()));
    }

    private void updateRemainingBalance() {
        double total = 0.0;
        double paid = 0.0;
        try {
            if (etTotalFees.getText() != null && !etTotalFees.getText().toString().trim().isEmpty()) {
                total = Double.parseDouble(etTotalFees.getText().toString().trim());
            }
        } catch (Exception ignored) {}

        try {
            if (etFeesPaid.getText() != null && !etFeesPaid.getText().toString().trim().isEmpty()) {
                paid = Double.parseDouble(etFeesPaid.getText().toString().trim());
            }
        } catch (Exception ignored) {}

        double balance = Math.max(0.0, total - paid);
        String formattedTotal = String.format(Locale.US, "₹%,.0f", total);
        String formattedPaid = String.format(Locale.US, "₹%,.0f", paid);
        String formattedBalance = String.format(Locale.US, "₹%,.0f", balance);

        tvBalanceFormula.setText("Total Fees (" + formattedTotal + ") - Paid (" + formattedPaid + ")");
        tvRemainingBalanceValue.setText(formattedBalance);

        if (balance <= 0 && total > 0) {
            tvRemainingBalanceValue.setTextColor(ContextCompat.getColor(this, R.color.status_active_text));
            dotPaymentStatus.setBackgroundResource(R.drawable.bg_circle_green);
            tvPaymentStatusLabel.setText("Fully Paid");
            tvPaymentStatusLabel.setTextColor(ContextCompat.getColor(this, R.color.status_active_text));
        } else {
            tvRemainingBalanceValue.setTextColor(ContextCompat.getColor(this, R.color.brand_crimson));
            dotPaymentStatus.setBackgroundResource(R.drawable.bg_circle_red);
            tvPaymentStatusLabel.setText("Pending Payment");
            tvPaymentStatusLabel.setTextColor(ContextCompat.getColor(this, R.color.brand_crimson));
        }
    }

    private void checkCameraPermissionAndLaunch() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            launchCamera();
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void launchCamera() {
        try {
            File photoFile = ImageUtils.createImageFile(this);
            if (photoFile != null) {
                tempCameraUri = ImageUtils.getUriForFile(this, photoFile);
                cameraLauncher.launch(tempCameraUri);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Unable to initialize camera.", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadStudentForEditing() {
        tvTitle.setText("Edit Customer / Student");
        btnSave.setText("Update Record");

        DatabaseHelper db = DatabaseHelper.getInstance(this);
        editingStudent = db.getStudentById(editStudentId);

        if (editingStudent != null) {
            etName.setText(editingStudent.getName());
            etMobile.setText(editingStudent.getMobile());
            etCollege.setText(editingStudent.getCollege());

            if (editingStudent.getEnrollmentDate() > 0) {
                joiningCalendar.setTimeInMillis(editingStudent.getEnrollmentDate());
            }
            if (editingStudent.getEndDate() > 0) {
                endCalendar.setTimeInMillis(editingStudent.getEndDate());
            }
            updateDateLabels();

            etTotalFees.setText(String.format(Locale.US, "%.0f", editingStudent.getMonthlyAmount()));
            etFeesPaid.setText(String.format(Locale.US, "%.0f", editingStudent.getAmountPaid()));
            updateRemainingBalance();

            currentPhotoPath = editingStudent.getPhotoPath();
            if (currentPhotoPath != null && !currentPhotoPath.isEmpty()) {
                ivPhoto.setPadding(0, 0, 0, 0);
                ivPhoto.setScaleType(ImageView.ScaleType.CENTER_CROP);
                ivPhoto.setImageBitmap(ImageUtils.loadScaledBitmap(currentPhotoPath, 250, 250));
                tvRemovePhoto.setVisibility(View.VISIBLE);
            }
        }
    }

    private void saveStudent() {
        String name = etName.getText() != null ? etName.getText().toString().trim() : "";
        String mobile = etMobile.getText() != null ? etMobile.getText().toString().trim() : "";
        String college = etCollege.getText() != null ? etCollege.getText().toString().trim() : "";
        String totalStr = etTotalFees.getText() != null ? etTotalFees.getText().toString().trim() : "";
        String paidStr = etFeesPaid.getText() != null ? etFeesPaid.getText().toString().trim() : "";

        if (name.isEmpty()) {
            etName.setError("Student full name is required");
            etName.requestFocus();
            return;
        }

        if (mobile.isEmpty()) {
            etMobile.setError("Phone number is required");
            etMobile.requestFocus();
            return;
        }

        double totalFees = 4500.0;
        if (!totalStr.isEmpty()) {
            try {
                totalFees = Double.parseDouble(totalStr);
            } catch (Exception ignored) {}
        }

        double feesPaid = 0.0;
        if (!paidStr.isEmpty()) {
            try {
                feesPaid = Double.parseDouble(paidStr);
            } catch (Exception ignored) {}
        }

        boolean isActive = true;
        String userEmail = SessionManager.getInstance(this).getUserEmail();
        DatabaseHelper db = DatabaseHelper.getInstance(this);

        long joiningDate = joiningCalendar.getTimeInMillis();
        long endDate = endCalendar.getTimeInMillis();

        if (editStudentId > 0 && editingStudent != null) {
            editingStudent.setName(name);
            editingStudent.setMobile(mobile);
            editingStudent.setCollege(college);
            editingStudent.setMonthlyAmount(totalFees);
            editingStudent.setAmountPaid(feesPaid);
            editingStudent.setEnrollmentDate(joiningDate);
            editingStudent.setEndDate(endDate);
            editingStudent.setActive(isActive);
            editingStudent.setPhotoPath(currentPhotoPath);

            db.updateStudent(editingStudent);
            Toast.makeText(this, "Customer record updated successfully!", Toast.LENGTH_SHORT).show();
        } else {
            Student newStudent = new Student(
                    userEmail,
                    name,
                    20,
                    college,
                    "",
                    feesPaid,
                    currentPhotoPath,
                    isActive,
                    mobile,
                    totalFees
            );
            newStudent.setEnrollmentDate(joiningDate);
            newStudent.setEndDate(endDate);

            long newId = db.insertStudent(newStudent);
            if (newId > 0 && feesPaid > 0) {
                // Record initial payment entry
                Payment payment = new Payment(
                        userEmail,
                        newId,
                        name,
                        feesPaid,
                        System.currentTimeMillis(),
                        "Initial Joining Fee",
                        "Cash",
                        "Joining deposit"
                );
                db.recordPayment(payment);
            }

            NotificationHelper.notifyStudentEnrolled(this, name);
            Toast.makeText(this, "Customer enrolled successfully!", Toast.LENGTH_SHORT).show();
        }

        // Trigger Auto-sync
        CloudBackupManager.getInstance().autoSyncIfEnabled(this);

        finish();
    }
}
