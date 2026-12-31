package com.alicezee.foodmod.datagen;

import com.alicezee.foodmod.FoodMod;
import com.alicezee.foodmod.registry.ModBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class ModBlockTags extends BlockTagsProvider {
    public ModBlockTags(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup, @Nullable ExistingFileHelper helper) {
        super(output, lookup, FoodMod.MODID, helper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(BlockTags.CROPS).add(
                ModBlocks.JALAPENO_CROP.get(), ModBlocks.COFFEE_CROP.get(), ModBlocks.TOMATO_CROP.get(),
                ModBlocks.LETTUCE_CROP.get(), ModBlocks.GARLIC_CROP.get(), ModBlocks.ONION_CROP.get(),
                ModBlocks.SOYBEAN_CROP.get(), ModBlocks.OAT_CROP.get(), ModBlocks.RICE_CROP.get(), ModBlocks.BASIL_CROP.get());
        tag(BlockTags.LEAVES).add(ModBlocks.LEMON_LEAVES.get(), ModBlocks.ORANGE_LEAVES.get(), ModBlocks.CINNAMON_LEAVES.get());
        tag(BlockTags.LOGS).add(ModBlocks.LEMON_LOG.get(), ModBlocks.ORANGE_LOG.get(), ModBlocks.CINNAMON_LOG.get());
        tag(BlockTags.SAPLINGS).add(ModBlocks.LEMON_SAPLING.get(), ModBlocks.ORANGE_SAPLING.get(), ModBlocks.CINNAMON_SAPLING.get());
        tag(BlockTags.MINEABLE_WITH_AXE).add(ModBlocks.LEMON_LOG.get(), ModBlocks.ORANGE_LOG.get(), ModBlocks.CINNAMON_LOG.get(),
                ModBlocks.COFFEE_GRINDER.get(), ModBlocks.BUTTER_CHURN.get(), ModBlocks.CHEESE_PRESS.get(), ModBlocks.DRYING_RACK.get(), ModBlocks.ICE_BOX.get());
        tag(BlockTags.MINEABLE_WITH_PICKAXE).add(ModBlocks.MILLSTONE.get(), ModBlocks.ROASTER.get(), ModBlocks.CARBONATOR.get(),
                ModBlocks.WATER_FILTER.get(), ModBlocks.SALT_EVAPORATOR.get(), ModBlocks.SAND_GRAVEL_COLUMN.get(), ModBlocks.PURIFIER_TANK.get());
    }
}
