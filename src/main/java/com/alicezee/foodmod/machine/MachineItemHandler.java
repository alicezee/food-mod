package com.alicezee.foodmod.machine;

import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class MachineItemHandler implements IItemHandler {
    private final MachineBlockEntity machine;
    private final @Nullable Direction side;

    public MachineItemHandler(MachineBlockEntity machine, @Nullable Direction side) {
        this.machine = machine;
        this.side = side;
    }

    @Override
    public int getSlots() {
        return machine.items().getSlots();
    }

    @Override
    public @NotNull ItemStack getStackInSlot(int slot) {
        return machine.items().getStackInSlot(slot);
    }

    @Override
    public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
        if (!canInsert(slot)) {
            return stack;
        }
        return machine.items().insertItem(slot, stack, simulate);
    }

    @Override
    public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (!canExtract(slot)) {
            return ItemStack.EMPTY;
        }
        return machine.items().extractItem(slot, amount, simulate);
    }

    @Override
    public int getSlotLimit(int slot) {
        return machine.items().getSlotLimit(slot);
    }

    @Override
    public boolean isItemValid(int slot, @NotNull ItemStack stack) {
        return canInsert(slot) && machine.canPlace(slot, stack);
    }

    private boolean canInsert(int slot) {
        if (side == Direction.DOWN) {
            return false;
        }
        return slot < machine.kind().firstOutput();
    }

    private boolean canExtract(int slot) {
        return side == null || side == Direction.DOWN ? slot >= machine.kind().firstOutput() : false;
    }
}
