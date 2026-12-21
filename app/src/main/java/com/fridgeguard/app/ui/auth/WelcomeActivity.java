package com.fridgeguard.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.fridgeguard.app.MainActivity;
import com.fridgeguard.app.R;
import com.fridgeguard.app.database.dao.UserDAO;
import com.fridgeguard.app.session.SessionManager;

import com.google.android.material.button.MaterialButton;

public class WelcomeActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private UserDAO userDAO;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        userDAO = new UserDAO(this);

        if (sessionManager.isLoggedIn()) {

            long userId = sessionManager.getCurrentUserId();

            if (userDAO.getUserById(userId) != null) {

                openMainActivity();
                return;
            }

            sessionManager.logout();
        }

        setContentView(R.layout.activity_welcome);

        applyWindowInsets();

        MaterialButton btnGetStarted =
                findViewById(R.id.btnGetStarted);

        btnGetStarted.setOnClickListener(v -> {

            Intent intent = new Intent(
                    this,
                    LoginActivity.class
            );

            startActivity(intent);
            finish();
        });
    }

    private void applyWindowInsets() {

        View root = findViewById(R.id.welcomeRoot);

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

                    return windowInsets;
                }
        );

        ViewCompat.requestApplyInsets(root);
    }

    private void openMainActivity() {

        Intent intent = new Intent(
                this,
                MainActivity.class
        );

        intent.setFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }
}