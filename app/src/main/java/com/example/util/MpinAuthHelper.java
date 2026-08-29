package com.example.util;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.Window;
import android.widget.EditText;
import android.widget.TextView;

import com.example.R;
import com.example.db.DatabaseHelper;
import com.example.model.User;
import com.google.android.material.button.MaterialButton;

public class MpinAuthHelper {

    public interface OnMpinVerifiedCallback {
        void onMpinVerified();
    }

    public static void promptMpin(
            final Context context,
            final String userEmail,
            final String actionTitle,
            final String actionSubtitle,
            final OnMpinVerifiedCallback callback
    ) {
        if (context == null || userEmail == null) return;

        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        View view = LayoutInflater.from(context).inflate(R.layout.dialog_mpin_prompt, null);
        dialog.setContentView(view);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(
                    (int) (context.getResources().getDisplayMetrics().widthPixels * 0.88),
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT
            );
        }

        TextView tvTitle = view.findViewById(R.id.tv_mpin_dialog_title);
        TextView tvSubtitle = view.findViewById(R.id.tv_mpin_dialog_subtitle);
        EditText etMpin = view.findViewById(R.id.et_dialog_mpin);
        TextView tvError = view.findViewById(R.id.tv_mpin_error);
        MaterialButton btnCancel = view.findViewById(R.id.btn_cancel_mpin);
        MaterialButton btnAuthorize = view.findViewById(R.id.btn_verify_mpin);

        if (actionTitle != null && !actionTitle.isEmpty()) {
            tvTitle.setText(actionTitle);
        }
        if (actionSubtitle != null && !actionSubtitle.isEmpty()) {
            tvSubtitle.setText(actionSubtitle);
        }

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnAuthorize.setOnClickListener(v -> {
            String enteredMpin = etMpin.getText().toString().trim();
            if (enteredMpin.length() != 4) {
                tvError.setVisibility(View.VISIBLE);
                tvError.setText("Please enter your 4-digit MPIN.");
                return;
            }

            DatabaseHelper db = DatabaseHelper.getInstance(context);
            User user = db.getUserByEmail(userEmail);
            if (user == null) {
                tvError.setVisibility(View.VISIBLE);
                tvError.setText("User account not found.");
                return;
            }

            boolean isMatch = SecurityUtils.verifyMpin(enteredMpin, user.getMpinSalt(), user.getMpinHash());
            if (isMatch) {
                dialog.dismiss();
                if (callback != null) {
                    callback.onMpinVerified();
                }
            } else {
                tvError.setVisibility(View.VISIBLE);
                tvError.setText("Incorrect MPIN. Authorization failed.");
            }
        });

        dialog.show();
    }
}
