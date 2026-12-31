package com.alicezee.foodmod.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Supplier;

/**
 * Crop growth shape adapted from Kaleidoscope Cookery BaseCropBlock
 * (https://github.com/KaleidoscopeMods/KaleidoscopeCookery), BSD-3-Clause.
 * Changed: generic seed/result suppliers and optional wet-farmland rule for rice.
 */
public class FoodCropBlock extends CropBlock {
    private static final VoxelShape[] SHAPE_BY_AGE = new VoxelShape[]{
            Block.box(0.0D, 0.0D, 0.0D, 16.0D, 2.0D, 16.0D),
            Block.box(0.0D, 0.0D, 0.0D, 16.0D, 3.0D, 16.0D),
            Block.box(0.0D, 0.0D, 0.0D, 16.0D, 4.0D, 16.0D),
            Block.box(0.0D, 0.0D, 0.0D, 16.0D, 5.0D, 16.0D),
            Block.box(0.0D, 0.0D, 0.0D, 16.0D, 6.0D, 16.0D),
            Block.box(0.0D, 0.0D, 0.0D, 16.0D, 7.0D, 16.0D),
            Block.box(0.0D, 0.0D, 0.0D, 16.0D, 8.0D, 16.0D),
            Block.box(0.0D, 0.0D, 0.0D, 16.0D, 9.0D, 16.0D)
    };

    private final Supplier<? extends ItemLike> seed;
    private final boolean wetFarmland;
    private final int maxAge;

    public FoodCropBlock(Supplier<? extends ItemLike> seed) {
        this(seed, false, 7);
    }

    public FoodCropBlock(Supplier<? extends ItemLike> seed, boolean wetFarmland) {
        this(seed, wetFarmland, 7);
    }

    public FoodCropBlock(Supplier<? extends ItemLike> seed, boolean wetFarmland, int maxAge) {
        super(Properties.of()
                .mapColor(MapColor.PLANT)
                .noCollission()
                .randomTicks()
                .instabreak()
                .sound(SoundType.CROP)
                .pushReaction(PushReaction.DESTROY));
        this.seed = seed;
        this.wetFarmland = wetFarmland;
        this.maxAge = maxAge;
    }

    @Override
    public int getMaxAge() {
        return maxAge;
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return seed.get();
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE_BY_AGE[Math.min(getAge(state), SHAPE_BY_AGE.length - 1)];
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        if (!super.mayPlaceOn(state, level, pos)) {
            return false;
        }
        if (!wetFarmland) {
            return true;
        }
        return state.hasProperty(net.minecraft.world.level.block.FarmBlock.MOISTURE)
                && state.getValue(net.minecraft.world.level.block.FarmBlock.MOISTURE) > 0;
    }
}
