package com.example.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.R;
import com.example.adapter.StudentAdapter;
import com.example.db.DatabaseHelper;
import com.example.model.Student;
import com.example.util.PaymentDialogHelper;
import com.example.util.SessionManager;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class StudentsFragment extends Fragment {

    private enum FilterMode { ALL, ACTIVE, INACTIVE, PENDING_DUE, FULLY_PAID }

    private FilterMode currentFilter = FilterMode.ALL;
    private String currentSearchQuery = "";

    private TextView tvCountBadge;
    private MaterialButton btnAddStudentTop;
    private EditText etSearch;
    private ImageView btnClearSearch;
    private TextView chipAll, chipActive, chipInactive, chipPendingDue, chipPaidUp;
    private RecyclerView rvStudents;
    private LinearLayout containerEmpty;
    private TextView tvEmptyTitle, tvEmptyDesc;
    private StudentAdapter adapter;
    private List<Student> fullStudentList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_students, container, false);
        initViews(root);
        setupListeners();
        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadStudents();
    }

    private void initViews(View root) {
        tvCountBadge = root.findViewById(R.id.tv_students_count_badge);
        btnAddStudentTop = root.findViewById(R.id.btn_add_student_top);
        etSearch = root.findViewById(R.id.et_search_students);
        btnClearSearch = root.findViewById(R.id.btn_clear_search);
        chipAll = root.findViewById(R.id.chip_all);
        chipActive = root.findViewById(R.id.chip_active);
        chipInactive = root.findViewById(R.id.chip_inactive);
        chipPendingDue = root.findViewById(R.id.chip_pending_due);
        chipPaidUp = root.findViewById(R.id.chip_paid_up);
        rvStudents = root.findViewById(R.id.rv_students_list);
        containerEmpty = root.findViewById(R.id.container_empty_students);
        tvEmptyTitle = root.findViewById(R.id.tv_empty_title);
        tvEmptyDesc = root.findViewById(R.id.tv_empty_desc);

        rvStudents.setLayoutManager(new LinearLayoutManager(getContext()));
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
                PaymentDialogHelper.showRecordPaymentDialog(getContext(), student, email, payment -> loadStudents());
            }
        });
        rvStudents.setAdapter(adapter);
    }

    private void setupListeners() {
        btnAddStudentTop.setOnClickListener(v -> {
            startActivity(new Intent(getContext(), AddEditStudentActivity.class));
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearchQuery = s.toString().trim();
                btnClearSearch.setVisibility(currentSearchQuery.isEmpty() ? View.GONE : View.VISIBLE);
                applyFilterAndSearch();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnClearSearch.setOnClickListener(v -> etSearch.setText(""));

        chipAll.setOnClickListener(v -> setFilter(FilterMode.ALL));
        chipActive.setOnClickListener(v -> setFilter(FilterMode.ACTIVE));
        chipInactive.setOnClickListener(v -> setFilter(FilterMode.INACTIVE));
        chipPendingDue.setOnClickListener(v -> setFilter(FilterMode.PENDING_DUE));
        chipPaidUp.setOnClickListener(v -> setFilter(FilterMode.FULLY_PAID));
    }

    private void setFilter(FilterMode filter) {
        this.currentFilter = filter;
        updateChipStyles();
        applyFilterAndSearch();
    }

    private void updateChipStyles() {
        resetChip(chipAll);
        resetChip(chipActive);
        resetChip(chipInactive);
        resetChip(chipPendingDue);
        resetChip(chipPaidUp);

        switch (currentFilter) {
            case ALL:
                highlightChip(chipAll);
                break;
            case ACTIVE:
                highlightChip(chipActive);
                break;
            case INACTIVE:
                highlightChip(chipInactive);
                break;
            case PENDING_DUE:
                highlightChip(chipPendingDue);
                break;
            case FULLY_PAID:
                highlightChip(chipPaidUp);
                break;
        }
    }

    private void resetChip(TextView chip) {
        if (getContext() == null) return;
        chip.setBackgroundResource(R.drawable.bg_chip_filter_unselected);
        chip.setTextColor(ContextCompat.getColor(getContext(), R.color.slate_700));
    }

    private void highlightChip(TextView chip) {
        if (getContext() == null) return;
        chip.setBackgroundResource(R.drawable.bg_chip_filter_selected);
        chip.setTextColor(ContextCompat.getColor(getContext(), R.color.white));
    }

    private void loadStudents() {
        if (getContext() == null) return;
        String userEmail = SessionManager.getInstance(getContext()).getUserEmail();
        fullStudentList = DatabaseHelper.getInstance(getContext()).getAllStudents(userEmail);
        applyFilterAndSearch();
    }

    private void applyFilterAndSearch() {
        List<Student> filtered = new ArrayList<>();

        for (Student s : fullStudentList) {
            // Check status filter
            boolean matchesFilter = true;
            if (currentFilter == FilterMode.ACTIVE && !s.isActive()) {
                matchesFilter = false;
            } else if (currentFilter == FilterMode.INACTIVE && s.isActive()) {
                matchesFilter = false;
            } else if (currentFilter == FilterMode.PENDING_DUE && s.isFullyPaid()) {
                matchesFilter = false;
            } else if (currentFilter == FilterMode.FULLY_PAID && !s.isFullyPaid()) {
                matchesFilter = false;
            }

            if (!matchesFilter) continue;

            // Check query
            if (!currentSearchQuery.isEmpty()) {
                String q = currentSearchQuery.toLowerCase();
                boolean matchesName = s.getName() != null && s.getName().toLowerCase().contains(q);
                boolean matchesCollege = s.getCollege() != null && s.getCollege().toLowerCase().contains(q);
                boolean matchesMobile = s.getMobile() != null && s.getMobile().toLowerCase().contains(q);
                boolean matchesAddress = s.getAddress() != null && s.getAddress().toLowerCase().contains(q);

                if (!matchesName && !matchesCollege && !matchesMobile && !matchesAddress) {
                    continue;
                }
            }

            filtered.add(s);
        }

        tvCountBadge.setText("Showing " + filtered.size() + " of " + fullStudentList.size() + " students");

        if (filtered.isEmpty()) {
            rvStudents.setVisibility(View.GONE);
            containerEmpty.setVisibility(View.VISIBLE);
            if (fullStudentList.isEmpty()) {
                tvEmptyTitle.setText("No Students Enrolled");
                tvEmptyDesc.setText("Tap '+ Add Student' above to enroll your first mess member.");
            } else {
                tvEmptyTitle.setText("No Matching Students");
                tvEmptyDesc.setText("No students match your filter or search keyword.");
            }
        } else {
            rvStudents.setVisibility(View.VISIBLE);
            containerEmpty.setVisibility(View.GONE);
        }

        adapter.updateList(filtered);
    }
}
