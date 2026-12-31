package com.alicezee.foodmod.worldgen;

import com.alicezee.foodmod.FoodMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, FoodMod.MODID);

    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> WILD_CROP =
            FEATURES.register("wild_crop", () -> new WildCropFeature(NoneFeatureConfiguration.CODEC));

    private ModFeatures() {}
}
