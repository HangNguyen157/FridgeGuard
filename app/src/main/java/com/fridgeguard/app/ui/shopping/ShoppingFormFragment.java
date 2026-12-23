
package com.fridgeguard.app.ui.shopping;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.fridgeguard.app.R;
import com.fridgeguard.app.database.FridgeDBHelper;
import com.fridgeguard.app.database.dao.ShoppingDAO;
import com.fridgeguard.app.model.ShoppingItem;
import com.fridgeguard.app.session.SessionManager;

import java.math.BigDecimal;

public class ShoppingFormFragment extends Fragment {

    private ShoppingDAO shoppingDAO;
    private SessionManager sessionManager;

    private EditText nameInput;
    private EditText quantityInput;
    private EditText unitInput;
    private Spinner categoryInput;

    private TextView title;
    private TextView errorText;

    private View saveButton;
    private View deleteButton;

    private long userId;
    private long itemId = -1;

    private ShoppingItem editingItem;

    private final String[] categories = {
            "COOL",
            "FREEZER",
            "MEDICINE",
            "DRY"
    };

    private final String[] categoryLabels = {
            "Ngăn mát",
            "Ngăn đông",
            "Tủ thuốc",
            "Đồ khô"
    };

    public static ShoppingFormFragment newInstance(
            long itemId) {

        ShoppingFormFragment fragment =
                new ShoppingFormFragment();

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
                R.layout.fragment_shopping_form,
                container,
                false
        );
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        shoppingDAO = new ShoppingDAO(requireContext());

        sessionManager =
                new SessionManager(requireContext());

        userId = sessionManager.getCurrentUserId();

        if (getArguments() != null) {

            itemId = getArguments().getLong(
                    "item_id", -1
            );
        }

        title =
                view.findViewById(R.id.rsShoppingFormTitle);

        nameInput =
                view.findViewById(R.id.rsShoppingNameInput);

        quantityInput =
                view.findViewById(R.id.rsShoppingQuantityInput);

        unitInput =
                view.findViewById(R.id.rsShoppingUnitInput);

        categoryInput =
                view.findViewById(R.id.rsShoppingCategoryInput);

        errorText =
                view.findViewById(R.id.rsShoppingFormError);

        saveButton =
                view.findViewById(R.id.rsSaveShoppingItem);

        deleteButton =
                view.findViewById(R.id.rsDeleteShoppingItem);

        setupCategories();

        saveButton.setOnClickListener(
                v -> saveItem()
        );

        deleteButton.setOnClickListener(
                v -> confirmDelete()
        );

        if (userId <= 0) {

            showError("Phiên đăng nhập không hợp lệ");

            saveButton.setEnabled(false);

            return;
        }

        if (itemId > 0) {

            loadEditingItem();
        }
    }

    private void setupCategories() {

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        requireContext(),
                        android.R.layout.simple_spinner_item,
                        categoryLabels
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        categoryInput.setAdapter(adapter);
    }

    private void loadEditingItem() {

        try {

            for (ShoppingItem item :
                    shoppingDAO.getAll(userId)) {

                if (item.getId() == itemId) {

                    editingItem = item;
                    break;
                }
            }

            if (editingItem == null) {

                showError("Không tìm thấy món cần mua");

                saveButton.setEnabled(false);

                return;
            }

            title.setText("Chỉnh sửa món cần mua");

            nameInput.setText(editingItem.getName());

            quantityInput.setText(
                    formatQuantity(
                            editingItem.getQuantity()
                    )
            );

            unitInput.setText(editingItem.getUnit());

            for (int i = 0; i < categories.length; i++) {

                if (categories[i].equals(
                        editingItem.getCategory())) {

                    categoryInput.setSelection(i);
                    break;
                }
            }

            deleteButton.setVisibility(View.VISIBLE);

        } catch (Exception e) {

            showError("Không thể tải dữ liệu");

            saveButton.setEnabled(false);
        }
    }

    private void saveItem() {

        errorText.setVisibility(View.GONE);

        if (userId <= 0
                || userId != sessionManager.getCurrentUserId()) {

            showError("Phiên đăng nhập không hợp lệ");
            return;
        }

        String name =
                nameInput.getText().toString().trim();

        String unit =
                unitInput.getText().toString().trim();

        if (name.isEmpty()) {

            nameInput.setError("Vui lòng nhập tên thực phẩm");

            nameInput.requestFocus();

            return;
        }

        double quantity;

        try {

            quantity = Double.parseDouble(
                    quantityInput.getText().toString()
                            .trim().replace(',', '.')
            );

        } catch (NumberFormatException e) {

            quantityInput.setError("Số lượng không hợp lệ");

            quantityInput.requestFocus();

            return;
        }

        if (!Double.isFinite(quantity)
                || quantity <= 0) {

            quantityInput.setError(
                    "Số lượng phải lớn hơn 0"
            );

            quantityInput.requestFocus();

            return;
        }

        if (unit.isEmpty()) {

            unitInput.setError("Vui lòng nhập đơn vị");

            unitInput.requestFocus();

            return;
        }

        int position =
                categoryInput.getSelectedItemPosition();

        if (position < 0
                || position >= categories.length) {

            showError("Vui lòng chọn ngăn bảo quản");
            return;
        }

        String category = categories[position];

        saveButton.setEnabled(false);

        try {

            if (itemId > 0) {

                if (editingItem == null) {

                    throw new IllegalStateException(
                            "Không tìm thấy món cần mua"
                    );
                }

                ShoppingItem updated =
                        new ShoppingItem();

                updated.setId(itemId);

                updated.setUserId(userId);

                updated.setIngredientId(
                        name.equalsIgnoreCase(
                                editingItem.getName()
                        )
                                ? editingItem.getIngredientId()
                                : ""
                );

                updated.setName(name);

                updated.setQuantity(quantity);

                updated.setUnit(unit);

                updated.setCategory(category);

                if (!shoppingDAO.update(updated)) {

                    throw new IllegalStateException(
                            "Cập nhật thất bại"
                    );
                }

            } else {

                ShoppingItem item =
                        new ShoppingItem();

                item.setUserId(userId);

                item.setIngredientId("");

                item.setName(name);

                item.setQuantity(quantity);

                item.setUnit(unit);

                item.setCategory(category);

                if (shoppingDAO.insert(item) <= 0) {

                    throw new IllegalStateException(
                            "Thêm món thất bại"
                    );
                }
            }

            Toast.makeText(
                    requireContext(),
                    "Đã lưu vào danh sách đi chợ",
                    Toast.LENGTH_SHORT
            ).show();

            getParentFragmentManager().popBackStack();

        } catch (Exception e) {

            showError("Không thể lưu thực phẩm");

            saveButton.setEnabled(true);
        }
    }

    private void confirmDelete() {

        if (editingItem == null) {
            return;
        }

        new AlertDialog.Builder(requireContext())
                .setTitle("Xóa món cần mua?")
                .setMessage(
                        "Bạn có muốn xóa "
                                + editingItem.getName()
                                + " khỏi danh sách đi chợ không?"
                )
                .setNegativeButton("Hủy", null)
                .setPositiveButton(
                        "Xóa",
                        (dialog, which) -> deleteItem()
                )
                .show();
    }

    private void deleteItem() {

        if (userId <= 0
                || userId != sessionManager.getCurrentUserId()) {

            showError("Phiên đăng nhập không hợp lệ");
            return;
        }

        try {

            int deleted = FridgeDBHelper
                    .getInstance(requireContext())
                    .getWritableDatabase()
                    .delete(
                            "shopping_items",
                            "id = ? AND user_id = ?",
                            new String[]{
                                    String.valueOf(itemId),
                                    String.valueOf(userId)
                            }
                    );

            if (deleted != 1) {

                throw new IllegalStateException(
                        "Xóa thất bại"
                );
            }

            Toast.makeText(
                    requireContext(),
                    "Đã xóa món cần mua",
                    Toast.LENGTH_SHORT
            ).show();

            getParentFragmentManager().popBackStack();

        } catch (Exception e) {

            showError("Không thể xóa thực phẩm");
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
