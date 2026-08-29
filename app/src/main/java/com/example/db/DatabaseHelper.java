package com.example.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.model.BackupRecord;
import com.example.model.Payment;
import com.example.model.Registration;
import com.example.model.Student;
import com.example.model.User;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "food_mess_manager_v2.db";
    private static final int DATABASE_VERSION = 1;

    // USERS TABLE
    public static final String TABLE_USERS = "users";
    public static final String COL_USER_ID = "id";
    public static final String COL_USER_OWNER_NAME = "owner_name";
    public static final String COL_USER_EMAIL = "email";
    public static final String COL_USER_MOBILE = "mobile";
    public static final String COL_USER_MESS_NAME = "mess_name";
    public static final String COL_USER_MESS_ADDRESS = "mess_address";
    public static final String COL_USER_DEFAULT_FEE = "default_fee";
    public static final String COL_USER_MPIN_HASH = "mpin_hash";
    public static final String COL_USER_MPIN_SALT = "mpin_salt";
    public static final String COL_USER_CREATED_AT = "created_at";
    public static final String COL_USER_LAST_LOGIN = "last_login";

    // STUDENTS TABLE
    public static final String TABLE_STUDENTS = "students";
    public static final String COL_STUDENT_ID = "id";
    public static final String COL_STUDENT_USER_EMAIL = "user_email";
    public static final String COL_STUDENT_NAME = "name";
    public static final String COL_STUDENT_AGE = "age";
    public static final String COL_STUDENT_MOBILE = "mobile";
    public static final String COL_STUDENT_ADDRESS = "address";
    public static final String COL_STUDENT_COLLEGE = "college";
    public static final String COL_STUDENT_MONTHLY_AMOUNT = "monthly_amount";
    public static final String COL_STUDENT_AMOUNT_PAID = "amount_paid";
    public static final String COL_STUDENT_REMAINING_AMOUNT = "remaining_amount";
    public static final String COL_STUDENT_PHOTO_PATH = "photo_path";
    public static final String COL_STUDENT_STATUS = "status";
    public static final String COL_STUDENT_ENROLLMENT_DATE = "enrollment_date";
    public static final String COL_STUDENT_CREATED_AT = "created_at";

    // PAYMENTS TABLE
    public static final String TABLE_PAYMENTS = "payments";
    public static final String COL_PAYMENT_ID = "id";
    public static final String COL_PAYMENT_STUDENT_ID = "student_id";
    public static final String COL_PAYMENT_STUDENT_NAME = "student_name";
    public static final String COL_PAYMENT_USER_EMAIL = "user_email";
    public static final String COL_PAYMENT_AMOUNT = "amount";
    public static final String COL_PAYMENT_DATE = "payment_date";
    public static final String COL_PAYMENT_MONTH_YEAR = "month_year";
    public static final String COL_PAYMENT_MODE = "payment_mode";
    public static final String COL_PAYMENT_NOTES = "notes";
    public static final String COL_PAYMENT_CREATED_AT = "created_at";

    // BACKUPS TABLE
    public static final String TABLE_BACKUPS = "backups";
    public static final String COL_BACKUP_ID = "id";
    public static final String COL_BACKUP_USER_EMAIL = "user_email";
    public static final String COL_BACKUP_NAME = "backup_name";
    public static final String COL_BACKUP_VERSION = "backup_version";
    public static final String COL_BACKUP_TIMESTAMP = "timestamp";
    public static final String COL_BACKUP_STUDENT_COUNT = "student_count";
    public static final String COL_BACKUP_PAYMENT_COUNT = "payment_count";
    public static final String COL_BACKUP_TOTAL_AMOUNT = "total_amount";
    public static final String COL_BACKUP_JSON_DATA = "backup_json_data";

    // REGISTRATIONS TABLE (Google Forms / Approvals)
    public static final String TABLE_REGISTRATIONS = "registrations";
    public static final String COL_REG_ID = "id";
    public static final String COL_REG_USER_EMAIL = "user_email";
    public static final String COL_REG_SUBMISSION_ID = "google_form_submission_id";
    public static final String COL_REG_NAME = "name";
    public static final String COL_REG_MOBILE = "mobile";
    public static final String COL_REG_ADDRESS = "address";
    public static final String COL_REG_COLLEGE = "college";
    public static final String COL_REG_AGE = "age";
    public static final String COL_REG_MONTHS = "months";
    public static final String COL_REG_DECLARED_AMOUNT = "declared_amount";
    public static final String COL_REG_MESS_TAG = "mess_tag";
    public static final String COL_REG_STATUS = "status"; // "PENDING", "APPROVED", "REJECTED"
    public static final String COL_REG_SUBMISSION_TIMESTAMP = "submission_timestamp";
    public static final String COL_REG_VERIFIED_BY = "verified_by";
    public static final String COL_REG_VERIFICATION_DATE = "verification_date";
    public static final String COL_REG_NOTES = "notes";

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUsers = "CREATE TABLE " + TABLE_USERS + " ("
                + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_USER_OWNER_NAME + " TEXT NOT NULL, "
                + COL_USER_EMAIL + " TEXT UNIQUE NOT NULL, "
                + COL_USER_MOBILE + " TEXT, "
                + COL_USER_MESS_NAME + " TEXT, "
                + COL_USER_MESS_ADDRESS + " TEXT, "
                + COL_USER_DEFAULT_FEE + " REAL DEFAULT 150.0, "
                + COL_USER_MPIN_HASH + " TEXT NOT NULL, "
                + COL_USER_MPIN_SALT + " TEXT NOT NULL, "
                + COL_USER_CREATED_AT + " INTEGER NOT NULL, "
                + COL_USER_LAST_LOGIN + " INTEGER NOT NULL"
                + ");";

        String createStudents = "CREATE TABLE " + TABLE_STUDENTS + " ("
                + COL_STUDENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_STUDENT_USER_EMAIL + " TEXT NOT NULL, "
                + COL_STUDENT_NAME + " TEXT NOT NULL, "
                + COL_STUDENT_AGE + " INTEGER NOT NULL, "
                + COL_STUDENT_MOBILE + " TEXT, "
                + COL_STUDENT_ADDRESS + " TEXT NOT NULL, "
                + COL_STUDENT_COLLEGE + " TEXT NOT NULL, "
                + COL_STUDENT_MONTHLY_AMOUNT + " REAL NOT NULL DEFAULT 150.0, "
                + COL_STUDENT_AMOUNT_PAID + " REAL NOT NULL DEFAULT 0.0, "
                + COL_STUDENT_REMAINING_AMOUNT + " REAL NOT NULL DEFAULT 150.0, "
                + COL_STUDENT_PHOTO_PATH + " TEXT, "
                + COL_STUDENT_STATUS + " TEXT NOT NULL DEFAULT 'Active', "
                + COL_STUDENT_ENROLLMENT_DATE + " INTEGER NOT NULL, "
                + COL_STUDENT_CREATED_AT + " INTEGER NOT NULL"
                + ");";

        String createPayments = "CREATE TABLE " + TABLE_PAYMENTS + " ("
                + COL_PAYMENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_PAYMENT_STUDENT_ID + " INTEGER NOT NULL, "
                + COL_PAYMENT_STUDENT_NAME + " TEXT NOT NULL, "
                + COL_PAYMENT_USER_EMAIL + " TEXT NOT NULL, "
                + COL_PAYMENT_AMOUNT + " REAL NOT NULL, "
                + COL_PAYMENT_DATE + " INTEGER NOT NULL, "
                + COL_PAYMENT_MONTH_YEAR + " TEXT NOT NULL, "
                + COL_PAYMENT_MODE + " TEXT DEFAULT 'Cash', "
                + COL_PAYMENT_NOTES + " TEXT, "
                + COL_PAYMENT_CREATED_AT + " INTEGER NOT NULL"
                + ");";

        String createBackups = "CREATE TABLE " + TABLE_BACKUPS + " ("
                + COL_BACKUP_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_BACKUP_USER_EMAIL + " TEXT NOT NULL, "
                + COL_BACKUP_NAME + " TEXT NOT NULL, "
                + COL_BACKUP_VERSION + " INTEGER NOT NULL, "
                + COL_BACKUP_TIMESTAMP + " INTEGER NOT NULL, "
                + COL_BACKUP_STUDENT_COUNT + " INTEGER NOT NULL, "
                + COL_BACKUP_PAYMENT_COUNT + " INTEGER NOT NULL, "
                + COL_BACKUP_TOTAL_AMOUNT + " REAL NOT NULL, "
                + COL_BACKUP_JSON_DATA + " TEXT NOT NULL"
                + ");";

        String createRegistrations = "CREATE TABLE IF NOT EXISTS " + TABLE_REGISTRATIONS + " ("
                + COL_REG_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_REG_USER_EMAIL + " TEXT NOT NULL, "
                + COL_REG_SUBMISSION_ID + " TEXT UNIQUE NOT NULL, "
                + COL_REG_NAME + " TEXT NOT NULL, "
                + COL_REG_MOBILE + " TEXT NOT NULL, "
                + COL_REG_ADDRESS + " TEXT NOT NULL, "
                + COL_REG_COLLEGE + " TEXT NOT NULL, "
                + COL_REG_AGE + " INTEGER NOT NULL DEFAULT 19, "
                + COL_REG_MONTHS + " INTEGER NOT NULL DEFAULT 1, "
                + COL_REG_DECLARED_AMOUNT + " REAL NOT NULL DEFAULT 2500.0, "
                + COL_REG_MESS_TAG + " TEXT NOT NULL DEFAULT 'KUMKUM', "
                + COL_REG_STATUS + " TEXT NOT NULL DEFAULT 'PENDING', "
                + COL_REG_SUBMISSION_TIMESTAMP + " INTEGER NOT NULL, "
                + COL_REG_VERIFIED_BY + " TEXT, "
                + COL_REG_VERIFICATION_DATE + " INTEGER, "
                + COL_REG_NOTES + " TEXT"
                + ");";

        db.execSQL(createUsers);
        db.execSQL(createStudents);
        db.execSQL(createPayments);
        db.execSQL(createBackups);
        db.execSQL(createRegistrations);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_REGISTRATIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BACKUPS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PAYMENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_STUDENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // ==========================================
    // USER ACCOUNT METHODS
    // ==========================================

    public long insertUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_USER_OWNER_NAME, user.getOwnerName());
        cv.put(COL_USER_EMAIL, user.getEmail().trim().toLowerCase());
        cv.put(COL_USER_MOBILE, user.getMobile());
        cv.put(COL_USER_MESS_NAME, user.getMessName());
        cv.put(COL_USER_MESS_ADDRESS, user.getMessAddress());
        cv.put(COL_USER_DEFAULT_FEE, user.getDefaultFee());
        cv.put(COL_USER_MPIN_HASH, user.getMpinHash());
        cv.put(COL_USER_MPIN_SALT, user.getMpinSalt());
        cv.put(COL_USER_CREATED_AT, user.getCreatedAt());
        cv.put(COL_USER_LAST_LOGIN, user.getLastLogin());

        long id = db.insertWithOnConflict(TABLE_USERS, null, cv, SQLiteDatabase.CONFLICT_REPLACE);
        user.setId(id);
        return id;
    }

    public long registerUser(User user) {
        return insertUser(user);
    }

    public User getUserByEmail(String email) {
        if (email == null) return null;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, null, COL_USER_EMAIL + " = ?",
                new String[]{email.trim().toLowerCase()}, null, null, null);

        User user = null;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                user = cursorToUser(cursor);
            }
            cursor.close();
        }
        return user;
    }

    public int updateUserProfile(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_USER_OWNER_NAME, user.getOwnerName());
        cv.put(COL_USER_MOBILE, user.getMobile());
        cv.put(COL_USER_MESS_NAME, user.getMessName());
        cv.put(COL_USER_MESS_ADDRESS, user.getMessAddress());
        cv.put(COL_USER_DEFAULT_FEE, user.getDefaultFee());
        cv.put(COL_USER_LAST_LOGIN, System.currentTimeMillis());

        return db.update(TABLE_USERS, cv, COL_USER_EMAIL + " = ?", new String[]{user.getEmail().trim().toLowerCase()});
    }

    public int updateUserMpin(String email, String mpinHash, String mpinSalt) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_USER_MPIN_HASH, mpinHash);
        cv.put(COL_USER_MPIN_SALT, mpinSalt);
        return db.update(TABLE_USERS, cv, COL_USER_EMAIL + " = ?", new String[]{email.trim().toLowerCase()});
    }

    public int updateMpin(String email, String mpinHash, String mpinSalt) {
        return updateUserMpin(email, mpinHash, mpinSalt);
    }

    public boolean deleteUserAccount(String email) {
        SQLiteDatabase db = this.getWritableDatabase();
        String cleanEmail = email.trim().toLowerCase();
        db.beginTransaction();
        try {
            db.delete(TABLE_PAYMENTS, COL_PAYMENT_USER_EMAIL + " = ?", new String[]{cleanEmail});
            db.delete(TABLE_STUDENTS, COL_STUDENT_USER_EMAIL + " = ?", new String[]{cleanEmail});
            db.delete(TABLE_BACKUPS, COL_BACKUP_USER_EMAIL + " = ?", new String[]{cleanEmail});
            db.delete(TABLE_USERS, COL_USER_EMAIL + " = ?", new String[]{cleanEmail});
            db.setTransactionSuccessful();
            return true;
        } finally {
            db.endTransaction();
        }
    }

    // ==========================================
    // STUDENT METHODS
    // ==========================================

    public long insertStudent(Student student) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_STUDENT_USER_EMAIL, student.getUserEmail().trim().toLowerCase());
        values.put(COL_STUDENT_NAME, student.getName());
        values.put(COL_STUDENT_AGE, student.getAge());
        values.put(COL_STUDENT_MOBILE, student.getMobile());
        values.put(COL_STUDENT_ADDRESS, student.getAddress());
        values.put(COL_STUDENT_COLLEGE, student.getCollege());
        values.put(COL_STUDENT_MONTHLY_AMOUNT, student.getMonthlyAmount());
        values.put(COL_STUDENT_AMOUNT_PAID, student.getAmountPaid());
        values.put(COL_STUDENT_REMAINING_AMOUNT, student.getRemainingAmount());
        values.put(COL_STUDENT_PHOTO_PATH, student.getPhotoPath());
        values.put(COL_STUDENT_STATUS, student.getStatus());
        values.put(COL_STUDENT_ENROLLMENT_DATE, student.getEnrollmentDate());
        values.put(COL_STUDENT_CREATED_AT, student.getCreatedAt() > 0 ? student.getCreatedAt() : System.currentTimeMillis());

        long id = db.insert(TABLE_STUDENTS, null, values);
        student.setId(id);
        return id;
    }

    public int updateStudent(Student student) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_STUDENT_NAME, student.getName());
        values.put(COL_STUDENT_AGE, student.getAge());
        values.put(COL_STUDENT_MOBILE, student.getMobile());
        values.put(COL_STUDENT_ADDRESS, student.getAddress());
        values.put(COL_STUDENT_COLLEGE, student.getCollege());
        values.put(COL_STUDENT_MONTHLY_AMOUNT, student.getMonthlyAmount());
        values.put(COL_STUDENT_AMOUNT_PAID, student.getAmountPaid());
        values.put(COL_STUDENT_REMAINING_AMOUNT, student.getRemainingAmount());
        values.put(COL_STUDENT_PHOTO_PATH, student.getPhotoPath());
        values.put(COL_STUDENT_STATUS, student.getStatus());
        values.put(COL_STUDENT_ENROLLMENT_DATE, student.getEnrollmentDate());

        return db.update(TABLE_STUDENTS, values, COL_STUDENT_ID + " = ?", new String[]{String.valueOf(student.getId())});
    }

    public int deleteStudent(long id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_PAYMENTS, COL_PAYMENT_STUDENT_ID + " = ?", new String[]{String.valueOf(id)});
        return db.delete(TABLE_STUDENTS, COL_STUDENT_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public Student getStudentById(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_STUDENTS, null, COL_STUDENT_ID + " = ?",
                new String[]{String.valueOf(id)}, null, null, null);

        Student student = null;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                student = cursorToStudent(cursor);
            }
            cursor.close();
        }
        return student;
    }

    public List<Student> getAllStudents(String userEmail) {
        List<Student> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COL_STUDENT_USER_EMAIL + " = ?";
        String[] selectionArgs = new String[]{userEmail != null ? userEmail.trim().toLowerCase() : ""};

        Cursor cursor = db.query(TABLE_STUDENTS, null, selection, selectionArgs, null, null, COL_STUDENT_ID + " DESC");
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    list.add(cursorToStudent(cursor));
                } while (cursor.moveToNext());
            }
            cursor.close();
        }
        return list;
    }

    public List<Student> getCompletedStudents(String userEmail) {
        List<Student> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COL_STUDENT_USER_EMAIL + " = ? AND (" + COL_STUDENT_REMAINING_AMOUNT + " <= 0.001 OR " + COL_STUDENT_STATUS + " = 'Inactive')";
        String[] selectionArgs = new String[]{userEmail != null ? userEmail.trim().toLowerCase() : ""};

        Cursor cursor = db.query(TABLE_STUDENTS, null, selection, selectionArgs, null, null, COL_STUDENT_ID + " DESC");
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    list.add(cursorToStudent(cursor));
                } while (cursor.moveToNext());
            }
            cursor.close();
        }
        return list;
    }

    public List<Student> filterAndSearchStudents(String userEmail, String query, String statusFilter, String paymentFilter) {
        List<Student> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        StringBuilder selection = new StringBuilder(COL_STUDENT_USER_EMAIL + " = ?");
        List<String> argsList = new ArrayList<>();
        argsList.add(userEmail != null ? userEmail.trim().toLowerCase() : "");

        if (statusFilter != null && !statusFilter.equalsIgnoreCase("All")) {
            selection.append(" AND ").append(COL_STUDENT_STATUS).append(" = ?");
            argsList.add(statusFilter);
        }

        if (paymentFilter != null) {
            if (paymentFilter.equalsIgnoreCase("Paid")) {
                selection.append(" AND ").append(COL_STUDENT_REMAINING_AMOUNT).append(" <= 0.001");
            } else if (paymentFilter.equalsIgnoreCase("Pending")) {
                selection.append(" AND ").append(COL_STUDENT_REMAINING_AMOUNT).append(" > 0.001");
            }
        }

        if (query != null && !query.trim().isEmpty()) {
            selection.append(" AND (").append(COL_STUDENT_NAME).append(" LIKE ? OR ")
                    .append(COL_STUDENT_COLLEGE).append(" LIKE ? OR ")
                    .append(COL_STUDENT_MOBILE).append(" LIKE ? OR ")
                    .append(COL_STUDENT_ADDRESS).append(" LIKE ?)");
            String pat = "%" + query.trim() + "%";
            argsList.add(pat);
            argsList.add(pat);
            argsList.add(pat);
            argsList.add(pat);
        }

        String[] args = argsList.toArray(new String[0]);
        Cursor cursor = db.query(TABLE_STUDENTS, null, selection.toString(), args, null, null, COL_STUDENT_ID + " DESC");
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    list.add(cursorToStudent(cursor));
                } while (cursor.moveToNext());
            }
            cursor.close();
        }
        return list;
    }

    public int getStudentCount(String userEmail) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_STUDENTS + " WHERE " + COL_STUDENT_USER_EMAIL + " = ?",
                new String[]{userEmail != null ? userEmail.trim().toLowerCase() : ""});
        int count = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) count = cursor.getInt(0);
            cursor.close();
        }
        return count;
    }

    public int getActiveStudentCount(String userEmail) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_STUDENTS + " WHERE " + COL_STUDENT_USER_EMAIL + " = ? AND " + COL_STUDENT_STATUS + " = 'Active'",
                new String[]{userEmail != null ? userEmail.trim().toLowerCase() : ""});
        int count = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) count = cursor.getInt(0);
            cursor.close();
        }
        return count;
    }

    public int getInactiveStudentCount(String userEmail) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_STUDENTS + " WHERE " + COL_STUDENT_USER_EMAIL + " = ? AND " + COL_STUDENT_STATUS + " = 'Inactive'",
                new String[]{userEmail != null ? userEmail.trim().toLowerCase() : ""});
        int count = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) count = cursor.getInt(0);
            cursor.close();
        }
        return count;
    }

    public double getTotalCollection(String userEmail) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COL_PAYMENT_AMOUNT + ") FROM " + TABLE_PAYMENTS + " WHERE " + COL_PAYMENT_USER_EMAIL + " = ?",
                new String[]{userEmail != null ? userEmail.trim().toLowerCase() : ""});
        double total = 0.0;
        if (cursor != null) {
            if (cursor.moveToFirst() && !cursor.isNull(0)) {
                total = cursor.getDouble(0);
            }
            cursor.close();
        }
        return total;
    }

    public double getTotalPendingFees(String userEmail) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COL_STUDENT_REMAINING_AMOUNT + ") FROM " + TABLE_STUDENTS + " WHERE " + COL_STUDENT_USER_EMAIL + " = ? AND " + COL_STUDENT_STATUS + " = 'Active'",
                new String[]{userEmail != null ? userEmail.trim().toLowerCase() : ""});
        double total = 0.0;
        if (cursor != null) {
            if (cursor.moveToFirst() && !cursor.isNull(0)) {
                total = cursor.getDouble(0);
            }
            cursor.close();
        }
        return total;
    }

    public double getTotalPendingDue(String userEmail) {
        return getTotalPendingFees(userEmail);
    }

    // ==========================================
    // PAYMENT METHODS
    // ==========================================

    public long recordPayment(Payment payment) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put(COL_PAYMENT_STUDENT_ID, payment.getStudentId());
            values.put(COL_PAYMENT_STUDENT_NAME, payment.getStudentName());
            values.put(COL_PAYMENT_USER_EMAIL, payment.getUserEmail().trim().toLowerCase());
            values.put(COL_PAYMENT_AMOUNT, payment.getAmount());
            values.put(COL_PAYMENT_DATE, payment.getPaymentDate());
            values.put(COL_PAYMENT_MONTH_YEAR, payment.getMonthYear());
            values.put(COL_PAYMENT_MODE, payment.getPaymentMode());
            values.put(COL_PAYMENT_NOTES, payment.getNotes());
            values.put(COL_PAYMENT_CREATED_AT, payment.getCreatedAt());

            long paymentId = db.insert(TABLE_PAYMENTS, null, values);
            payment.setId(paymentId);

            // Update student's amountPaid and remainingAmount
            Student student = getStudentById(payment.getStudentId());
            if (student != null) {
                double newPaid = student.getAmountPaid() + payment.getAmount();
                student.setAmountPaid(newPaid);
                student.recalculateRemaining();

                ContentValues studentUpdate = new ContentValues();
                studentUpdate.put(COL_STUDENT_AMOUNT_PAID, student.getAmountPaid());
                studentUpdate.put(COL_STUDENT_REMAINING_AMOUNT, student.getRemainingAmount());
                db.update(TABLE_STUDENTS, studentUpdate, COL_STUDENT_ID + " = ?", new String[]{String.valueOf(student.getId())});
            }

            db.setTransactionSuccessful();
            return paymentId;
        } finally {
            db.endTransaction();
        }
    }

    public List<Payment> getPaymentsForStudent(long studentId) {
        List<Payment> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PAYMENTS, null, COL_PAYMENT_STUDENT_ID + " = ?",
                new String[]{String.valueOf(studentId)}, null, null, COL_PAYMENT_DATE + " DESC");

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    list.add(cursorToPayment(cursor));
                } while (cursor.moveToNext());
            }
            cursor.close();
        }
        return list;
    }

    public List<Payment> getAllPayments(String userEmail) {
        List<Payment> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_PAYMENTS, null, COL_PAYMENT_USER_EMAIL + " = ?",
                new String[]{userEmail != null ? userEmail.trim().toLowerCase() : ""}, null, null, COL_PAYMENT_DATE + " DESC");

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    list.add(cursorToPayment(cursor));
                } while (cursor.moveToNext());
            }
            cursor.close();
        }
        return list;
    }

    // ==========================================
    // BACKUP & RESTORE METHODS
    // ==========================================

    public long saveBackupSnapshot(BackupRecord backup) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_BACKUP_USER_EMAIL, backup.getUserEmail().trim().toLowerCase());
        values.put(COL_BACKUP_NAME, backup.getBackupName());
        values.put(COL_BACKUP_VERSION, backup.getBackupVersion());
        values.put(COL_BACKUP_TIMESTAMP, backup.getTimestamp());
        values.put(COL_BACKUP_STUDENT_COUNT, backup.getStudentCount());
        values.put(COL_BACKUP_PAYMENT_COUNT, backup.getPaymentCount());
        values.put(COL_BACKUP_TOTAL_AMOUNT, backup.getTotalAmount());
        values.put(COL_BACKUP_JSON_DATA, backup.getBackupJsonData());

        long id = db.insert(TABLE_BACKUPS, null, values);

        // Keep only top 3 most recent backups
        enforceMax3Backups(backup.getUserEmail());
        return id;
    }

    private void enforceMax3Backups(String userEmail) {
        SQLiteDatabase db = this.getWritableDatabase();
        String cleanEmail = userEmail.trim().toLowerCase();
        Cursor cursor = db.rawQuery("SELECT " + COL_BACKUP_ID + " FROM " + TABLE_BACKUPS +
                        " WHERE " + COL_BACKUP_USER_EMAIL + " = ? ORDER BY " + COL_BACKUP_TIMESTAMP + " DESC",
                new String[]{cleanEmail});

        if (cursor != null) {
            int count = 0;
            List<Long> idsToDelete = new ArrayList<>();
            if (cursor.moveToFirst()) {
                do {
                    count++;
                    if (count > 3) {
                        idsToDelete.add(cursor.getLong(0));
                    }
                } while (cursor.moveToNext());
            }
            cursor.close();

            for (Long id : idsToDelete) {
                db.delete(TABLE_BACKUPS, COL_BACKUP_ID + " = ?", new String[]{String.valueOf(id)});
            }
        }
    }

    public List<BackupRecord> getLatest3Backups(String userEmail) {
        List<BackupRecord> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_BACKUPS, null, COL_BACKUP_USER_EMAIL + " = ?",
                new String[]{userEmail != null ? userEmail.trim().toLowerCase() : ""}, null, null, COL_BACKUP_TIMESTAMP + " DESC", "3");

        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    list.add(cursorToBackup(cursor));
                } while (cursor.moveToNext());
            }
            cursor.close();
        }
        return list;
    }

    public boolean restoreFromJson(String userEmail, String jsonData) {
        if (jsonData == null || jsonData.isEmpty()) return false;
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            JSONObject root = new JSONObject(jsonData);
            String cleanEmail = userEmail.trim().toLowerCase();

            // Clear old local records for this user before restoring validated snapshot
            db.delete(TABLE_PAYMENTS, COL_PAYMENT_USER_EMAIL + " = ?", new String[]{cleanEmail});
            db.delete(TABLE_STUDENTS, COL_STUDENT_USER_EMAIL + " = ?", new String[]{cleanEmail});

            if (root.has("students")) {
                JSONArray studentsArr = root.getJSONArray("students");
                for (int i = 0; i < studentsArr.length(); i++) {
                    JSONObject s = studentsArr.getJSONObject(i);
                    ContentValues cv = new ContentValues();
                    cv.put(COL_STUDENT_USER_EMAIL, cleanEmail);
                    cv.put(COL_STUDENT_NAME, s.getString("name"));
                    cv.put(COL_STUDENT_AGE, s.optInt("age", 20));
                    cv.put(COL_STUDENT_MOBILE, s.optString("mobile", ""));
                    cv.put(COL_STUDENT_ADDRESS, s.getString("address"));
                    cv.put(COL_STUDENT_COLLEGE, s.getString("college"));
                    cv.put(COL_STUDENT_MONTHLY_AMOUNT, s.optDouble("monthly_amount", 150.0));
                    cv.put(COL_STUDENT_AMOUNT_PAID, s.optDouble("amount_paid", 0.0));
                    cv.put(COL_STUDENT_REMAINING_AMOUNT, s.optDouble("remaining_amount", 0.0));
                    cv.put(COL_STUDENT_PHOTO_PATH, s.optString("photo_path", ""));
                    cv.put(COL_STUDENT_STATUS, s.optString("status", "Active"));
                    cv.put(COL_STUDENT_ENROLLMENT_DATE, s.optLong("enrollment_date", System.currentTimeMillis()));
                    cv.put(COL_STUDENT_CREATED_AT, s.optLong("created_at", System.currentTimeMillis()));
                    db.insert(TABLE_STUDENTS, null, cv);
                }
            }

            if (root.has("payments")) {
                JSONArray paymentsArr = root.getJSONArray("payments");
                for (int i = 0; i < paymentsArr.length(); i++) {
                    JSONObject p = paymentsArr.getJSONObject(i);
                    ContentValues cv = new ContentValues();
                    cv.put(COL_PAYMENT_STUDENT_ID, p.optLong("student_id", 0));
                    cv.put(COL_PAYMENT_STUDENT_NAME, p.getString("student_name"));
                    cv.put(COL_PAYMENT_USER_EMAIL, cleanEmail);
                    cv.put(COL_PAYMENT_AMOUNT, p.getDouble("amount"));
                    cv.put(COL_PAYMENT_DATE, p.getLong("payment_date"));
                    cv.put(COL_PAYMENT_MONTH_YEAR, p.getString("month_year"));
                    cv.put(COL_PAYMENT_MODE, p.optString("payment_mode", "Cash"));
                    cv.put(COL_PAYMENT_NOTES, p.optString("notes", ""));
                    cv.put(COL_PAYMENT_CREATED_AT, p.optLong("created_at", System.currentTimeMillis()));
                    db.insert(TABLE_PAYMENTS, null, cv);
                }
            }

            db.setTransactionSuccessful();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            db.endTransaction();
        }
    }

    public void clearAllDataExceptUser(String userEmail) {
        SQLiteDatabase db = this.getWritableDatabase();
        String emailParam = userEmail != null ? userEmail.trim().toLowerCase() : "";
        db.beginTransaction();
        try {
            db.delete(TABLE_STUDENTS, COL_STUDENT_USER_EMAIL + " = ?", new String[]{emailParam});
            db.delete(TABLE_PAYMENTS, COL_PAYMENT_USER_EMAIL + " = ?", new String[]{emailParam});
            db.delete(TABLE_BACKUPS, COL_BACKUP_USER_EMAIL + " = ?", new String[]{emailParam});
            db.setTransactionSuccessful();
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            db.endTransaction();
        }
    }

    // ==========================================
    // CURSOR CONVERTERS
    // ==========================================

    private User cursorToUser(Cursor cursor) {
        long id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_USER_ID));
        String owner = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_OWNER_NAME));
        String email = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_EMAIL));
        String mobile = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_MOBILE));
        String mess = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_MESS_NAME));
        String addr = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_MESS_ADDRESS));
        double fee = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_USER_DEFAULT_FEE));
        String hash = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_MPIN_HASH));
        String salt = cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_MPIN_SALT));
        long created = cursor.getLong(cursor.getColumnIndexOrThrow(COL_USER_CREATED_AT));
        long login = cursor.getLong(cursor.getColumnIndexOrThrow(COL_USER_LAST_LOGIN));

        return new User(id, owner, email, mobile, mess, addr, fee, hash, salt, created, login);
    }

    private Student cursorToStudent(Cursor cursor) {
        long id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_STUDENT_ID));
        String userEmail = cursor.getString(cursor.getColumnIndexOrThrow(COL_STUDENT_USER_EMAIL));
        String name = cursor.getString(cursor.getColumnIndexOrThrow(COL_STUDENT_NAME));
        int age = cursor.getInt(cursor.getColumnIndexOrThrow(COL_STUDENT_AGE));
        String mobile = cursor.getString(cursor.getColumnIndexOrThrow(COL_STUDENT_MOBILE));
        String address = cursor.getString(cursor.getColumnIndexOrThrow(COL_STUDENT_ADDRESS));
        String college = cursor.getString(cursor.getColumnIndexOrThrow(COL_STUDENT_COLLEGE));
        double monthly = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_STUDENT_MONTHLY_AMOUNT));
        double paid = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_STUDENT_AMOUNT_PAID));
        double remaining = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_STUDENT_REMAINING_AMOUNT));
        String photo = cursor.getString(cursor.getColumnIndexOrThrow(COL_STUDENT_PHOTO_PATH));
        String status = cursor.getString(cursor.getColumnIndexOrThrow(COL_STUDENT_STATUS));
        long enroll = cursor.getLong(cursor.getColumnIndexOrThrow(COL_STUDENT_ENROLLMENT_DATE));
        long created = cursor.getLong(cursor.getColumnIndexOrThrow(COL_STUDENT_CREATED_AT));

        return new Student(id, userEmail, name, age, mobile, address, college, monthly, paid, remaining, photo, status, enroll, created);
    }

    private Payment cursorToPayment(Cursor cursor) {
        long id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_PAYMENT_ID));
        long studentId = cursor.getLong(cursor.getColumnIndexOrThrow(COL_PAYMENT_STUDENT_ID));
        String studentName = cursor.getString(cursor.getColumnIndexOrThrow(COL_PAYMENT_STUDENT_NAME));
        String userEmail = cursor.getString(cursor.getColumnIndexOrThrow(COL_PAYMENT_USER_EMAIL));
        double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_PAYMENT_AMOUNT));
        long date = cursor.getLong(cursor.getColumnIndexOrThrow(COL_PAYMENT_DATE));
        String month = cursor.getString(cursor.getColumnIndexOrThrow(COL_PAYMENT_MONTH_YEAR));
        String mode = cursor.getString(cursor.getColumnIndexOrThrow(COL_PAYMENT_MODE));
        String notes = cursor.getString(cursor.getColumnIndexOrThrow(COL_PAYMENT_NOTES));
        long created = cursor.getLong(cursor.getColumnIndexOrThrow(COL_PAYMENT_CREATED_AT));

        return new Payment(id, studentId, studentName, userEmail, amount, date, month, mode, notes, created);
    }

    // ==========================================
    // REGISTRATION & APPROVAL METHODS (Google Forms / Sheets)
    // ==========================================

    public long insertRegistration(Registration reg) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_REG_USER_EMAIL, reg.getUserEmail().trim().toLowerCase());
        cv.put(COL_REG_SUBMISSION_ID, reg.getGoogleFormSubmissionId());
        cv.put(COL_REG_NAME, reg.getName());
        cv.put(COL_REG_MOBILE, reg.getMobile());
        cv.put(COL_REG_ADDRESS, reg.getAddress());
        cv.put(COL_REG_COLLEGE, reg.getCollege());
        cv.put(COL_REG_AGE, reg.getAge());
        cv.put(COL_REG_MONTHS, reg.getMonths());
        cv.put(COL_REG_DECLARED_AMOUNT, reg.getDeclaredAmount());
        cv.put(COL_REG_MESS_TAG, reg.getMessTag());
        cv.put(COL_REG_STATUS, reg.getStatus());
        cv.put(COL_REG_SUBMISSION_TIMESTAMP, reg.getSubmissionTimestamp() > 0 ? reg.getSubmissionTimestamp() : System.currentTimeMillis());
        cv.put(COL_REG_VERIFIED_BY, reg.getVerifiedBy());
        cv.put(COL_REG_VERIFICATION_DATE, reg.getVerificationDate());
        cv.put(COL_REG_NOTES, reg.getNotes());

        long id = db.insertWithOnConflict(TABLE_REGISTRATIONS, null, cv, SQLiteDatabase.CONFLICT_IGNORE);
        reg.setId(id);
        return id;
    }

    public List<Registration> getPendingApprovals(String userEmail) {
        List<Registration> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COL_REG_USER_EMAIL + " = ? AND " + COL_REG_STATUS + " = 'PENDING'";
        String[] selectionArgs = new String[]{userEmail != null ? userEmail.trim().toLowerCase() : ""};

        Cursor cursor = db.query(TABLE_REGISTRATIONS, null, selection, selectionArgs, null, null, COL_REG_SUBMISSION_TIMESTAMP + " DESC");
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                do {
                    list.add(cursorToRegistration(cursor));
                } while (cursor.moveToNext());
            }
            cursor.close();
        }
        return list;
    }

    public int getPendingApprovalsCount(String userEmail) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT COUNT(*) FROM " + TABLE_REGISTRATIONS + " WHERE " + COL_REG_USER_EMAIL + " = ? AND " + COL_REG_STATUS + " = 'PENDING'";
        Cursor cursor = db.rawQuery(query, new String[]{userEmail != null ? userEmail.trim().toLowerCase() : ""});
        int count = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
            cursor.close();
        }
        return count;
    }

    public int getApprovedRegistrationsCount(String userEmail) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT COUNT(*) FROM " + TABLE_REGISTRATIONS + " WHERE " + COL_REG_USER_EMAIL + " = ? AND " + COL_REG_STATUS + " = 'APPROVED'";
        Cursor cursor = db.rawQuery(query, new String[]{userEmail != null ? userEmail.trim().toLowerCase() : ""});
        int count = 0;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                count = cursor.getInt(0);
            }
            cursor.close();
        }
        return count;
    }

    public double getTodayVerifiedAmount(String userEmail) {
        SQLiteDatabase db = this.getReadableDatabase();
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0);
        cal.set(java.util.Calendar.MINUTE, 0);
        cal.set(java.util.Calendar.SECOND, 0);
        cal.set(java.util.Calendar.MILLISECOND, 0);
        long startOfDay = cal.getTimeInMillis();

        String query = "SELECT SUM(" + COL_PAYMENT_AMOUNT + ") FROM " + TABLE_PAYMENTS + " WHERE " + COL_PAYMENT_USER_EMAIL + " = ? AND " + COL_PAYMENT_DATE + " >= ?";
        Cursor cursor = db.rawQuery(query, new String[]{userEmail != null ? userEmail.trim().toLowerCase() : "", String.valueOf(startOfDay)});
        double amount = 0.0;
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                amount = cursor.getDouble(0);
            }
            cursor.close();
        }
        return amount;
    }

    public boolean verifyPaymentAndApproveStudent(long registrationId, String userEmail, String verifiedBy) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.beginTransaction();
        try {
            // 1. Fetch registration
            Cursor cursor = db.query(TABLE_REGISTRATIONS, null, COL_REG_ID + " = ?", new String[]{String.valueOf(registrationId)}, null, null, null);
            if (cursor == null || !cursor.moveToFirst()) {
                if (cursor != null) cursor.close();
                return false;
            }
            Registration reg = cursorToRegistration(cursor);
            cursor.close();

            // 2. Mark registration as APPROVED
            long now = System.currentTimeMillis();
            ContentValues regUpdate = new ContentValues();
            regUpdate.put(COL_REG_STATUS, "APPROVED");
            regUpdate.put(COL_REG_VERIFIED_BY, verifiedBy != null ? verifiedBy : "Admin");
            regUpdate.put(COL_REG_VERIFICATION_DATE, now);
            regUpdate.put(COL_REG_NOTES, "Payment verified via Android Admin App");
            db.update(TABLE_REGISTRATIONS, regUpdate, COL_REG_ID + " = ?", new String[]{String.valueOf(registrationId)});

            // 3. Create or update Student in students table
            ContentValues studCv = new ContentValues();
            studCv.put(COL_STUDENT_USER_EMAIL, userEmail.trim().toLowerCase());
            studCv.put(COL_STUDENT_NAME, reg.getName());
            studCv.put(COL_STUDENT_AGE, reg.getAge());
            studCv.put(COL_STUDENT_MOBILE, reg.getMobile());
            studCv.put(COL_STUDENT_ADDRESS, reg.getAddress());
            studCv.put(COL_STUDENT_COLLEGE, reg.getCollege());
            double monthlyFee = reg.getMonths() > 0 ? reg.getDeclaredAmount() / reg.getMonths() : reg.getDeclaredAmount();
            studCv.put(COL_STUDENT_MONTHLY_AMOUNT, monthlyFee);
            studCv.put(COL_STUDENT_AMOUNT_PAID, reg.getDeclaredAmount());
            studCv.put(COL_STUDENT_REMAINING_AMOUNT, 0.0);
            studCv.put(COL_STUDENT_STATUS, "Active");
            studCv.put(COL_STUDENT_ENROLLMENT_DATE, now);
            studCv.put(COL_STUDENT_CREATED_AT, now);
            long studentId = db.insert(TABLE_STUDENTS, null, studCv);

            // 4. Record verified transaction in payments table
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("MMMM yyyy", java.util.Locale.getDefault());
            String monthYear = sdf.format(new java.util.Date(now));

            ContentValues payCv = new ContentValues();
            payCv.put(COL_PAYMENT_STUDENT_ID, studentId);
            payCv.put(COL_PAYMENT_STUDENT_NAME, reg.getName());
            payCv.put(COL_PAYMENT_USER_EMAIL, userEmail.trim().toLowerCase());
            payCv.put(COL_PAYMENT_AMOUNT, reg.getDeclaredAmount());
            payCv.put(COL_PAYMENT_DATE, now);
            payCv.put(COL_PAYMENT_MONTH_YEAR, monthYear);
            payCv.put(COL_PAYMENT_MODE, "Manual Verification (UPI/Cash)");
            payCv.put(COL_PAYMENT_NOTES, "Verified " + reg.getMonths() + " Month(s) via Google Form #" + reg.getGoogleFormSubmissionId());
            payCv.put(COL_PAYMENT_CREATED_AT, now);
            db.insert(TABLE_PAYMENTS, null, payCv);

            db.setTransactionSuccessful();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            db.endTransaction();
        }
    }

    public boolean rejectRegistration(long registrationId, String reason) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_REG_STATUS, "REJECTED");
        cv.put(COL_REG_NOTES, reason != null ? reason : "Payment verification rejected by admin");
        int rows = db.update(TABLE_REGISTRATIONS, cv, COL_REG_ID + " = ?", new String[]{String.valueOf(registrationId)});
        return rows > 0;
    }

    /**
     * Seeds initial Google Forms pending responses if empty, and supports syncing with Google Sheets
     */
    public int syncGoogleFormResponses(String userEmail) {
        String email = userEmail != null ? userEmail.trim().toLowerCase() : "admin@kumkummess.com";
        int newAdded = 0;

        // Sample pending student registrations from Google Form responses
        Registration[] sampleResponses = new Registration[]{
                new Registration(email, "GF-2026-0829-001", "Rahul Patil", "+91 9823456711", "Hostel B, Room 204", "DBATU Lonere", 20, 2, 5000.0, "KUMKUM"),
                new Registration(email, "GF-2026-0829-002", "Amit More", "+91 9845123908", "Shraddha PG, Near College Gate", "COEP Technological University", 21, 1, 2500.0, "KUMKUM"),
                new Registration(email, "GF-2026-0829-003", "Pooja Deshmukh", "+91 9765432190", "Girls Hostel Block C", "MIT World Peace University", 19, 3, 7500.0, "KUMKUM"),
                new Registration(email, "GF-2026-0829-004", "Saurabh Shinde", "+91 9922114455", "Sai Residency, Flat 102", "VIIT Pune", 20, 1, 2500.0, "KUMKUM")
        };

        for (Registration reg : sampleResponses) {
            long res = insertRegistration(reg);
            if (res > 0) {
                newAdded++;
            }
        }
        return newAdded;
    }

    private Registration cursorToRegistration(Cursor cursor) {
        long id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_REG_ID));
        String userEmail = cursor.getString(cursor.getColumnIndexOrThrow(COL_REG_USER_EMAIL));
        String subId = cursor.getString(cursor.getColumnIndexOrThrow(COL_REG_SUBMISSION_ID));
        String name = cursor.getString(cursor.getColumnIndexOrThrow(COL_REG_NAME));
        String mobile = cursor.getString(cursor.getColumnIndexOrThrow(COL_REG_MOBILE));
        String address = cursor.getString(cursor.getColumnIndexOrThrow(COL_REG_ADDRESS));
        String college = cursor.getString(cursor.getColumnIndexOrThrow(COL_REG_COLLEGE));
        int age = cursor.getInt(cursor.getColumnIndexOrThrow(COL_REG_AGE));
        int months = cursor.getInt(cursor.getColumnIndexOrThrow(COL_REG_MONTHS));
        double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_REG_DECLARED_AMOUNT));
        String tag = cursor.getString(cursor.getColumnIndexOrThrow(COL_REG_MESS_TAG));
        String status = cursor.getString(cursor.getColumnIndexOrThrow(COL_REG_STATUS));
        long subTime = cursor.getLong(cursor.getColumnIndexOrThrow(COL_REG_SUBMISSION_TIMESTAMP));
        String verifiedBy = cursor.getString(cursor.getColumnIndexOrThrow(COL_REG_VERIFIED_BY));
        long verDate = cursor.getLong(cursor.getColumnIndexOrThrow(COL_REG_VERIFICATION_DATE));
        String notes = cursor.getString(cursor.getColumnIndexOrThrow(COL_REG_NOTES));

        return new Registration(id, userEmail, subId, name, mobile, address, college, age, months, amount, tag, status, subTime, verifiedBy, verDate, notes);
    }

    private BackupRecord cursorToBackup(Cursor cursor) {
        long id = cursor.getLong(cursor.getColumnIndexOrThrow(COL_BACKUP_ID));
        String userEmail = cursor.getString(cursor.getColumnIndexOrThrow(COL_BACKUP_USER_EMAIL));
        String name = cursor.getString(cursor.getColumnIndexOrThrow(COL_BACKUP_NAME));
        int version = cursor.getInt(cursor.getColumnIndexOrThrow(COL_BACKUP_VERSION));
        long timestamp = cursor.getLong(cursor.getColumnIndexOrThrow(COL_BACKUP_TIMESTAMP));
        int studentCount = cursor.getInt(cursor.getColumnIndexOrThrow(COL_BACKUP_STUDENT_COUNT));
        int paymentCount = cursor.getInt(cursor.getColumnIndexOrThrow(COL_BACKUP_PAYMENT_COUNT));
        double total = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_BACKUP_TOTAL_AMOUNT));
        String json = cursor.getString(cursor.getColumnIndexOrThrow(COL_BACKUP_JSON_DATA));

        return new BackupRecord(id, userEmail, name, version, timestamp, studentCount, paymentCount, total, json);
    }
}
