package com.alicezee.foodmod.datagen;

import com.alicezee.foodmod.FoodMod;
import com.alicezee.foodmod.registry.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import org.jetbrains.annotations.Nullable;

import java.util.concurrent.CompletableFuture;

public class ModItemTags extends ItemTagsProvider {
    public ModItemTags(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup, CompletableFuture<TagsProvider.TagLookup<Block>> blockTags, @Nullable ExistingFileHelper helper) {
        super(output, lookup, blockTags, FoodMod.MODID, helper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(ItemTags.VILLAGER_PLANTABLE_SEEDS).add(ModItems.JALAPENO_SEEDS.get(), ModItems.COFFEE_SEEDS.get(), ModItems.TOMATO_SEEDS.get(),
                ModItems.LETTUCE_SEEDS.get(), ModItems.GARLIC_CLOVE.get(), ModItems.ONION_SEEDS.get(), ModItems.SOYBEAN_SEEDS.get(),
                ModItems.OAT_SEEDS.get(), ModItems.RICE_SEEDS.get(), ModItems.BASIL_SEEDS.get());
        tag(Tags.Items.SEEDS).add(ModItems.JALAPENO_SEEDS.get(), ModItems.COFFEE_SEEDS.get(), ModItems.TOMATO_SEEDS.get(),
                ModItems.LETTUCE_SEEDS.get(), ModItems.ONION_SEEDS.get(), ModItems.SOYBEAN_SEEDS.get(),
                ModItems.OAT_SEEDS.get(), ModItems.RICE_SEEDS.get(), ModItems.BASIL_SEEDS.get());
    }
}
