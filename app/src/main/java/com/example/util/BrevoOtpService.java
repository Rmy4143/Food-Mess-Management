package com.example.util;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Brevo Transactional Email OTP Service.
 *
 * Directly connects to the official Brevo REST API endpoint (https://api.brevo.com/v3/smtp/email)
 * to dispatch 6-digit one-time password (OTP) verification emails with zero intermediate proxies.
 */
public class BrevoOtpService {

    public interface OtpCallback {
        default void onSending() {}
        void onOtpSent(String message);
        void onError(String errorMessage);
    }

    public interface VerificationCallback {
        default void onVerifying() {}
        void onSuccess(String message);
        void onFailed(String errorMessage);
    }

    // Direct Brevo REST API v3 Endpoint
    private static final String BREVO_API_URL = "https://api.brevo.com/v3/smtp/email";
    private static final String BREVO_API_KEY = "";
    private static final String SENDER_EMAIL = "rmy6056@gmail.com";
    private static final String SENDER_NAME = "Brevo Api Providers";

    private static final long OTP_EXPIRATION_MS = 5 * 60 * 1000; // 5 minutes
    private static final long RESEND_COOLDOWN_MS = 30 * 1000;      // 30 seconds

    private static class OtpSession {
        final String otp;
        final long expiresAt;
        final long sentAt;
        int attempts;

        OtpSession(String otp, long expiresAt, long sentAt) {
            this.otp = otp;
            this.expiresAt = expiresAt;
            this.sentAt = sentAt;
            this.attempts = 0;
        }
    }

    private static BrevoOtpService instance;
    private final Map<String, OtpSession> activeSessions = new ConcurrentHashMap<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final SecureRandom secureRandom = new SecureRandom();

    public static synchronized BrevoOtpService getInstance() {
        if (instance == null) {
            instance = new BrevoOtpService();
        }
        return instance;
    }

    private BrevoOtpService() {}

    /**
     * Generates a 6-digit numeric OTP and dispatches it directly through Brevo.
     */
    public void sendOtpEmail(final String email, final OtpCallback callback) {
        sendOtpEmail(email, "Mess Owner", callback);
    }

    public void sendOtpEmail(final String email, final String recipientName, final OtpCallback callback) {
        if (email == null || !android.util.Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches()) {
            if (callback != null) {
                callback.onError("Please enter a valid email address.");
            }
            return;
        }

        final String cleanEmail = email.trim().toLowerCase();
        final long now = System.currentTimeMillis();

        // Check 30-second resend cooldown
        OtpSession existingSession = activeSessions.get(cleanEmail);
        if (existingSession != null && (now - existingSession.sentAt < RESEND_COOLDOWN_MS)) {
            long remainingSec = Math.max(1, (RESEND_COOLDOWN_MS - (now - existingSession.sentAt)) / 1000);
            if (callback != null) {
                callback.onError("Please wait " + remainingSec + "s before requesting a new code.");
            }
            return;
        }

        if (callback != null) {
            callback.onSending();
        }

        // Generate cryptographically secure 6-digit code (100000 - 999999)
        int randomNum = 100000 + secureRandom.nextInt(900000);
        final String otpCode = String.valueOf(randomNum);

        // Store active session with 5-minute expiration
        activeSessions.put(cleanEmail, new OtpSession(otpCode, now + OTP_EXPIRATION_MS, now));

        executor.execute(() -> {
            boolean success = dispatchBrevoEmailDirect(cleanEmail, recipientName, otpCode);
            mainHandler.post(() -> {
                if (callback == null) return;
                if (success) {
                    callback.onOtpSent("Verification code sent to " + cleanEmail);
                } else {
                    activeSessions.remove(cleanEmail);
                    callback.onError("Failed to send OTP email via Brevo. Please verify your network and try again.");
                }
            });
        });
    }

    /**
     * Verifies the user-entered OTP against the stored active session.
     */
    public void verifyOtp(final String email, final String enteredOtp, final VerificationCallback callback) {
        if (email == null || enteredOtp == null || enteredOtp.trim().length() != 6) {
            if (callback != null) {
                callback.onFailed("Please enter a valid 6-digit OTP code.");
            }
            return;
        }

        final String cleanEmail = email.trim().toLowerCase();
        final String cleanOtp = enteredOtp.trim();
        final long now = System.currentTimeMillis();

        if (callback != null) {
            callback.onVerifying();
        }

        OtpSession session = activeSessions.get(cleanEmail);

        if (session == null) {
            if (callback != null) {
                callback.onFailed("No active OTP request found. Please tap Resend Code.");
            }
            return;
        }

        if (now > session.expiresAt) {
            activeSessions.remove(cleanEmail);
            if (callback != null) {
                callback.onFailed("Verification code expired (5-min validity). Please request a new code.");
            }
            return;
        }

        if (session.attempts >= 5) {
            activeSessions.remove(cleanEmail);
            if (callback != null) {
                callback.onFailed("Too many failed attempts. Please request a new verification code.");
            }
            return;
        }

        if (session.otp.equals(cleanOtp)) {
            // One-time use: invalidate immediately upon success
            activeSessions.remove(cleanEmail);
            if (callback != null) {
                callback.onSuccess("OTP verified successfully!");
            }
        } else {
            session.attempts++;
            if (callback != null) {
                callback.onFailed("Incorrect verification code. Please check and try again.");
            }
        }
    }

    /**
     * Direct HTTP POST to https://api.brevo.com/v3/smtp/email
     */
    private boolean dispatchBrevoEmailDirect(String recipientEmail, String recipientName, String otp) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(BREVO_API_URL);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("api-key", BREVO_API_KEY);
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setRequestProperty("Accept", "application/json");
            conn.setConnectTimeout(12000);
            conn.setReadTimeout(12000);
            conn.setDoOutput(true);

            // Construct Brevo v3 Transactional Payload
            JSONObject payload = new JSONObject();

            JSONObject sender = new JSONObject();
            sender.put("name", SENDER_NAME);
            sender.put("email", SENDER_EMAIL);
            payload.put("sender", sender);

            JSONArray toArray = new JSONArray();
            JSONObject recipient = new JSONObject();
            recipient.put("email", recipientEmail);
            recipient.put("name", (recipientName != null && !recipientName.isEmpty()) ? recipientName : "Mess Owner");
            toArray.put(recipient);
            payload.put("to", toArray);

            payload.put("subject", "KumKum Mess — Your OTP Verification Code");
            payload.put("htmlContent", buildEmailHtml(recipientName, otp));

            byte[] bodyBytes = payload.toString().getBytes(StandardCharsets.UTF_8);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(bodyBytes, 0, bodyBytes.length);
            }

            int responseCode = conn.getResponseCode();
            if (responseCode == 200 || responseCode == 201 || responseCode == 202) {
                return true;
            } else {
                InputStream errStream = conn.getErrorStream();
                String errBody = readStream(errStream);
                android.util.Log.e("BrevoOtpService", "Brevo API error " + responseCode + ": " + errBody);
                return false;
            }
        } catch (Exception e) {
            android.util.Log.e("BrevoOtpService", "Error dispatching email via Brevo API: " + e.getMessage(), e);
            return false;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private String buildEmailHtml(String recipientName, String otp) {
        String name = (recipientName != null && !recipientName.trim().isEmpty()) ? recipientName.trim() : "Guest";
        return "<!DOCTYPE html PUBLIC \"-//W3C//DTD XHTML 1.0 Transitional//EN\" \"http://www.w3.org/TR/xhtml1/DTD/xhtml1-transitional.dtd\">\n" +
                "<html xmlns=\"http://www.w3.org/1999/xhtml\" xmlns:v=\"urn:schemas-microsoft-com:vml\" xmlns:o=\"urn:schemas-microsoft-com:office:office\" style=\"min-height: 100%; font-family: Helvetica Neue, Helvetica, Arial, sans-serif; font-size: 14px; line-height: 150%; text-align: left; background: #FAF7F2;\" lang=\"en\">\n" +
                "<head>\n" +
                "    <title>KumKum Mess - OTP Verification</title>\n" +
                "    <meta http-equiv=\"Content-Type\" content=\"text/html; charset=UTF-8\">\n" +
                "    <meta name=\"viewport\" content=\"width=device-width\">\n" +
                "    <meta http-equiv=\"X-UA-Compatible\" content=\"IE=edge\">\n" +
                "    <!--[if gte mso 9]>\n" +
                "    <xml>\n" +
                "        <o:OfficeDocumentSettings>\n" +
                "            <o:AllowPNG/>\n" +
                "            <o:PixelsPerInch>96</o:PixelsPerInch>\n" +
                "        </o:OfficeDocumentSettings>\n" +
                "    </xml>\n" +
                "    <![endif]-->\n" +
                "    <!--[if mso]>\n" +
                "    <style type=\"text/css\">\n" +
                "        table {\n" +
                "            border-collapse: collapse;\n" +
                "            mso-table-lspace: 0;\n" +
                "            mso-table-rspace: 0;\n" +
                "        }\n" +
                "        img {\n" +
                "            -ms-interpolation-mode: bicubic;\n" +
                "        }\n" +
                "    </style>\n" +
                "    <![endif]-->\n" +
                "    <style type=\"text/css\">\n" +
                "        @media screen and (max-width: 500px){.pmw-responsive-table .pmw-responsive-cell{width:100% !important;display:block;}}\n" +
                "        @media screen and (max-width: 550px){.pmw-responsive-table .pmw-responsive-cell{width:100% !important;display:block;}}\n" +
                "        @media screen and (max-width: 550px){.auto-width-cta{display:table !important;}}\n" +
                "        @media screen and (max-width: 550px){.pmw-responsive-table{min-height:10px !important;}}\n" +
                "        @media screen and (max-width: 550px){.pmw-content-container{width:100% !important;}}\n" +
                "        @media screen and (max-width: 550px){.pmw-media-type{width:100% !important;}}\n" +
                "        @media screen and (max-width: 550px){.pmw-content-button{min-width:fit-content !important;}}\n" +
                "        ::-webkit-scrollbar {\n" +
                "            width: 8px;\n" +
                "            background: #FAF7F2;\n" +
                "        }\n" +
                "        ::-webkit-scrollbar-thumb {\n" +
                "            background-color: #E2D7C8;\n" +
                "            border-radius: 4px;\n" +
                "        }\n" +
                "    </style>\n" +
                "</head>\n" +
                "<body style=\"margin: 0 !important; -webkit-text-size-adjust:100%; -ms-text-size-adjust:100%; width: 100% !important; background-color: #FAF7F2;\">\n" +
                "<table data-is-pmw-wrapper=\"1\" data-pmw-type=\"postermywall-wrapper\" cellspacing=\"0\" cellpadding=\"0\" id=\"i7dl\" bgcolor=\"#FAF7F2\" style=\"box-sizing: border-box; background-color: #FAF7F2; height: 100%; width: 100%;\" width=\"100%\" height=\"100%\">\n" +
                "<tbody data-is-pmw-tbody=\"1\" data-pmw-type=\"postermywall-tbody\" style=\"box-sizing: border-box;\">\n" +
                "<tr data-is-pmw-row=\"1\" data-pmw-type=\"postermywall-row\" id=\"idgl\" style=\"box-sizing: border-box; height: 100%;\">\n" +
                "<td data-is-pmw-wrapper-cell=\"1\" data-pmw-type=\"postermywall-wrapper-cell\" cellspacing=\"0\" align=\"center\" id=\"ibti\" style=\"box-sizing: border-box; height: 100%; padding: 20px 10px;\" height=\"100%\" bgcolor=\"#FAF7F2\">\n" +
                "<!--[if mso]><table role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" border=\"0\"><tr><td align=\"center\"><center><table class=\"pmw-outlook-ghost\" role=\"presentation\" width=\"660\" style=\"width:660px;\" align=\"center\" cellpadding=\"0\" cellspacing=\"0\" border=\"0\"><tr><td><![endif]-->\n" +
                "<table data-is-pmw-content=\"1\" data-pmw-type=\"postermywall-content\" cellspacing=\"0\" id=\"id5j\" cellpadding=\"0\" bgcolor=\"#FFFFFF\" class=\"pmw-content-container\" style=\"box-sizing: border-box; background-color: #FFFFFF; border: 1px solid #E8DFD1; border-radius: 12px; overflow: hidden; font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; margin-left: auto; margin-right: auto; height: 100%; min-width: min(600px, 100%); min-height: 100%; max-width: 660px; max-height: none; vertical-align: top; width: 100%; padding: 0px; mso-padding-alt: 0px;\" width=\"660\" height=\"100%\" valign=\"top\">\n" +
                "<tbody data-is-pmw-tbody=\"1\" data-pmw-type=\"postermywall-tbody\" style=\"box-sizing: border-box;\">\n" +
                "<tr data-is-pmw-row=\"1\" data-pmw-type=\"postermywall-row\" style=\"box-sizing: border-box;\">\n" +
                "<td data-pmw-type=\"postermywall-content-container\" data-is-pmw-content-container=\"1\" align=\"center\" id=\"ig7n\" cellpadding=\"0\" style=\"box-sizing: border-box; background: none; width: 100%; margin: 0; padding: 0; height: 100%; min-height: 100%; max-height: none; vertical-align: top; mso-padding-alt: 0;\" width=\"660\" height=\"100%\" valign=\"top\" bgcolor=\"#FFFFFF\">\n" +
                "\n" +
                "<!-- Top Header Banner: KumKum Mess & Royal Greeting -->\n" +
                "<table data-is-pmw-section=\"1\" data-pmw-type=\"postermywall-section\" cellspacing=\"0\" cellpadding=\"15\" id=\"ifggkp\" bgcolor=\"#780016\" width=\"100%\" class=\"pmw-responsive-table\" style=\"box-sizing:border-box;padding:15px;margin:0px;width:100%;vertical-align:middle;height:auto;font-family:Helvetica, sans-serif;border-color:#FFFFFF;border-radius:0;background-color:#780016;mso-padding-alt:15px;\" height=\"auto\" valign=\"middle\">\n" +
                "<tbody data-is-pmw-tbody=\"1\" data-pmw-type=\"postermywall-tbody\" style=\"box-sizing: border-box;\">\n" +
                "<tr data-is-pmw-row=\"1\" data-pmw-type=\"postermywall-row\" style=\"box-sizing: border-box;\">\n" +
                "<td data-is-pmw-cell=\"1\" data-pmw-type=\"postermywall-cell\" id=\"ipq1al\" align=\"center\" data-has-extended-controls=\"1\" cellpadding=\"20\" width=\"auto\" class=\"pmw-responsive-cell\" style=\"box-sizing:border-box;margin:0px;min-width:10px;padding:20px;width:auto;mso-padding-alt:20px;\" bgcolor=\"#780016\">\n" +
                "    <div style=\"font-size: 28px; line-height: 32px;\">🍲</div>\n" +
                "    <p style=\"color: #FBBF24; font-size: 22px; font-weight: 800; letter-spacing: 2px; margin: 6px 0 2px 0; text-transform: uppercase; font-family: Georgia, serif;\">KumKum Mess</p>\n" +
                "    <p style=\"color: #FED7AA; font-size: 13px; font-weight: 500; margin: 0; letter-spacing: 1px;\">AUTHENTIC RAJASTHANI RASOI &bull; JODHPUR</p>\n" +
                "</td></tr></tbody></table>\n" +
                "\n" +
                "<!-- Main OTP Verification Card -->\n" +
                "<table data-is-pmw-section=\"1\" data-pmw-type=\"postermywall-section\" cellspacing=\"0\" cellpadding=\"15\" id=\"icuvg\" bgcolor=\"#C2410C\" width=\"100%\" class=\"pmw-responsive-table\" style=\"box-sizing:border-box;padding:15px;margin:0px;width:100%;vertical-align:middle;height:auto;font-family:Helvetica, sans-serif;border-color:#FFFFFF;border-radius:0;background-color:#C2410C;mso-padding-alt:15px;\" height=\"auto\" valign=\"middle\">\n" +
                "<tbody data-is-pmw-tbody=\"1\" data-pmw-type=\"postermywall-tbody\" style=\"box-sizing: border-box;\">\n" +
                "<tr data-is-pmw-row=\"1\" data-pmw-type=\"postermywall-row\" style=\"box-sizing: border-box;\">\n" +
                "<td data-is-pmw-cell=\"1\" data-pmw-type=\"postermywall-cell\" id=\"iao6z\" data-has-extended-controls=\"1\" cellpadding=\"30\" width=\"auto\" class=\"pmw-responsive-cell\" style=\"box-sizing:border-box;margin:0px;min-width:10px;padding:30px 20px;width:auto;mso-padding-alt:30px;\" bgcolor=\"#C2410C\">\n" +
                "    <p data-pmw-type=\"postermywall-text\" data-has-extended-controls=\"1\" id=\"ibc4f\" style=\"color:#FEF3C7;display:block;padding:0px;margin:0;width:unset;box-sizing:border-box;word-break:break-word;overflow-wrap:break-word;letter-spacing:1px;font-size:32px;mso-ansi-font-size:24pt;font-weight:bold;mso-line-height-rule:exactly;line-height:36pt;font-family:Georgia, 'Times New Roman', serif;text-align:center;padding-bottom:10px;\">Khammaghani 🙏</p>\n" +
                "    <p data-pmw-type=\"postermywall-text\" data-has-extended-controls=\"1\" id=\"iuhpa\" style=\"color:#FFFFFF;display:block;padding:0px;margin:0;width:unset;box-sizing:border-box;word-break:break-word;overflow-wrap:break-word;letter-spacing:normal;font-size:18px;mso-ansi-font-size:13pt;font-weight:500;mso-line-height-rule:exactly;line-height:24pt;font-family:Tahoma, Geneva, sans-serif;text-align:center;padding-bottom:20px;\">Hello <strong>" + name + "</strong>,<br/>Please use the verification code below to complete your KumKum Mess authentication.</p>\n" +
                "    \n" +
                "    <!-- High Contrast OTP Highlight Box -->\n" +
                "    <table align=\"center\" border=\"0\" cellpadding=\"0\" cellspacing=\"0\" style=\"margin: 0 auto 20px auto; background-color: #FFF7ED; border: 3px dashed #F97316; border-radius: 12px; width: 85%; max-width: 360px;\">\n" +
                "        <tr>\n" +
                "            <td align=\"center\" style=\"padding: 18px 10px;\">\n" +
                "                <div style=\"font-family: Tahoma, sans-serif; font-size: 11px; font-weight: 700; color: #9A3412; letter-spacing: 2px; text-transform: uppercase; margin-bottom: 6px;\">Your Verification Code</div>\n" +
                "                <div style=\"font-family: 'Courier New', Courier, monospace; font-size: 38px; font-weight: 900; letter-spacing: 12px; color: #780016; text-align: center; margin-left: 12px;\">" + otp + "</div>\n" +
                "            </td>\n" +
                "        </tr>\n" +
                "    </table>\n" +
                "    \n" +
                "    <p style=\"color: #FFEDD5; font-size: 13px; text-align: center; margin: 0;\">⏱️ Valid for <strong>5 minutes</strong> &bull; Do not share this code with anyone.</p>\n" +
                "</td></tr></tbody></table>\n" +
                "\n" +
                "<!-- Section: Authentic Rajasthani Specialties -->\n" +
                "<!--[if mso]><table class=\"pmw-outlook-bgfallback\" role=\"presentation\" width=\"100%\" cellpadding=\"0\" cellspacing=\"0\" border=\"0\"><tr><td bgcolor=\"#FFFBEB\"><![endif]-->\n" +
                "<table data-is-pmw-section=\"1\" data-pmw-type=\"postermywall-section\" cellspacing=\"0\" cellpadding=\"15\" bgcolor=\"#FFFBEB\" id=\"i0o5f\" width=\"100%\" class=\"pmw-responsive-table\" style=\"box-sizing: border-box; padding: 15px; margin: 0px; width: 100%; vertical-align: middle; height: auto; font-family: Helvetica, sans-serif; border-color: #FFFFFF; mso-padding-alt: 15px; background-color: #FFFBEB;\" height=\"auto\" valign=\"middle\">\n" +
                "<tbody data-is-pmw-tbody=\"1\" data-pmw-type=\"postermywall-tbody\" style=\"box-sizing: border-box;\">\n" +
                "<tr data-is-pmw-row=\"1\" data-pmw-type=\"postermywall-row\" style=\"box-sizing: border-box;\">\n" +
                "<td data-is-pmw-cell=\"1\" data-pmw-type=\"postermywall-cell\" cellpadding=\"30\" data-has-extended-controls=\"1\" id=\"i60u7\" width=\"auto\" class=\"pmw-responsive-cell\" style=\"box-sizing:border-box;margin:0px;min-width:10px;padding:25px 20px 10px 20px;width:auto;mso-padding-alt:30px;\">\n" +
                "    <p data-pmw-type=\"postermywall-text\" data-has-extended-controls=\"1\" id=\"iiwu1\" style=\"color:#780016;display:block;padding:0px;margin:0;width:unset;box-sizing:border-box;word-break:break-word;overflow-wrap:break-word;letter-spacing:1px;font-size:24px;mso-ansi-font-size:18pt;font-weight:bold;mso-line-height-rule:exactly;line-height:28pt;font-family:Georgia, serif;text-align:center;padding-bottom:8px;\">AUTHENTIC RAJASTHANI THALI</p>\n" +
                "    <p data-pmw-type=\"postermywall-text\" data-has-extended-controls=\"1\" id=\"iptf2\" style=\"color:#475569;display:block;padding:0px;margin:0;width:unset;box-sizing:border-box;word-break:break-word;overflow-wrap:break-word;letter-spacing:normal;font-size:14px;mso-ansi-font-size:10pt;font-weight:normal;mso-line-height-rule:exactly;line-height:20pt;font-family:Tahoma, Geneva, sans-serif;text-align:center;padding-bottom:5px;\">Freshly prepared with pure Desi Ghee and traditional Marwari spices every day at KumKum Mess.</p>\n" +
                "</td></tr></tbody></table>\n" +
                "<!--[if mso]></td></tr></table><![endif]-->\n" +
                "\n" +
                "<!-- 3 Column Rajasthani Specialties -->\n" +
                "<table data-is-pmw-section=\"1\" data-pmw-type=\"postermywall-section\" cellspacing=\"0\" cellpadding=\"15\" id=\"inmd2\" bgcolor=\"#FFFBEB\" data-has-extended-controls=\"1\" width=\"100%\" class=\"pmw-responsive-table\" style=\"box-sizing:border-box;padding:15px;margin:0px;width:100%;vertical-align:middle;height:auto;font-family:Helvetica, sans-serif;border-color:#FFFFFF;border-radius:0;mso-padding-alt:15px;background-color:#FFFBEB;padding-left:25px;padding-right:25px;padding-top:0px;padding-bottom:20px;\" height=\"auto\" valign=\"middle\">\n" +
                "<tbody data-is-pmw-tbody=\"1\" data-pmw-type=\"postermywall-tbody\" style=\"box-sizing: border-box;\">\n" +
                "<tr data-is-pmw-row=\"1\" data-pmw-type=\"postermywall-row\" style=\"box-sizing: border-box;\">\n" +
                "\n" +
                "<!-- Item 1: Dal Baati Churma -->\n" +
                "<td data-is-pmw-cell=\"1\" data-pmw-type=\"postermywall-cell\" id=\"ithhm\" cellpadding=\"10\" align=\"center\" width=\"198\" class=\"pmw-responsive-cell\" style=\"box-sizing:border-box;margin:0px;min-width:10px;padding:12px;width:33%;mso-padding-alt:10px;\" bgcolor=\"#FFFBEB\">\n" +
                "    <div style=\"background-color:#FFFFFF; border:1px solid #E5E7EB; border-radius:10px; padding:14px 10px; text-align:center;\">\n" +
                "        <div style=\"font-size:32px; margin-bottom:8px;\">🫓</div>\n" +
                "        <p data-pmw-type=\"postermywall-text\" style=\"color:#780016;display:block;margin:0 0 6px 0;font-size:16px;font-weight:bold;font-family:Georgia, serif;text-align:center;\">Dal Baati Churma</p>\n" +
                "        <p data-pmw-type=\"postermywall-text\" style=\"color:#64748B;display:block;margin:0 0 10px 0;font-size:12px;line-height:16px;font-family:Tahoma, sans-serif;text-align:center;\">Crispy baatis drenched in pure desi ghee with Panchmel dal and sweet churma.</p>\n" +
                "        <span style=\"display:inline-block; background-color:#FEF3C7; color:#92400E; font-size:11px; font-weight:700; padding:4px 8px; border-radius:4px; text-transform:uppercase;\">Royal Classic</span>\n" +
                "    </div>\n" +
                "</td>\n" +
                "\n" +
                "<!-- Item 2: Gatte Ki Sabzi -->\n" +
                "<td data-is-pmw-cell=\"1\" data-pmw-type=\"postermywall-cell\" id=\"itmll\" cellpadding=\"10\" align=\"center\" width=\"198\" class=\"pmw-responsive-cell\" style=\"box-sizing:border-box;margin:0px;min-width:10px;padding:12px;width:33%;mso-padding-alt:10px;\" bgcolor=\"#FFFBEB\">\n" +
                "    <div style=\"background-color:#FFFFFF; border:1px solid #E5E7EB; border-radius:10px; padding:14px 10px; text-align:center;\">\n" +
                "        <div style=\"font-size:32px; margin-bottom:8px;\">🍲</div>\n" +
                "        <p data-pmw-type=\"postermywall-text\" style=\"color:#780016;display:block;margin:0 0 6px 0;font-size:16px;font-weight:bold;font-family:Georgia, serif;text-align:center;\">Gatte Ki Sabzi</p>\n" +
                "        <p data-pmw-type=\"postermywall-text\" style=\"color:#64748B;display:block;margin:0 0 10px 0;font-size:12px;line-height:16px;font-family:Tahoma, sans-serif;text-align:center;\">Tender besan dumplings cooked in rich tangy curd and Rajasthani masala gravy.</p>\n" +
                "        <span style=\"display:inline-block; background-color:#FEF3C7; color:#92400E; font-size:11px; font-weight:700; padding:4px 8px; border-radius:4px; text-transform:uppercase;\">Traditional</span>\n" +
                "    </div>\n" +
                "</td>\n" +
                "\n" +
                "<!-- Item 3: Ker Sangri -->\n" +
                "<td data-is-pmw-cell=\"1\" data-pmw-type=\"postermywall-cell\" id=\"i2glm\" cellpadding=\"10\" align=\"center\" width=\"198\" class=\"pmw-responsive-cell\" style=\"box-sizing:border-box;margin:0px;min-width:10px;padding:12px;width:33%;mso-padding-alt:10px;\" bgcolor=\"#FFFBEB\">\n" +
                "    <div style=\"background-color:#FFFFFF; border:1px solid #E5E7EB; border-radius:10px; padding:14px 10px; text-align:center;\">\n" +
                "        <div style=\"font-size:32px; margin-bottom:8px;\">🥣</div>\n" +
                "        <p data-pmw-type=\"postermywall-text\" style=\"color:#780016;display:block;margin:0 0 6px 0;font-size:16px;font-weight:bold;font-family:Georgia, serif;text-align:center;\">Ker Sangri</p>\n" +
                "        <p data-pmw-type=\"postermywall-text\" style=\"color:#64748B;display:block;margin:0 0 10px 0;font-size:12px;line-height:16px;font-family:Tahoma, sans-serif;text-align:center;\">Authentic Marwari desert berries and beans tempered with aromatic dry spices.</p>\n" +
                "        <span style=\"display:inline-block; background-color:#FEF3C7; color:#92400E; font-size:11px; font-weight:700; padding:4px 8px; border-radius:4px; text-transform:uppercase;\">Marwari Special</span>\n" +
                "    </div>\n" +
                "</td></tr></tbody></table>\n" +
                "\n" +
                "<!-- Section: Rajasthani Breads & Snacks Header -->\n" +
                "<table data-is-pmw-section=\"1\" data-pmw-type=\"postermywall-section\" cellspacing=\"0\" cellpadding=\"15\" bgcolor=\"#FFFBEB\" id=\"ix0wn\" data-has-extended-controls=\"1\" width=\"100%\" class=\"pmw-responsive-table\" style=\"box-sizing:border-box;padding:15px;margin:0px;width:100%;vertical-align:middle;height:auto;font-family:Helvetica, sans-serif;background-color:#FFFBEB;padding-top:10px;\" height=\"auto\" valign=\"middle\">\n" +
                "<tbody data-is-pmw-tbody=\"1\" data-pmw-type=\"postermywall-tbody\" style=\"box-sizing: border-box;\">\n" +
                "<tr data-is-pmw-row=\"1\" data-pmw-type=\"postermywall-row\" style=\"box-sizing: border-box;\">\n" +
                "<td data-is-pmw-cell=\"1\" data-pmw-type=\"postermywall-cell\" cellpadding=\"30\" data-has-extended-controls=\"1\" id=\"iaphk\" width=\"auto\" class=\"pmw-responsive-cell\" style=\"box-sizing:border-box;margin:0px;min-width:10px;padding:15px 20px 5px 20px;width:auto;\" bgcolor=\"#FFFBEB\">\n" +
                "    <p data-pmw-type=\"postermywall-text\" data-has-extended-controls=\"1\" id=\"il9bu\" style=\"color:#780016;display:block;padding:0px;margin:0;width:unset;box-sizing:border-box;word-break:break-word;overflow-wrap:break-word;letter-spacing:1px;font-size:22px;mso-ansi-font-size:16pt;font-weight:bold;mso-line-height-rule:exactly;line-height:26pt;font-family:Georgia, serif;text-align:center;padding-bottom:8px;\">ROTI, KACHORI &amp; SHAHI DESSERTS</p>\n" +
                "    <p data-pmw-type=\"postermywall-text\" data-has-extended-controls=\"1\" id=\"ittrl\" style=\"color:#475569;display:block;padding:0px;margin:0;width:unset;box-sizing:border-box;word-break:break-word;overflow-wrap:break-word;letter-spacing:normal;font-size:14px;mso-ansi-font-size:10pt;font-weight:normal;mso-line-height-rule:exactly;line-height:20pt;font-family:Tahoma, Geneva, sans-serif;text-align:center;padding-bottom:0px;\">Savor the crunch of freshly fried Pyaz Kachoris and the coolness of Makhaniya Lassi.</p>\n" +
                "</td></tr></tbody></table>\n" +
                "\n" +
                "<!-- 3 Column Rajasthani Breads & Sweets -->\n" +
                "<table data-is-pmw-section=\"1\" data-pmw-type=\"postermywall-section\" cellspacing=\"0\" cellpadding=\"15\" bgcolor=\"#FFFBEB\" data-has-extended-controls=\"1\" id=\"it1xk\" width=\"100%\" class=\"pmw-responsive-table\" style=\"box-sizing:border-box;padding:15px;margin:0px;width:100%;vertical-align:middle;height:auto;font-family:Helvetica, sans-serif;background-color:#FFFBEB;padding-left:25px;padding-right:25px;padding-top:10px;padding-bottom:30px;\" height=\"auto\" valign=\"middle\">\n" +
                "<tbody data-is-pmw-tbody=\"1\" data-pmw-type=\"postermywall-tbody\" style=\"box-sizing: border-box;\">\n" +
                "<tr data-is-pmw-row=\"1\" data-pmw-type=\"postermywall-row\" style=\"box-sizing: border-box;\">\n" +
                "\n" +
                "<!-- Item 4: Pyaz Kachori & Mirchi Vada -->\n" +
                "<td data-is-pmw-cell=\"1\" data-pmw-type=\"postermywall-cell\" cellpadding=\"10\" align=\"center\" id=\"isww3\" width=\"198\" class=\"pmw-responsive-cell\" style=\"box-sizing:border-box;margin:0px;min-width:10px;padding:12px;width:33%;\" bgcolor=\"#FFFBEB\">\n" +
                "    <div style=\"background-color:#FFFFFF; border:1px solid #E5E7EB; border-radius:10px; padding:14px 10px; text-align:center;\">\n" +
                "        <div style=\"font-size:32px; margin-bottom:8px;\">🥟</div>\n" +
                "        <p data-pmw-type=\"postermywall-text\" style=\"color:#780016;display:block;margin:0 0 6px 0;font-size:15px;font-weight:bold;font-family:Georgia, serif;text-align:center;\">Pyaz Kachori</p>\n" +
                "        <p data-pmw-type=\"postermywall-text\" style=\"color:#64748B;display:block;margin:0 0 10px 0;font-size:12px;line-height:16px;font-family:Tahoma, sans-serif;text-align:center;\">Flaky, crisp golden kachori with spiced onion filling and tangy tamarind chutney.</p>\n" +
                "        <span style=\"display:inline-block; background-color:#FFEDD5; color:#C2410C; font-size:11px; font-weight:700; padding:4px 8px; border-radius:4px; text-transform:uppercase;\">Jodhpur Crisp</span>\n" +
                "    </div>\n" +
                "</td>\n" +
                "\n" +
                "<!-- Item 5: Bajra & Missi Roti -->\n" +
                "<td data-is-pmw-cell=\"1\" data-pmw-type=\"postermywall-cell\" cellpadding=\"10\" id=\"iu00v\" align=\"center\" width=\"198\" class=\"pmw-responsive-cell\" style=\"box-sizing:border-box;margin:0px;min-width:10px;padding:12px;width:33%;\" bgcolor=\"#FFFBEB\">\n" +
                "    <div style=\"background-color:#FFFFFF; border:1px solid #E5E7EB; border-radius:10px; padding:14px 10px; text-align:center;\">\n" +
                "        <div style=\"font-size:32px; margin-bottom:8px;\">🫓</div>\n" +
                "        <p data-pmw-type=\"postermywall-text\" style=\"color:#780016;display:block;margin:0 0 6px 0;font-size:15px;font-weight:bold;font-family:Georgia, serif;text-align:center;\">Bajra &amp; Missi Roti</p>\n" +
                "        <p data-pmw-type=\"postermywall-text\" style=\"color:#64748B;display:block;margin:0 0 10px 0;font-size:12px;line-height:16px;font-family:Tahoma, sans-serif;text-align:center;\">Earthen tandoor baked wholesome rotis served with fresh white makhan and garlic chutney.</p>\n" +
                "        <span style=\"display:inline-block; background-color:#FFEDD5; color:#C2410C; font-size:11px; font-weight:700; padding:4px 8px; border-radius:4px; text-transform:uppercase;\">Rasoi Fresh</span>\n" +
                "    </div>\n" +
                "</td>\n" +
                "\n" +
                "<!-- Item 6: Ghevar & Makhaniya Lassi -->\n" +
                "<td data-is-pmw-cell=\"1\" data-pmw-type=\"postermywall-cell\" cellpadding=\"10\" id=\"icvmi\" align=\"center\" width=\"198\" class=\"pmw-responsive-cell\" style=\"box-sizing:border-box;margin:0px;min-width:10px;padding:12px;width:33%;\" bgcolor=\"#FFFBEB\">\n" +
                "    <div style=\"background-color:#FFFFFF; border:1px solid #E5E7EB; border-radius:10px; padding:14px 10px; text-align:center;\">\n" +
                "        <div style=\"font-size:32px; margin-bottom:8px;\">🥛</div>\n" +
                "        <p data-pmw-type=\"postermywall-text\" style=\"color:#780016;display:block;margin:0 0 6px 0;font-size:15px;font-weight:bold;font-family:Georgia, serif;text-align:center;\">Ghevar &amp; Lassi</p>\n" +
                "        <p data-pmw-type=\"postermywall-text\" style=\"color:#64748B;display:block;margin:0 0 10px 0;font-size:12px;line-height:16px;font-family:Tahoma, sans-serif;text-align:center;\">Shahi Malai Ghevar soaked in saffron rabdi with creamy, thick Makhaniya lassi.</p>\n" +
                "        <span style=\"display:inline-block; background-color:#FFEDD5; color:#C2410C; font-size:11px; font-weight:700; padding:4px 8px; border-radius:4px; text-transform:uppercase;\">Royal Sweet</span>\n" +
                "    </div>\n" +
                "</td></tr></tbody></table>\n" +
                "\n" +
                "<!-- Message / About KumKum Mess Card -->\n" +
                "<table data-is-pmw-section=\"1\" data-pmw-type=\"postermywall-section\" cellspacing=\"0\" cellpadding=\"30\" id=\"i1nck\" bgcolor=\"#780016\" width=\"100%\" class=\"pmw-responsive-table\" style=\"box-sizing:border-box;padding:30px 20px;margin:0px;width:100%;vertical-align:middle;height:auto;font-family:Helvetica, sans-serif;background-color:#780016;\" height=\"auto\" valign=\"middle\">\n" +
                "<tbody data-is-pmw-tbody=\"1\" data-pmw-type=\"postermywall-tbody\" style=\"box-sizing: border-box;\">\n" +
                "<tr data-is-pmw-row=\"1\" data-pmw-type=\"postermywall-row\" style=\"box-sizing: border-box;\">\n" +
                "<td data-is-pmw-cell=\"1\" data-pmw-type=\"postermywall-cell\" id=\"ij5lz\" align=\"center\" cellpadding=\"20\" width=\"auto\" class=\"pmw-responsive-cell\" style=\"box-sizing:border-box;margin:0px;min-width:10px;padding:20px;width:auto;\" bgcolor=\"#780016\">\n" +
                "    <p style=\"color:#FBBF24; font-size:14px; font-weight:700; letter-spacing:2px; text-transform:uppercase; margin:0 0 6px 0;\">Home-Style Rajasthani Meals</p>\n" +
                "    <p style=\"color:#FFFFFF; font-size:15px; line-height:22px; margin:0 0 12px 0; font-family:Tahoma, sans-serif;\">At KumKum Mess, we prepare pure, nutritious, and hygienic meals every single day for students and professionals alike. From our kitchen to your heart.</p>\n" +
                "    <div style=\"display:inline-block; border-top:1px solid #991B1B; padding-top:10px; color:#FED7AA; font-size:14px; font-style:italic;\">&ldquo;From our rasoi to your table.&rdquo;</div>\n" +
                "</td></tr></tbody></table>\n" +
                "\n" +
                "<!-- Footer Section -->\n" +
                "<table data-is-pmw-section=\"1\" data-pmw-type=\"postermywall-section\" cellspacing=\"0\" cellpadding=\"15\" id=\"i1ix2\" bgcolor=\"#1C0F0A\" width=\"100%\" class=\"pmw-responsive-table\" style=\"box-sizing:border-box;padding:20px;margin:0px;width:100%;vertical-align:middle;height:auto;font-family:Helvetica, sans-serif;background-color:#1C0F0A;\" height=\"auto\" valign=\"middle\">\n" +
                "<tbody data-is-pmw-tbody=\"1\" data-pmw-type=\"postermywall-tbody\" style=\"box-sizing: border-box;\">\n" +
                "<tr data-is-pmw-row=\"1\" data-pmw-type=\"postermywall-row\" style=\"box-sizing: border-box;\">\n" +
                "<td data-is-pmw-cell=\"1\" data-pmw-type=\"postermywall-cell\" id=\"idpe9\" cellpadding=\"20\" align=\"center\" width=\"auto\" class=\"pmw-responsive-cell\" style=\"box-sizing:border-box;margin:0px;min-width:10px;padding:20px;width:auto;\" bgcolor=\"#1C0F0A\">\n" +
                "    <p style=\"color:#FFFFFF; font-size:15px; font-weight:700; margin:0 0 4px 0;\">KumKum Mess Management</p>\n" +
                "    <p style=\"color:#A8A29E; font-size:12px; margin:0 0 10px 0;\">&ldquo;From our rasoi to your table.&rdquo;</p>\n" +
                "    <p style=\"color:#78716C; font-size:11px; margin:0; line-height:16px;\">Automated Transactional OTP Verification &bull; Powered by Brevo</p>\n" +
                "</td></tr></tbody></table>\n" +
                "\n" +
                "</td></tr></tbody></table>\n" +
                "<!--[if mso]></td></tr></table></center></td></tr></table><![endif]-->\n" +
                "</td></tr></tbody></table>\n" +
                "</body>\n" +
                "</html>";
    }

    private String readStream(InputStream is) {
        if (is == null) return "";
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            return sb.toString();
        } catch (Exception e) {
            return "";
        }
    }
}
