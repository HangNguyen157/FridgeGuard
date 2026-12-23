
package com.fridgeguard.app.model;

public class Ingredient {

    private final String ingredientId;
    private final String name;
    private final double quantity;
    private final String unit;

    public Ingredient(String ingredientId,
                      String name,
                      double quantity,
                      String unit) {
        this.ingredientId = ingredientId;
        this.name = name;
        this.quantity = quantity;
        this.unit = unit;
    }

    public String getIngredientId() {
        return ingredientId;
    }

    public String getName() {
        return name;
    }

    public double getQuantity() {
        return quantity;
    }

    public String getUnit() {
        return unit;
    }
}
