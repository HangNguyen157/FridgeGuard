package com.fridgeguard.app.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.fridgeguard.app.R;
import com.fridgeguard.app.database.dao.ProductDAO;
import com.fridgeguard.app.database.dao.ShoppingDAO;
import com.fridgeguard.app.database.dao.UserDAO;
import com.fridgeguard.app.model.Product;
import com.fridgeguard.app.model.ShoppingItem;
import com.fridgeguard.app.session.SessionManager;
import com.fridgeguard.app.ui.auth.WelcomeActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    private ProductDAO productDAO;
    private ShoppingDAO shoppingDAO;
    private SessionManager sessionManager;

    private LinearLayout historyList;
    private TextView tvHistoryEmpty;

    private long userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);

        userId = sessionManager.getCurrentUserId();

        if (userId <= 0
                || new UserDAO(this).getUserById(userId) == null) {

            sessionManager.logout();

            Intent intent = new Intent(
                    this, WelcomeActivity.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK
                            | Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
            return;
        }

        setContentView(R.layout.activity_history);

        applyWindowInsets();

        productDAO = new ProductDAO(this);
        shoppingDAO = new ShoppingDAO(this);

        historyList = findViewById(R.id.historyList);
        tvHistoryEmpty = findViewById(R.id.tvHistoryEmpty);

        findViewById(R.id.btnBackHistory)
                .setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {

        super.onResume();

        if (productDAO != null && !isFinishing()) {
            loadHistory();
        }
    }

    private void loadHistory() {

        if (!isCurrentSession()) {
            finish();
            return;
        }

        historyList.removeAllViews();

        List<Product> products =
                productDAO.getHistory(userId);

        tvHistoryEmpty.setVisibility(
                products.isEmpty()
                        ? View.VISIBLE
                        : View.GONE
        );

        for (Product product : products) {
            addHistoryItem(product);
        }
    }

    private void addHistoryItem(Product product) {

        View item = getLayoutInflater().inflate(
                R.layout.item_history,
                historyList,
                false
        );

        TextView tvName =
                item.findViewById(R.id.tvHistoryName);

        TextView tvStatus =
                item.findViewById(R.id.tvHistoryStatus);

        TextView tvDate =
                item.findViewById(R.id.tvHistoryDate);

        tvName.setText(product.getName());

        boolean consumed =
                Product.CONSUMED.equals(
                        product.getStatus()
                );

        tvStatus.setText(
                consumed ? "● Đã sử dụng" : "● Đã bỏ"
        );

        tvStatus.setTextColor(
                ContextCompat.getColor(
                        this,
                        consumed
                                ? R.color.fg_success
                                : R.color.fg_error
                )
        );

        tvDate.setText(
                formatEndedAt(product.getEndedAt())
        );

        item.findViewById(R.id.btnBuyAgain)
                .setOnClickListener(
                        v -> showBuyAgainDialog(product)
                );

        item.findViewById(R.id.btnDeleteHistory)
                .setOnClickListener(
                        v -> confirmDelete(product)
                );

        historyList.addView(item);
    }

    private void showBuyAgainDialog(Product product) {

        if (!isCurrentSession()) {
            finish();
            return;
        }

        LinearLayout container = new LinearLayout(this);

        container.setOrientation(LinearLayout.VERTICAL);

        container.setPadding(
                dp(24), dp(8), dp(24), dp(8)
        );

        TextInputLayout inputLayout =
                new TextInputLayout(
                        this,
                        null,
                        com.google.android.material.R.attr
                                .textInputOutlinedStyle
                );

        inputLayout.setHint(
                "Số lượng (" + product.getUnit() + ")"
        );

        TextInputEditText input =
                new TextInputEditText(inputLayout.getContext());

        input.setInputType(
                InputType.TYPE_CLASS_NUMBER
                        | InputType.TYPE_NUMBER_FLAG_DECIMAL
        );

        double defaultQuantity =
                product.getQuantity() > 0
                        ? product.getQuantity()
                        : 1;

        DecimalFormat formatter = new DecimalFormat(
                "0.########",
                DecimalFormatSymbols.getInstance(Locale.US)
        );

        input.setText(
                formatter.format(defaultQuantity)
        );

        inputLayout.addView(
                input,
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                )
        );

        container.addView(inputLayout);

        AlertDialog dialog =
                new MaterialAlertDialogBuilder(this)
                        .setTitle("Mua lại " + product.getName())
                        .setMessage(
                                "Thêm thực phẩm vào danh sách đi chợ."
                        )
                        .setView(container)
                        .setNegativeButton("Hủy", null)
                        .setPositiveButton("Thêm", null)
                        .create();

        dialog.show();

        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {

                    inputLayout.setError(null);

                    String value = input.getText() == null
                            ? ""
                            : input.getText().toString()
                            .trim()
                            .replace(',', '.');

                    double quantity;

                    try {

                        quantity = Double.parseDouble(value);

                    } catch (NumberFormatException e) {

                        inputLayout.setError(
                                "Số lượng không hợp lệ"
                        );

                        return;
                    }

                    if (!Double.isFinite(quantity)
                            || quantity <= 0) {

                        inputLayout.setError(
                                "Số lượng phải lớn hơn 0"
                        );

                        return;
                    }

                    if (buyAgain(product, quantity)) {
                        dialog.dismiss();
                    }
                });
    }

    private boolean buyAgain(
            Product product,
            double quantity) {

        if (!isCurrentSession()) {
            finish();
            return false;
        }

        ShoppingItem item = new ShoppingItem();

        item.setUserId(userId);
        item.setIngredientId(product.getIngredientId());
        item.setName(product.getName());
        item.setCategory(product.getCategory());
        item.setQuantity(quantity);
        item.setUnit(product.getUnit());

        try {

            long id = shoppingDAO.insert(item);

            if (id > 0) {

                showMessage(
                        "Đã thêm vào danh sách đi chợ"
                );

                return true;
            }

        } catch (RuntimeException e) {

            showMessage("Không thể thêm thực phẩm");
            return false;
        }

        showMessage("Thêm thực phẩm thất bại");

        return false;
    }

    private void confirmDelete(Product product) {

        new MaterialAlertDialogBuilder(this)
                .setTitle("Xóa bản ghi?")
                .setMessage(
                        "Bản ghi " + product.getName()
                                + " sẽ bị xóa vĩnh viễn "
                                + "và không còn được tính "
                                + "trong thống kê."
                )
                .setNegativeButton("Hủy", null)
                .setPositiveButton(
                        "Xóa",
                        (dialog, which) ->
                                deleteHistory(product)
                )
                .show();
    }

    private void deleteHistory(Product product) {

        if (!isCurrentSession()) {
            finish();
            return;
        }

        try {

            Product current = productDAO.getById(
                    userId,
                    product.getId()
            );

            if (current == null
                    || (!Product.CONSUMED.equals(
                    current.getStatus()
            ) && !Product.DISCARDED.equals(
                    current.getStatus()
            ))) {

                showMessage("Bản ghi không còn tồn tại");

                loadHistory();
                return;
            }

            boolean deleted =
                    productDAO.deletePermanently(
                            userId,
                            product.getId()
                    );

            showMessage(
                    deleted
                            ? "Đã xóa bản ghi"
                            : "Không thể xóa bản ghi"
            );

            loadHistory();

        } catch (RuntimeException e) {

            showMessage("Có lỗi khi xóa bản ghi");
        }
    }

    private boolean isCurrentSession() {

        return sessionManager.getCurrentUserId() == userId
                && userId > 0;
    }

    private String formatEndedAt(String value) {

        if (value == null || value.isEmpty()) {
            return "";
        }

        try {

            return OffsetDateTime.parse(value)
                    .format(
                            DateTimeFormatter.ofPattern(
                                    "dd/MM/yyyy · HH:mm",
                                    Locale.getDefault()
                            )
                    );

        } catch (Exception e) {

            return value;
        }
    }

    private void showMessage(String message) {

        Toast.makeText(
                this,
                message,
                Toast.LENGTH_SHORT
        ).show();
    }

    private int dp(float value) {

        return Math.round(
                value * getResources()
                        .getDisplayMetrics().density
        );
    }

    private void applyWindowInsets() {

        View root = findViewById(R.id.historyRoot);

        ViewCompat.setOnApplyWindowInsetsListener(
                root,
                (view, insets) -> {

                    Insets bars = insets.getInsets(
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
}