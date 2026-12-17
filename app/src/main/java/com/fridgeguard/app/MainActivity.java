package com.fridgeguard.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.fridgeguard.app.database.dao.UserDAO;
import com.fridgeguard.app.session.SessionManager;
import com.fridgeguard.app.ui.auth.LoginActivity;
import com.fridgeguard.app.ui.home.HomeFragment;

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
            openLogin();
            return;
        }

        setContentView(R.layout.activity_main);

        applyWindowInsets();

        bottomNavigation =
                findViewById(R.id.bottomNavigation);

        bottomNavigation.setOnItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_inventory) {

                showHome();
                return true;

            } else if (id == R.id.nav_recipe) {

                showPending("Hôm nay ăn gì?");

            } else if (id == R.id.nav_shopping) {

                showPending("Đi chợ");

            } else if (id == R.id.nav_profile) {

                showPending("Cá nhân");
            }

            return false;
        });

        if (savedInstanceState == null) {
            showHome();
        }
    }

    private void showHome() {

        if (getSupportFragmentManager()
                .findFragmentById(R.id.fragmentContainer)
                instanceof HomeFragment) {

            return;
        }

        getSupportFragmentManager()
                .beginTransaction()
                .replace(
                        R.id.fragmentContainer,
                        new HomeFragment()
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

    private void openLogin() {

        Intent intent = new Intent(
                this,
                LoginActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }
}