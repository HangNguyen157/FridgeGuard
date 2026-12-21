package com.fridgeguard.app.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.fridgeguard.app.R;
import com.fridgeguard.app.database.dao.UserDAO;
import com.fridgeguard.app.model.User;
import com.fridgeguard.app.session.SessionManager;
import com.fridgeguard.app.ui.auth.WelcomeActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class AccountActivity extends AppCompatActivity {

    private SessionManager sessionManager;
    private UserDAO userDAO;

    private TextInputLayout layoutAccountName;
    private TextInputEditText etAccountName;

    private TextView tvAccountName;
    private TextView tvAccountUsername;

    private MaterialButton btnSaveAccount;

    private long userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        userDAO = new UserDAO(this);

        userId = sessionManager.getCurrentUserId();

        User user = userId > 0
                ? userDAO.getUserById(userId)
                : null;

        if (user == null) {

            redirectToLogin();
            return;
        }

        setContentView(R.layout.activity_account);

        applyWindowInsets();

        initViews();

        tvAccountName.setText(user.getFullName());

        tvAccountUsername.setText(user.getUsername());

        if (savedInstanceState == null) {

            etAccountName.setText(user.getFullName());
        }

        findViewById(R.id.btnBackAccount)
                .setOnClickListener(v -> finish());

        btnSaveAccount.setOnClickListener(
                v -> saveAccount()
        );
    }

    private void initViews() {

        layoutAccountName =
                findViewById(R.id.layoutAccountName);

        etAccountName =
                findViewById(R.id.etAccountName);

        tvAccountName =
                findViewById(R.id.tvAccountName);

        tvAccountUsername =
                findViewById(R.id.tvAccountUsername);

        btnSaveAccount =
                findViewById(R.id.btnSaveAccount);
    }

    private void saveAccount() {

        layoutAccountName.setError(null);

        if (sessionManager.getCurrentUserId() != userId) {

            finish();
            return;
        }

        String fullName =
                etAccountName.getText() == null
                        ? ""
                        : etAccountName.getText()
                        .toString()
                        .trim();

        if (fullName.isEmpty()) {

            layoutAccountName.setError(
                    "Vui lòng nhập họ và tên"
            );

            etAccountName.requestFocus();

            return;
        }

        btnSaveAccount.setEnabled(false);

        try {

            boolean success =
                    userDAO.updateFullName(
                            userId,
                            fullName
                    );

            if (success) {

                Toast.makeText(
                        this,
                        "Đã cập nhật thông tin tài khoản",
                        Toast.LENGTH_SHORT
                ).show();

                finish();

            } else {

                Toast.makeText(
                        this,
                        "Không thể cập nhật thông tin",
                        Toast.LENGTH_SHORT
                ).show();
            }

        } catch (RuntimeException e) {

            Toast.makeText(
                    this,
                    "Có lỗi khi lưu thông tin",
                    Toast.LENGTH_SHORT
            ).show();

        } finally {

            btnSaveAccount.setEnabled(true);
        }
    }

    private void redirectToLogin() {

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
    }

    private void applyWindowInsets() {

        View root = findViewById(R.id.accountRoot);

        ViewCompat.setOnApplyWindowInsetsListener(
                root,
                (view, insets) -> {

                    Insets bars = insets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    Insets ime = insets.getInsets(
                            WindowInsetsCompat.Type.ime()
                    );

                    view.setPadding(
                            bars.left,
                            bars.top,
                            bars.right,
                            Math.max(bars.bottom, ime.bottom)
                    );

                    return WindowInsetsCompat.CONSUMED;
                }
        );

        ViewCompat.requestApplyInsets(root);
    }
}