package com.example.util;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CrashHandler implements Thread.UncaughtExceptionHandler {

    private static final String TAG = "CrashHandler";
    public static final String CRASH_REPORT_EMAIL = "alitaazib1@gmail.com";

    private final Context context;
    private final Thread.UncaughtExceptionHandler defaultHandler;

    private static CrashHandler instance;

    public static synchronized void init(Context context) {
        if (instance == null) {
            instance = new CrashHandler(context.getApplicationContext());
            Thread.setDefaultUncaughtExceptionHandler(instance);
        }
    }

    private CrashHandler(Context context) {
        this.context = context;
        this.defaultHandler = Thread.getDefaultUncaughtExceptionHandler();
    }

    @Override
    public void uncaughtException(Thread thread, Throwable throwable) {
        try {
            String report = buildCrashReport(throwable);
            saveCrashReportLocally(report);
            Log.e(TAG, "FATAL CRASH DETECTED:\n" + report);
        } catch (Exception e) {
            Log.e(TAG, "Error generating crash report", e);
        } finally {
            if (defaultHandler != null) {
                defaultHandler.uncaughtException(thread, throwable);
            } else {
                System.exit(1);
            }
        }
    }

    private String buildCrashReport(Throwable throwable) {
        StringBuilder sb = new StringBuilder();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss z", Locale.US);

        String userEmail = "Not Logged In";
        String ownerName = "N/A";
        String messName = "N/A";
        String messId = "N/A";

        try {
            SessionManager session = SessionManager.getInstance(context);
            if (session.isLoggedIn()) {
                userEmail = session.getUserEmail();
                ownerName = session.getOwnerName();
                messName = session.getMessName();
                messId = session.getMessId();
            }
        } catch (Exception ignored) {}

        sb.append("====================================================\n");
        sb.append("      FOOD / MESS MANAGEMENT - CRASH REPORT         \n");
        sb.append("====================================================\n\n");

        sb.append("CRASH TIME: ").append(sdf.format(new Date())).append("\n");
        sb.append("RECIPIENT: ").append(CRASH_REPORT_EMAIL).append("\n\n");

        sb.append("--- TENANT & USER DETAILS ---\n");
        sb.append("Admin Email: ").append(userEmail).append("\n");
        sb.append("Admin Name:  ").append(ownerName).append("\n");
        sb.append("Mess Name:   ").append(messName).append("\n");
        sb.append("Mess ID:     ").append(messId).append("\n\n");

        sb.append("--- ENVIRONMENT & DEVICE INFO ---\n");
        sb.append("App Version:       1.0.0 (Build 2026.08)\n");
        sb.append("Android Version:   ").append(Build.VERSION.RELEASE).append(" (API ").append(Build.VERSION.SDK_INT).append(")\n");
        sb.append("Manufacturer:      ").append(Build.MANUFACTURER).append("\n");
        sb.append("Model:             ").append(Build.MODEL).append("\n");
        sb.append("Device / Product:  ").append(Build.PRODUCT).append("\n\n");

        sb.append("--- EXCEPTION SUMMARY ---\n");
        sb.append("Exception Type: ").append(throwable.getClass().getName()).append("\n");
        sb.append("Message:        ").append(sanitizeText(throwable.getMessage())).append("\n\n");

        sb.append("--- SANITIZED STACK TRACE ---\n");
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        throwable.printStackTrace(pw);
        String rawTrace = sw.toString();
        sb.append(sanitizeText(rawTrace)).append("\n");

        sb.append("====================================================\n");
        sb.append("End of Crash Diagnostic Log\n");

        return sb.toString();
    }

    /**
     * Security sanitizer: Strips out passwords, tokens, pins, and auth headers
     */
    private static String sanitizeText(String input) {
        if (input == null) return "No message provided";
        return input.replaceAll("(?i)(password|mpin|pin|otp|token|key|secret)\\s*[:=]\\s*[^,\\s&]+", "$1=***REDACTED***");
    }

    private void saveCrashReportLocally(String report) {
        try {
            File dir = new File(context.getFilesDir(), "crash_reports");
            if (!dir.exists()) dir.mkdirs();
            File file = new File(dir, "crash_" + System.currentTimeMillis() + ".txt");
            FileOutputStream fos = new FileOutputStream(file);
            fos.write(report.getBytes(StandardCharsets.UTF_8));
            fos.flush();
            fos.close();
        } catch (Exception e) {
            Log.e(TAG, "Failed saving crash log locally", e);
        }
    }
}
