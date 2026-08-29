package com.example.ui;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.example.R;
import com.example.util.CloudBackupManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity implements NavigationBarView.OnItemSelectedListener {

    private BottomNavigationView bottomNav;
    private final Fragment dashboardFragment = new DashboardFragment();
    private final ApprovalsFragment approvalsFragment = new ApprovalsFragment();
    private final Fragment studentsFragment = new StudentsFragment();
    private final Fragment paymentsFragment = new PaymentsFragment();
    private final Fragment settingsFragment = new SettingsFragment();
    private Fragment activeFragment = dashboardFragment;

    private ActivityResultLauncher<String[]> permissionLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setupPermissionLauncher();
        checkAndRequestAppPermissions();

        bottomNav = findViewById(R.id.bottom_navigation);
        bottomNav.setOnItemSelectedListener(this);

        com.google.android.material.floatingactionbutton.FloatingActionButton fabAdd = findViewById(R.id.fab_add_student_quick);
        if (fabAdd != null) {
            fabAdd.setOnClickListener(v -> {
                android.content.Intent intent = new android.content.Intent(this, AddEditStudentActivity.class);
                startActivity(intent);
            });
        }

        FragmentManager fm = getSupportFragmentManager();
        fm.beginTransaction().add(R.id.fragment_container, settingsFragment, "5").hide(settingsFragment).commit();
        fm.beginTransaction().add(R.id.fragment_container, paymentsFragment, "4").hide(paymentsFragment).commit();
        fm.beginTransaction().add(R.id.fragment_container, studentsFragment, "3").hide(studentsFragment).commit();
        fm.beginTransaction().add(R.id.fragment_container, approvalsFragment, "2").hide(approvalsFragment).commit();
        fm.beginTransaction().add(R.id.fragment_container, dashboardFragment, "1").commit();

        // Run auto-sync if scheduled
        CloudBackupManager.getInstance().autoSyncIfEnabled(this);
    }

    private void setupPermissionLauncher() {
        permissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestMultiplePermissions(),
                result -> {
                    // Permissions granted or handled gracefully
                }
        );
    }

    private void checkAndRequestAppPermissions() {
        List<String> permissionsNeeded = new ArrayList<>();

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            permissionsNeeded.add(Manifest.permission.CAMERA);
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                permissionsNeeded.add(Manifest.permission.POST_NOTIFICATIONS);
            }
        }

        if (!permissionsNeeded.isEmpty()) {
            permissionLauncher.launch(permissionsNeeded.toArray(new String[0]));
        }
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.nav_dashboard) {
            getSupportFragmentManager().beginTransaction().hide(activeFragment).show(dashboardFragment).commit();
            activeFragment = dashboardFragment;
            return true;
        } else if (itemId == R.id.nav_approvals) {
            getSupportFragmentManager().beginTransaction().hide(activeFragment).show(approvalsFragment).commit();
            activeFragment = approvalsFragment;
            approvalsFragment.loadPendingApprovals(false);
            return true;
        } else if (itemId == R.id.nav_students) {
            getSupportFragmentManager().beginTransaction().hide(activeFragment).show(studentsFragment).commit();
            activeFragment = studentsFragment;
            return true;
        } else if (itemId == R.id.nav_payments) {
            getSupportFragmentManager().beginTransaction().hide(activeFragment).show(paymentsFragment).commit();
            activeFragment = paymentsFragment;
            return true;
        } else if (itemId == R.id.nav_settings) {
            getSupportFragmentManager().beginTransaction().hide(activeFragment).show(settingsFragment).commit();
            activeFragment = settingsFragment;
            return true;
        }
        return false;
    }

    public void updateApprovalsBadge(int count) {
        if (bottomNav != null) {
            if (count > 0) {
                com.google.android.material.badge.BadgeDrawable badge = bottomNav.getOrCreateBadge(R.id.nav_approvals);
                badge.setBackgroundColor(0xFFFF6F00);
                badge.setBadgeTextColor(0xFFFFFFFF);
                badge.setNumber(count);
                badge.setVisible(true);
            } else {
                bottomNav.removeBadge(R.id.nav_approvals);
            }
        }
    }

    public void navigateToTab(int tabId) {
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(tabId);
        }
    }
}
