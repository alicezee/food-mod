package com.alicezee.foodmod.machine;

import com.alicezee.foodmod.registry.ModBlockEntities;
import com.alicezee.foodmod.registry.ModItems;
import com.alicezee.foodmod.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

public class MachineBlockEntity extends BlockEntity implements MenuProvider {
    private final MachineKind kind;
    private final ItemStackHandler items;
    private int progress;
    private int maxProgress;
    private int fuel;
    private int maxFuel;
    private int cartridgeUses;
    private final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> progress;
                case 1 -> Math.max(1, maxProgress);
                case 2 -> fuel;
                case 3 -> Math.max(1, maxFuel);
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> progress = value;
                case 1 -> maxProgress = value;
                case 2 -> fuel = value;
                case 3 -> maxFuel = value;
            }
        }

        @Override
        public int getCount() {
            return 4;
        }
    };

    public MachineBlockEntity(BlockPos pos, BlockState state, MachineKind kind) {
        super(ModBlockEntities.typeFor(kind).get(), pos, state);
        this.kind = kind;
        this.items = new ItemStackHandler(kind.slotCount()) {
            @Override
            protected void onContentsChanged(int slot) {
                setChanged();
                if (level != null && !level.isClientSide) {
                    level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
                    level.playSound(null, worldPosition, ModSounds.MACHINE_INSERT.get(), SoundSource.BLOCKS, 0.35f, 1.0f);
                }
            }
        };
        this.maxProgress = kind.defaultTime;
    }

    public MachineKind kind() {
        return kind;
    }

    public ItemStackHandler items() {
        return items;
    }

    public ContainerData data() {
        return data;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, MachineBlockEntity be) {
        if (level.isClientSide) {
            return;
        }
        if (be.isIdle()) {
            if (be.progress != 0) {
                be.progress = 0;
                be.setChanged();
            }
            be.setWorking(false);
            if (be.kind.fueled) {
                be.setLit(false);
            }
            return;
        }
        boolean sunlit = level.canSeeSky(pos.above()) && level.isDay() && level.getBrightness(LightLayer.SKY, pos.above()) > 8;
        boolean heated = be.kind == MachineKind.SALT_EVAPORATOR && isHeated(level, pos);
        if (be.kind.fueled) {
            be.tickFuel();
            if (be.fuel <= 0) {
                be.progress = 0;
                be.setLit(false);
                return;
            }
        }
        MachineRecipes.Match match = MachineRecipes.find(be.kind, be.items, sunlit, heated);
        if (match == null || !be.canOutput(match)) {
            if (be.progress != 0) {
                be.progress = 0;
                be.setChanged();
            }
            be.setWorking(false);
            return;
        }
        be.maxProgress = match.time();
        be.progress++;
        be.setWorking(true);
        be.setChanged();
        if (be.kind.fueled) {
            be.fuel--;
        }
        if (be.progress % 20 == 0) {
            level.playSound(null, pos, ModSounds.MACHINE_WORK.get(), SoundSource.BLOCKS, 0.4f, 1.0f);
        }
        if (be.progress >= be.maxProgress) {
            be.finish(match);
            be.progress = 0;
            level.playSound(null, pos, ModSounds.MACHINE_FINISH.get(), SoundSource.BLOCKS, 0.8f, 1.0f);
        }
    }

    private boolean isIdle() {
        for (int i = 0; i < kind.inputs; i++) {
            if (!items.getStackInSlot(i).isEmpty()) {
                return false;
            }
        }
        return progress == 0;
    }

    private void finish(MachineRecipes.Match match) {
        consumeInputs(match);
        for (ItemStack output : match.produce()) {
            insertOutput(output.copy());
        }
        if (kind == MachineKind.CARBONATOR) {
            cartridgeUses++;
            if (cartridgeUses >= 8) {
                items.setStackInSlot(1, ItemStack.EMPTY);
                cartridgeUses = 0;
            }
        }
    }

    private void consumeInputs(MachineRecipes.Match match) {
        switch (kind) {
            case MILLSTONE, ROASTER, SALT_EVAPORATOR, BUTTER_CHURN, PURIFIER_TANK -> items.getStackInSlot(0).shrink(1);
            case COFFEE_GRINDER -> items.getStackInSlot(0).shrink(2);
            case CARBONATOR -> items.getStackInSlot(0).shrink(1);
            case CHEESE_PRESS -> {
                items.getStackInSlot(0).shrink(1);
                items.getStackInSlot(1).shrink(1);
            }
            case ICE_BOX -> {
                items.getStackInSlot(0).shrink(1);
                items.getStackInSlot(1).shrink(1);
            }
            case DRYING_RACK -> {
                for (int i = 0; i < 3; i++) {
                    ItemStack in = items.getStackInSlot(i);
                    if (in.is(ModItems.JALAPENO.get()) && in.getCount() >= 2) {
                        in.shrink(2);
                        return;
                    }
                    if (in.is(ModItems.TEA_LEAVES.get()) && in.getCount() >= 4) {
                        in.shrink(4);
                        return;
                    }
                    if (in.is(ModItems.GARLIC.get())) {
                        in.shrink(1);
                        return;
                    }
                }
            }
            case SAND_GRAVEL_COLUMN -> {
                for (int i = 0; i < 3; i++) {
                    if (items.getStackInSlot(i).is(ModItems.DIRTY_WATER_BOTTLE.get())) {
                        items.getStackInSlot(i).shrink(1);
                    }
                }
            }
        }
    }

    private boolean canOutput(MachineRecipes.Match match) {
        ItemStack[] snapshot = new ItemStack[kind.outputs];
        for (int i = 0; i < kind.outputs; i++) {
            snapshot[i] = items.getStackInSlot(kind.firstOutput() + i).copy();
        }
        for (ItemStack output : match.produce()) {
            if (!insertInto(snapshot, output.copy())) {
                return false;
            }
        }
        return true;
    }

    private static boolean insertInto(ItemStack[] slots, ItemStack stack) {
        if (stack.isEmpty()) {
            return true;
        }
        for (int i = 0; i < slots.length; i++) {
            if (slots[i].isEmpty()) {
                slots[i] = stack;
                return true;
            }
            if (ItemStack.isSameItemSameComponents(slots[i], stack) && slots[i].getCount() + stack.getCount() <= slots[i].getMaxStackSize()) {
                slots[i].grow(stack.getCount());
                return true;
            }
        }
        return false;
    }

    private void insertOutput(ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        for (int i = 0; i < kind.outputs; i++) {
            int slot = kind.firstOutput() + i;
            ItemStack current = items.getStackInSlot(slot);
            if (current.isEmpty()) {
                items.setStackInSlot(slot, stack);
                return;
            }
            if (ItemStack.isSameItemSameComponents(current, stack) && current.getCount() + stack.getCount() <= current.getMaxStackSize()) {
                current.grow(stack.getCount());
                return;
            }
        }
        if (level != null) {
            net.minecraft.world.level.block.Block.popResource(level, worldPosition, stack);
        }
    }

    private void tickFuel() {
        if (fuel > 0) {
            return;
        }
        ItemStack fuelStack = items.getStackInSlot(kind.fuelSlot());
        int burn = fuelStack.getBurnTime(RecipeType.SMELTING);
        if (burn > 0) {
            maxFuel = Math.max(1, burn * 8 / 8);
            fuel = Math.max(burn * 3 / 2, 1);
            ItemStack remainder = fuelStack.getCraftingRemainingItem();
            fuelStack.shrink(1);
            if (fuelStack.isEmpty() && !remainder.isEmpty()) {
                items.setStackInSlot(kind.fuelSlot(), remainder);
            }
            setLit(true);
        } else {
            setLit(false);
        }
    }

    private void setLit(boolean lit) {
        if (level != null && getBlockState().hasProperty(MachineBlock.LIT) && getBlockState().getValue(MachineBlock.LIT) != lit) {
            level.setBlock(worldPosition, getBlockState().setValue(MachineBlock.LIT, lit), 3);
        }
    }

    private void setWorking(boolean working) {
        if (level != null && getBlockState().hasProperty(MachineBlock.WORKING) && getBlockState().getValue(MachineBlock.WORKING) != working) {
            level.setBlock(worldPosition, getBlockState().setValue(MachineBlock.WORKING, working), 3);
        }
    }

    private static boolean isHeated(Level level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        return below.is(Blocks.CAMPFIRE) || below.is(Blocks.SOUL_CAMPFIRE) || below.is(Blocks.MAGMA_BLOCK) || below.is(Blocks.LAVA) || below.is(Blocks.FIRE);
    }

    public boolean canPlace(int slot, ItemStack stack) {
        if (slot >= kind.firstOutput()) {
            return false;
        }
        if (kind.fueled && slot == kind.fuelSlot()) {
            return stack.getBurnTime(RecipeType.SMELTING) > 0;
        }
        return true;
    }

    public int[] slotsFor(Direction side) {
        if (side == Direction.DOWN) {
            int[] out = new int[kind.outputs];
            for (int i = 0; i < kind.outputs; i++) {
                out[i] = kind.firstOutput() + i;
            }
            return out;
        }
        int[] in = new int[kind.inputs + (kind.fueled ? 1 : 0)];
        for (int i = 0; i < in.length; i++) {
            in[i] = i;
        }
        return in;
    }

    public int comparator() {
        int filled = 0;
        int total = items.getSlots();
        for (int i = 0; i < total; i++) {
            if (!items.getStackInSlot(i).isEmpty()) {
                filled++;
            }
        }
        return total == 0 ? 0 : Math.round(15f * filled / total);
    }

    public void drops() {
        if (level == null) {
            return;
        }
        for (int i = 0; i < items.getSlots(); i++) {
            net.minecraft.world.level.block.Block.popResource(level, worldPosition, items.getStackInSlot(i));
            items.setStackInSlot(i, ItemStack.EMPTY);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("Items", items.serializeNBT(registries));
        tag.putInt("Progress", progress);
        tag.putInt("MaxProgress", maxProgress);
        tag.putInt("Fuel", fuel);
        tag.putInt("MaxFuel", maxFuel);
        tag.putInt("CartridgeUses", cartridgeUses);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items.deserializeNBT(registries, tag.getCompound("Items"));
        progress = tag.getInt("Progress");
        maxProgress = tag.getInt("MaxProgress");
        fuel = tag.getInt("Fuel");
        maxFuel = tag.getInt("MaxFuel");
        cartridgeUses = tag.getInt("CartridgeUses");
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.foodmod." + kind.name().toLowerCase());
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return new MachineMenu(id, inventory, this, data);
    }
}
