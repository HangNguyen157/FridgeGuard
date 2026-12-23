
package com.fridgeguard.app.ui.shopping;

import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.fridgeguard.app.R;
import com.fridgeguard.app.database.FridgeDBHelper;
import com.fridgeguard.app.model.ShoppingItem;
import com.fridgeguard.app.session.SessionManager;
import com.fridgeguard.app.utils.DateUtils;

import java.math.BigDecimal;
import java.util.Locale;

public class ConfirmPurchaseFragment extends Fragment {

    private FridgeDBHelper dbHelper;
    private SessionManager sessionManager;

    private TextView nameText;
    private TextView infoText;
    private TextView buyDateButton;
    private TextView expireDateButton;
    private TextView unitText;
    private TextView errorText;

    private EditText quantityInput;
    private View saveButton;

    private long userId;
    private long itemId = -1;

    private String buyDate;
    private String expireDate;

    public static ConfirmPurchaseFragment newInstance(
            long itemId) {

        ConfirmPurchaseFragment fragment =
                new ConfirmPurchaseFragment();

        Bundle args = new Bundle();
        args.putLong("item_id", itemId);

        fragment.setArguments(args);

        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        return inflater.inflate(
                R.layout.fragment_confirm_purchase,
                container,
                false
        );
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        dbHelper = FridgeDBHelper.getInstance(
                requireContext()
        );

        sessionManager =
                new SessionManager(requireContext());

        userId = sessionManager.getCurrentUserId();

        if (getArguments() != null) {

            itemId = getArguments().getLong(
                    "item_id", -1
            );
        }

        nameText =
                view.findViewById(R.id.rsPurchaseName);

        infoText =
                view.findViewById(R.id.rsPurchaseInfo);

        buyDateButton =
                view.findViewById(R.id.rsPurchaseBuyDate);

        expireDateButton =
                view.findViewById(R.id.rsPurchaseExpireDate);

        quantityInput =
                view.findViewById(R.id.rsPurchaseQuantity);

        unitText =
                view.findViewById(R.id.rsPurchaseUnit);

        errorText =
                view.findViewById(R.id.rsPurchaseError);

        saveButton =
                view.findViewById(R.id.rsSavePurchase);

        buyDate = DateUtils.today();

        if (savedInstanceState != null) {

            buyDate = savedInstanceState.getString(
                    "buy_date", buyDate
            );

            expireDate = savedInstanceState.getString(
                    "expire_date"
            );
        }

        updateDates();

        buyDateButton.setOnClickListener(
                v -> showDatePicker(false)
        );

        expireDateButton.setOnClickListener(
                v -> showDatePicker(true)
        );

        saveButton.setOnClickListener(
                v -> savePurchase()
        );

        loadItem();
    }

    @Override
    public void onSaveInstanceState(
            @NonNull Bundle outState) {

        super.onSaveInstanceState(outState);

        outState.putString("buy_date", buyDate);
        outState.putString("expire_date", expireDate);
    }

    private void loadItem() {

        saveButton.setEnabled(false);

        if (userId <= 0 || itemId <= 0) {

            showError("Dữ liệu không hợp lệ");
            return;
        }

        try {

            ShoppingItem item = findItem(
                    dbHelper.getReadableDatabase()
            );

            if (item == null) {

                showError("Không tìm thấy món cần mua");
                return;
            }

            nameText.setText(item.getName());

            infoText.setText(
                    formatQuantity(item.getQuantity())
                            + " " + item.getUnit()
                            + " · "
                            + categoryLabel(item.getCategory())
            );

            quantityInput.setText(
                    formatQuantity(item.getQuantity())
            );

            unitText.setText(item.getUnit());

            saveButton.setEnabled(true);

        } catch (Exception e) {

            showError("Không thể tải thông tin thực phẩm");
        }
    }

    private ShoppingItem findItem(SQLiteDatabase db) {

        try (Cursor cursor = db.query(
                "shopping_items",
                new String[]{
                        "ingredient_id",
                        "name",
                        "category",
                        "quantity",
                        "unit"
                },
                "id = ? AND user_id = ?",
                new String[]{
                        String.valueOf(itemId),
                        String.valueOf(userId)
                },
                null,
                null,
                null
        )) {

            if (!cursor.moveToFirst()) {
                return null;
            }

            ShoppingItem item = new ShoppingItem();

            item.setId(itemId);
            item.setUserId(userId);
            item.setIngredientId(cursor.getString(0));
            item.setName(cursor.getString(1));
            item.setCategory(cursor.getString(2));
            item.setQuantity(cursor.getDouble(3));
            item.setUnit(cursor.getString(4));

            return item;
        }
    }

    private void showDatePicker(boolean isExpireDate) {

        String selectedDate = isExpireDate
                && expireDate != null
                ? expireDate
                : buyDate;

        String[] parts = selectedDate.split("-");

        int year = Integer.parseInt(parts[0]);
        int month = Integer.parseInt(parts[1]) - 1;
        int day = Integer.parseInt(parts[2]);

        DatePickerDialog dialog =
                new DatePickerDialog(
                        requireContext(),
                        (datePicker, y, m, d) -> {

                            String date = String.format(
                                    Locale.US,
                                    "%04d-%02d-%02d",
                                    y,
                                    m + 1,
                                    d
                            );

                            if (isExpireDate) {

                                expireDate = date;

                            } else {

                                buyDate = date;
                            }

                            updateDates();

                            errorText.setVisibility(View.GONE);
                        },
                        year,
                        month,
                        day
                );

        dialog.show();
    }

    private void updateDates() {

        buyDateButton.setText(
                displayDate(buyDate)
        );

        if (expireDate == null) {

            expireDateButton.setText(
                    "Chọn hạn sử dụng"
            );

        } else {

            expireDateButton.setText(
                    displayDate(expireDate)
            );

            expireDateButton.setTextColor(
                    ContextCompat.getColor(
                            requireContext(),
                            R.color.rs_text_primary
                    )
            );
        }
    }

    private String displayDate(String date) {

        String[] parts = date.split("-");

        return parts[2] + "/"
                + parts[1] + "/"
                + parts[0];
    }

    private void savePurchase() {

        errorText.setVisibility(View.GONE);

        if (userId <= 0
                || userId != sessionManager.getCurrentUserId()) {

            showError("Phiên đăng nhập không hợp lệ");
            return;
        }

        if (expireDate == null) {

            showError("Vui lòng chọn hạn sử dụng");
            return;
        }

        if (expireDate.compareTo(buyDate) < 0) {

            showError(
                    "Hạn sử dụng không được trước ngày mua"
            );

            return;
        }

        double quantity;

        try {

            quantity = Double.parseDouble(
                    quantityInput.getText()
                            .toString()
                            .trim()
                            .replace(',', '.')
            );

        } catch (NumberFormatException e) {

            quantityInput.setError(
                    "Số lượng không hợp lệ"
            );

            return;
        }

        if (!Double.isFinite(quantity)
                || quantity <= 0) {

            quantityInput.setError(
                    "Số lượng phải lớn hơn 0"
            );

            return;
        }

        saveButton.setEnabled(false);

        try {

            SQLiteDatabase db =
                    dbHelper.getWritableDatabase();

            db.beginTransaction();

            try {

                ShoppingItem item = findItem(db);

                if (item == null) {

                    throw new IllegalStateException(
                            "Món cần mua không còn tồn tại"
                    );
                }

                ContentValues values = new ContentValues();

                values.put("user_id", userId);

                values.put(
                        "ingredient_id",
                        item.getIngredientId() == null
                                ? ""
                                : item.getIngredientId()
                );

                values.put("name", item.getName());
                values.put("category", item.getCategory());
                values.put("quantity", quantity);
                values.put("unit", item.getUnit());
                values.put("buy_date", buyDate);
                values.put("expire_date", expireDate);
                values.put("status", "ACTIVE");
                values.put("note", "");
                values.putNull("image_path");
                values.putNull("ended_at");

                long productId = db.insertOrThrow(
                        "products",
                        null,
                        values
                );

                if (productId <= 0) {

                    throw new IllegalStateException(
                            "Không thể thêm thực phẩm vào kho"
                    );
                }

                int deleted = db.delete(
                        "shopping_items",
                        "id = ? AND user_id = ?",
                        new String[]{
                                String.valueOf(itemId),
                                String.valueOf(userId)
                        }
                );

                if (deleted != 1) {

                    throw new IllegalStateException(
                            "Không thể cập nhật danh sách đi chợ"
                    );
                }

                db.setTransactionSuccessful();

            } finally {

                db.endTransaction();
            }

        } catch (Exception e) {

            showError(
                    e.getMessage() == null
                            ? "Không thể lưu vào tủ lạnh"
                            : e.getMessage()
            );

            saveButton.setEnabled(true);

            return;
        }

        Toast.makeText(
                requireContext(),
                "Đã lưu thực phẩm vào tủ lạnh",
                Toast.LENGTH_SHORT
        ).show();

        getParentFragmentManager().popBackStack();
    }

    private String categoryLabel(String category) {

        if (category == null) {
            return "Chưa phân loại";
        }

        switch (category) {

            case "COOL":
                return "Ngăn mát";

            case "FREEZER":
                return "Ngăn đông";

            case "MEDICINE":
                return "Tủ thuốc";

            case "DRY":
                return "Đồ khô";

            default:
                return "Chưa phân loại";
        }
    }

    private String formatQuantity(double quantity) {

        return BigDecimal.valueOf(quantity)
                .stripTrailingZeros()
                .toPlainString();
    }

    private void showError(String message) {

        errorText.setText(message);
        errorText.setVisibility(View.VISIBLE);
    }
}
