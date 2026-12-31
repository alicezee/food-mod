package com.alicezee.foodmod.registry;

import com.alicezee.foodmod.FoodMod;
import com.alicezee.foodmod.item.DrinkItem;
import com.alicezee.foodmod.item.NutritionItem;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FoodMod.MODID);

    public static final DeferredItem<Item> FLOUR = ingredient("flour");
    public static final DeferredItem<Item> BUTTER = ingredient("butter");
    public static final DeferredItem<Item> CHEESE = edible("cheese", 3, 1.2f);
    public static final DeferredItem<Item> SALT = ingredient("salt");
    public static final DeferredItem<Item> BLACK_PEPPER = ingredient("black_pepper");
    public static final DeferredItem<Item> CINNAMON = ingredient("cinnamon");
    public static final DeferredItem<Item> CINNAMON_BARK = ingredient("cinnamon_bark");
    public static final DeferredItem<Item> OIL = ingredient("oil");
    public static final DeferredItem<Item> RICE = ingredient("rice");
    public static final DeferredItem<Item> RICE_PANICLE = ingredient("rice_panicle");
    public static final DeferredItem<Item> COFFEE_BEANS = ingredient("coffee_beans");
    public static final DeferredItem<Item> ROASTED_COFFEE_BEANS = ingredient("roasted_coffee_beans");
    public static final DeferredItem<Item> GROUND_COFFEE = ingredient("ground_coffee");
    public static final DeferredItem<Item> ROASTED_COCOA = ingredient("roasted_cocoa");
    public static final DeferredItem<Item> TEA_LEAVES = ingredient("tea_leaves");
    public static final DeferredItem<Item> DRIED_TEA = ingredient("dried_tea");
    public static final DeferredItem<Item> MATCHA_POWDER = ingredient("matcha_powder");
    public static final DeferredItem<Item> DRIED_GARLIC = ingredient("dried_garlic");
    public static final DeferredItem<Item> GARLIC_POWDER = ingredient("garlic_powder");
    public static final DeferredItem<Item> CHILI_FLAKES = ingredient("chili_flakes");
    public static final DeferredItem<Item> PEPPERCORN = ingredient("peppercorn");
    public static final DeferredItem<Item> ICE_CUBES = ingredient("ice_cubes");
    public static final DeferredItem<Item> CO2_CARTRIDGE = ingredient("co2_cartridge");
    public static final DeferredItem<Item> CHARCOAL_FILTER_CARTRIDGE = ingredient("charcoal_filter_cartridge");
    public static final DeferredItem<Item> LEMON = ingredient("lemon");
    public static final DeferredItem<Item> VANILLA_POD = ingredient("vanilla_pod");

    public static final DeferredItem<Item> JALAPENO = edible("jalapeno", 1, 0.6f);
    public static final DeferredItem<Item> ORANGE = edible("orange", 2, 0.4f);
    public static final DeferredItem<Item> TOMATO = edible("tomato", 2, 0.5f);
    public static final DeferredItem<Item> LETTUCE = edible("lettuce", 2, 0.0f);
    public static final DeferredItem<Item> GARLIC = edible("garlic", 1, 0.2f);
    public static final DeferredItem<Item> ONION = edible("onion", 2, 0.4f);
    public static final DeferredItem<Item> SOYBEANS = edible("soybeans", 3, 0.6f);
    public static final DeferredItem<Item> STRAWBERRY = edible("strawberry", 1, 0.3f);
    public static final DeferredItem<Item> MINT = edible("mint", 1, 0.2f);
    public static final DeferredItem<Item> BASIL = edible("basil", 1, 0.2f);
    public static final DeferredItem<Item> OATS = edible("oats", 2, 0.4f);

    public static final DeferredItem<Item> JALAPENO_SEEDS = seed("jalapeno_seeds", () -> ModBlocks.JALAPENO_CROP.get());
    public static final DeferredItem<Item> COFFEE_SEEDS = seed("coffee_seeds", () -> ModBlocks.COFFEE_CROP.get());
    public static final DeferredItem<Item> TOMATO_SEEDS = seed("tomato_seeds", () -> ModBlocks.TOMATO_CROP.get());
    public static final DeferredItem<Item> LETTUCE_SEEDS = seed("lettuce_seeds", () -> ModBlocks.LETTUCE_CROP.get());
    public static final DeferredItem<Item> GARLIC_CLOVE = seed("garlic_clove", () -> ModBlocks.GARLIC_CROP.get());
    public static final DeferredItem<Item> ONION_SEEDS = seed("onion_seeds", () -> ModBlocks.ONION_CROP.get());
    public static final DeferredItem<Item> SOYBEAN_SEEDS = seed("soybean_seeds", () -> ModBlocks.SOYBEAN_CROP.get());
    public static final DeferredItem<Item> OAT_SEEDS = seed("oat_seeds", () -> ModBlocks.OAT_CROP.get());
    public static final DeferredItem<Item> RICE_SEEDS = seed("rice_seeds", () -> ModBlocks.RICE_CROP.get());
    public static final DeferredItem<Item> BASIL_SEEDS = seed("basil_seeds", () -> ModBlocks.BASIL_CROP.get());
    public static final DeferredItem<Item> PEPPERCORN_BUSH_ITEM = seed("peppercorn_bush", () -> ModBlocks.PEPPERCORN_BUSH.get());

    public static final DeferredItem<DrinkItem> DIRTY_WATER_BOTTLE = ITEMS.register("dirty_water_bottle",
            () -> new DrinkItem(new Item.Properties().stacksTo(16).craftRemainder(Items.GLASS_BOTTLE)
                    .food(new FoodProperties.Builder().alwaysEdible().nutrition(0).saturationModifier(0).build()), true));
    public static final DeferredItem<DrinkItem> CLEAN_WATER_BOTTLE = ITEMS.register("clean_water_bottle",
            () -> new DrinkItem(new Item.Properties().stacksTo(16).craftRemainder(Items.GLASS_BOTTLE)
                    .food(new FoodProperties.Builder().alwaysEdible().nutrition(0).saturationModifier(0).build()), false));
    public static final DeferredItem<DrinkItem> CARBONATED_WATER = ITEMS.register("carbonated_water",
            () -> new DrinkItem(new Item.Properties().stacksTo(16).craftRemainder(Items.GLASS_BOTTLE)
                    .food(new FoodProperties.Builder().alwaysEdible().nutrition(0).saturationModifier(0).build()), false));
    public static final DeferredItem<DrinkItem> BUTTERMILK_BOTTLE = ITEMS.register("buttermilk_bottle",
            () -> new DrinkItem(new Item.Properties().stacksTo(16).craftRemainder(Items.GLASS_BOTTLE)
                    .food(new FoodProperties.Builder().alwaysEdible().nutrition(2).saturationModifier(0.3f).build()), false));

    public static final DeferredItem<Item> SEA_WATER_BUCKET = ITEMS.register("sea_water_bucket",
            () -> new BucketItem(Fluids.WATER, new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final DeferredItem<Item> DIRTY_WATER_BUCKET = ITEMS.register("dirty_water_bucket",
            () -> new BucketItem(Fluids.WATER, new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));
    public static final DeferredItem<Item> CLEAN_WATER_BUCKET = ITEMS.register("clean_water_bucket",
            () -> new BucketItem(Fluids.WATER, new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));

    public static final DeferredItem<Item> ALLERGY_RELIEF_BASE = ITEMS.register("allergy_relief_base",
            () -> new Item(new Item.Properties().stacksTo(16)));
    public static final DeferredItem<Item> ALLERGY_RELIEF = ITEMS.register("allergy_relief",
            () -> new com.alicezee.foodmod.item.UsablePotionItem(new Item.Properties().stacksTo(16)
                    .food(new FoodProperties.Builder().alwaysEdible().nutrition(0).saturationModifier(0).build())));
    public static final DeferredItem<Item> ALLERGEN_POTION = ITEMS.register("allergen_potion",
            () -> new com.alicezee.foodmod.item.UsablePotionItem(new Item.Properties().stacksTo(16)
                    .food(new FoodProperties.Builder().alwaysEdible().nutrition(0).saturationModifier(0).build())));
    public static final DeferredItem<Item> ALLERGEN_SPLASH = ITEMS.register("allergen_splash",
            () -> new com.alicezee.foodmod.item.AreaAllergyItem(new Item.Properties().stacksTo(16), false));
    public static final DeferredItem<Item> ALLERGEN_LINGERING = ITEMS.register("allergen_lingering",
            () -> new com.alicezee.foodmod.item.AreaAllergyItem(new Item.Properties().stacksTo(16), true));

    public static final DeferredItem<BlockItem> WATER_FILTER = blockItem("water_filter", () -> ModBlocks.WATER_FILTER.get());
    public static final DeferredItem<BlockItem> SAND_GRAVEL_COLUMN = blockItem("sand_gravel_column", () -> ModBlocks.SAND_GRAVEL_COLUMN.get());
    public static final DeferredItem<BlockItem> PURIFIER_TANK = blockItem("purifier_tank", () -> ModBlocks.PURIFIER_TANK.get());
    public static final DeferredItem<BlockItem> MILLSTONE = blockItem("millstone", () -> ModBlocks.MILLSTONE.get());
    public static final DeferredItem<BlockItem> COFFEE_GRINDER = blockItem("coffee_grinder", () -> ModBlocks.COFFEE_GRINDER.get());
    public static final DeferredItem<BlockItem> ROASTER = blockItem("roaster", () -> ModBlocks.ROASTER.get());
    public static final DeferredItem<BlockItem> SALT_EVAPORATOR = blockItem("salt_evaporator", () -> ModBlocks.SALT_EVAPORATOR.get());
    public static final DeferredItem<BlockItem> CARBONATOR = blockItem("carbonator", () -> ModBlocks.CARBONATOR.get());
    public static final DeferredItem<BlockItem> BUTTER_CHURN = blockItem("butter_churn", () -> ModBlocks.BUTTER_CHURN.get());
    public static final DeferredItem<BlockItem> CHEESE_PRESS = blockItem("cheese_press", () -> ModBlocks.CHEESE_PRESS.get());
    public static final DeferredItem<BlockItem> DRYING_RACK = blockItem("drying_rack", () -> ModBlocks.DRYING_RACK.get());
    public static final DeferredItem<BlockItem> ICE_BOX = blockItem("ice_box", () -> ModBlocks.ICE_BOX.get());

    public static final DeferredItem<BlockItem> LEMON_SAPLING = blockItem("lemon_sapling", () -> ModBlocks.LEMON_SAPLING.get());
    public static final DeferredItem<BlockItem> ORANGE_SAPLING = blockItem("orange_sapling", () -> ModBlocks.ORANGE_SAPLING.get());
    public static final DeferredItem<BlockItem> CINNAMON_SAPLING = blockItem("cinnamon_sapling", () -> ModBlocks.CINNAMON_SAPLING.get());
    public static final DeferredItem<BlockItem> WILD_PEPPER_BUSH = blockItem("wild_pepper_bush", () -> ModBlocks.WILD_PEPPER_BUSH.get());
    public static final DeferredItem<BlockItem> TEA_BUSH = blockItem("tea_bush", () -> ModBlocks.TEA_BUSH.get());
    public static final DeferredItem<BlockItem> STRAWBERRY_BUSH = blockItem("strawberry_bush", () -> ModBlocks.STRAWBERRY_BUSH.get());
    public static final DeferredItem<BlockItem> MINT_PLANT = blockItem("mint_plant", () -> ModBlocks.MINT_PLANT.get());
    public static final DeferredItem<BlockItem> VANILLA_ORCHID = blockItem("vanilla_orchid", () -> ModBlocks.VANILLA_ORCHID.get());

    private ModItems() {}

    private static DeferredItem<Item> ingredient(String name) {
        return ITEMS.register(name, () -> new NutritionItem(new Item.Properties()));
    }

    private static DeferredItem<Item> edible(String name, int nutrition, float saturation) {
        return ITEMS.register(name, () -> new NutritionItem(new Item.Properties()
                .food(new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation).build())));
    }

    private static DeferredItem<Item> seed(String name, java.util.function.Supplier<net.minecraft.world.level.block.Block> block) {
        return ITEMS.register(name, () -> new ItemNameBlockItem(block.get(), new Item.Properties()));
    }

    private static DeferredItem<BlockItem> blockItem(String name, java.util.function.Supplier<net.minecraft.world.level.block.Block> block) {
        return ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }
}
