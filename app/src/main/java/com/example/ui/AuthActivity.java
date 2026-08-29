package com.example.ui;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.R;
import com.example.db.DatabaseHelper;
import com.example.model.User;
import com.example.util.BrevoOtpService;
import com.example.util.CloudBackupManager;
import com.example.util.NotificationHelper;
import com.example.util.SecurityUtils;
import com.example.util.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.checkbox.MaterialCheckBox;

import java.util.Locale;

public class AuthActivity extends AppCompatActivity {

    private boolean isLoginMode = true;
    private String currentEmail = "";
    private CountDownTimer resendTimer;
    private Handler greetingHandler = new Handler(Looper.getMainLooper());
    private boolean isGreetingRunning = false;

    // Greeting UI Elements
    private LinearLayout containerStartupGreeting;
    private FrameLayout frameGreetingIcon;
    private ImageView ivGreetingIcon;
    private TextView tvGreetingMain;
    private TextView tvGreetingSub;
    private TextView tvGreetingSkip;
    private View[] greetingDots = new View[5];

    // Main Auth Containers
    private LinearLayout containerMainAuth;
    private TextView tvAuthTitle;
    private TextView tvAuthSubtitle;
    private TextView tabLogin;
    private TextView tabRegister;
    private LinearLayout containerFormStep;
    private LinearLayout containerRegisterFields;
    private LinearLayout containerOtpStep;
    private LinearLayout containerAuthLoading;
    private TextView tvLoadingStatus;

    // Form inputs
    private EditText etOwnerName;
    private EditText etMobile;
    private EditText etMessName;
    private EditText etMessAddress;
    private EditText etMpin;
    private EditText etEmail;
    private MaterialCheckBox cbRememberMe;
    private MaterialButton btnSendOtp;
    private TextView tvSwitchPrompt;
    private TextView tvSwitchAction;
    private MaterialButton btnDemoFill;

    // OTP inputs
    private TextView tvOtpSentRecipient;
    private EditText etOtpInput;
    private TextView tvOtpErrorMsg;
    private MaterialButton btnVerifyOtp;
    private TextView tvResendCooldown;
    private TextView tvResendButton;
    private TextView tvChangeEmail;

    // Greeting Sequence Data
    private static class GreetingStep {
        final String mainText;
        final String subText;
        final int iconRes;

        GreetingStep(String mainText, String subText, int iconRes) {
            this.mainText = mainText;
            this.subText = subText;
            this.iconRes = iconRes;
        }
    }

    private final GreetingStep[] greetingSequence = new GreetingStep[]{
            new GreetingStep("Hello", "Welcome to KumKum Mess", R.drawable.ic_food_dish),
            new GreetingStep("Namaste", "अतिथि देवो भव: 🙏 Traditional Welcome", R.drawable.ic_namaste_hands),
            new GreetingStep("Namaskar", "आपले सहर्ष स्वागत आहे 🙏", R.drawable.ic_namaste_hands),
            new GreetingStep("Khammaghani", "पधारो सा 🙏 Authentic Marwari Hospitality", R.drawable.ic_namaste_hands),
            new GreetingStep("KumKum Mess", "Smart Mess & Student Operations", R.drawable.ic_kumkum_logo)
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);

        initViews();
        setupListeners();
        updateTabState();

        // Check if coming from first launch or splash
        boolean playGreeting = getIntent().getBooleanExtra("PLAY_GREETING", true);
        if (playGreeting) {
            startStartupGreetingAnimation();
        } else {
            showMainAuthDirectly();
        }
    }

    private void initViews() {
        // Startup Greeting Elements
        containerStartupGreeting = findViewById(R.id.container_startup_greeting);
        frameGreetingIcon = findViewById(R.id.frame_greeting_icon);
        ivGreetingIcon = findViewById(R.id.iv_greeting_icon);
        tvGreetingMain = findViewById(R.id.tv_greeting_main);
        tvGreetingSub = findViewById(R.id.tv_greeting_sub);
        tvGreetingSkip = findViewById(R.id.tv_greeting_skip);

        greetingDots[0] = findViewById(R.id.dot_step_1);
        greetingDots[1] = findViewById(R.id.dot_step_2);
        greetingDots[2] = findViewById(R.id.dot_step_3);
        greetingDots[3] = findViewById(R.id.dot_step_4);
        greetingDots[4] = findViewById(R.id.dot_step_5);

        // Main Auth Elements
        containerMainAuth = findViewById(R.id.container_main_auth);
        tvAuthTitle = findViewById(R.id.tv_auth_title);
        tvAuthSubtitle = findViewById(R.id.tv_auth_subtitle);
        tabLogin = findViewById(R.id.tab_login);
        tabRegister = findViewById(R.id.tab_register);
        containerFormStep = findViewById(R.id.container_form_step);
        containerRegisterFields = findViewById(R.id.container_register_fields);
        containerOtpStep = findViewById(R.id.container_otp_step);
        containerAuthLoading = findViewById(R.id.container_auth_loading);
        tvLoadingStatus = findViewById(R.id.tv_loading_status);

        etOwnerName = findViewById(R.id.et_auth_owner_name);
        etMobile = findViewById(R.id.et_auth_mobile);
        etMessName = findViewById(R.id.et_auth_mess_name);
        etMessAddress = findViewById(R.id.et_auth_mess_address);
        etMpin = findViewById(R.id.et_auth_mpin);
        etEmail = findViewById(R.id.et_auth_email);
        cbRememberMe = findViewById(R.id.cb_remember_me);
        btnSendOtp = findViewById(R.id.btn_send_otp);
        tvSwitchPrompt = findViewById(R.id.tv_switch_prompt);
        tvSwitchAction = findViewById(R.id.tv_switch_action);
        btnDemoFill = findViewById(R.id.btn_demo_fill);

        tvOtpSentRecipient = findViewById(R.id.tv_otp_sent_recipient);
        etOtpInput = findViewById(R.id.et_otp_input);
        tvOtpErrorMsg = findViewById(R.id.tv_otp_error_msg);
        btnVerifyOtp = findViewById(R.id.btn_verify_otp);
        tvResendCooldown = findViewById(R.id.tv_resend_cooldown);
        tvResendButton = findViewById(R.id.tv_resend_button);
        tvChangeEmail = findViewById(R.id.tv_change_email);
    }

    private void setupListeners() {
        tabLogin.setOnClickListener(v -> {
            if (!isLoginMode) {
                isLoginMode = true;
                updateTabState();
            }
        });

        tabRegister.setOnClickListener(v -> {
            if (isLoginMode) {
                isLoginMode = false;
                updateTabState();
            }
        });

        tvSwitchAction.setOnClickListener(v -> {
            isLoginMode = !isLoginMode;
            updateTabState();
        });

        btnDemoFill.setOnClickListener(v -> populateDemoCredentials());

        btnSendOtp.setOnClickListener(v -> processSendOtp());

        btnVerifyOtp.setOnClickListener(v -> processVerifyOtp());

        tvResendButton.setOnClickListener(v -> {
            if (!currentEmail.isEmpty()) {
                sendOtpCode(currentEmail);
            }
        });

        tvChangeEmail.setOnClickListener(v -> {
            if (resendTimer != null) resendTimer.cancel();
            containerOtpStep.setVisibility(View.GONE);
            containerFormStep.setVisibility(View.VISIBLE);
            findViewById(R.id.container_auth_tabs).setVisibility(View.VISIBLE);
            tvAuthTitle.setText(isLoginMode ? "Sign In To Your Account." : "Create Mess Account.");
            tvAuthSubtitle.setText(isLoginMode ? "Enter your email to receive an instant verification code." : "Register your mess to manage students & fee collections.");
        });

        tvGreetingSkip.setOnClickListener(v -> finishGreetingAndRevealLogin());
    }

    /**
     * Startup Greeting Animation Engine
     * Cycles through "Hello" -> "Namaste" -> "Namaskar" -> "Khammaghani" -> "KumKum Mess"
     * with fluid scale, alpha, and kinetic typography.
     */
    private void startStartupGreetingAnimation() {
        isGreetingRunning = true;
        containerStartupGreeting.setVisibility(View.VISIBLE);
        containerMainAuth.setVisibility(View.GONE);
        containerMainAuth.setAlpha(0f);
        containerMainAuth.setTranslationY(60f);

        runGreetingStep(0);
    }

    private void runGreetingStep(final int index) {
        if (!isGreetingRunning || index >= greetingSequence.length) {
            finishGreetingAndRevealLogin();
            return;
        }

        GreetingStep step = greetingSequence[index];

        // Animate Step Indicators
        for (int i = 0; i < greetingDots.length; i++) {
            if (i == index) {
                greetingDots[i].setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.orange_primary));
                greetingDots[i].animate().scaleX(1.4f).scaleY(1.4f).setDuration(200).start();
            } else {
                greetingDots[i].setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.orange_border));
                greetingDots[i].animate().scaleX(1.0f).scaleY(1.0f).setDuration(200).start();
            }
        }

        // Animate Out current text & icon
        ObjectAnimator fadeOutText = ObjectAnimator.ofFloat(tvGreetingMain, "alpha", 1f, 0f).setDuration(120);
        ObjectAnimator fadeOutSub = ObjectAnimator.ofFloat(tvGreetingSub, "alpha", 1f, 0f).setDuration(120);
        ObjectAnimator fadeOutIcon = ObjectAnimator.ofFloat(frameGreetingIcon, "scaleX", 1f, 0.8f).setDuration(120);
        ObjectAnimator fadeOutIconY = ObjectAnimator.ofFloat(frameGreetingIcon, "scaleY", 1f, 0.8f).setDuration(120);

        AnimatorSet setOut = new AnimatorSet();
        setOut.playTogether(fadeOutText, fadeOutSub, fadeOutIcon, fadeOutIconY);
        setOut.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                if (!isGreetingRunning) return;

                // Update content
                tvGreetingMain.setText(step.mainText);
                tvGreetingSub.setText(step.subText);
                ivGreetingIcon.setImageResource(step.iconRes);

                // Animate In with spring/deceleration
                tvGreetingMain.setTranslationY(20f);
                tvGreetingSub.setTranslationY(10f);

                ObjectAnimator fadeInText = ObjectAnimator.ofFloat(tvGreetingMain, "alpha", 0f, 1f).setDuration(220);
                ObjectAnimator slideInText = ObjectAnimator.ofFloat(tvGreetingMain, "translationY", 20f, 0f).setDuration(220);
                ObjectAnimator fadeInSub = ObjectAnimator.ofFloat(tvGreetingSub, "alpha", 0f, 1f).setDuration(220);
                ObjectAnimator slideInSub = ObjectAnimator.ofFloat(tvGreetingSub, "translationY", 10f, 0f).setDuration(220);

                ObjectAnimator scaleIconX = ObjectAnimator.ofFloat(frameGreetingIcon, "scaleX", 0.8f, 1.08f, 1.0f).setDuration(300);
                ObjectAnimator scaleIconY = ObjectAnimator.ofFloat(frameGreetingIcon, "scaleY", 0.8f, 1.08f, 1.0f).setDuration(300);
                scaleIconX.setInterpolator(new OvershootInterpolator(1.5f));
                scaleIconY.setInterpolator(new OvershootInterpolator(1.5f));

                AnimatorSet setIn = new AnimatorSet();
                setIn.playTogether(fadeInText, slideInText, fadeInSub, slideInSub, scaleIconX, scaleIconY);
                setIn.start();

                // Schedule next step (approx 380ms per greeting)
                greetingHandler.postDelayed(() -> runGreetingStep(index + 1), index == greetingSequence.length - 1 ? 550 : 380);
            }
        });
        setOut.start();
    }

    private void finishGreetingAndRevealLogin() {
        isGreetingRunning = false;
        greetingHandler.removeCallbacksAndMessages(null);

        // Smoothly collapse greeting container and slide up login card
        containerStartupGreeting.animate()
                .alpha(0f)
                .translationY(-40f)
                .setDuration(250)
                .setListener(new AnimatorListenerAdapter() {
                    @Override
                    public void onAnimationEnd(Animator animation) {
                        containerStartupGreeting.setVisibility(View.GONE);
                        containerMainAuth.setVisibility(View.VISIBLE);
                        containerMainAuth.animate()
                                .alpha(1f)
                                .translationY(0f)
                                .setDuration(350)
                                .setInterpolator(new DecelerateInterpolator(1.5f))
                                .start();
                    }
                })
                .start();
    }

    private void showMainAuthDirectly() {
        containerStartupGreeting.setVisibility(View.GONE);
        containerMainAuth.setVisibility(View.VISIBLE);
        containerMainAuth.setAlpha(1f);
        containerMainAuth.setTranslationY(0f);
    }

    private void populateDemoCredentials() {
        if (isLoginMode) {
            etEmail.setText("admin@kumkummess.com");
            Toast.makeText(this, "Demo credentials loaded. Tap 'Sign In' to receive OTP.", Toast.LENGTH_SHORT).show();
        } else {
            etOwnerName.setText("Bhagyesh Joshi");
            etMobile.setText("+91 8459406802");
            etMessName.setText("KumKum Mess & Dining");
            etMessAddress.setText("Plot No. 42, Anand Nagar, Pune 411038");
            etMpin.setText("1234");
            etEmail.setText("admin@kumkummess.com");
            Toast.makeText(this, "Demo registration details loaded.", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateTabState() {
        if (isLoginMode) {
            tabLogin.setBackgroundResource(R.drawable.bg_chip_filter_selected);
            tabLogin.setTextColor(ContextCompat.getColor(this, R.color.white));
            tabRegister.setBackground(null);
            tabRegister.setTextColor(ContextCompat.getColor(this, R.color.slate_500));

            containerRegisterFields.setVisibility(View.GONE);
            tvAuthTitle.setText("Sign In To Your Account.");
            tvAuthSubtitle.setText("Enter your email to receive an instant verification code.");
            btnSendOtp.setText("Sign In  ➔");
            tvSwitchPrompt.setText("Don't have an account? ");
            tvSwitchAction.setText("Sign Up");
            btnDemoFill.setText("⚡ Auto-Fill Demo Owner");
        } else {
            tabRegister.setBackgroundResource(R.drawable.bg_chip_filter_selected);
            tabRegister.setTextColor(ContextCompat.getColor(this, R.color.white));
            tabLogin.setBackground(null);
            tabLogin.setTextColor(ContextCompat.getColor(this, R.color.slate_500));

            containerRegisterFields.setVisibility(View.VISIBLE);
            tvAuthTitle.setText("Create Mess Account.");
            tvAuthSubtitle.setText("Register your mess to manage students & fee collections.");
            btnSendOtp.setText("Create Account & Send OTP  ➔");
            tvSwitchPrompt.setText("Already have an account? ");
            tvSwitchAction.setText("Sign In");
            btnDemoFill.setText("⚡ Auto-Fill Registration Form");
        }
    }

    private void processSendOtp() {
        String email = etEmail.getText().toString().trim();
        if (email.isEmpty() || !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Please enter a valid email address");
            etEmail.requestFocus();
            return;
        }

        if (!isLoginMode) {
            String ownerName = etOwnerName.getText().toString().trim();
            String mobile = etMobile.getText().toString().trim();
            String messName = etMessName.getText().toString().trim();
            String messAddress = etMessAddress.getText().toString().trim();
            String mpin = etMpin.getText().toString().trim();

            if (ownerName.isEmpty()) {
                etOwnerName.setError("Owner name is required");
                etOwnerName.requestFocus();
                return;
            }
            if (mobile.isEmpty()) {
                etMobile.setError("Mobile number is required");
                etMobile.requestFocus();
                return;
            }
            if (messName.isEmpty()) {
                etMessName.setError("Mess name is required");
                etMessName.requestFocus();
                return;
            }
            if (messAddress.isEmpty()) {
                etMessAddress.setError("Mess location is required");
                etMessAddress.requestFocus();
                return;
            }
            if (mpin.length() != 4) {
                etMpin.setError("4-Digit MPIN is required");
                etMpin.requestFocus();
                return;
            }
        }

        currentEmail = email;
        sendOtpCode(email);
    }

    private void sendOtpCode(String email) {
        showLoading(true, "Requesting Brevo verification code for " + email + "...");

        String recipientName = !isLoginMode ? etOwnerName.getText().toString().trim() : "Mess Owner";

        BrevoOtpService.getInstance().sendOtpEmail(email, recipientName, new BrevoOtpService.OtpCallback() {
            @Override
            public void onOtpSent(String message) {
                showLoading(false, "");
                Toast.makeText(AuthActivity.this, message, Toast.LENGTH_SHORT).show();
                showOtpScreen(email);
            }

            @Override
            public void onError(String errorMessage) {
                showLoading(false, "");
                Toast.makeText(AuthActivity.this, errorMessage, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showOtpScreen(String email) {
        containerFormStep.setVisibility(View.GONE);
        findViewById(R.id.container_auth_tabs).setVisibility(View.GONE);
        containerOtpStep.setVisibility(View.VISIBLE);
        tvAuthTitle.setText("Verify Your Email");
        tvAuthSubtitle.setText("Please enter the 6-digit code sent to your inbox.");
        tvOtpSentRecipient.setText("We sent a 6-digit verification code to\n" + email);
        etOtpInput.setText("");
        tvOtpErrorMsg.setVisibility(View.GONE);

        startResendTimer();
    }

    private void startResendTimer() {
        tvResendButton.setVisibility(View.GONE);
        tvResendCooldown.setVisibility(View.VISIBLE);

        if (resendTimer != null) resendTimer.cancel();
        resendTimer = new CountDownTimer(30000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                tvResendCooldown.setText(String.format(Locale.getDefault(), "Resend code in %ds", millisUntilFinished / 1000));
            }

            @Override
            public void onFinish() {
                tvResendCooldown.setVisibility(View.GONE);
                tvResendButton.setVisibility(View.VISIBLE);
            }
        }.start();
    }

    private void processVerifyOtp() {
        String enteredOtp = etOtpInput.getText().toString().trim();
        if (enteredOtp.length() != 6) {
            tvOtpErrorMsg.setVisibility(View.VISIBLE);
            tvOtpErrorMsg.setText("Please enter the complete 6-digit OTP code.");
            return;
        }

        showLoading(true, "Verifying OTP code with Brevo server...");
        tvOtpErrorMsg.setVisibility(View.GONE);

        BrevoOtpService.getInstance().verifyOtp(currentEmail, enteredOtp, new BrevoOtpService.VerificationCallback() {
            @Override
            public void onSuccess(String message) {
                showLoading(false, "");
                completeAuthentication();
            }

            @Override
            public void onFailed(String errorMessage) {
                showLoading(false, "");
                tvOtpErrorMsg.setVisibility(View.VISIBLE);
                tvOtpErrorMsg.setText(errorMessage);
            }
        });
    }

    private void completeAuthentication() {
        showLoading(true, "Setting up your workspace...");

        DatabaseHelper db = DatabaseHelper.getInstance(this);
        SessionManager session = SessionManager.getInstance(this);

        if (!isLoginMode) {
            // New Registration
            String ownerName = etOwnerName.getText().toString().trim();
            String mobile = etMobile.getText().toString().trim();
            String messName = etMessName.getText().toString().trim();
            String messAddress = etMessAddress.getText().toString().trim();
            String mpin = etMpin.getText().toString().trim();

            String salt = SecurityUtils.generateSalt();
            String hashedMpin = SecurityUtils.hashMpin(mpin, salt);

            User newUser = new User(
                    currentEmail,
                    ownerName,
                    mobile,
                    messName,
                    messAddress,
                    hashedMpin,
                    salt,
                    4500.0 // standard default monthly fee
            );

            db.registerUser(newUser);

            session.createLoginSession(
                    currentEmail,
                    ownerName,
                    messName,
                    mobile,
                    messAddress,
                    4500.0
            );

            // Trigger initial welcome notification
            NotificationHelper.notifyWelcome(this, ownerName, messName);

        } else {
            // Login Mode
            User user = db.getUserByEmail(currentEmail);
            if (user != null) {
                session.createLoginSession(
                        user.getEmail(),
                        user.getOwnerName(),
                        user.getMessName(),
                        user.getMobile(),
                        user.getMessAddress(),
                        user.getDefaultFee()
                );
            } else {
                // Auto create default profile for this verified email
                String defaultOwner = "Bhagyesh Joshi";
                String defaultMess = "KumKum Mess";
                String defaultMobile = "+91 8459406802";
                String defaultAddress = "Plot No. 42, Anand Nagar, Near Engineering College Road, Pune 411038";
                double defaultFee = 4500.0;
                String salt = SecurityUtils.generateSalt();
                String hashedMpin = SecurityUtils.hashMpin("1234", salt);

                User defaultUser = new User(currentEmail, defaultOwner, defaultMobile, defaultMess, defaultAddress, hashedMpin, salt, defaultFee);
                db.registerUser(defaultUser);

                session.createLoginSession(
                        currentEmail,
                        defaultOwner,
                        defaultMess,
                        defaultMobile,
                        defaultAddress,
                        defaultFee
                );
            }
        }

        // Automatic restore or sync if enabled
        CloudBackupManager.getInstance().autoSyncIfEnabled(this);

        Toast.makeText(this, "Welcome to KumKum Mess Management!", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(AuthActivity.this, MainActivity.class));
        finish();
    }

    private void showLoading(boolean show, String message) {
        containerAuthLoading.setVisibility(show ? View.VISIBLE : View.GONE);
        tvLoadingStatus.setText(message);
        btnSendOtp.setEnabled(!show);
        btnVerifyOtp.setEnabled(!show);
        btnDemoFill.setEnabled(!show);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        isGreetingRunning = false;
        if (greetingHandler != null) {
            greetingHandler.removeCallbacksAndMessages(null);
        }
        if (resendTimer != null) {
            resendTimer.cancel();
        }
    }
}
