package com.alicezee.foodmod.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class VanillaOrchidBlock extends BushBlock {
    private static final VoxelShape SHAPE = Block.box(4, 0, 4, 12, 12, 12);

    public VanillaOrchidBlock() {
        super(Properties.of().mapColor(MapColor.PLANT).noCollission().instabreak().sound(SoundType.GRASS).pushReaction(PushReaction.DESTROY));
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.is(BlockTags.JUNGLE_LOGS) || state.is(BlockTags.DIRT) || state.is(net.minecraft.world.level.block.Blocks.MOSS_BLOCK);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        BlockPos north = pos.north();
        return mayPlaceOn(level.getBlockState(below), level, below)
                || level.getBlockState(north).is(BlockTags.JUNGLE_LOGS)
                || level.getBlockState(pos.south()).is(BlockTags.JUNGLE_LOGS)
                || level.getBlockState(pos.east()).is(BlockTags.JUNGLE_LOGS)
                || level.getBlockState(pos.west()).is(BlockTags.JUNGLE_LOGS);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected MapCodec<? extends BushBlock> codec() {
        return MapCodec.unit(this);
    }
}
