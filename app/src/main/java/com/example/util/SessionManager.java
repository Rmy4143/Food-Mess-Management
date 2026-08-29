package com.example.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.model.User;

public class SessionManager {
    private static final String PREF_NAME = "food_mess_session";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_MESS_ID = "mess_id";
    private static final String KEY_OWNER_NAME = "owner_name";
    private static final String KEY_MESS_NAME = "mess_name";
    private static final String KEY_MOBILE = "mobile";
    private static final String KEY_MESS_ADDRESS = "mess_address";
    private static final String KEY_DEFAULT_FEE = "default_fee";
    private static final String KEY_GOOGLE_FORM_URL = "google_form_url";
    private static final String KEY_GOOGLE_SPREADSHEET_ID = "google_spreadsheet_id";
    private static final String KEY_AUTO_BACKUP_ENABLED = "auto_backup_enabled";
    private static final String KEY_NOTIFICATIONS_ENABLED = "notifications_enabled";
    private static final String KEY_LAST_BACKUP_TIME = "last_backup_time";

    private final SharedPreferences prefs;
    private final SharedPreferences.Editor editor;

    private static SessionManager instance;

    public static synchronized SessionManager getInstance(Context context) {
        if (instance == null) {
            instance = new SessionManager(context.getApplicationContext());
        }
        return instance;
    }

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();
    }

    public void createLoginSession(User user) {
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putString(KEY_USER_EMAIL, user.getEmail());
        editor.putString(KEY_MESS_ID, user.getMessId());
        editor.putString(KEY_OWNER_NAME, user.getOwnerName());
        editor.putString(KEY_MESS_NAME, user.getMessName());
        editor.putString(KEY_MOBILE, user.getMobile());
        editor.putString(KEY_MESS_ADDRESS, user.getMessAddress());
        editor.putFloat(KEY_DEFAULT_FEE, (float) user.getDefaultFee());
        editor.putString(KEY_GOOGLE_FORM_URL, user.getGoogleFormUrl());
        editor.putString(KEY_GOOGLE_SPREADSHEET_ID, user.getGoogleSpreadsheetId());
        editor.apply();
    }

    public void createLoginSession(String email, String ownerName, String messName, String mobile, String messAddress, double defaultFee) {
        String generatedMessId = "MESS_" + Math.abs(email.hashCode());
        editor.putBoolean(KEY_IS_LOGGED_IN, true);
        editor.putString(KEY_USER_EMAIL, email);
        editor.putString(KEY_MESS_ID, generatedMessId);
        editor.putString(KEY_OWNER_NAME, ownerName);
        editor.putString(KEY_MESS_NAME, messName);
        editor.putString(KEY_MOBILE, mobile);
        editor.putString(KEY_MESS_ADDRESS, messAddress);
        editor.putFloat(KEY_DEFAULT_FEE, (float) defaultFee);
        editor.apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public String getUserEmail() {
        return prefs.getString(KEY_USER_EMAIL, "");
    }

    public String getMessId() {
        String messId = prefs.getString(KEY_MESS_ID, "");
        if (messId.isEmpty()) {
            String email = getUserEmail();
            messId = "MESS_" + Math.abs((email != null && !email.isEmpty() ? email.hashCode() : 1001));
            editor.putString(KEY_MESS_ID, messId).apply();
        }
        return messId;
    }

    public void setMessId(String messId) {
        editor.putString(KEY_MESS_ID, messId);
        editor.apply();
    }

    public String getGoogleFormUrl() {
        return prefs.getString(KEY_GOOGLE_FORM_URL, "https://forms.gle/KumKumMessStudentReg2026");
    }

    public void setGoogleFormUrl(String url) {
        editor.putString(KEY_GOOGLE_FORM_URL, url);
        editor.apply();
    }

    public String getGoogleSpreadsheetId() {
        return prefs.getString(KEY_GOOGLE_SPREADSHEET_ID, "");
    }

    public void setGoogleSpreadsheetId(String spreadsheetId) {
        editor.putString(KEY_GOOGLE_SPREADSHEET_ID, spreadsheetId);
        editor.apply();
    }

    public String getOwnerName() {
        return prefs.getString(KEY_OWNER_NAME, "Admin");
    }

    public String getMessName() {
        return prefs.getString(KEY_MESS_NAME, "KumKum Mess");
    }

    public String getMobile() {
        return prefs.getString(KEY_MOBILE, "");
    }

    public String getMessAddress() {
        return prefs.getString(KEY_MESS_ADDRESS, "");
    }

    public double getDefaultFee() {
        return (double) prefs.getFloat(KEY_DEFAULT_FEE, 2500.0f);
    }

    public void setDefaultFee(double fee) {
        editor.putFloat(KEY_DEFAULT_FEE, (float) fee);
        editor.apply();
    }

    public void setMessAddress(String address) {
        editor.putString(KEY_MESS_ADDRESS, address);
        editor.apply();
    }

    public void updateProfileCache(String ownerName, String messName, String mobile, String messAddress, double defaultFee) {
        editor.putString(KEY_OWNER_NAME, ownerName);
        editor.putString(KEY_MESS_NAME, messName);
        editor.putString(KEY_MOBILE, mobile);
        editor.putString(KEY_MESS_ADDRESS, messAddress);
        editor.putFloat(KEY_DEFAULT_FEE, (float) defaultFee);
        editor.apply();
    }

    public void updateProfileCache(String ownerName, String messName, String mobile) {
        editor.putString(KEY_OWNER_NAME, ownerName);
        editor.putString(KEY_MESS_NAME, messName);
        editor.putString(KEY_MOBILE, mobile);
        editor.apply();
    }

    public boolean isAutoBackupEnabled() {
        return prefs.getBoolean(KEY_AUTO_BACKUP_ENABLED, true);
    }

    public void setAutoBackupEnabled(boolean enabled) {
        editor.putBoolean(KEY_AUTO_BACKUP_ENABLED, enabled);
        editor.apply();
    }

    public boolean areNotificationsEnabled() {
        return prefs.getBoolean(KEY_NOTIFICATIONS_ENABLED, true);
    }

    public void setNotificationsEnabled(boolean enabled) {
        editor.putBoolean(KEY_NOTIFICATIONS_ENABLED, enabled);
        editor.apply();
    }

    public long getLastBackupTime() {
        return prefs.getLong(KEY_LAST_BACKUP_TIME, 0L);
    }

    public void setLastBackupTime(long timestamp) {
        editor.putLong(KEY_LAST_BACKUP_TIME, timestamp);
        editor.apply();
    }

    public void logout() {
        editor.clear();
        editor.apply();
    }
}
