package com.fridgeguard.app.ui.profile;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.fridgeguard.app.R;
import com.fridgeguard.app.database.dao.UserDAO;
import com.fridgeguard.app.session.SessionManager;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ChangePasswordActivity extends AppCompatActivity {

    private TextInputLayout layoutOldPassword;
    private TextInputLayout layoutNewPassword;
    private TextInputLayout layoutConfirmPassword;

    private TextInputEditText etOldPassword;
    private TextInputEditText etNewPassword;
    private TextInputEditText etConfirmPassword;

    private MaterialButton btnSavePassword;

    private UserDAO userDAO;
    private SessionManager sessionManager;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        userDAO = new UserDAO(this);

        if (!sessionManager.isLoggedIn()
                || userDAO.getUserById(
                sessionManager.getCurrentUserId()
        ) == null) {

            sessionManager.logout();
            finish();
            return;
        }

        setContentView(R.layout.activity_change_password);

        applyWindowInsets();
        initViews();

        findViewById(R.id.btnBack)
                .setOnClickListener(v -> finish());

        btnSavePassword.setOnClickListener(
                v -> changePassword()
        );
    }

    private void initViews() {

        layoutOldPassword =
                findViewById(R.id.layoutOldPassword);

        layoutNewPassword =
                findViewById(R.id.layoutNewPassword);

        layoutConfirmPassword =
                findViewById(R.id.layoutConfirmPassword);

        etOldPassword =
                findViewById(R.id.etOldPassword);

        etNewPassword =
                findViewById(R.id.etNewPassword);

        etConfirmPassword =
                findViewById(R.id.etConfirmPassword);

        btnSavePassword =
                findViewById(R.id.btnSavePassword);
    }

    private void changePassword() {

        layoutOldPassword.setError(null);
        layoutNewPassword.setError(null);
        layoutConfirmPassword.setError(null);

        String oldPassword = getValue(etOldPassword);
        String newPassword = getValue(etNewPassword);
        String confirmPassword = getValue(etConfirmPassword);

        if (oldPassword.isEmpty()) {

            layoutOldPassword.setError(
                    "Vui lòng nhập mật khẩu hiện tại"
            );

            etOldPassword.requestFocus();
            return;
        }

        if (newPassword.length() < 6) {

            layoutNewPassword.setError(
                    "Mật khẩu phải có ít nhất 6 ký tự"
            );

            etNewPassword.requestFocus();
            return;
        }

        if (newPassword.equals(oldPassword)) {

            layoutNewPassword.setError(
                    "Mật khẩu mới phải khác mật khẩu hiện tại"
            );

            etNewPassword.requestFocus();
            return;
        }

        if (!newPassword.equals(confirmPassword)) {

            layoutConfirmPassword.setError(
                    "Mật khẩu xác nhận không khớp"
            );

            etConfirmPassword.requestFocus();
            return;
        }

        long userId = sessionManager.getCurrentUserId();

        if (userId <= 0) {
            finish();
            return;
        }

        setLoading(true);

        executor.execute(() -> {

            try {

                boolean success = userDAO.changePassword(
                        userId,
                        oldPassword,
                        newPassword
                );

                runOnUiThread(() -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    setLoading(false);

                    if (success) {

                        Toast.makeText(
                                this,
                                "Đổi mật khẩu thành công",
                                Toast.LENGTH_SHORT
                        ).show();

                        finish();

                    } else {

                        layoutOldPassword.setError(
                                "Mật khẩu hiện tại không đúng "
                                        + "hoặc tài khoản đã thay đổi"
                        );

                        etOldPassword.requestFocus();
                    }
                });

            } catch (Exception e) {

                runOnUiThread(() -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    setLoading(false);

                    Toast.makeText(
                            this,
                            "Không thể đổi mật khẩu. Vui lòng thử lại.",
                            Toast.LENGTH_SHORT
                    ).show();
                });
            }
        });
    }

    private String getValue(TextInputEditText input) {

        return input.getText() == null
                ? ""
                : input.getText().toString();
    }

    private void setLoading(boolean loading) {

        btnSavePassword.setEnabled(!loading);

        etOldPassword.setEnabled(!loading);
        etNewPassword.setEnabled(!loading);
        etConfirmPassword.setEnabled(!loading);

        btnSavePassword.setText(
                loading
                        ? "Đang lưu..."
                        : "Lưu mật khẩu"
        );
    }

    private void applyWindowInsets() {

        View root = findViewById(R.id.changePasswordRoot);

        ViewCompat.setOnApplyWindowInsetsListener(
                root,
                (view, windowInsets) -> {

                    Insets bars = windowInsets.getInsets(
                            WindowInsetsCompat.Type.systemBars()
                    );

                    Insets ime = windowInsets.getInsets(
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

    @Override
    protected void onDestroy() {

        executor.shutdown();

        super.onDestroy();
    }
}