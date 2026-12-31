package com.alicezee.foodmod.nutrition;

import com.alicezee.foodmod.FoodMod;
import com.alicezee.foodmod.registry.ModItems;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.core.component.DataComponents;

import java.util.HashMap;
import java.util.Map;

public final class NutritionRegistry {
    private static final Map<Item, Nutrition> VALUES = new HashMap<>();
    private static boolean vanillaReady;

    private NutritionRegistry() {}

    public static Nutrition get(ItemStack stack) {
        ensureVanilla();
        if (stack.isEmpty()) {
            return Nutrition.EMPTY;
        }
        if (stack.is(Items.POTION) || stack.is(Items.GLASS_BOTTLE)) {
            PotionContents contents = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
            if (contents.is(Potions.WATER) || stack.is(Items.POTION) && contents.is(Potions.WATER)) {
                return drink(0, 0, 0, 0, 0, 0, 500, 0);
            }
        }
        if (stack.is(ModItems.DIRTY_WATER_BOTTLE.get())) {
            return drink(0, 0, 0, 0, 0, 0, 500, 0);
        }
        if (stack.is(ModItems.CLEAN_WATER_BOTTLE.get())) {
            return drink(0, 0, 0, 0, 0, 0, 500, 0);
        }
        return VALUES.getOrDefault(stack.getItem(), Nutrition.EMPTY);
    }

    public static void put(Item item, Nutrition nutrition) {
        VALUES.put(item, nutrition);
    }

    public static void registerModItems() {
        put(ModItems.FLOUR.get(), Nutrition.food(455, 95.4f, 12.9f, 1.2f, 0.3f, 3.4f).withAllergens(Allergen.WHEAT).edible(false));
        put(ModItems.BUTTER.get(), Nutrition.food(101.8f, 0, 0.1f, 11.5f, 0, 0).withAllergens(Allergen.MILK).edible(false));
        put(ModItems.CHEESE.get(), Nutrition.food(112.8f, 0.9f, 6.4f, 9.3f, 0.1f, 0).withAllergens(Allergen.MILK));
        put(ModItems.SALT.get(), Nutrition.food(0, 0, 0, 0, 0, 0).edible(false));
        put(ModItems.BLACK_PEPPER.get(), Nutrition.food(5.8f, 1.5f, 0.2f, 0.1f, 0, 0.6f).edible(false));
        put(ModItems.CINNAMON.get(), Nutrition.food(6.4f, 2.1f, 0.1f, 0, 0.1f, 1.4f).edible(false));
        put(ModItems.CINNAMON_BARK.get(), Nutrition.food(6.4f, 2.1f, 0.1f, 0, 0.1f, 1.4f).edible(false));
        // Raw jalapeno is heat 1, the same +1 as one pepper. Heat 2+ is a spicy meal.
        put(ModItems.JALAPENO.get(), Nutrition.food(4.1f, 0.9f, 0.1f, 0.1f, 0.6f, 0.4f).heat(1));
        put(ModItems.LEMON.get(), Nutrition.food(16.8f, 5.4f, 0.6f, 0.2f, 1.4f, 1.6f).edible(false));
        put(ModItems.ORANGE.get(), Nutrition.food(61.6f, 15.4f, 1.2f, 0.2f, 12.2f, 3.1f));
        put(ModItems.TOMATO.get(), Nutrition.food(22.1f, 4.8f, 1.1f, 0.2f, 3.2f, 1.5f));
        put(ModItems.LETTUCE.get(), Nutrition.food(5.4f, 1.0f, 0.5f, 0.1f, 0.3f, 0.5f));
        put(ModItems.GARLIC.get(), Nutrition.food(4.5f, 1.0f, 0.2f, 0, 0, 0.1f));
        put(ModItems.ONION.get(), Nutrition.food(44, 10.3f, 1.2f, 0.1f, 4.7f, 1.9f));
        put(ModItems.SOYBEANS.get(), Nutrition.food(829.6f, 56.1f, 67.9f, 37.1f, 13.6f, 17.3f).withAllergens(Allergen.SOY));
        put(ModItems.STRAWBERRY.get(), Nutrition.food(3.8f, 0.9f, 0.1f, 0, 0.6f, 0.2f));
        put(ModItems.MINT.get(), Nutrition.food(5, 1, 0.4f, 0.1f, 0, 0.8f));
        put(ModItems.BASIL.get(), Nutrition.food(1.2f, 0.1f, 0.2f, 0, 0, 0.1f));
        // USDA Branded 2031308 "VANILLA BEANS": 2 pods about 3 g, so 1 pod = 1.5 g.
        // Per 100 g: 333 kcal, 33.33 carb, 0 protein, 0 fat, 33.33 sugar, 33.3 fiber.
        put(ModItems.VANILLA_POD.get(), scale(333f, 33.33f, 0f, 0f, 33.33f, 33.3f, 1.5f).edible(false));
        put(ModItems.OATS.get(), Nutrition.food(606.8f, 103.4f, 26.3f, 10.8f, 0, 16.5f));
        put(ModItems.RICE_PANICLE.get(), Nutrition.food(675.2f, 147.9f, 13.2f, 1.2f, 0.2f, 2.4f).edible(false));
        put(ModItems.RICE.get(), Nutrition.food(675.2f, 147.9f, 13.2f, 1.2f, 0.2f, 2.4f).edible(false));
        // No USDA entry for green or roasted whole coffee beans with usable macros.
        // Whole-bean labels such as FDC 2560101 report 0. Estimate both from ground coffee FDC 2088673.
        // Item weight uses that whole-bean household portion: 2 tbsp = 28.3 g (FDC 2560101).
        put(ModItems.COFFEE_BEANS.get(), groundCoffee(28.3f));
        put(ModItems.ROASTED_COFFEE_BEANS.get(), groundCoffee(28.3f));
        // USDA Branded 2088673 "PURE BRAZILIAN GROUND COFFEE", serving 5 g.
        // Per 100 g: 500 kcal, 60 carb, 20 protein, 20 fat, 10 sugar, 40 fiber. Caffeine not listed.
        put(ModItems.GROUND_COFFEE.get(), groundCoffee(5.0f));
        // USDA Branded 2641433 "LOOSE LEAF PREMIUM BLACK TEA", 1 tsp = 2 g. Label macros are 0; fiber and sugar not listed.
        put(ModItems.TEA_LEAVES.get(), Nutrition.food(0, 0, 0, 0, 0, 0).edible(false));
        // No separate USDA dried-tea entry. Estimated from the same dry leaf, FDC 2641433, 2 g.
        put(ModItems.DRIED_TEA.get(), Nutrition.food(0, 0, 0, 0, 0, 0).edible(false));
        // Matcha plain: USDA Branded 2329810, 1 tsp = 2 g. Per 100 g: 250 kcal, 50 carb, 50 protein, 0 fat, 0 sugar, 0 fiber.
        // USDA lists no matcha caffeine. Locked prepared-matcha caffeine stays 70 mg.
        put(ModItems.MATCHA_POWDER.get(), scale(250f, 50f, 50f, 0f, 0f, 0f, 2.0f).drink(0, 70).edible(false));
        put(ModItems.DRIED_GARLIC.get(), Nutrition.food(10.3f, 2.3f, 0.5f, 0, 0.1f, 0.3f).edible(false));
        put(ModItems.GARLIC_POWDER.get(), Nutrition.food(10.3f, 2.3f, 0.5f, 0, 0.1f, 0.3f).edible(false));
        put(ModItems.CHILI_FLAKES.get(), Nutrition.food(7.6f, 1.3f, 0.4f, 0.4f, 0.2f, 0.9f).heat(1).edible(false));
        put(ModItems.OIL.get(), Nutrition.food(119.4f, 0, 0, 13.5f, 0, 0).edible(false));
        put(ModItems.BUTTERMILK_BOTTLE.get(), drink(137.2f, 13, 10, 4.9f, 13, 0, 245, 0).withAllergens(Allergen.MILK));
        put(ModItems.CARBONATED_WATER.get(), drink(0, 0, 0, 0, 0, 0, 500, 0));
        put(ModItems.ICE_CUBES.get(), Nutrition.food(0, 0, 0, 0, 0, 0).edible(false));
        put(ModItems.ROASTED_COCOA.get(), Nutrition.food(12.3f, 3.1f, 1.1f, 0.7f, 0.1f, 2).edible(false));
        put(ModItems.PEPPERCORN.get(), Nutrition.food(5.8f, 1.5f, 0.2f, 0.1f, 0, 0.6f).edible(false));
    }

    private static Nutrition groundCoffee(float grams) {
        return scale(500f, 60f, 20f, 20f, 10f, 40f, grams).edible(false);
    }

    private static Nutrition scale(float kcal, float carbs, float protein, float fat, float sugar, float fiber, float grams) {
        float s = grams / 100f;
        return Nutrition.food(kcal * s, carbs * s, protein * s, fat * s, sugar * s, fiber * s);
    }

    private static Nutrition drink(float kcal, float carbs, float protein, float fat, float sugar, float fiber, float hydration, float caffeine) {
        return new Nutrition(kcal, carbs, protein, fat, sugar, fiber, hydration, caffeine, 0, java.util.Set.of(), true);
    }

    private static void ensureVanilla() {
        if (vanillaReady) {
            return;
        }
        vanillaReady = true;
        put(Items.EGG, Nutrition.food(71.5f, 0.4f, 6.3f, 4.8f, 0.2f, 0).withAllergens(Allergen.EGG));
        put(Items.APPLE, Nutrition.food(94.6f, 25.1f, 0.5f, 0.3f, 18.9f, 4.4f));
        put(Items.SUGAR, Nutrition.food(16.3f, 4.2f, 0, 0, 4.2f, 0).edible(false));
        put(Items.MILK_BUCKET, drink(148.8f, 11.7f, 7.7f, 7.9f, 12.3f, 0, 244, 0).withAllergens(Allergen.MILK));
        put(Items.BREAD, Nutrition.food(77.1f, 14.3f, 2.6f, 1.0f, 1.6f, 0.8f).withAllergens(Allergen.WHEAT));
        put(Items.POTATO, Nutrition.food(164, 37.3f, 4.4f, 0.2f, 1.7f, 4.5f));
        put(Items.BAKED_POTATO, Nutrition.food(161, 36.6f, 4.3f, 0.2f, 2.0f, 3.8f));
        put(Items.WHEAT, Nutrition.food(37.0f, 8.2f, 1.5f, 0.3f, 0.1f, 1.3f).withAllergens(Allergen.WHEAT).edible(false));
        put(Items.PORKCHOP, Nutrition.food(231.7f, 0, 23.1f, 14.7f, 0, 0));
        put(Items.COOKED_PORKCHOP, Nutrition.food(281, 0, 30.0f, 16.9f, 0, 0));
        put(Items.CHICKEN, Nutrition.food(242.9f, 0, 21, 17, 0, 0));
        put(Items.COOKED_CHICKEN, Nutrition.food(270, 0, 33.4f, 14.0f, 0, 0));
        put(Items.BEEF, Nutrition.food(254, 0, 20.0f, 19.0f, 0, 0));
        put(Items.COOKED_BEEF, Nutrition.food(271, 0, 28.0f, 16.0f, 0, 0));
        put(Items.COD, Nutrition.food(82, 0, 17.8f, 0.7f, 0, 0).withAllergens(Allergen.FISH));
        put(Items.COOKED_COD, Nutrition.food(105, 0, 22.8f, 0.9f, 0, 0).withAllergens(Allergen.FISH));
        put(Items.SALMON, Nutrition.food(146, 0, 20.4f, 6.3f, 0, 0).withAllergens(Allergen.FISH));
        put(Items.COOKED_SALMON, Nutrition.food(206, 0, 22.1f, 12.3f, 0, 0).withAllergens(Allergen.FISH));
        put(Items.TROPICAL_FISH, Nutrition.food(82, 0, 17.8f, 0.7f, 0, 0).withAllergens(Allergen.FISH));
        put(Items.PUFFERFISH, Nutrition.food(82, 0, 17.8f, 0.7f, 0, 0).withAllergens(Allergen.FISH));
        put(Items.CARROT, Nutrition.food(25, 5.8f, 0.6f, 0.1f, 2.9f, 1.7f));
        put(Items.MELON_SLICE, Nutrition.food(30, 7.6f, 0.6f, 0.2f, 6.2f, 0.4f));
        put(Items.SWEET_BERRIES, Nutrition.food(29, 7.0f, 0.4f, 0.2f, 4.4f, 1.2f));
        put(Items.GLOW_BERRIES, Nutrition.food(29, 7.0f, 0.4f, 0.2f, 4.4f, 1.2f));
        put(Items.COOKIE, Nutrition.food(69.5f, 10, 1, 3, 4, 0).withAllergens(Allergen.WHEAT));
        put(Items.PUMPKIN_PIE, Nutrition.food(316, 41, 5, 14, 20, 2).withAllergens(Allergen.EGG, Allergen.WHEAT));
        put(Items.CAKE, Nutrition.food(262, 38, 3.5f, 10, 28, 0.6f).withAllergens(Allergen.MILK, Allergen.EGG, Allergen.WHEAT));
        put(Items.MUSHROOM_STEW, Nutrition.food(73, 10, 3, 2, 3, 2));
        put(Items.BEETROOT, Nutrition.food(43, 9.6f, 1.6f, 0.2f, 6.8f, 2.8f));
        put(Items.BEETROOT_SOUP, Nutrition.food(43, 9.6f, 1.6f, 0.2f, 6.8f, 2.8f));
        put(Items.DRIED_KELP, Nutrition.food(12, 2.5f, 0.5f, 0.2f, 0.2f, 0.4f));
        put(Items.ROTTEN_FLESH, Nutrition.food(80, 0, 8, 5, 0, 0));
        put(Items.SPIDER_EYE, Nutrition.food(20, 0, 3, 0.5f, 0, 0));
        put(Items.GOLDEN_APPLE, Nutrition.food(94.6f, 25.1f, 0.5f, 0.3f, 18.9f, 4.4f));
        put(Items.ENCHANTED_GOLDEN_APPLE, Nutrition.food(94.6f, 25.1f, 0.5f, 0.3f, 18.9f, 4.4f));
        put(Items.GOLDEN_CARROT, Nutrition.food(25, 5.8f, 0.6f, 0.1f, 2.9f, 1.7f));
        put(Items.HONEY_BOTTLE, drink(91.3f, 24.7f, 0.1f, 0, 24.6f, 0, 60, 0));
        put(Items.COCOA_BEANS, Nutrition.food(12.3f, 3.1f, 1.1f, 0.7f, 0.1f, 2).edible(false));
        put(Items.BROWN_MUSHROOM, Nutrition.food(4, 0.6f, 0.6f, 0.1f, 0.4f, 0.2f));
        put(Items.RED_MUSHROOM, Nutrition.food(4, 0.6f, 0.6f, 0.1f, 0.4f, 0.2f));
        put(Items.MUTTON, Nutrition.food(282, 0, 19.0f, 22.0f, 0, 0));
        put(Items.COOKED_MUTTON, Nutrition.food(312, 0, 27.0f, 21.0f, 0, 0));
        put(Items.RABBIT, Nutrition.food(136, 0, 20.0f, 5.5f, 0, 0));
        put(Items.COOKED_RABBIT, Nutrition.food(173, 0, 26.0f, 6.8f, 0, 0));
        put(Items.RABBIT_STEW, Nutrition.food(206, 14, 16, 8, 4, 2));
        FoodMod.LOGGER.debug("Registered vanilla nutrition for {} items", VALUES.size());
    }

    public static ResourceLocation id(Item item) {
        return BuiltInRegistries.ITEM.getKey(item);
    }
}
