package com.example.util;

import android.app.Activity;
import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.net.Uri;
import android.os.Build;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import com.example.R;
import com.example.model.Student;
import com.google.android.material.button.MaterialButton;

import java.util.Locale;

public class SmsModalHelper {

    public enum SmsTemplateType {
        WELCOME,
        FEE_REMINDER,
        CUSTOM
    }

    public interface OnDialogCloseListener {
        void onClosed();
    }

    public static void showSmsDialog(Activity activity, Student student, SmsTemplateType initialType, OnDialogCloseListener closeListener) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }

        final Dialog dialog = new Dialog(activity);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_student_sms);

        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            
            // Native Dim
            window.setDimAmount(0.65f);

            // Native Android 12+ (API 31+) Background Blur Behind
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                window.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
                window.getAttributes().setBlurBehindRadius(35);
            }
        }

        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);

        // Find Views
        TextView tvRecipient = dialog.findViewById(R.id.tv_sms_recipient);
        ImageButton btnClose = dialog.findViewById(R.id.btn_sms_close_dialog);

        View btnTemplateWelcome = dialog.findViewById(R.id.btn_template_welcome);
        TextView tvWelcomeTitle = dialog.findViewById(R.id.tv_template_welcome_title);

        View btnTemplateFee = dialog.findViewById(R.id.btn_template_fee);
        TextView tvFeeTitle = dialog.findViewById(R.id.tv_template_fee_title);

        View btnTemplateCustom = dialog.findViewById(R.id.btn_template_custom);
        TextView tvCustomTitle = dialog.findViewById(R.id.tv_template_custom_title);

        TextView tvCharCount = dialog.findViewById(R.id.tv_sms_char_count);
        EditText etMessageBody = dialog.findViewById(R.id.et_sms_message_body);

        MaterialButton btnCancel = dialog.findViewById(R.id.btn_sms_cancel);
        MaterialButton btnOpenNative = dialog.findViewById(R.id.btn_sms_open_native);

        // Format student name and phone
        final String studentName = (student != null && student.getName() != null && !student.getName().trim().isEmpty())
                ? student.getName().trim() : "Student";
        final String mobileNumber = (student != null && student.getMobile() != null) ? student.getMobile().trim() : "";
        final double remainingFee = (student != null) ? Math.max(0.0, student.getRemainingAmount()) : 0.0;

        String formattedMobile = mobileNumber.isEmpty() ? "No Mobile Provided" : mobileNumber;
        tvRecipient.setText("To: " + formattedMobile + " (" + studentName + ")");

        // Track selected template
        final SmsTemplateType[] currentTemplate = new SmsTemplateType[]{initialType != null ? initialType : SmsTemplateType.WELCOME};

        // Helper to generate template strings
        Runnable updateTextForTemplate = () -> {
            String generatedMessage;
            if (currentTemplate[0] == SmsTemplateType.WELCOME) {
                generatedMessage = "Hello " + studentName + ",\n\n"
                        + "Welcome to KumKum Mess. Your mess registration has been successfully completed.\n\n"
                        + "Thank you,\nKumKum Mess";
            } else if (currentTemplate[0] == SmsTemplateType.FEE_REMINDER) {
                String formattedDue = String.format(Locale.US, "₹%,.0f", remainingFee > 0 ? remainingFee : 4500.0);
                generatedMessage = "Hello " + studentName + ",\n\n"
                        + "This is a friendly reminder from KumKum Mess that your mess fee balance of " + formattedDue + " is pending. Please clear your dues at the earliest.\n\n"
                        + "Thank you,\nKumKum Mess";
            } else {
                generatedMessage = "Hello " + studentName + ",\n\n\n\nThank you,\nKumKum Mess";
            }
            etMessageBody.setText(generatedMessage);
            etMessageBody.setSelection(generatedMessage.length());
        };

        // Helper to update button visual selection
        Runnable updateButtonStates = () -> {
            if (currentTemplate[0] == SmsTemplateType.WELCOME) {
                btnTemplateWelcome.setBackgroundResource(R.drawable.bg_template_selected);
                tvWelcomeTitle.setTextColor(Color.WHITE);

                btnTemplateFee.setBackgroundResource(R.drawable.bg_template_unselected);
                tvFeeTitle.setTextColor(ContextCompat.getColor(activity, R.color.slate_700));

                btnTemplateCustom.setBackgroundResource(R.drawable.bg_template_unselected);
                tvCustomTitle.setTextColor(ContextCompat.getColor(activity, R.color.slate_700));
            } else if (currentTemplate[0] == SmsTemplateType.FEE_REMINDER) {
                btnTemplateWelcome.setBackgroundResource(R.drawable.bg_template_unselected);
                tvWelcomeTitle.setTextColor(ContextCompat.getColor(activity, R.color.slate_700));

                btnTemplateFee.setBackgroundResource(R.drawable.bg_template_selected);
                tvFeeTitle.setTextColor(Color.WHITE);

                btnTemplateCustom.setBackgroundResource(R.drawable.bg_template_unselected);
                tvCustomTitle.setTextColor(ContextCompat.getColor(activity, R.color.slate_700));
            } else {
                btnTemplateWelcome.setBackgroundResource(R.drawable.bg_template_unselected);
                tvWelcomeTitle.setTextColor(ContextCompat.getColor(activity, R.color.slate_700));

                btnTemplateFee.setBackgroundResource(R.drawable.bg_template_unselected);
                tvFeeTitle.setTextColor(ContextCompat.getColor(activity, R.color.slate_700));

                btnTemplateCustom.setBackgroundResource(R.drawable.bg_template_selected);
                tvCustomTitle.setTextColor(Color.WHITE);
            }
        };

        // Initial setup
        updateButtonStates.run();
        updateTextForTemplate.run();

        // Character counter
        Runnable updateCharCount = () -> {
            int len = etMessageBody.getText() != null ? etMessageBody.getText().length() : 0;
            int smsCount = Math.max(1, (int) Math.ceil((double) len / 160.0));
            tvCharCount.setText(len + " chars (~" + smsCount + " SMS)");
        };
        updateCharCount.run();

        etMessageBody.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updateCharCount.run();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Template button click listeners
        btnTemplateWelcome.setOnClickListener(v -> {
            currentTemplate[0] = SmsTemplateType.WELCOME;
            updateButtonStates.run();
            updateTextForTemplate.run();
        });

        btnTemplateFee.setOnClickListener(v -> {
            currentTemplate[0] = SmsTemplateType.FEE_REMINDER;
            updateButtonStates.run();
            updateTextForTemplate.run();
        });

        btnTemplateCustom.setOnClickListener(v -> {
            currentTemplate[0] = SmsTemplateType.CUSTOM;
            updateButtonStates.run();
            updateTextForTemplate.run();
        });

        // Close/Cancel actions
        btnClose.setOnClickListener(v -> dialog.dismiss());
        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.setOnDismissListener(d -> {
            if (closeListener != null) {
                closeListener.onClosed();
            }
        });

        // Open Native SMS App
        btnOpenNative.setOnClickListener(v -> {
            if (mobileNumber.isEmpty()) {
                Toast.makeText(activity, "Student has no registered phone number.", Toast.LENGTH_SHORT).show();
                return;
            }

            String message = etMessageBody.getText() != null ? etMessageBody.getText().toString().trim() : "";
            if (message.isEmpty()) {
                Toast.makeText(activity, "Please enter a message to send.", Toast.LENGTH_SHORT).show();
                return;
            }

            try {
                // Launch Native SMS App via smsto: intent with prefilled recipient and body
                Uri smsUri = Uri.parse("smsto:" + Uri.encode(mobileNumber));
                Intent sendIntent = new Intent(Intent.ACTION_SENDTO, smsUri);
                sendIntent.putExtra("sms_body", message);
                sendIntent.putExtra(Intent.EXTRA_TEXT, message);
                
                activity.startActivity(sendIntent);
                dialog.dismiss();
            } catch (Exception e) {
                // Fallback to standard ACTION_VIEW if ACTION_SENDTO has no handler
                try {
                    Intent fallbackIntent = new Intent(Intent.ACTION_VIEW);
                    fallbackIntent.setData(Uri.parse("sms:" + Uri.encode(mobileNumber)));
                    fallbackIntent.putExtra("sms_body", message);
                    fallbackIntent.putExtra(Intent.EXTRA_TEXT, message);
                    activity.startActivity(fallbackIntent);
                    dialog.dismiss();
                } catch (Exception ex) {
                    Toast.makeText(activity, "No native SMS messaging application found on this device.", Toast.LENGTH_LONG).show();
                }
            }
        });

        dialog.show();
    }
}
