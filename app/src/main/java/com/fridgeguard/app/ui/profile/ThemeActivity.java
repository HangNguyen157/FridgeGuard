package com.fridgeguard.app.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.fridgeguard.app.R;
import com.fridgeguard.app.database.dao.UserDAO;
import com.fridgeguard.app.session.SessionManager;
import com.fridgeguard.app.ui.auth.WelcomeActivity;
import com.fridgeguard.app.utils.ThemeManager;

public class ThemeActivity extends AppCompatActivity {

    private RadioGroup themeRadioGroup;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        SessionManager sessionManager =
                new SessionManager(this);

        UserDAO userDAO = new UserDAO(this);

        if (!sessionManager.isLoggedIn()
                || userDAO.getUserById(
                sessionManager.getCurrentUserId()) == null) {

            sessionManager.logout();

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
            return;
        }

        setContentView(R.layout.activity_theme);

        View root = findViewById(R.id.themeRoot);

        ViewCompat.setOnApplyWindowInsetsListener(
                root,
                (view, windowInsets) -> {

                    Insets insets = windowInsets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    view.setPadding(
                            insets.left,
                            insets.top,
                            insets.right,
                            insets.bottom
                    );

                    return windowInsets;
                }
        );

        themeRadioGroup =
                findViewById(R.id.themeRadioGroup);

        if (savedInstanceState == null) {
            loadCurrentTheme();
        }

        findViewById(R.id.btnBackTheme)
                .setOnClickListener(v -> finish());

        findViewById(R.id.btnSaveTheme)
                .setOnClickListener(v -> saveTheme());
    }

    private void loadCurrentTheme() {

        String currentTheme =
                ThemeManager.getTheme(this);

        switch (currentTheme) {

            case ThemeManager.LIGHT:
                themeRadioGroup.check(R.id.radioLight);
                break;

            case ThemeManager.DARK:
                themeRadioGroup.check(R.id.radioDark);
                break;

            default:
                themeRadioGroup.check(R.id.radioSystem);
                break;
        }
    }

    private void saveTheme() {

        int selectedId =
                themeRadioGroup.getCheckedRadioButtonId();

        String selectedTheme;

        if (selectedId == R.id.radioLight) {

            selectedTheme = ThemeManager.LIGHT;

        } else if (selectedId == R.id.radioDark) {

            selectedTheme = ThemeManager.DARK;

        } else {

            selectedTheme = ThemeManager.SYSTEM;
        }

        ThemeManager.setTheme(
                getApplicationContext(),
                selectedTheme
        );

        Toast.makeText(
                getApplicationContext(),
                "Đã lưu giao diện",
                Toast.LENGTH_SHORT
        ).show();

        finish();
    }
}