
package com.fridgeguard.app.model;

import java.util.List;

public class Recipe {

    private final String recipeId;
    private final String name;
    private final int servings;
    private final int minutes;
    private final List<Ingredient> ingredients;
    private final List<String> steps;

    public Recipe(String recipeId,
                  String name,
                  int servings,
                  int minutes,
                  List<Ingredient> ingredients,
                  List<String> steps) {

        this.recipeId = recipeId;
        this.name = name;
        this.servings = servings;
        this.minutes = minutes;
        this.ingredients = ingredients;
        this.steps = steps;
    }

    public String getRecipeId() {
        return recipeId;
    }

    public String getName() {
        return name;
    }

    public int getServings() {
        return servings;
    }

    public int getMinutes() {
        return minutes;
    }

    public List<Ingredient> getIngredients() {
        return ingredients;
    }

    public List<String> getSteps() {
        return steps;
    }
}
