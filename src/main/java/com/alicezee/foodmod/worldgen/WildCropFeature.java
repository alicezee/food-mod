package com.alicezee.foodmod.worldgen;

import com.alicezee.foodmod.registry.ModBlocks;
import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public class WildCropFeature extends Feature<NoneFeatureConfiguration> {
    public WildCropFeature(Codec<NoneFeatureConfiguration> codec) {
        super(codec);
    }

    @Override
    public boolean place(FeaturePlaceContext<NoneFeatureConfiguration> context) {
        WorldGenLevel level = context.level();
        BlockPos origin = context.origin();
        RandomSource random = context.random();
        BlockState crop = pick(random);
        boolean placed = false;
        for (int i = 0; i < 8; i++) {
            BlockPos pos = origin.offset(random.nextInt(6) - 3, 0, random.nextInt(6) - 3);
            BlockPos ground = pos.below();
            if (level.getBlockState(pos).isAir() && (level.getBlockState(ground).is(Blocks.GRASS_BLOCK) || level.getBlockState(ground).is(Blocks.DIRT) || level.getBlockState(ground).is(Blocks.SAND))) {
                if (crop.getBlock() instanceof CropBlock cropBlock) {
                    level.setBlock(pos, cropBlock.getStateForAge(cropBlock.getMaxAge()), 2);
                } else {
                    level.setBlock(pos, crop, 2);
                }
                placed = true;
            }
        }
        return placed;
    }

    private static BlockState pick(RandomSource random) {
        return switch (random.nextInt(12)) {
            case 0 -> ModBlocks.WILD_PEPPER_BUSH.get().defaultBlockState();
            case 1 -> ModBlocks.COFFEE_CROP.get().defaultBlockState();
            case 2 -> ModBlocks.PEPPERCORN_BUSH.get().defaultBlockState();
            case 3 -> ModBlocks.TEA_BUSH.get().defaultBlockState();
            case 4 -> ModBlocks.TOMATO_CROP.get().defaultBlockState();
            case 5 -> ModBlocks.LETTUCE_CROP.get().defaultBlockState();
            case 6 -> ModBlocks.GARLIC_CROP.get().defaultBlockState();
            case 7 -> ModBlocks.ONION_CROP.get().defaultBlockState();
            case 8 -> ModBlocks.SOYBEAN_CROP.get().defaultBlockState();
            case 9 -> ModBlocks.STRAWBERRY_BUSH.get().defaultBlockState();
            case 10 -> ModBlocks.MINT_PLANT.get().defaultBlockState();
            case 11 -> ModBlocks.VANILLA_ORCHID.get().defaultBlockState();
            default -> ModBlocks.BASIL_CROP.get().defaultBlockState();
        };
    }
}
