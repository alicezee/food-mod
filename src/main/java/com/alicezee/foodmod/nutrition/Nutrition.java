package com.alicezee.foodmod.nutrition;

import java.util.EnumSet;
import java.util.Set;

public record Nutrition(
        float kcal,
        float carbs,
        float protein,
        float fat,
        float sugar,
        float fiber,
        float hydrationMl,
        float caffeineMg,
        int heat,
        Set<Allergen> allergens,
        boolean edible
) {
    public static final Nutrition EMPTY = new Nutrition(0, 0, 0, 0, 0, 0, 0, 0, 0, Set.of(), false);

    public static Nutrition food(float kcal, float carbs, float protein, float fat, float sugar, float fiber) {
        return new Nutrition(kcal, carbs, protein, fat, sugar, fiber, 0, 0, 0, Set.of(), true);
    }

    public Nutrition withAllergens(Allergen... values) {
        EnumSet<Allergen> set = EnumSet.noneOf(Allergen.class);
        set.addAll(allergens);
        for (Allergen value : values) {
            set.add(value);
        }
        return new Nutrition(kcal, carbs, protein, fat, sugar, fiber, hydrationMl, caffeineMg, heat, Set.copyOf(set), edible);
    }

    public Nutrition drink(float hydrationMl, float caffeineMg) {
        return new Nutrition(kcal, carbs, protein, fat, sugar, fiber, hydrationMl, caffeineMg, heat, allergens, true);
    }

    public Nutrition heat(int heat) {
        return new Nutrition(kcal, carbs, protein, fat, sugar, fiber, hydrationMl, caffeineMg, Math.min(5, heat), allergens, edible);
    }

    public Nutrition edible(boolean edible) {
        return new Nutrition(kcal, carbs, protein, fat, sugar, fiber, hydrationMl, caffeineMg, heat, allergens, edible);
    }
}
