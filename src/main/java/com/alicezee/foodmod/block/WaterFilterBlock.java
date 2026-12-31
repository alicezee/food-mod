package com.alicezee.foodmod.block;

import com.alicezee.foodmod.registry.ModItems;
import com.alicezee.foodmod.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class WaterFilterBlock extends Block {
    public static final IntegerProperty USES = IntegerProperty.create("uses", 0, 48);
    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 10, 14);

    public WaterFilterBlock() {
        super(Properties.of().mapColor(MapColor.STONE).strength(1.5f).sound(SoundType.STONE).noOcclusion());
        registerDefaultState(stateDefinition.any().setValue(USES, 16));
    }

    public static boolean nextToWater(LevelAccessor level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            FluidState fluid = level.getFluidState(pos.relative(direction));
            if (fluid.is(Fluids.WATER) || fluid.is(Fluids.FLOWING_WATER)) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return level instanceof LevelAccessor accessor && nextToWater(accessor, pos);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        return canSurvive(state, level, pos) ? state : Blocks.AIR.defaultBlockState();
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!nextToWater(level, pos)) {
            return ItemInteractionResult.FAIL;
        }
        int uses = state.getValue(USES);
        if (stack.is(ModItems.CHARCOAL_FILTER_CARTRIDGE.get())) {
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(USES, 48), Block.UPDATE_ALL);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (stack.is(Items.SAND) || stack.is(Items.CHARCOAL)) {
            ItemStack other = player.getItemInHand(hand == InteractionHand.MAIN_HAND ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
            boolean pair = stack.is(Items.SAND) && other.is(Items.CHARCOAL) || stack.is(Items.CHARCOAL) && other.is(Items.SAND);
            if (!pair) {
                return ItemInteractionResult.FAIL;
            }
            if (!level.isClientSide) {
                level.setBlock(pos, state.setValue(USES, 16), Block.UPDATE_ALL);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                    other.shrink(1);
                }
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        if (stack.is(ModItems.DIRTY_WATER_BOTTLE.get()) && uses > 0) {
            if (!level.isClientSide) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
                ItemStack clean = new ItemStack(ModItems.CLEAN_WATER_BOTTLE.get());
                if (!player.addItem(clean)) {
                    player.drop(clean, false);
                }
                if (!player.getAbilities().instabuild) {
                    ItemStack bottle = new ItemStack(Items.GLASS_BOTTLE);
                    if (!player.addItem(bottle)) {
                        player.drop(bottle, false);
                    }
                }
                level.setBlock(pos, state.setValue(USES, uses - 1), Block.UPDATE_ALL);
                level.playSound(null, pos, ModSounds.MACHINE_FINISH.get(), SoundSource.BLOCKS, 0.7f, 1.2f);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Override
    public VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(USES);
    }
}
