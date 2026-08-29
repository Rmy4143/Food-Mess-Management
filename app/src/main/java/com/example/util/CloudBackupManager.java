package com.example.util;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.example.db.DatabaseHelper;
import com.example.model.BackupRecord;
import com.example.model.Payment;
import com.example.model.Student;
import com.example.model.User;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CloudBackupManager {

    public interface BackupCallback {
        void onBackupStarted();
        void onBackupProgress(String step);
        void onBackupSuccess(BackupRecord record);
        void onBackupError(String errorMessage);
    }

    public interface RestoreCallback {
        void onRestoreStarted();
        void onRestoreProgress(String step, int progressPercent);
        void onRestoreSuccess(int studentCount, int paymentCount);
        void onRestoreError(String errorMessage);
    }

    private static CloudBackupManager instance;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public static synchronized CloudBackupManager getInstance() {
        if (instance == null) {
            instance = new CloudBackupManager();
        }
        return instance;
    }

    private CloudBackupManager() {}

    public void createBackup(final Context context, final String userEmail, final BackupCallback callback) {
        if (context == null || userEmail == null || userEmail.trim().isEmpty()) {
            if (callback != null) callback.onBackupError("Invalid user session for backup.");
            return;
        }

        if (callback != null) callback.onBackupStarted();

        executor.execute(() -> {
            try {
                DatabaseHelper db = DatabaseHelper.getInstance(context);
                User user = db.getUserByEmail(userEmail);
                List<Student> students = db.getAllStudents(userEmail);
                List<Payment> payments = db.getAllPayments(userEmail);
                double totalAmount = db.getTotalCollection(userEmail);

                if (callback != null) {
                    mainHandler.post(() -> callback.onBackupProgress("Serializing student & payment records..."));
                }

                JSONObject root = new JSONObject();
                root.put("user_email", userEmail);
                root.put("timestamp", System.currentTimeMillis());

                if (user != null) {
                    JSONObject userObj = new JSONObject();
                    userObj.put("owner_name", user.getOwnerName());
                    userObj.put("mobile", user.getMobile());
                    userObj.put("mess_name", user.getMessName());
                    userObj.put("mess_address", user.getMessAddress());
                    userObj.put("default_fee", user.getDefaultFee());
                    root.put("profile", userObj);
                }

                JSONArray studentArray = new JSONArray();
                for (Student s : students) {
                    JSONObject sObj = new JSONObject();
                    sObj.put("id", s.getId());
                    sObj.put("name", s.getName());
                    sObj.put("age", s.getAge());
                    sObj.put("mobile", s.getMobile());
                    sObj.put("address", s.getAddress());
                    sObj.put("college", s.getCollege());
                    sObj.put("monthly_amount", s.getMonthlyAmount());
                    sObj.put("amount_paid", s.getAmountPaid());
                    sObj.put("remaining_amount", s.getRemainingAmount());
                    sObj.put("photo_path", s.getPhotoPath());
                    sObj.put("status", s.getStatus());
                    sObj.put("enrollment_date", s.getEnrollmentDate());
                    sObj.put("created_at", s.getCreatedAt());
                    studentArray.put(sObj);
                }
                root.put("students", studentArray);

                JSONArray paymentArray = new JSONArray();
                for (Payment p : payments) {
                    JSONObject pObj = new JSONObject();
                    pObj.put("id", p.getId());
                    pObj.put("student_id", p.getStudentId());
                    pObj.put("student_name", p.getStudentName());
                    pObj.put("amount", p.getAmount());
                    pObj.put("payment_date", p.getPaymentDate());
                    pObj.put("month_year", p.getMonthYear());
                    pObj.put("payment_mode", p.getPaymentMode());
                    pObj.put("notes", p.getNotes());
                    pObj.put("created_at", p.getCreatedAt());
                    paymentArray.put(pObj);
                }
                root.put("payments", paymentArray);

                // Version determination
                List<BackupRecord> existing = db.getLatest3Backups(userEmail);
                int nextVersion = 1;
                if (!existing.isEmpty()) {
                    nextVersion = existing.get(0).getBackupVersion() + 1;
                }

                SimpleDateFormat sdf = new SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault());
                String backupName = "Snapshot v" + nextVersion + " (" + sdf.format(new Date()) + ")";

                BackupRecord record = new BackupRecord(
                        userEmail,
                        backupName,
                        nextVersion,
                        students.size(),
                        payments.size(),
                        totalAmount,
                        root.toString()
                );

                db.saveBackupSnapshot(record);
                SessionManager.getInstance(context).setLastBackupTime(System.currentTimeMillis());

                mainHandler.post(() -> {
                    NotificationHelper.notifyBackupCompleted(context, record.getStudentCount(), record.getPaymentCount());
                    if (callback != null) callback.onBackupSuccess(record);
                });

            } catch (Exception e) {
                e.printStackTrace();
                mainHandler.post(() -> {
                    if (callback != null) callback.onBackupError("Backup failed: " + e.getMessage());
                });
            }
        });
    }

    public void restoreBackup(final Context context, final String userEmail, final BackupRecord backup, final RestoreCallback callback) {
        if (context == null || backup == null || backup.getBackupJsonData().isEmpty()) {
            if (callback != null) callback.onRestoreError("Invalid backup snapshot selected.");
            return;
        }

        if (callback != null) callback.onRestoreStarted();

        executor.execute(() -> {
            try {
                // Step 1
                mainHandler.post(() -> {
                    if (callback != null) callback.onRestoreProgress("Preparing snapshot restoration...", 20);
                });
                Thread.sleep(400);

                // Step 2
                mainHandler.post(() -> {
                    if (callback != null) callback.onRestoreProgress("Restoring student profiles & fees...", 50);
                });
                Thread.sleep(400);

                DatabaseHelper db = DatabaseHelper.getInstance(context);
                boolean success = db.restoreFromJson(userEmail, backup.getBackupJsonData());

                // Step 3
                mainHandler.post(() -> {
                    if (callback != null) callback.onRestoreProgress("Restoring payment ledger & settling balances...", 80);
                });
                Thread.sleep(400);

                if (success) {
                    mainHandler.post(() -> {
                        if (callback != null) {
                            callback.onRestoreProgress("Finalizing...", 100);
                            callback.onRestoreSuccess(backup.getStudentCount(), backup.getPaymentCount());
                        }
                    });
                } else {
                    mainHandler.post(() -> {
                        if (callback != null) callback.onRestoreError("Failed to apply snapshot to database.");
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
                mainHandler.post(() -> {
                    if (callback != null) callback.onRestoreError("Restore encountered an error: " + e.getMessage());
                });
            }
        });
    }

    public void autoSyncIfEnabled(final Context context) {
        if (context == null) return;
        SessionManager session = SessionManager.getInstance(context);
        if (!session.isLoggedIn() || !session.isAutoBackupEnabled()) return;

        createBackup(context, session.getUserEmail(), null);
    }
}
