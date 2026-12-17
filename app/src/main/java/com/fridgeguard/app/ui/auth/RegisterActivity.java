package com.fridgeguard.app.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.fridgeguard.app.R;
import com.fridgeguard.app.database.dao.UserDAO;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout tilFullName;
    private TextInputLayout tilUsername;
    private TextInputLayout tilPassword;
    private TextInputLayout tilConfirmPassword;

    private TextInputEditText edtFullName;
    private TextInputEditText edtUsername;
    private TextInputEditText edtPassword;
    private TextInputEditText edtConfirmPassword;

    private MaterialButton btnRegister;
    private MaterialButton btnOpenLogin;
    private MaterialButton btnBack;

    private TextView tvRegisterError;
    private ProgressBar progressRegister;

    private UserDAO userDAO;

    private boolean loading = false;

    private final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_register);

        userDAO = new UserDAO(this);

        applyWindowInsets();
        initViews();
        initListeners();
    }

    private void applyWindowInsets() {

        View root = findViewById(R.id.registerRoot);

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

                    return windowInsets;
                }
        );

        ViewCompat.requestApplyInsets(root);
    }

    private void initViews() {

        tilFullName = findViewById(R.id.tilFullName);

        tilUsername = findViewById(
                R.id.tilRegisterUsername
        );

        tilPassword = findViewById(
                R.id.tilRegisterPassword
        );

        tilConfirmPassword = findViewById(
                R.id.tilConfirmPassword
        );

        edtFullName = findViewById(R.id.edtFullName);

        edtUsername = findViewById(
                R.id.edtRegisterUsername
        );

        edtPassword = findViewById(
                R.id.edtRegisterPassword
        );

        edtConfirmPassword = findViewById(
                R.id.edtConfirmPassword
        );

        btnRegister = findViewById(R.id.btnRegister);
        btnOpenLogin = findViewById(R.id.btnOpenLogin);
        btnBack = findViewById(R.id.btnBack);

        tvRegisterError = findViewById(
                R.id.tvRegisterError
        );

        progressRegister = findViewById(
                R.id.progressRegister
        );
    }

    private void initListeners() {

        btnRegister.setOnClickListener(v -> register());

        btnBack.setOnClickListener(v -> finish());

        btnOpenLogin.setOnClickListener(v -> finish());

        edtConfirmPassword.setOnEditorActionListener(
                (v, actionId, event) -> {

                    if (actionId == EditorInfo.IME_ACTION_DONE) {

                        register();
                        return true;
                    }

                    return false;
                }
        );
    }

    private String getText(TextInputEditText editText) {

        if (editText.getText() == null) {
            return "";
        }

        return editText.getText().toString();
    }

    private void clearErrors() {

        tilFullName.setError(null);
        tilUsername.setError(null);
        tilPassword.setError(null);
        tilConfirmPassword.setError(null);

        tvRegisterError.setVisibility(View.GONE);
    }

    private void register() {

        if (loading) {
            return;
        }

        clearErrors();

        String fullName = getText(edtFullName).trim();

        String username = getText(edtUsername).trim();

        String password = getText(edtPassword);

        String confirmPassword =
                getText(edtConfirmPassword);

        boolean valid = true;

        if (fullName.isEmpty()) {

            tilFullName.setError(
                    "Vui lòng nhập họ và tên"
            );

            valid = false;
        }

        if (username.isEmpty()) {

            tilUsername.setError(
                    "Vui lòng nhập tên đăng nhập"
            );

            valid = false;

        } else if (username.matches(".*\\s+.*")) {

            tilUsername.setError(
                    "Tên đăng nhập không được chứa khoảng trắng"
            );

            valid = false;
        }

        if (password.isEmpty()) {

            tilPassword.setError(
                    "Vui lòng nhập mật khẩu"
            );

            valid = false;

        } else if (password.length() < 6) {

            tilPassword.setError(
                    "Mật khẩu phải có ít nhất 6 ký tự"
            );

            valid = false;
        }

        if (confirmPassword.isEmpty()) {

            tilConfirmPassword.setError(
                    "Vui lòng xác nhận mật khẩu"
            );

            valid = false;

        } else if (!password.equals(confirmPassword)) {

            tilConfirmPassword.setError(
                    "Mật khẩu xác nhận không khớp"
            );

            valid = false;
        }

        if (!valid) {
            return;
        }

        setLoading(true);

        executor.execute(() -> {

            try {

                if (userDAO.isUsernameExists(username)) {

                    runOnUiThread(() -> {

                        if (isFinishing() || isDestroyed()) {
                            return;
                        }

                        setLoading(false);

                        tilUsername.setError(
                                "Tên đăng nhập đã tồn tại"
                        );
                    });

                    return;
                }

                long userId = userDAO.register(
                        fullName,
                        username,
                        password
                );

                runOnUiThread(() -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    setLoading(false);

                    if (userId <= 0) {

                        showError(
                                "Đăng ký thất bại. "
                                        + "Tên đăng nhập có thể đã tồn tại."
                        );

                        return;
                    }

                    Toast.makeText(
                            this,
                            "Đăng ký thành công!",
                            Toast.LENGTH_SHORT
                    ).show();

                    Intent result = new Intent();

                    result.putExtra(
                            "registered_username",
                            username
                    );

                    setResult(RESULT_OK, result);

                    finish();
                });

            } catch (Exception e) {

                runOnUiThread(() -> {

                    if (isFinishing() || isDestroyed()) {
                        return;
                    }

                    setLoading(false);

                    showError(
                            "Không thể tạo tài khoản. "
                                    + "Vui lòng thử lại."
                    );
                });
            }
        });
    }

    private void setLoading(boolean value) {

        loading = value;

        btnRegister.setEnabled(!value);
        btnOpenLogin.setEnabled(!value);
        btnBack.setEnabled(!value);

        edtFullName.setEnabled(!value);
        edtUsername.setEnabled(!value);
        edtPassword.setEnabled(!value);
        edtConfirmPassword.setEnabled(!value);

        progressRegister.setVisibility(
                value ? View.VISIBLE : View.GONE
        );

        btnRegister.setText(
                value ? "Đang tạo tài khoản..." : "Đăng ký"
        );
    }

    private void showError(String message) {

        tvRegisterError.setText(message);

        tvRegisterError.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onDestroy() {

        executor.shutdownNow();

        super.onDestroy();
    }
}