package com.example.ui;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.R;
import com.example.adapter.PaymentAdapter;
import com.example.db.DatabaseHelper;
import com.example.model.Payment;
import com.example.model.Student;
import com.example.util.ImageUtils;
import com.example.util.PaymentDialogHelper;
import com.example.util.SessionManager;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class PaymentsFragment extends Fragment {

    private TextView tvTotalAmount;
    private TextView tvTotalCount;
    private MaterialButton btnRecordNewPayment;
    private RecyclerView rvPayments;
    private LinearLayout containerEmpty;
    private PaymentAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View root = inflater.inflate(R.layout.fragment_payments, container, false);
        initViews(root);
        setupListeners();
        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadPayments();
    }

    private void initViews(View root) {
        tvTotalAmount = root.findViewById(R.id.tv_payments_total_amount);
        tvTotalCount = root.findViewById(R.id.tv_payments_total_count);
        btnRecordNewPayment = root.findViewById(R.id.btn_record_new_payment_main);
        rvPayments = root.findViewById(R.id.rv_payments_list);
        containerEmpty = root.findViewById(R.id.container_empty_payments);

        rvPayments.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new PaymentAdapter(getContext(), new ArrayList<>(), payment -> {
            Toast.makeText(getContext(), "Receipt for " + payment.getStudentName() + " (" + ImageUtils.formatCurrency(payment.getAmount()) + ")", Toast.LENGTH_SHORT).show();
        });
        rvPayments.setAdapter(adapter);
    }

    private void setupListeners() {
        btnRecordNewPayment.setOnClickListener(v -> showStudentPickerForPayment());
    }

    private void showStudentPickerForPayment() {
        if (getContext() == null) return;
        String userEmail = SessionManager.getInstance(getContext()).getUserEmail();
        DatabaseHelper db = DatabaseHelper.getInstance(getContext());
        List<Student> students = db.getAllStudents(userEmail);

        if (students.isEmpty()) {
            Toast.makeText(getContext(), "No students enrolled yet. Please add a student first.", Toast.LENGTH_SHORT).show();
            return;
        }

        String[] names = new String[students.size()];
        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            names[i] = s.getName() + " (Due: " + ImageUtils.formatCurrency(s.getRemainingAmount()) + ")";
        }

        new AlertDialog.Builder(getContext())
                .setTitle("Select Student for Fee Payment")
                .setItems(names, (dialog, which) -> {
                    Student selected = students.get(which);
                    PaymentDialogHelper.showRecordPaymentDialog(getContext(), selected, userEmail, payment -> loadPayments());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void loadPayments() {
        if (getContext() == null) return;
        String userEmail = SessionManager.getInstance(getContext()).getUserEmail();
        DatabaseHelper db = DatabaseHelper.getInstance(getContext());

        List<Payment> payments = db.getAllPayments(userEmail);
        double total = db.getTotalCollection(userEmail);

        tvTotalAmount.setText(ImageUtils.formatCurrency(total));
        tvTotalCount.setText(payments.size() + " Records");

        if (payments.isEmpty()) {
            rvPayments.setVisibility(View.GONE);
            containerEmpty.setVisibility(View.VISIBLE);
            adapter.updateList(new ArrayList<>());
        } else {
            rvPayments.setVisibility(View.VISIBLE);
            containerEmpty.setVisibility(View.GONE);
            adapter.updateList(payments);
        }
    }
}
