package com.example.ui;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.R;
import com.example.adapter.ApprovalAdapter;
import com.example.db.DatabaseHelper;
import com.example.model.Registration;
import com.example.model.User;
import com.example.util.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.snackbar.Snackbar;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ApprovalsFragment extends Fragment implements ApprovalAdapter.OnApprovalActionListener, SwipeRefreshLayout.OnRefreshListener {

    private SwipeRefreshLayout swipeRefreshLayout;
    private RecyclerView recyclerView;
    private View emptyStateView;
    private TextView tvApprovalsCountSubtitle;
    private MaterialButton btnManualSyncSheets;
    private MaterialButton btnEmptySyncNow;

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private ApprovalAdapter adapter;
    private List<Registration> pendingList = new ArrayList<>();
    private String currentUserEmail = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_approvals, container, false);

        dbHelper = DatabaseHelper.getInstance(requireContext());
        sessionManager = SessionManager.getInstance(requireContext());

        currentUserEmail = sessionManager.getUserEmail();
        if (currentUserEmail == null || currentUserEmail.isEmpty()) {
            currentUserEmail = "admin@kumkummess.com";
        }

        swipeRefreshLayout = view.findViewById(R.id.swipe_refresh_approvals);
        recyclerView = view.findViewById(R.id.recycler_approvals);
        emptyStateView = view.findViewById(R.id.layout_empty_approvals);
        tvApprovalsCountSubtitle = view.findViewById(R.id.text_approvals_count_subtitle);
        btnManualSyncSheets = view.findViewById(R.id.btn_manual_sync_sheets);
        btnEmptySyncNow = view.findViewById(R.id.btn_empty_sync_now);

        swipeRefreshLayout.setColorSchemeColors(0xFFFF6F00, 0xFFE65100, 0xFFFFA000);
        swipeRefreshLayout.setOnRefreshListener(this);

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ApprovalAdapter(requireContext(), pendingList, this);
        recyclerView.setAdapter(adapter);

        btnManualSyncSheets.setOnClickListener(v -> triggerGoogleSheetsSync(true));
        if (btnEmptySyncNow != null) {
            btnEmptySyncNow.setOnClickListener(v -> triggerGoogleSheetsSync(true));
        }

        // Initial load
        loadPendingApprovals(false);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadPendingApprovals(false);
    }

    @Override
    public void onRefresh() {
        triggerGoogleSheetsSync(false);
    }

    private void triggerGoogleSheetsSync(boolean showLoadingIndicator) {
        if (showLoadingIndicator) {
            swipeRefreshLayout.setRefreshing(true);
        }

        // Simulate network Google Sheet fetch & idempotent sync to MySQL/Local DB
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (!isAdded()) return;

            int newAdded = dbHelper.syncGoogleFormResponses(currentUserEmail);
            loadPendingApprovals(false);
            swipeRefreshLayout.setRefreshing(false);

            if (newAdded > 0) {
                Snackbar.make(requireView(), "Synced " + newAdded + " new Google Form submissions!", Snackbar.LENGTH_SHORT)
                        .setBackgroundTint(0xFFE65100)
                        .setTextColor(Color.WHITE)
                        .show();
            } else {
                Toast.makeText(requireContext(), "Google Sheets up to date.", Toast.LENGTH_SHORT).show();
            }
        }, 1000);
    }

    public void loadPendingApprovals(boolean forceSync) {
        if (dbHelper == null) return;

        pendingList = dbHelper.getPendingApprovals(currentUserEmail);

        // If empty on first launch, auto-seed Google Form test submissions
        if (pendingList.isEmpty() && dbHelper.getPendingApprovalsCount(currentUserEmail) == 0 && dbHelper.getApprovedRegistrationsCount(currentUserEmail) == 0) {
            dbHelper.syncGoogleFormResponses(currentUserEmail);
            pendingList = dbHelper.getPendingApprovals(currentUserEmail);
        }

        if (adapter != null) {
            adapter.updateList(pendingList);
        }

        int count = pendingList.size();
        if (count == 0) {
            emptyStateView.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
            tvApprovalsCountSubtitle.setText("0 pending verifications");
        } else {
            emptyStateView.setVisibility(View.GONE);
            recyclerView.setVisibility(View.VISIBLE);
            tvApprovalsCountSubtitle.setText(count + (count == 1 ? " pending verification from Google Sheets" : " pending verifications from Google Sheets"));
        }

        // Update badge on MainActivity if available
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).updateApprovalsBadge(count);
        }
    }

    @Override
    public void onVerifyPayment(Registration reg) {
        showPaymentVerificationDialog(reg);
    }

    private void showPaymentVerificationDialog(Registration reg) {
        if (getContext() == null) return;

        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_confirm_approval, null);
        AlertDialog dialog = new AlertDialog.Builder(getContext())
                .setView(dialogView)
                .setCancelable(true)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        }

        TextView tvName = dialogView.findViewById(R.id.dialog_student_name);
        TextView tvCollege = dialogView.findViewById(R.id.dialog_college_name);
        TextView tvDuration = dialogView.findViewById(R.id.dialog_duration_months);
        TextView tvAmount = dialogView.findViewById(R.id.dialog_verified_amount);
        MaterialButton btnCancel = dialogView.findViewById(R.id.btn_dialog_cancel);
        MaterialButton btnConfirm = dialogView.findViewById(R.id.btn_dialog_confirm);

        tvName.setText(reg.getName());
        tvCollege.setText(reg.getCollege());
        tvDuration.setText(reg.getMonths() + (reg.getMonths() == 1 ? " Month" : " Months"));
        
        try {
            NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));
            tvAmount.setText(nf.format(reg.getDeclaredAmount()));
        } catch (Exception e) {
            tvAmount.setText("₹" + String.format(Locale.getDefault(), "%,.0f", reg.getDeclaredAmount()));
        }

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnConfirm.setOnClickListener(v -> {
            dialog.dismiss();
            processVerification(reg);
        });

        dialog.show();
    }

    private void processVerification(Registration reg) {
        String verifiedBy = sessionManager.getOwnerName();
        if (verifiedBy == null || verifiedBy.isEmpty()) {
            verifiedBy = "Admin";
        }

        boolean success = dbHelper.verifyPaymentAndApproveStudent(reg.getId(), currentUserEmail, verifiedBy);

        if (success) {
            loadPendingApprovals(false);
            if (getView() != null) {
                Snackbar.make(getView(), "Payment verified! " + reg.getName() + " enrolled successfully.", Snackbar.LENGTH_LONG)
                        .setBackgroundTint(0xFF2E7D32)
                        .setTextColor(Color.WHITE)
                        .show();
            }
        } else {
            Toast.makeText(requireContext(), "Failed to verify payment. Please try again.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onReject(Registration reg) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Reject Registration")
                .setMessage("Are you sure you want to reject the registration for " + reg.getName() + "? This cannot be undone.")
                .setPositiveButton("Reject", (dialog, which) -> {
                    boolean success = dbHelper.rejectRegistration(reg.getId(), "Rejected by admin: payment unconfirmed");
                    if (success) {
                        loadPendingApprovals(false);
                        Toast.makeText(requireContext(), "Registration rejected.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
