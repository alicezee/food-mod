package com.alicezee.foodmod.datagen;

import com.alicezee.foodmod.FoodMod;
import com.alicezee.foodmod.registry.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Blocks;

import java.util.concurrent.CompletableFuture;

public class ModRecipesProvider extends RecipeProvider {
    public ModRecipesProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
        super(output, lookup);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.WATER_FILTER.get())
                .pattern("G G")
                .pattern("GSG")
                .pattern(" C ")
                .define('G', Items.GLASS_PANE)
                .define('S', Items.SAND)
                .define('C', Items.CHARCOAL)
                .unlockedBy("has_sand", has(Items.SAND))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MILLSTONE.get())
                .pattern(" F ")
                .pattern("SG ")
                .pattern("TTT")
                .define('F', Items.OAK_FENCE)
                .define('G', Items.GRINDSTONE)
                .define('S', Items.STICK)
                .define('T', Items.SMOOTH_STONE)
                .unlockedBy("has_grindstone", has(Items.GRINDSTONE))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.COFFEE_GRINDER.get())
                .pattern("I ")
                .pattern("G ")
                .pattern("PS")
                .define('I', Items.IRON_INGOT)
                .define('G', Items.GLASS)
                .define('P', Items.OAK_PLANKS)
                .define('S', Items.STICK)
                .unlockedBy("has_iron", has(Items.IRON_INGOT))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.ROASTER.get())
                .requires(Items.FURNACE)
                .requires(Items.IRON_INGOT).requires(Items.IRON_INGOT)
                .requires(Items.COPPER_INGOT)
                .unlockedBy("has_furnace", has(Items.FURNACE))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SALT_EVAPORATOR.get())
                .pattern("TTT")
                .pattern("TGT")
                .define('T', Items.TERRACOTTA)
                .define('G', Items.GLASS_PANE)
                .unlockedBy("has_terracotta", has(Items.TERRACOTTA))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CARBONATOR.get())
                .pattern("CIC")
                .pattern("GIG")
                .pattern("CLC")
                .define('C', Items.COPPER_INGOT)
                .define('I', Items.IRON_INGOT)
                .define('G', Items.GLASS)
                .define('L', Items.LEVER)
                .unlockedBy("has_copper", has(Items.COPPER_INGOT))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.CO2_CARTRIDGE.get())
                .requires(Items.IRON_NUGGET)
                .requires(Items.CHARCOAL)
                .requires(Items.GUNPOWDER)
                .unlockedBy("has_gunpowder", has(Items.GUNPOWDER))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BUTTER_CHURN.get())
                .pattern("PSP")
                .pattern("P P")
                .pattern("PPP")
                .define('P', Items.OAK_PLANKS)
                .define('S', Items.STICK)
                .unlockedBy("has_planks", has(Items.OAK_PLANKS))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.CHEESE_PRESS.get())
                .pattern("SIS")
                .pattern("SPS")
                .define('S', Items.OAK_SLAB)
                .define('I', Items.IRON_INGOT)
                .define('P', Items.PISTON)
                .unlockedBy("has_piston", has(Items.PISTON))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.DRYING_RACK.get())
                .pattern("SSS")
                .pattern("T T")
                .pattern("SSS")
                .define('S', Items.STICK)
                .define('T', Items.STRING)
                .unlockedBy("has_string", has(Items.STRING))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.ICE_BOX.get())
                .pattern("PIP")
                .pattern("I I")
                .pattern("PPP")
                .define('P', Items.OAK_PLANKS)
                .define('I', Items.ICE)
                .unlockedBy("has_ice", has(Items.ICE))
                .save(output);

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.CHARCOAL_FILTER_CARTRIDGE.get())
                .requires(Items.CHARCOAL)
                .requires(Items.PAPER)
                .unlockedBy("has_charcoal", has(Items.CHARCOAL))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.SAND_GRAVEL_COLUMN.get())
                .pattern("G G")
                .pattern("SGS")
                .pattern(" C ")
                .define('G', Items.GLASS)
                .define('S', Items.SAND)
                .define('C', Items.CHARCOAL)
                .unlockedBy("has_filter", has(ModItems.WATER_FILTER.get()))
                .save(output);

        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.PURIFIER_TANK.get())
                .pattern("IGI")
                .pattern("G G")
                .pattern("ICI")
                .define('I', Items.IRON_INGOT)
                .define('G', Items.GLASS)
                .define('C', Items.CHARCOAL)
                .unlockedBy("has_filter", has(ModItems.WATER_FILTER.get()))
                .save(output);

        SimpleCookingRecipeBuilder.smelting(Ingredient.of(ModItems.DIRTY_WATER_BOTTLE.get()), RecipeCategory.MISC, ModItems.CLEAN_WATER_BOTTLE.get(), 0.1f, 200)
                .unlockedBy("has_dirty_water", has(ModItems.DIRTY_WATER_BOTTLE.get())).save(output, FoodMod.MODID + ":boil_dirty_water");
        SimpleCookingRecipeBuilder.smoking(Ingredient.of(ModItems.DIRTY_WATER_BOTTLE.get()), RecipeCategory.MISC, ModItems.CLEAN_WATER_BOTTLE.get(), 0.1f, 100)
                .unlockedBy("has_dirty_water", has(ModItems.DIRTY_WATER_BOTTLE.get())).save(output, FoodMod.MODID + ":smoke_dirty_water");
        SimpleCookingRecipeBuilder.campfireCooking(Ingredient.of(ModItems.DIRTY_WATER_BOTTLE.get()), RecipeCategory.MISC, ModItems.CLEAN_WATER_BOTTLE.get(), 0.1f, 600)
                .unlockedBy("has_dirty_water", has(ModItems.DIRTY_WATER_BOTTLE.get())).save(output, FoodMod.MODID + ":campfire_dirty_water");

        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.JALAPENO_SEEDS.get())
                .requires(ModItems.JALAPENO.get()).unlockedBy("has_jalapeno", has(ModItems.JALAPENO.get())).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.TOMATO_SEEDS.get())
                .requires(ModItems.TOMATO.get()).unlockedBy("has_tomato", has(ModItems.TOMATO.get())).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.ONION_SEEDS.get())
                .requires(ModItems.ONION.get()).unlockedBy("has_onion", has(ModItems.ONION.get())).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.OAT_SEEDS.get())
                .requires(ModItems.OATS.get()).unlockedBy("has_oats", has(ModItems.OATS.get())).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BASIL_SEEDS.get(), 2)
                .requires(ModItems.BASIL.get()).unlockedBy("has_basil", has(ModItems.BASIL.get())).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.SOYBEAN_SEEDS.get())
                .requires(ModItems.SOYBEANS.get()).unlockedBy("has_soy", has(ModItems.SOYBEANS.get())).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.LETTUCE_SEEDS.get())
                .requires(ModItems.LETTUCE.get()).unlockedBy("has_lettuce", has(ModItems.LETTUCE.get())).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.GARLIC_CLOVE.get())
                .requires(ModItems.GARLIC.get()).unlockedBy("has_garlic", has(ModItems.GARLIC.get())).save(output);
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.BLACK_PEPPER.get())
                .requires(ModItems.PEPPERCORN.get()).unlockedBy("has_peppercorn", has(ModItems.PEPPERCORN.get())).save(output);
    }
}
