package com.example.ui;

import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.R;
import com.example.adapter.BackupAdapter;
import com.example.db.DatabaseHelper;
import com.example.model.BackupRecord;
import com.example.model.User;
import com.example.util.BrevoOtpService;
import com.example.util.CloudBackupManager;
import com.example.util.MpinAuthHelper;
import com.example.util.SecurityUtils;
import com.example.util.SessionManager;
import com.google.android.material.button.MaterialButton;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class SettingsFragment extends Fragment {

    private TextView tvCurrentLang;
    private ImageButton btnRefreshBackup;
    private TextView tvLastBackup;
    private MaterialButton btnCreateBackup;
    private TextView tvBackupSlotCount;
    private LinearLayout layoutEmptyBackups;
    private RecyclerView rvSettingsBackups;

    private TextView tvAvatarLetter;
    private TextView tvOwnerName;
    private TextView tvEmailMobile;
    private View btnLogoutPill;

    private MaterialButton btnChangeMpin;
    private MaterialButton btnLanguage;
    private MaterialButton btnResetAccount;
    private MaterialButton btnContactDev;

    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault());

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_settings, container, false);
        initViews(root);
        setupListeners();
        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadProfileData();
    }

    private void initViews(View root) {
        btnChangeMpin = root.findViewById(R.id.btn_settings_change_mpin);
        tvCurrentLang = root.findViewById(R.id.tv_settings_current_lang);
        btnLanguage = root.findViewById(R.id.btn_settings_language);

        btnRefreshBackup = root.findViewById(R.id.btn_settings_refresh_backup);
        tvLastBackup = root.findViewById(R.id.tv_settings_last_backup);
        btnCreateBackup = root.findViewById(R.id.btn_settings_create_backup);
        tvBackupSlotCount = root.findViewById(R.id.tv_backup_slot_count);
        layoutEmptyBackups = root.findViewById(R.id.layout_empty_backups_card);
        rvSettingsBackups = root.findViewById(R.id.rv_settings_backups);

        tvAvatarLetter = root.findViewById(R.id.tv_settings_avatar_letter);
        tvOwnerName = root.findViewById(R.id.tv_settings_owner_name);
        tvEmailMobile = root.findViewById(R.id.tv_settings_email_mobile);
        btnLogoutPill = root.findViewById(R.id.btn_settings_logout_pill);

        btnResetAccount = root.findViewById(R.id.btn_settings_reset_account);
        btnContactDev = root.findViewById(R.id.btn_settings_contact_developer);
    }

    private void setupListeners() {
        SessionManager session = SessionManager.getInstance(getContext());

        btnChangeMpin.setOnClickListener(v -> {
            String[] options = {"Verify with Current MPIN", "Forgot MPIN? Reset via Email OTP"};
            new AlertDialog.Builder(getContext())
                    .setTitle("Update Security MPIN")
                    .setItems(options, (dialog, which) -> {
                        if (which == 0) {
                            MpinAuthHelper.promptMpin(
                                    getContext(),
                                    session.getUserEmail(),
                                    "Verify Current MPIN",
                                    "Enter your current MPIN before creating a new one.",
                                    this::showChangeMpinDialog
                            );
                        } else {
                            sendOtpForMpinReset(session.getUserEmail(), session.getOwnerName());
                        }
                    })
                    .show();
        });

        btnLanguage.setOnClickListener(v -> {
            String[] languages = {"English", "हिन्दी (Hindi)", "मराठी (Marathi)", "ગુજરાતી (Gujarati)"};
            new AlertDialog.Builder(getContext())
                    .setTitle("Select Application Language")
                    .setItems(languages, (dialog, which) -> {
                        tvCurrentLang.setText("Current Language: " + languages[which]);
                        Toast.makeText(getContext(), "Language set to " + languages[which], Toast.LENGTH_SHORT).show();
                    })
                    .show();
        });

        btnRefreshBackup.setOnClickListener(v -> performBackup());
        btnCreateBackup.setOnClickListener(v -> performBackup());

        btnLogoutPill.setOnClickListener(v -> {
            new AlertDialog.Builder(getContext())
                    .setTitle("Sign Out")
                    .setMessage("Are you sure you want to sign out of KumKum Mess Management?")
                    .setPositiveButton("Sign Out", (dialog, which) -> {
                        session.logout();
                        Intent intent = new Intent(getContext(), AuthActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        btnResetAccount.setOnClickListener(v -> {
            MpinAuthHelper.promptMpin(
                    getContext(),
                    session.getUserEmail(),
                    "Authorize Account Data Reset",
                    "Warning: This will delete all enrolled students and payment history from this device.",
                    this::performAccountReset
            );
        });

        btnContactDev.setOnClickListener(v -> showContactDeveloperDialog());
    }

    private void loadProfileData() {
        if (getContext() == null) return;
        SessionManager session = SessionManager.getInstance(getContext());
        String email = session.getUserEmail();
        DatabaseHelper db = DatabaseHelper.getInstance(getContext());
        User user = db.getUserByEmail(email);

        String owner = session.getOwnerName();
        String mobile = session.getMobile();

        if (user != null) {
            owner = user.getOwnerName();
            mobile = user.getMobile();
        }

        if (owner == null || owner.isEmpty()) owner = "KumKum Admin";
        if (mobile == null || mobile.isEmpty()) mobile = "+91 9822012345";
        if (email == null || email.isEmpty()) email = "kumkum@mess.com";
        final String finalEmail = email;

        tvOwnerName.setText(owner);
        tvAvatarLetter.setText(owner.substring(0, 1).toUpperCase());
        tvEmailMobile.setText(finalEmail + " • " + mobile);

        List<BackupRecord> backups = db.getLatest3Backups(finalEmail);
        int slotCount = backups.size();
        tvBackupSlotCount.setText(slotCount + " / 3 slots used");

        if (backups.isEmpty()) {
            tvLastBackup.setText("Last synced: 24 Aug 2026, 07:54 pm");
            layoutEmptyBackups.setVisibility(View.VISIBLE);
            rvSettingsBackups.setVisibility(View.GONE);
        } else {
            tvLastBackup.setText("Last synced: " + dateFormat.format(new Date(backups.get(0).getTimestamp())));
            layoutEmptyBackups.setVisibility(View.GONE);
            rvSettingsBackups.setVisibility(View.VISIBLE);

            BackupAdapter adapter = new BackupAdapter(getContext(), backups, record -> {
                String dateFormatted = dateFormat.format(new Date(record.getTimestamp()));
                MpinAuthHelper.promptMpin(
                        getContext(),
                        finalEmail,
                        "Authorize Database Restore",
                        "Restoring will restore snapshot from " + dateFormatted,
                        () -> {
                            CloudBackupManager.getInstance().restoreBackup(getContext(), finalEmail, record, new CloudBackupManager.RestoreCallback() {
                                @Override
                                public void onRestoreStarted() {
                                    Toast.makeText(getContext(), "Restoring records...", Toast.LENGTH_SHORT).show();
                                }

                                @Override
                                public void onRestoreProgress(String step, int progressPercent) {}

                                @Override
                                public void onRestoreSuccess(int studentCount, int paymentCount) {
                                    Toast.makeText(getContext(), "Restored " + studentCount + " students & " + paymentCount + " payments!", Toast.LENGTH_LONG).show();
                                    loadProfileData();
                                }

                                @Override
                                public void onRestoreError(String errorMessage) {
                                    Toast.makeText(getContext(), "Restore failed: " + errorMessage, Toast.LENGTH_SHORT).show();
                                }
                            });
                        }
                );
            });
            rvSettingsBackups.setLayoutManager(new LinearLayoutManager(getContext()));
            rvSettingsBackups.setAdapter(adapter);
        }
    }

    private void performBackup() {
        if (getContext() == null) return;
        String email = SessionManager.getInstance(getContext()).getUserEmail();
        CloudBackupManager.getInstance().createBackup(getContext(), email, new CloudBackupManager.BackupCallback() {
            @Override
            public void onBackupStarted() {
                Toast.makeText(getContext(), "Creating secure snapshot...", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onBackupProgress(String step) {}

            @Override
            public void onBackupSuccess(BackupRecord record) {
                Toast.makeText(getContext(), "Cloud snapshot saved successfully!", Toast.LENGTH_SHORT).show();
                loadProfileData();
            }

            @Override
            public void onBackupError(String errorMessage) {
                Toast.makeText(getContext(), "Backup status: " + errorMessage, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void performAccountReset() {
        if (getContext() == null) return;
        SessionManager session = SessionManager.getInstance(getContext());
        DatabaseHelper db = DatabaseHelper.getInstance(getContext());
        db.clearAllDataExceptUser(session.getUserEmail());
        Toast.makeText(getContext(), "Application data reset successfully. Credentials preserved.", Toast.LENGTH_LONG).show();
        loadProfileData();
    }

    private void showContactDeveloperDialog() {
        if (getContext() == null) return;
        Dialog dialog = new Dialog(getContext());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_contact_developer);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        ImageButton btnClose = dialog.findViewById(R.id.btn_close_contact_dev);
        MaterialButton btnCall = dialog.findViewById(R.id.btn_contact_call);
        MaterialButton btnWhatsApp = dialog.findViewById(R.id.btn_contact_whatsapp);
        MaterialButton btnLinkedIn = dialog.findViewById(R.id.btn_contact_linkedin);
        MaterialButton btnCloseAction = dialog.findViewById(R.id.btn_close_contact_dialog_action);

        btnClose.setOnClickListener(v -> dialog.dismiss());
        btnCloseAction.setOnClickListener(v -> dialog.dismiss());

        btnCall.setOnClickListener(v -> {
            try {
                Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:+918459406802"));
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(getContext(), "Dialer not available.", Toast.LENGTH_SHORT).show();
            }
        });

        btnWhatsApp.setOnClickListener(v -> {
            try {
                String url = "https://wa.me/918459406802?text=Hello%20Bhagyesh,%20I%20am%20using%20KumKum%20Mess%20Application";
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(getContext(), "WhatsApp not installed.", Toast.LENGTH_SHORT).show();
            }
        });

        btnLinkedIn.setOnClickListener(v -> {
            try {
                String url = "https://www.linkedin.com/in/bhagyesh-patil";
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(getContext(), "Browser not available.", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
    }

    private void showChangeMpinDialog() {
        if (getContext() == null) return;
        Dialog dialog = new Dialog(getContext());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_change_mpin);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        EditText etNewMpin = dialog.findViewById(R.id.et_new_mpin);
        EditText etConfirmMpin = dialog.findViewById(R.id.et_confirm_mpin);
        MaterialButton btnUpdate = dialog.findViewById(R.id.btn_update_mpin);
        MaterialButton btnCancel = dialog.findViewById(R.id.btn_cancel_mpin);

        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnUpdate.setOnClickListener(v -> {
            String mpin = etNewMpin.getText().toString().trim();
            String confirm = etConfirmMpin.getText().toString().trim();

            if (mpin.length() != 4 || confirm.length() != 4) {
                Toast.makeText(getContext(), "MPIN must be 4 digits.", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!mpin.equals(confirm)) {
                Toast.makeText(getContext(), "MPIN numbers do not match.", Toast.LENGTH_SHORT).show();
                return;
            }

            SessionManager session = SessionManager.getInstance(getContext());
            String salt = SecurityUtils.generateSalt();
            String hashed = SecurityUtils.hashMpin(mpin, salt);
            DatabaseHelper db = DatabaseHelper.getInstance(getContext());
            db.updateUserMpin(session.getUserEmail(), hashed, salt);

            Toast.makeText(getContext(), "MPIN updated successfully!", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });

        dialog.show();
    }

    private void sendOtpForMpinReset(String email, String ownerName) {
        if (getContext() == null || email == null || email.isEmpty()) {
            Toast.makeText(getContext(), "No valid email associated with account.", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(getContext(), "Sending verification code to " + email + "...", Toast.LENGTH_SHORT).show();

        BrevoOtpService.getInstance().sendOtpEmail(email, ownerName, new BrevoOtpService.OtpCallback() {
            @Override
            public void onOtpSent(String message) {
                Toast.makeText(getContext(), message, Toast.LENGTH_LONG).show();
                showOtpVerifyDialog(email);
            }

            @Override
            public void onError(String errorMessage) {
                Toast.makeText(getContext(), errorMessage, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showOtpVerifyDialog(String email) {
        if (getContext() == null) return;
        Dialog dialog = new Dialog(getContext());
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_otp_verify_mpin);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        TextView tvSubtitle = dialog.findViewById(R.id.tv_otp_dialog_subtitle);
        EditText etOtp = dialog.findViewById(R.id.et_dialog_otp);
        TextView tvError = dialog.findViewById(R.id.tv_otp_error);
        TextView tvResend = dialog.findViewById(R.id.tv_resend_otp_prompt);
        MaterialButton btnCancel = dialog.findViewById(R.id.btn_cancel_otp);
        MaterialButton btnVerify = dialog.findViewById(R.id.btn_verify_otp_submit);

        tvSubtitle.setText("A 6-digit OTP has been sent to\n" + email);

        tvResend.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Resending OTP code...", Toast.LENGTH_SHORT).show();
            BrevoOtpService.getInstance().sendOtpEmail(email, SessionManager.getInstance(getContext()).getOwnerName(), new BrevoOtpService.OtpCallback() {
                @Override
                public void onOtpSent(String message) {
                    Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onError(String errorMessage) {
                    tvError.setVisibility(View.VISIBLE);
                    tvError.setText(errorMessage);
                }
            });
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnVerify.setOnClickListener(v -> {
            String enteredCode = etOtp.getText().toString().trim();
            if (enteredCode.length() != 6) {
                tvError.setVisibility(View.VISIBLE);
                tvError.setText("Please enter the complete 6-digit OTP.");
                return;
            }

            BrevoOtpService.getInstance().verifyOtp(email, enteredCode, new BrevoOtpService.VerificationCallback() {
                @Override
                public void onSuccess(String message) {
                    dialog.dismiss();
                    Toast.makeText(getContext(), "OTP verified! Please set your new MPIN.", Toast.LENGTH_SHORT).show();
                    showChangeMpinDialog();
                }

                @Override
                public void onFailed(String errorMessage) {
                    tvError.setVisibility(View.VISIBLE);
                    tvError.setText(errorMessage);
                }
            });
        });

        dialog.show();
    }
}
