
package com.fridgeguard.app.ui.recipe;

import android.os.Bundle;
import android.database.sqlite.SQLiteDatabase;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.fridgeguard.app.R;
import com.fridgeguard.app.database.FridgeDBHelper;
import com.fridgeguard.app.database.dao.ShoppingDAO;
import com.fridgeguard.app.model.Ingredient;
import com.fridgeguard.app.model.Product;
import com.fridgeguard.app.model.RecipeMatch;
import com.fridgeguard.app.model.ShoppingItem;
import com.fridgeguard.app.service.RecipeService;
import com.fridgeguard.app.session.SessionManager;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AddMissingFragment extends Fragment {

    private RecipeService recipeService;
    private ShoppingDAO shoppingDAO;
    private SessionManager sessionManager;

    private LinearLayout ingredientList;
    private TextView emptyText;
    private View confirmButton;

    private String recipeId;
    private long userId;

    private final List<RecipeMatch.IngredientMatch> missing =
            new ArrayList<>();

    private final List<EditText> quantityInputs =
            new ArrayList<>();

    public static AddMissingFragment newInstance(
            String recipeId) {

        AddMissingFragment fragment =
                new AddMissingFragment();

        Bundle args = new Bundle();
        args.putString("recipe_id", recipeId);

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
                R.layout.fragment_add_missing,
                container,
                false
        );
    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {

        super.onViewCreated(view, savedInstanceState);

        recipeService = new RecipeService(requireContext());
        shoppingDAO = new ShoppingDAO(requireContext());
        sessionManager = new SessionManager(requireContext());

        userId = sessionManager.getCurrentUserId();

        if (getArguments() != null) {
            recipeId = getArguments().getString("recipe_id");
        }

        ingredientList =
                view.findViewById(R.id.rsMissingIngredientList);

        emptyText =
                view.findViewById(R.id.rsMissingEmpty);

        confirmButton =
                view.findViewById(R.id.rsConfirmAddMissing);

        confirmButton.setOnClickListener(v -> saveMissing());

        loadMissing();
    }

    private void loadMissing() {

        missing.clear();
        quantityInputs.clear();
        ingredientList.removeAllViews();

        try {

            for (RecipeMatch recipe :
                    recipeService.getSuggestions()) {

                if (!recipe.getRecipe().getRecipeId()
                        .equals(recipeId)) {

                    continue;
                }

                for (RecipeMatch.IngredientMatch match :
                        recipe.getIngredientMatches()) {

                    if (match.getMissingQuantity() > 0.000001) {
                        missing.add(match);
                    }
                }

                break;
            }

            for (RecipeMatch.IngredientMatch match : missing) {

                renderIngredient(match);
            }

            emptyText.setText(
                    "Không có nguyên liệu cần mua thêm."
            );

            emptyText.setVisibility(
                    missing.isEmpty()
                            ? View.VISIBLE
                            : View.GONE
            );

            confirmButton.setEnabled(!missing.isEmpty());

        } catch (Exception e) {

            missing.clear();
            quantityInputs.clear();
            ingredientList.removeAllViews();

            emptyText.setText(
                    "Không thể tải nguyên liệu"
            );

            emptyText.setVisibility(View.VISIBLE);

            confirmButton.setEnabled(false);
        }
    }

    private void renderIngredient(
            RecipeMatch.IngredientMatch match) {

        Ingredient ingredient = match.getIngredient();

        View item = getLayoutInflater().inflate(
                R.layout.item_missing_ingredient,
                ingredientList,
                false
        );

        TextView name =
                item.findViewById(R.id.rsMissingName);

        TextView amount =
                item.findViewById(R.id.rsMissingAmount);

        TextView unit =
                item.findViewById(R.id.rsMissingUnit);

        EditText input =
                item.findViewById(R.id.rsMissingQuantityInput);

        name.setText(ingredient.getName());

        amount.setText(
                "Thiếu "
                        + formatQuantity(
                        match.getMissingQuantity())
                        + " " + ingredient.getUnit()
        );

        unit.setText(ingredient.getUnit());

        input.setText(
                formatQuantity(match.getMissingQuantity())
        );

        quantityInputs.add(input);

        ingredientList.addView(item);
    }

    private void saveMissing() {

        if (missing.isEmpty()) {
            return;
        }

        if (userId <= 0
                || userId != sessionManager.getCurrentUserId()) {

            showMessage("Phiên đăng nhập không hợp lệ");
            return;
        }

        List<Double> amounts = new ArrayList<>();

        for (int i = 0; i < quantityInputs.size(); i++) {

            EditText input = quantityInputs.get(i);

            double quantity;

            try {

                quantity = Double.parseDouble(
                        input.getText().toString()
                                .trim().replace(',', '.')
                );

            } catch (NumberFormatException e) {

                input.setError("Số lượng không hợp lệ");
                input.requestFocus();
                return;
            }

            if (!Double.isFinite(quantity) || quantity <= 0) {

                input.setError("Số lượng phải lớn hơn 0");
                input.requestFocus();
                return;
            }

            double required =
                    missing.get(i).getMissingQuantity();

            if (quantity + 0.000001 < required) {

                input.setError(
                        "Số lượng tối thiểu: "
                                + formatQuantity(required)
                );

                input.requestFocus();
                return;
            }

            amounts.add(Math.max(quantity, required));
        }

        confirmButton.setEnabled(false);

        try {

            SQLiteDatabase db =
                    FridgeDBHelper.getInstance(
                            requireContext()
                    ).getWritableDatabase();

            db.beginTransaction();

            try {

                for (int i = 0; i < missing.size(); i++) {

                    Ingredient ingredient =
                            missing.get(i).getIngredient();

                    saveIngredient(
                            ingredient,
                            amounts.get(i)
                    );
                }

                db.setTransactionSuccessful();

            } finally {

                db.endTransaction();
            }

            showMessage(
                    "Đã thêm nguyên liệu vào danh sách đi chợ"
            );

            getParentFragmentManager().popBackStack();

        } catch (Exception e) {

            confirmButton.setEnabled(true);

            showMessage(
                    "Không thể lưu nguyên liệu: "
                            + e.getMessage()
            );
        }
    }

    private void saveIngredient(
            Ingredient ingredient,
            double quantity) {

        ShoppingItem existing = null;

        for (ShoppingItem item : shoppingDAO.getAll(userId)) {

            if (sameIngredient(ingredient, item)) {

                existing = item;
                break;
            }
        }

        if (existing != null) {

            double converted = convertQuantity(
                    quantity,
                    ingredient.getUnit(),
                    existing.getUnit()
            );

            existing.setQuantity(
                    Math.max(
                            existing.getQuantity(),
                            converted
                    )
            );

            existing.setIngredientId(
                    ingredient.getIngredientId()
            );

            if (!shoppingDAO.update(existing)) {

                throw new IllegalStateException(
                        "Cập nhật thất bại"
                );
            }

        } else {

            ShoppingItem item = new ShoppingItem();

            item.setUserId(userId);

            item.setIngredientId(
                    ingredient.getIngredientId()
            );

            item.setName(ingredient.getName());

            item.setCategory(
                    getCategory(ingredient.getIngredientId())
            );

            item.setQuantity(quantity);

            item.setUnit(ingredient.getUnit());

            if (shoppingDAO.insert(item) <= 0) {

                throw new IllegalStateException(
                        "Thêm nguyên liệu thất bại"
                );
            }
        }
    }

    private boolean sameIngredient(
            Ingredient ingredient,
            ShoppingItem item) {

        String id = item.getIngredientId();

        if (id != null && !id.trim().isEmpty()) {

            return id.equalsIgnoreCase(
                    ingredient.getIngredientId()
            );
        }

        return normalizeName(item.getName()).equals(
                normalizeName(ingredient.getName())
        );
    }

    private String normalizeName(String value) {

        if (value == null) {
            return "";
        }

        return Normalizer.normalize(
                        value,
                        Normalizer.Form.NFD
                )
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT)
                .replace('đ', 'd')
                .trim()
                .replaceAll("\\s+", " ");
    }

    private double convertQuantity(
            double quantity,
            String from,
            String to) {

        from = from.trim().toLowerCase(Locale.ROOT);
        to = to.trim().toLowerCase(Locale.ROOT);

        if (from.equals(to)) {
            return quantity;
        }

        if (from.equals("kg") && to.equals("g")) {
            return quantity * 1000;
        }

        if (from.equals("g") && to.equals("kg")) {
            return quantity / 1000;
        }

        if (from.equals("l") && to.equals("ml")) {
            return quantity * 1000;
        }

        if (from.equals("ml") && to.equals("l")) {
            return quantity / 1000;
        }

        throw new IllegalArgumentException(
                "Đơn vị nguyên liệu không tương thích"
        );
    }

    private String getCategory(String ingredientId) {

        if ("rice".equals(ingredientId)
                || "noodle".equals(ingredientId)) {

            return Product.DRY;
        }

        if ("chicken".equals(ingredientId)
                || "pork".equals(ingredientId)) {

            return Product.FREEZER;
        }

        return Product.COOL;
    }

    private String formatQuantity(double quantity) {

        return BigDecimal.valueOf(quantity)
                .stripTrailingZeros()
                .toPlainString();
    }

    private void showMessage(String message) {

        Toast.makeText(
                requireContext(),
                message,
                Toast.LENGTH_SHORT
        ).show();
    }
}
