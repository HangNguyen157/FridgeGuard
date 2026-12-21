package com.fridgeguard.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.fridgeguard.app.database.dao.UserDAO;
import com.fridgeguard.app.session.SessionManager;
import com.fridgeguard.app.ui.auth.WelcomeActivity;
import com.fridgeguard.app.ui.home.HomeFragment;
import com.fridgeguard.app.ui.profile.ProfileFragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private BottomNavigationView bottomNavigation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        UserDAO userDAO = new UserDAO(this);

        if (!sessionManager.isLoggedIn()
                || userDAO.getUserById(
                sessionManager.getCurrentUserId()
        ) == null) {

            sessionManager.logout();
            openWelcome();
            return;
        }

        setContentView(R.layout.activity_main);

        com.fridgeguard.app.utils.ReminderManager.schedule(this);

        requestReminderPermission();

        applyWindowInsets();

        bottomNavigation =
                findViewById(R.id.bottomNavigation);

        bottomNavigation.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_inventory) {

                showFragment(new HomeFragment());
                return true;

            } else if (id == R.id.nav_profile) {

                showFragment(new ProfileFragment());
                return true;

            } else if (id == R.id.nav_recipe) {

                showPending("Hôm nay ăn gì?");

            } else if (id == R.id.nav_shopping) {

                showPending("Đi chợ");
            }

            return false;
        });

        if (savedInstanceState == null) {
            showFragment(new HomeFragment());
        }
    }

    private void requestReminderPermission() {

        if (!com.fridgeguard.app.utils.ReminderManager.isEnabled(this)) {
            return;
        }

        if (android.os.Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(
                android.Manifest.permission.POST_NOTIFICATIONS
        ) != android.content.pm.PackageManager.PERMISSION_GRANTED) {

            android.content.SharedPreferences prefs =
                    getSharedPreferences(
                            "fridgeguard_settings",
                            MODE_PRIVATE
                    );

            if (!prefs.getBoolean("notification_permission_asked", false)) {

                prefs.edit()
                        .putBoolean("notification_permission_asked", true)
                        .apply();

                requestPermissions(
                        new String[]{
                                android.Manifest.permission.POST_NOTIFICATIONS
                        },
                        1001
                );
            }
        }
    }

    private void showFragment(Fragment fragment) {

        Fragment current = getSupportFragmentManager()
                .findFragmentById(R.id.fragmentContainer);

        if (current != null
                && current.getClass() == fragment.getClass()) {

            return;
        }

        getSupportFragmentManager()
                .beginTransaction()
                .replace(
                        R.id.fragmentContainer,
                        fragment
                )
                .commit();
    }

    private void showPending(String name) {

        Toast.makeText(
                this,
                name + " chưa được tích hợp",
                Toast.LENGTH_SHORT
        ).show();
    }

    private void applyWindowInsets() {

        View root = findViewById(R.id.mainRoot);

        ViewCompat.setOnApplyWindowInsetsListener(
                root,
                (view, windowInsets) -> {

                    Insets bars = windowInsets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    view.setPadding(
                            bars.left,
                            bars.top,
                            bars.right,
                            bars.bottom
                    );

                    return WindowInsetsCompat.CONSUMED;
                }
        );

        ViewCompat.requestApplyInsets(root);
    }

    private void openWelcome() {

        Intent intent = new Intent(
                this,
                WelcomeActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }
}