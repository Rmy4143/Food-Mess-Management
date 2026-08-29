package com.example.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.R;
import com.example.adapter.StudentAdapter;
import com.example.db.DatabaseHelper;
import com.example.model.Student;
import com.example.util.PaymentDialogHelper;
import com.example.util.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class CompletedFragment extends Fragment {

    private TextView tvCompletedCount;
    private RecyclerView rvCompleted;
    private LinearLayout containerEmpty;
    private StudentAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_completed, container, false);
        initViews(root);
        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadCompletedStudents();
    }

    private void initViews(View root) {
        tvCompletedCount = root.findViewById(R.id.tv_completed_count);
        rvCompleted = root.findViewById(R.id.rv_completed_list);
        containerEmpty = root.findViewById(R.id.container_empty_completed);

        rvCompleted.setLayoutManager(new LinearLayoutManager(getContext()));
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
                PaymentDialogHelper.showRecordPaymentDialog(getContext(), student, email, payment -> loadCompletedStudents());
            }
        });
        rvCompleted.setAdapter(adapter);
    }

    private void loadCompletedStudents() {
        if (getContext() == null) return;
        String userEmail = SessionManager.getInstance(getContext()).getUserEmail();
        DatabaseHelper db = DatabaseHelper.getInstance(getContext());

        List<Student> allStudents = db.getAllStudents(userEmail);
        List<Student> completedStudents = new ArrayList<>();

        for (Student s : allStudents) {
            if (s.isFullyPaid() || !s.isActive()) {
                completedStudents.add(s);
            }
        }

        tvCompletedCount.setText(completedStudents.size() + " Students Cleared");

        if (completedStudents.isEmpty()) {
            rvCompleted.setVisibility(View.GONE);
            containerEmpty.setVisibility(View.VISIBLE);
            adapter.updateList(new ArrayList<>());
        } else {
            rvCompleted.setVisibility(View.VISIBLE);
            containerEmpty.setVisibility(View.GONE);
            adapter.updateList(completedStudents);
        }
    }
}
