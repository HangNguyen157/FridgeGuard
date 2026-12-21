package com.fridgeguard.app.ui.product;

import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.fridgeguard.app.R;
import com.fridgeguard.app.database.dao.ProductDAO;
import com.fridgeguard.app.database.dao.UserDAO;
import com.fridgeguard.app.model.Product;
import com.fridgeguard.app.session.SessionManager;
import com.fridgeguard.app.ui.auth.WelcomeActivity;
import com.fridgeguard.app.utils.DateUtils;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.io.File;
import java.text.DecimalFormat;

public class ProductDetailActivity extends AppCompatActivity {

    public static final String EXTRA_PRODUCT_ID = "extra_product_id";

    private ProductDAO productDAO;
    private SessionManager sessionManager;

    private long userId;
    private long productId = -1;
    private Product currentProduct;

    private ImageView ivDetailImage;
    private TextView tvDetailName;
    private TextView tvDetailStatusBadge;
    private TextView tvDetailCategory;
    private TextView tvDetailQuantity;
    private TextView tvDetailBuyDate;
    private TextView tvDetailExpireDate;
    private TextView tvDetailNote;

    private MaterialButton btnDecreaseQty;
    private MaterialButton btnIncreaseQty;
    private MaterialButton btnMoveCategory;
    private MaterialButton btnEditProduct;
    private MaterialButton btnMarkConsumed;
    private MaterialButton btnMarkDiscarded;
    private MaterialButton btnDeletePermanently;

    private final DecimalFormat quantityFormat = new DecimalFormat("0.##");

    private final String[] categoryCodes = new String[]{
            Product.COOL, Product.FREEZER, Product.MEDICINE, Product.DRY
    };

    private final String[] categoryDisplayNames = new String[]{
            "Ngăn mát", "Ngăn đông", "Tủ thuốc", "Đồ khô"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);
        userId = sessionManager.getCurrentUserId();

        if (userId <= 0 || new UserDAO(this).getUserById(userId) == null) {
            sessionManager.logout();
            Intent intent = new Intent(this, WelcomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return;
        }

        if (getIntent() != null) {
            productId = getIntent().getLongExtra(EXTRA_PRODUCT_ID, -1);
        }

        if (productId <= 0) {
            Toast.makeText(this, "ID thực phẩm không hợp lệ", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setContentView(R.layout.activity_product_detail);
        applyWindowInsets();

        productDAO = new ProductDAO(this);

        initViews();
        setupClickListeners();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (productDAO != null && !isFinishing()) {
            loadProductDetails();
        }
    }

    private void initViews() {
        ivDetailImage = findViewById(R.id.ivDetailImage);
        tvDetailName = findViewById(R.id.tvDetailName);
        tvDetailStatusBadge = findViewById(R.id.tvDetailStatusBadge);
        tvDetailCategory = findViewById(R.id.tvDetailCategory);
        tvDetailQuantity = findViewById(R.id.tvDetailQuantity);
        tvDetailBuyDate = findViewById(R.id.tvDetailBuyDate);
        tvDetailExpireDate = findViewById(R.id.tvDetailExpireDate);
        tvDetailNote = findViewById(R.id.tvDetailNote);

        btnDecreaseQty = findViewById(R.id.btnDecreaseQty);
        btnIncreaseQty = findViewById(R.id.btnIncreaseQty);
        btnMoveCategory = findViewById(R.id.btnMoveCategory);
        btnEditProduct = findViewById(R.id.btnEditProduct);
        btnMarkConsumed = findViewById(R.id.btnMarkConsumed);
        btnMarkDiscarded = findViewById(R.id.btnMarkDiscarded);
        btnDeletePermanently = findViewById(R.id.btnDeletePermanently);
    }

    private void setupClickListeners() {
        findViewById(R.id.btnBackDetail).setOnClickListener(v -> finish());
        findViewById(R.id.btnTopEdit).setOnClickListener(v -> openEditScreen());
        btnEditProduct.setOnClickListener(v -> openEditScreen());

        btnDecreaseQty.setOnClickListener(v -> adjustQuantity(-1));
        btnIncreaseQty.setOnClickListener(v -> adjustQuantity(1));

        btnMoveCategory.setOnClickListener(v -> showMoveCategoryDialog());
        btnMarkConsumed.setOnClickListener(v -> markConsumed());
        btnMarkDiscarded.setOnClickListener(v -> markDiscarded());
        btnDeletePermanently.setOnClickListener(v -> confirmDelete());
    }

    private void loadProductDetails() {
        currentProduct = productDAO.getById(userId, productId);

        if (currentProduct == null || !Product.ACTIVE.equals(currentProduct.getStatus())) {
            Toast.makeText(this, "Thực phẩm không còn trong tủ lạnh", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvDetailName.setText(currentProduct.getName());
        tvDetailCategory.setText(getCategoryDisplayName(currentProduct.getCategory()));
        tvDetailQuantity.setText(quantityFormat.format(currentProduct.getQuantity()) + " " + currentProduct.getUnit());
        tvDetailBuyDate.setText(DateUtils.formatForDisplay(currentProduct.getBuyDate()));
        tvDetailExpireDate.setText(DateUtils.formatForDisplay(currentProduct.getExpireDate()));

        String note = currentProduct.getNote();
        if (note != null && !note.trim().isEmpty()) {
            tvDetailNote.setText(note);
            tvDetailNote.setTextColor(ContextCompat.getColor(this, R.color.fg_text_primary));
        } else {
            tvDetailNote.setText("Không có ghi chú");
            tvDetailNote.setTextColor(ContextCompat.getColor(this, R.color.fg_text_secondary));
        }

        bindExpiryBadge(currentProduct.getExpireDate());
        displayImage(currentProduct.getImagePath());
    }

    private String getCategoryDisplayName(String categoryCode) {
        for (int i = 0; i < categoryCodes.length; i++) {
            if (categoryCodes[i].equals(categoryCode)) {
                return categoryDisplayNames[i];
            }
        }
        return categoryCode;
    }

    private void bindExpiryBadge(String expireDate) {
        long days = DateUtils.daysLeft(expireDate);
        boolean dark = isDarkMode();

        if (days < 0) {
            applyBadge(
                    tvDetailStatusBadge,
                    "● Quá hạn " + Math.abs(days) + " ngày",
                    dark ? "#7F1D1D" : "#FEE2E2",
                    dark ? "#FCA5A5" : "#991B1B"
            );
        } else if (days == 0) {
            applyBadge(
                    tvDetailStatusBadge,
                    "● Hết hạn hôm nay",
                    dark ? "#78350F" : "#FEF3C7",
                    dark ? "#FCD34D" : "#92400E"
            );
        } else if (days <= 3) {
            applyBadge(
                    tvDetailStatusBadge,
                    "● Sắp hết hạn (Còn " + days + " ngày)",
                    dark ? "#78350F" : "#FEF3C7",
                    dark ? "#FCD34D" : "#92400E"
            );
        } else {
            applyBadge(
                    tvDetailStatusBadge,
                    "● Còn " + days + " ngày",
                    dark ? "#064E3B" : "#D1FAE5",
                    dark ? "#6EE7B7" : "#065F46"
            );
        }
    }

    private void applyBadge(TextView view, String text, String background, String foreground) {
        view.setText(text);
        view.setTextColor(Color.parseColor(foreground));
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(Color.parseColor(background));
        drawable.setCornerRadius(dp(20));
        view.setBackground(drawable);
        view.setPadding(dp(10), dp(5), dp(10), dp(5));
    }

    private void adjustQuantity(double delta) {
        if (currentProduct == null) return;

        double newQuantity = currentProduct.getQuantity() + delta;
        if (newQuantity <= 0) {
            boolean updated = productDAO.updateQuantity(userId, productId, 0);
            if (updated) {
                Toast.makeText(this, "Đã dùng hết thực phẩm! Đã chuyển sang Lịch sử.", Toast.LENGTH_LONG).show();
                finish();
            } else {
                Toast.makeText(this, "Không thể cập nhật số lượng", Toast.LENGTH_SHORT).show();
            }
        } else {
            boolean updated = productDAO.updateQuantity(userId, productId, newQuantity);
            if (updated) {
                loadProductDetails();
            } else {
                Toast.makeText(this, "Không thể cập nhật số lượng", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void showMoveCategoryDialog() {
        if (currentProduct == null) return;

        int selectedIndex = 0;
        for (int i = 0; i < categoryCodes.length; i++) {
            if (categoryCodes[i].equals(currentProduct.getCategory())) {
                selectedIndex = i;
                break;
            }
        }

        final int[] choice = new int[]{selectedIndex};

        new MaterialAlertDialogBuilder(this)
                .setTitle("Chuyển ngăn bảo quản")
                .setSingleChoiceItems(categoryDisplayNames, selectedIndex, (dialog, which) -> choice[0] = which)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Chuyển", (dialog, which) -> {
                    String newCat = categoryCodes[choice[0]];
                    if (!newCat.equals(currentProduct.getCategory())) {
                        boolean moved = productDAO.moveCategory(userId, productId, newCat);
                        if (moved) {
                            Toast.makeText(this, "Đã chuyển sang " + categoryDisplayNames[choice[0]], Toast.LENGTH_SHORT).show();
                            loadProductDetails();
                        } else {
                            Toast.makeText(this, "Chuyển ngăn thất bại", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .show();
    }

    private void openEditScreen() {
        Intent intent = new Intent(this, ProductFormActivity.class);
        intent.putExtra(ProductFormActivity.EXTRA_PRODUCT_ID, productId);
        startActivity(intent);
    }

    private void markConsumed() {
        if (currentProduct == null) return;
        boolean success = productDAO.markConsumed(userId, productId);
        if (success) {
            Toast.makeText(this, "Đã ghi nhận dùng hết thực phẩm!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Thao tác thất bại", Toast.LENGTH_SHORT).show();
        }
    }

    private void markDiscarded() {
        if (currentProduct == null) return;
        boolean success = productDAO.markDiscarded(userId, productId);
        if (success) {
            Toast.makeText(this, "Đã ghi nhận bỏ đi thực phẩm!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Thao tác thất bại", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete() {
        if (currentProduct == null) return;

        new MaterialAlertDialogBuilder(this)
                .setTitle("Xóa vĩnh viễn?")
                .setMessage("Thực phẩm \"" + currentProduct.getName() + "\" sẽ bị xóa hoàn toàn khỏi tủ lạnh và không lưu lịch sử.")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Xóa vĩnh viễn", (dialog, which) -> {
                    boolean deleted = productDAO.deletePermanently(userId, productId);
                    if (deleted) {
                        Toast.makeText(this, "Đã xóa thực phẩm", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, "Xóa thất bại", Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void displayImage(String path) {
        if (path == null || path.isEmpty()) {
            ivDetailImage.setImageResource(R.drawable.ic_nav_fridge);
            return;
        }
        File file = new File(path);
        if (!file.exists()) {
            ivDetailImage.setImageResource(R.drawable.ic_nav_fridge);
            return;
        }

        Bitmap bitmap = loadSampledBitmapFromFile(path, 500, 350);
        if (bitmap != null) {
            ivDetailImage.setImageBitmap(bitmap);
            ivDetailImage.clearColorFilter();
        } else {
            ivDetailImage.setImageResource(R.drawable.ic_nav_fridge);
        }
    }

    private Bitmap loadSampledBitmapFromFile(String path, int reqWidth, int reqHeight) {
        try {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(path, options);

            options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight);
            options.inJustDecodeBounds = false;
            return BitmapFactory.decodeFile(path, options);
        } catch (Exception e) {
            return null;
        }
    }

    private int calculateInSampleSize(BitmapFactory.Options options, int reqWidth, int reqHeight) {
        final int height = options.outHeight;
        final int width = options.outWidth;
        int inSampleSize = 1;

        if (height > reqHeight || width > reqWidth) {
            final int halfHeight = height / 2;
            final int halfWidth = width / 2;
            while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2;
            }
        }
        return inSampleSize;
    }

    private boolean isDarkMode() {
        int mode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    private int dp(float value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void applyWindowInsets() {
        View root = findViewById(R.id.productDetailRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
        ViewCompat.requestApplyInsets(root);
    }
}
