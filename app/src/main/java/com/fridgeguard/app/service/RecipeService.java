
package com.fridgeguard.app.service;

import android.content.Context;

import com.fridgeguard.app.database.dao.ProductDAO;
import com.fridgeguard.app.model.Ingredient;
import com.fridgeguard.app.model.Product;
import com.fridgeguard.app.model.Recipe;
import com.fridgeguard.app.model.RecipeMatch;
import com.fridgeguard.app.session.SessionManager;
import com.fridgeguard.app.utils.DateUtils;

import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONException;

import java.io.InputStream;
import java.io.IOException;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class RecipeService {

    private final Context context;
    private final ProductDAO productDAO;
    private final SessionManager sessionManager;

    public RecipeService(Context context) {
        this.context = context.getApplicationContext();
        this.productDAO = new ProductDAO(context);
        this.sessionManager = new SessionManager(context);
    }

    public List<Recipe> loadRecipes()
            throws IOException, JSONException {

        List<Recipe> recipes = new ArrayList<>();
        JSONArray recipeArray =
                new JSONArray(readJsonFile());

        for (int i = 0; i < recipeArray.length(); i++) {

            JSONObject item = recipeArray.getJSONObject(i);

            List<Ingredient> ingredients = new ArrayList<>();

            JSONArray ingredientArray =
                    item.getJSONArray("ingredients");

            for (int j = 0; j < ingredientArray.length(); j++) {

                JSONObject ingredient =
                        ingredientArray.getJSONObject(j);

                ingredients.add(new Ingredient(
                        ingredient.getString("ingredient_id"),
                        ingredient.getString("name"),
                        ingredient.getDouble("quantity"),
                        ingredient.getString("unit")
                ));
            }

            List<String> steps = new ArrayList<>();

            JSONArray stepArray = item.getJSONArray("steps");

            for (int j = 0; j < stepArray.length(); j++) {
                steps.add(stepArray.getString(j));
            }

            recipes.add(new Recipe(
                    item.getString("recipe_id"),
                    item.getString("name"),
                    item.getInt("servings"),
                    item.getInt("minutes"),
                    ingredients,
                    steps
            ));
        }

        return recipes;
    }

    private String readJsonFile() throws IOException {

        try (InputStream inputStream =
                     context.getAssets().open("recipes.json");

             ByteArrayOutputStream outputStream =
                     new ByteArrayOutputStream()) {

            byte[] buffer = new byte[4096];
            int length;

            while ((length = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, length);
            }

            return new String(
                    outputStream.toByteArray(),
                    StandardCharsets.UTF_8
            );
        }
    }

    private static String normalizeText(String text) {

        if (text == null) {
            return "";
        }

        String result = Normalizer.normalize(
                text, Normalizer.Form.NFD
        );

        return result
                .replaceAll("\\p{M}+", "")
                .toLowerCase(Locale.ROOT)
                .replace('đ', 'd')
                .trim()
                .replaceAll("\\s+", " ");
    }

    public static String normalizeUnit(String unit) {

        String value = normalizeText(unit);

        switch (value) {
            case "kg":
                return "g";

            case "l":
                return "ml";

            default:
                return value;
        }
    }

    private static double unitFactor(String unit) {

        String value = normalizeText(unit);

        if ("kg".equals(value) || "l".equals(value)) {
            return 1000;
        }

        return 1;
    }

    public static double convertQuantity(
            double quantity,
            String fromUnit,
            String toUnit) {

        String from = normalizeUnit(fromUnit);
        String to = normalizeUnit(toUnit);

        if (from.isEmpty() || !from.equals(to)) {
            throw new IllegalArgumentException(
                    "Đơn vị không tương thích"
            );
        }

        return quantity * unitFactor(fromUnit)
                / unitFactor(toUnit);
    }

    public static boolean matchesIngredient(
            Ingredient ingredient,
            Product product) {

        String productId = product.getIngredientId();

        if (productId != null
                && !productId.trim().isEmpty()) {

            return productId.trim().equalsIgnoreCase(
                    ingredient.getIngredientId()
            );
        }

        String ingredientName =
                normalizeText(ingredient.getName());

        return !ingredientName.isEmpty()
                && ingredientName.equals(
                normalizeText(product.getName())
        );
    }

    public RecipeMatch matchRecipe(
            Recipe recipe,
            List<Product> products) {

        List<RecipeMatch.IngredientMatch> matches =
                new ArrayList<>();

        for (Ingredient ingredient : recipe.getIngredients()) {

            double availableQuantity = 0;
            boolean expiringSoon = false;

            for (Product product : products) {

                if (!Product.ACTIVE.equals(product.getStatus())
                        || Product.MEDICINE.equals(product.getCategory())
                        || product.getQuantity() <= 0
                        || !Double.isFinite(product.getQuantity())) {

                    continue;
                }

                long daysLeft =
                        DateUtils.daysLeft(product.getExpireDate());

                if (daysLeft < 0) {
                    continue;
                }

                if (!matchesIngredient(ingredient, product)) {
                    continue;
                }

                if (!normalizeUnit(ingredient.getUnit()).equals(
                        normalizeUnit(product.getUnit()))) {

                    continue;
                }

                double quantity = convertQuantity(
                        product.getQuantity(),
                        product.getUnit(),
                        ingredient.getUnit()
                );

                availableQuantity += quantity;

                if (daysLeft <= 3) {
                    expiringSoon = true;
                }
            }

            matches.add(
                    new RecipeMatch.IngredientMatch(
                            ingredient,
                            availableQuantity,
                            expiringSoon
                    )
            );
        }

        return new RecipeMatch(recipe, matches);
    }

    public List<RecipeMatch> getSuggestions()
            throws IOException, JSONException {

        long userId = sessionManager.getCurrentUserId();

        if (userId <= 0) {
            throw new IllegalStateException(
                    "Người dùng chưa đăng nhập"
            );
        }

        return getSuggestions(userId);
    }

    public List<RecipeMatch> getSuggestions(long userId)
            throws IOException, JSONException {

        if (userId <= 0) {
            throw new IllegalArgumentException(
                    "User ID không hợp lệ"
            );
        }

        List<Product> products =
                productDAO.getAvailableIngredients(userId);

        List<Recipe> recipes = loadRecipes();

        List<RecipeMatch> result = new ArrayList<>();

        for (Recipe recipe : recipes) {
            result.add(matchRecipe(recipe, products));
        }

        result.sort((a, b) -> {

            if (a.isEnough() != b.isEnough()) {
                return a.isEnough() ? -1 : 1;
            }

            int expiryCompare = Integer.compare(
                    b.getExpiringCount(),
                    a.getExpiringCount()
            );

            if (expiryCompare != 0) {
                return expiryCompare;
            }

            int missingCompare = Integer.compare(
                    a.getMissingCount(),
                    b.getMissingCount()
            );

            if (missingCompare != 0) {
                return missingCompare;
            }

            return a.getRecipe().getName()
                    .compareToIgnoreCase(
                            b.getRecipe().getName()
                    );
        });

        return result;
    }

    public RecipeMatch randomRecipe(
            List<RecipeMatch> suggestions) {

        if (suggestions == null || suggestions.isEmpty()) {
            return null;
        }

        List<RecipeMatch> candidates = new ArrayList<>();
        int maxExpiring = -1;

        for (RecipeMatch item : suggestions) {

            if (!item.isEnough()) {
                continue;
            }

            int expiring = item.getExpiringCount();

            if (expiring > maxExpiring) {

                candidates.clear();
                candidates.add(item);
                maxExpiring = expiring;

            } else if (expiring == maxExpiring) {

                candidates.add(item);
            }
        }

        if (!candidates.isEmpty()) {

            Random random = new Random();

            return candidates.get(
                    random.nextInt(candidates.size())
            );
        }

        RecipeMatch best = null;

        for (RecipeMatch item : suggestions) {

            if (best == null
                    || item.getMissingCount()
                    < best.getMissingCount()
                    || (item.getMissingCount()
                    == best.getMissingCount()
                    && item.getExpiringCount()
                    > best.getExpiringCount())) {

                best = item;
            }
        }

        return best;
    }
}
