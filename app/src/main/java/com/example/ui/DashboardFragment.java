package com.example.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.R;
import com.example.adapter.StudentAdapter;
import com.example.db.DatabaseHelper;
import com.example.model.Student;
import com.example.util.CloudBackupManager;
import com.example.util.ImageUtils;
import com.example.util.PaymentDialogHelper;
import com.example.util.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class DashboardFragment extends Fragment {

    private TextView tvMessBadge;
    private TextView tvGreeting;
    private TextView tvSubGreeting;
    private MaterialButton btnAddStudent;
    private MaterialButton btnViewStudents;
    private MaterialButton btnEmptyEnroll;
    private FrameLayout btnThemeToggle;
    private LinearLayout btnProfileShortcut;
    private TextView tvMessUncleLabel;

    private TextView tvTotalStudents;
    private TextView tvActiveSub;
    private TextView tvTotalCollected;
    private TextView tvPendingFees;
    private TextView tvPendingSub;

    private MaterialCardView cardPendingApprovals;
    private TextView badgePendingApprovalsCount;
    private TextView tvPendingApprovalsSubtitle;
    private MaterialButton btnReviewApprovals;
    private MaterialCardView cardQrCode;

    private TextView tvSeeAll;
    private MaterialCardView cardEmptyState;
    private RecyclerView rvRecentStudents;
    private StudentAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_dashboard, container, false);
        initViews(root);
        setupListeners();
        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadDashboardData();
    }

    private void initViews(View root) {
        tvMessBadge = root.findViewById(R.id.tv_dash_mess_badge);
        tvGreeting = root.findViewById(R.id.tv_dash_greeting);
        tvSubGreeting = root.findViewById(R.id.tv_dash_sub_greeting);
        btnAddStudent = root.findViewById(R.id.btn_dash_add_student);
        btnViewStudents = root.findViewById(R.id.btn_dash_view_students);
        btnEmptyEnroll = root.findViewById(R.id.btn_dash_empty_enroll);
        btnThemeToggle = root.findViewById(R.id.btn_dash_theme_toggle);
        btnProfileShortcut = root.findViewById(R.id.btn_dash_profile_shortcut);
        tvMessUncleLabel = root.findViewById(R.id.tv_dash_mess_uncle_label);

        tvTotalStudents = root.findViewById(R.id.tv_dash_total_students);
        tvActiveSub = root.findViewById(R.id.tv_dash_active_sub);
        tvTotalCollected = root.findViewById(R.id.tv_dash_total_collected);
        tvPendingFees = root.findViewById(R.id.tv_dash_pending_fees);
        tvPendingSub = root.findViewById(R.id.tv_dash_pending_sub);

        cardPendingApprovals = root.findViewById(R.id.card_dash_pending_approvals);
        badgePendingApprovalsCount = root.findViewById(R.id.badge_dash_pending_approvals_count);
        tvPendingApprovalsSubtitle = root.findViewById(R.id.tv_dash_pending_approvals_subtitle);
        btnReviewApprovals = root.findViewById(R.id.btn_dash_review_approvals);
        cardQrCode = root.findViewById(R.id.card_dash_qr_code);

        tvSeeAll = root.findViewById(R.id.tv_dash_see_all);
        cardEmptyState = root.findViewById(R.id.card_dash_empty_state);
        rvRecentStudents = root.findViewById(R.id.rv_dash_recent_students);

        rvRecentStudents.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new StudentAdapter(getContext(), new ArrayList<>(), new StudentAdapter.OnStudentClickListener() {
            @Override
            public void onStudentClick(Student student) {
                Intent intent = new Intent(getContext(), StudentDetailsActivity.class);
                intent.putExtra(StudentDetailsActivity.EXTRA_STUDENT_ID, student.getId());
                startActivity(intent);
            }

            @Override
            public void onRecordPaymentClick(Student student) {
                String email = SessionManager.getInstance(getContext()).getUserEmail();
                PaymentDialogHelper.showRecordPaymentDialog(getContext(), student, email, payment -> loadDashboardData());
            }
        });
        rvRecentStudents.setAdapter(adapter);
    }

    private void setupListeners() {
        View.OnClickListener openAddStudent = v -> {
            startActivity(new Intent(getContext(), AddEditStudentActivity.class));
        };

        btnAddStudent.setOnClickListener(openAddStudent);
        btnEmptyEnroll.setOnClickListener(openAddStudent);

        btnViewStudents.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToTab(R.id.nav_students);
            }
        });

        View.OnClickListener openApprovals = v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToTab(R.id.nav_approvals);
            }
        };

        if (cardPendingApprovals != null) cardPendingApprovals.setOnClickListener(openApprovals);
        if (btnReviewApprovals != null) btnReviewApprovals.setOnClickListener(openApprovals);

        if (cardQrCode != null) {
            cardQrCode.setOnClickListener(v -> showRegistrationQrDialog());
        }

        tvSeeAll.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToTab(R.id.nav_students);
            }
        });

        btnProfileShortcut.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).navigateToTab(R.id.nav_settings);
            }
        });

        btnThemeToggle.setOnClickListener(v -> {
            Toast.makeText(getContext(), "KumKum Mess is optimized in high-contrast light mode.", Toast.LENGTH_SHORT).show();
        });
    }

    private void showRegistrationQrDialog() {
        if (getContext() == null) return;
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_qr_code, null);
        android.app.AlertDialog dialog = new android.app.AlertDialog.Builder(getContext())
                .setView(dialogView)
                .setCancelable(true)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(android.graphics.Color.TRANSPARENT));
        }

        View btnClose = dialogView.findViewById(R.id.btn_close_qr_dialog);
        View btnCopy = dialogView.findViewById(R.id.btn_copy_form_url);

        if (btnClose != null) btnClose.setOnClickListener(v -> dialog.dismiss());
        if (btnCopy != null) {
            btnCopy.setOnClickListener(v -> {
                android.content.ClipboardManager clipboard = (android.content.ClipboardManager) requireContext().getSystemService(android.content.Context.CLIPBOARD_SERVICE);
                android.content.ClipData clip = android.content.ClipData.newPlainText("Google Form Link", "https://forms.gle/KumKumMessStudentReg2026");
                if (clipboard != null) clipboard.setPrimaryClip(clip);
                Toast.makeText(getContext(), "Registration Form URL copied to clipboard!", Toast.LENGTH_SHORT).show();
            });
        }

        dialog.show();
    }

    private void loadDashboardData() {
        if (getContext() == null) return;
        SessionManager session = SessionManager.getInstance(getContext());
        String userEmail = session.getUserEmail();
        String ownerName = session.getOwnerName();
        String messName = session.getMessName();

        if (ownerName.isEmpty()) ownerName = "Admin";
        if (messName.isEmpty()) messName = "KumKum Mess";

        tvMessBadge.setText(messName);
        tvGreeting.setText("Namaste, " + ownerName + "! 🙏");

        DatabaseHelper db = DatabaseHelper.getInstance(getContext());
        int total = db.getStudentCount(userEmail);
        int active = db.getActiveStudentCount(userEmail);
        int pendingCount = 0;
        double totalCollected = db.getTotalCollection(userEmail);
        double pendingFees = db.getTotalPendingDue(userEmail);

        // Pending Approvals from Google Form submissions
        int pendingApprovals = db.getPendingApprovalsCount(userEmail);
        if (pendingApprovals > 0) {
            if (cardPendingApprovals != null) cardPendingApprovals.setVisibility(View.VISIBLE);
            if (badgePendingApprovalsCount != null) badgePendingApprovalsCount.setText(pendingApprovals + " New");
            if (tvPendingApprovalsSubtitle != null) {
                tvPendingApprovalsSubtitle.setText(pendingApprovals + (pendingApprovals == 1 ? " Google Form submission awaiting payment check" : " Google Form submissions awaiting payment check"));
            }
        } else {
            if (cardPendingApprovals != null) cardPendingApprovals.setVisibility(View.GONE);
        }

        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).updateApprovalsBadge(pendingApprovals);
        }

        List<Student> allStudents = db.getAllStudents(userEmail);
        for (Student s : allStudents) {
            if (s.getRemainingAmount() > 0) {
                pendingCount++;
            }
        }

        tvSubGreeting.setText("Here is your mess summary for today. Total Students: " + active + " active student records.");
        tvTotalStudents.setText(String.valueOf(total));
        tvActiveSub.setText(active + " active members");
        tvTotalCollected.setText(ImageUtils.formatCurrency(totalCollected));
        tvPendingFees.setText(ImageUtils.formatCurrency(pendingFees));
        tvPendingSub.setText(pendingCount + " students pending");
        tvSeeAll.setText("See All (" + total + ") ›");

        if (allStudents.isEmpty()) {
            cardEmptyState.setVisibility(View.VISIBLE);
            rvRecentStudents.setVisibility(View.GONE);
            adapter.updateList(new ArrayList<>());
        } else {
            cardEmptyState.setVisibility(View.GONE);
            rvRecentStudents.setVisibility(View.VISIBLE);
            int displayCount = Math.min(allStudents.size(), 5);
            adapter.updateList(allStudents.subList(0, displayCount));
        }
    }
}
