
package com.fridgeguard.app.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RecipeMatch {

    private final Recipe recipe;
    private final List<IngredientMatch> ingredientMatches;

    public RecipeMatch(Recipe recipe,
                       List<IngredientMatch> ingredientMatches) {
        this.recipe = recipe;
        this.ingredientMatches = new ArrayList<>(ingredientMatches);
    }

    public Recipe getRecipe() {
        return recipe;
    }

    public List<IngredientMatch> getIngredientMatches() {
        return Collections.unmodifiableList(ingredientMatches);
    }

    public int getMissingCount() {
        int count = 0;

        for (IngredientMatch item : ingredientMatches) {
            if (item.getMissingQuantity() > 0) {
                count++;
            }
        }

        return count;
    }

    public boolean isEnough() {
        return getMissingCount() == 0;
    }

    public int getMatchedCount() {
        return ingredientMatches.size() - getMissingCount();
    }

    public int getExpiringCount() {
        int count = 0;

        for (IngredientMatch item : ingredientMatches) {
            if (item.isExpiringSoon()) {
                count++;
            }
        }

        return count;
    }

    public List<IngredientMatch> getMissingIngredients() {
        List<IngredientMatch> result = new ArrayList<>();

        for (IngredientMatch item : ingredientMatches) {
            if (item.getMissingQuantity() > 0) {
                result.add(item);
            }
        }

        return result;
    }

    public static class IngredientMatch {

        private final Ingredient ingredient;
        private final double availableQuantity;
        private final boolean expiringSoon;

        public IngredientMatch(Ingredient ingredient,
                               double availableQuantity,
                               boolean expiringSoon) {

            this.ingredient = ingredient;
            this.availableQuantity = availableQuantity;
            this.expiringSoon = expiringSoon;
        }

        public Ingredient getIngredient() {
            return ingredient;
        }

        public double getAvailableQuantity() {
            return availableQuantity;
        }

        public double getRequiredQuantity() {
            return ingredient.getQuantity();
        }

        public double getMissingQuantity() {
            double missing = getRequiredQuantity()
                    - availableQuantity;

            return missing > 0.000001 ? missing : 0;
        }

        public boolean isExpiringSoon() {
            return expiringSoon;
        }
    }
}
