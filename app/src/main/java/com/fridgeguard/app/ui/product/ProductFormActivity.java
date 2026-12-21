package com.fridgeguard.app.ui.product;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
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
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.text.DecimalFormat;
import java.util.Calendar;
import java.util.Locale;

public class ProductFormActivity extends AppCompatActivity {

    public static final String EXTRA_PRODUCT_ID = "extra_product_id";
    public static final String EXTRA_PRESET_CATEGORY = "extra_preset_category";

    private ProductDAO productDAO;
    private SessionManager sessionManager;
    private long userId;
    private long productId = -1;

    private ImageView ivProductImage;
    private TextView tvFormTitle;
    private TextInputLayout layoutProductName;
    private TextInputEditText etProductName;
    private Spinner spCategory;
    private TextInputLayout layoutProductQuantity;
    private TextInputEditText etProductQuantity;
    private TextInputLayout layoutProductUnit;
    private TextInputEditText etProductUnit;
    private TextInputLayout layoutBuyDate;
    private TextInputEditText etBuyDate;
    private TextInputLayout layoutExpireDate;
    private TextInputEditText etExpireDate;
    private TextInputLayout layoutProductNote;
    private TextInputEditText etProductNote;
    private MaterialButton btnSaveProduct;

    private String selectedBuyDate;
    private String selectedExpireDate;
    private String selectedCategory = Product.COOL;
    private String currentImagePath = null;

    private final String[] categoryCodes = new String[]{
            Product.COOL, Product.FREEZER, Product.MEDICINE, Product.DRY
    };

    private final String[] categoryLabels = new String[]{
            "Ngăn mát (COOL)", "Ngăn đông (FREEZER)", "Tủ thuốc (MEDICINE)", "Đồ khô (DRY)"
    };

    private final ActivityResultLauncher<String> galleryLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    String path = saveUriToInternalStorage(uri);
                    if (path != null) {
                        currentImagePath = path;
                        displayImage(path);
                    } else {
                        Toast.makeText(this, "Không thể lưu ảnh từ thư viện", Toast.LENGTH_SHORT).show();
                    }
                }
            });

    private final ActivityResultLauncher<Void> cameraLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicturePreview(), bitmap -> {
                if (bitmap != null) {
                    String path = saveBitmapToInternalStorage(bitmap);
                    if (path != null) {
                        currentImagePath = path;
                        displayImage(path);
                    } else {
                        Toast.makeText(this, "Không thể lưu ảnh chụp", Toast.LENGTH_SHORT).show();
                    }
                }
            });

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

        setContentView(R.layout.activity_product_form);
        applyWindowInsets();

        productDAO = new ProductDAO(this);

        initViews();
        setupSpinner();
        setupDatePickers();

        if (getIntent() != null) {
            productId = getIntent().getLongExtra(EXTRA_PRODUCT_ID, -1);
            String presetCat = getIntent().getStringExtra(EXTRA_PRESET_CATEGORY);
            if (presetCat != null && !presetCat.isEmpty()) {
                selectedCategory = presetCat;
            }
        }

        if (productId > 0) {
            loadExistingProduct();
        } else {
            setupNewProductDefaults();
        }

        findViewById(R.id.btnBackForm).setOnClickListener(v -> finish());
        findViewById(R.id.btnPickGallery).setOnClickListener(v -> galleryLauncher.launch("image/*"));
        findViewById(R.id.btnTakePhoto).setOnClickListener(v -> cameraLauncher.launch(null));
        btnSaveProduct.setOnClickListener(v -> saveProduct());
    }

    private void initViews() {
        tvFormTitle = findViewById(R.id.tvFormTitle);
        ivProductImage = findViewById(R.id.ivProductImage);
        layoutProductName = findViewById(R.id.layoutProductName);
        etProductName = findViewById(R.id.etProductName);
        spCategory = findViewById(R.id.spCategory);
        layoutProductQuantity = findViewById(R.id.layoutProductQuantity);
        etProductQuantity = findViewById(R.id.etProductQuantity);
        layoutProductUnit = findViewById(R.id.layoutProductUnit);
        etProductUnit = findViewById(R.id.etProductUnit);
        layoutBuyDate = findViewById(R.id.layoutBuyDate);
        etBuyDate = findViewById(R.id.etBuyDate);
        layoutExpireDate = findViewById(R.id.layoutExpireDate);
        etExpireDate = findViewById(R.id.etExpireDate);
        layoutProductNote = findViewById(R.id.layoutProductNote);
        etProductNote = findViewById(R.id.etProductNote);
        btnSaveProduct = findViewById(R.id.btnSaveProduct);
    }

    private void setupSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categoryLabels
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategory.setAdapter(adapter);

        spCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < categoryCodes.length) {
                    selectedCategory = categoryCodes[position];
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void setupDatePickers() {
        etBuyDate.setOnClickListener(v -> showDatePicker(true));
        etExpireDate.setOnClickListener(v -> showDatePicker(false));
    }

    private void showDatePicker(boolean isBuyDate) {
        String currentDateStr = isBuyDate ? selectedBuyDate : selectedExpireDate;
        int year, month, day;

        if (currentDateStr != null && DateUtils.isValidDate(currentDateStr)) {
            String[] parts = currentDateStr.split("-");
            year = Integer.parseInt(parts[0]);
            month = Integer.parseInt(parts[1]) - 1;
            day = Integer.parseInt(parts[2]);
        } else {
            Calendar calendar = Calendar.getInstance();
            year = calendar.get(Calendar.YEAR);
            month = calendar.get(Calendar.MONTH);
            day = calendar.get(Calendar.DAY_OF_MONTH);
        }

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    String formatted = String.format(Locale.US, "%04d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDay);
                    if (isBuyDate) {
                        selectedBuyDate = formatted;
                        etBuyDate.setText(DateUtils.formatForDisplay(selectedBuyDate));
                    } else {
                        selectedExpireDate = formatted;
                        etExpireDate.setText(DateUtils.formatForDisplay(selectedExpireDate));
                    }
                },
                year, month, day
        );
        dialog.show();
    }

    private void setupNewProductDefaults() {
        tvFormTitle.setText("Thêm thực phẩm");
        selectedBuyDate = DateUtils.today();
        selectedExpireDate = DateUtils.addDays(selectedBuyDate, 7);

        etBuyDate.setText(DateUtils.formatForDisplay(selectedBuyDate));
        etExpireDate.setText(DateUtils.formatForDisplay(selectedExpireDate));

        selectCategoryInSpinner(selectedCategory);
    }

    private void loadExistingProduct() {
        tvFormTitle.setText("Chỉnh sửa thực phẩm");
        Product product = productDAO.getById(userId, productId);

        if (product == null) {
            Toast.makeText(this, "Không tìm thấy thực phẩm", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        etProductName.setText(product.getName());
        DecimalFormat format = new DecimalFormat("0.##");
        etProductQuantity.setText(format.format(product.getQuantity()));
        etProductUnit.setText(product.getUnit());

        selectedBuyDate = product.getBuyDate();
        selectedExpireDate = product.getExpireDate();
        etBuyDate.setText(DateUtils.formatForDisplay(selectedBuyDate));
        etExpireDate.setText(DateUtils.formatForDisplay(selectedExpireDate));

        if (product.getNote() != null) {
            etProductNote.setText(product.getNote());
        }

        selectedCategory = product.getCategory();
        selectCategoryInSpinner(selectedCategory);

        currentImagePath = product.getImagePath();
        displayImage(currentImagePath);
    }

    private void selectCategoryInSpinner(String category) {
        for (int i = 0; i < categoryCodes.length; i++) {
            if (categoryCodes[i].equals(category)) {
                spCategory.setSelection(i);
                break;
            }
        }
    }

    private void saveProduct() {
        layoutProductName.setError(null);
        layoutProductQuantity.setError(null);
        layoutProductUnit.setError(null);

        String name = etProductName.getText() == null ? "" : etProductName.getText().toString().trim();
        String quantityStr = etProductQuantity.getText() == null ? "" : etProductQuantity.getText().toString().trim().replace(',', '.');
        String unit = etProductUnit.getText() == null ? "" : etProductUnit.getText().toString().trim();
        String note = etProductNote.getText() == null ? "" : etProductNote.getText().toString().trim();

        if (name.isEmpty()) {
            layoutProductName.setError("Vui lòng nhập tên thực phẩm");
            etProductName.requestFocus();
            return;
        }

        double quantity;
        try {
            quantity = Double.parseDouble(quantityStr);
        } catch (NumberFormatException e) {
            layoutProductQuantity.setError("Số lượng không hợp lệ");
            etProductQuantity.requestFocus();
            return;
        }

        if (!Double.isFinite(quantity) || quantity <= 0) {
            layoutProductQuantity.setError("Số lượng phải lớn hơn 0");
            etProductQuantity.requestFocus();
            return;
        }

        if (unit.isEmpty()) {
            layoutProductUnit.setError("Vui lòng nhập đơn vị");
            etProductUnit.requestFocus();
            return;
        }

        if (!DateUtils.isValidDateRange(selectedBuyDate, selectedExpireDate)) {
            Toast.makeText(this, "Hạn sử dụng phải lớn hơn hoặc bằng ngày mua", Toast.LENGTH_LONG).show();
            return;
        }

        Product product;
        if (productId > 0) {
            product = productDAO.getById(userId, productId);
            if (product == null) {
                Toast.makeText(this, "Thực phẩm không còn tồn tại", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
        } else {
            product = new Product();
            product.setUserId(userId);
        }

        product.setName(name);
        product.setCategory(selectedCategory);
        product.setQuantity(quantity);
        product.setUnit(unit);
        product.setBuyDate(selectedBuyDate);
        product.setExpireDate(selectedExpireDate);
        product.setImagePath(currentImagePath);
        product.setNote(note);

        if (productId > 0) {
            boolean updated = productDAO.update(product);
            if (updated) {
                Toast.makeText(this, "Đã cập nhật thực phẩm", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Cập nhật thực phẩm thất bại", Toast.LENGTH_SHORT).show();
            }
        } else {
            long newId = productDAO.insert(product);
            if (newId > 0) {
                Toast.makeText(this, "Thêm thực phẩm thành công", Toast.LENGTH_SHORT).show();
                setResult(RESULT_OK);
                finish();
            } else {
                Toast.makeText(this, "Thêm thực phẩm thất bại", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void displayImage(String path) {
        if (path == null || path.isEmpty()) {
            ivProductImage.setImageResource(R.drawable.ic_nav_fridge);
            return;
        }
        File file = new File(path);
        if (!file.exists()) {
            ivProductImage.setImageResource(R.drawable.ic_nav_fridge);
            return;
        }

        Bitmap bitmap = loadSampledBitmapFromFile(path, 400, 300);
        if (bitmap != null) {
            ivProductImage.setImageBitmap(bitmap);
            ivProductImage.clearColorFilter();
        } else {
            ivProductImage.setImageResource(R.drawable.ic_nav_fridge);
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

    private String saveUriToInternalStorage(Uri uri) {
        File dir = new File(getFilesDir(), "product_images");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File file = new File(dir, "img_" + System.currentTimeMillis() + ".jpg");
        try (InputStream in = getContentResolver().openInputStream(uri);
             FileOutputStream out = new FileOutputStream(file)) {
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
            return file.getAbsolutePath();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private String saveBitmapToInternalStorage(Bitmap bitmap) {
        File dir = new File(getFilesDir(), "product_images");
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File file = new File(dir, "img_" + System.currentTimeMillis() + ".jpg");
        try (FileOutputStream out = new FileOutputStream(file)) {
            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out);
            return file.getAbsolutePath();
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private void applyWindowInsets() {
        View root = findViewById(R.id.productFormRoot);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
        ViewCompat.requestApplyInsets(root);
    }
}
