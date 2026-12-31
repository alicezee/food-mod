package com.alicezee.foodmod.machine;

import com.alicezee.foodmod.registry.ModMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.SlotItemHandler;

public class MachineMenu extends AbstractContainerMenu {
    private final MachineBlockEntity machine;
    private final ContainerData data;

    public MachineMenu(int id, Inventory inventory, FriendlyByteBuf buf) {
        this(id, inventory, requireMachine(inventory, buf), new SimpleContainerData(4));
    }

    private static MachineBlockEntity requireMachine(Inventory inventory, FriendlyByteBuf buf) {
        var be = inventory.player.level().getBlockEntity(buf.readBlockPos());
        if (!(be instanceof MachineBlockEntity machine)) {
            throw new IllegalStateException("Missing food machine");
        }
        return machine;
    }

    public MachineMenu(int id, Inventory inventory, MachineBlockEntity machine, ContainerData data) {
        super(ModMenus.MACHINE.get(), id);
        this.machine = machine;
        this.data = data;
        MachineKind kind = machine.kind();
        int slot = 0;
        for (int i = 0; i < kind.inputs; i++) {
            final int inputSlot = slot;
            addSlot(new SlotItemHandler(machine.items(), slot++, 44 + i * 18, 35) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return machine.canPlace(inputSlot, stack);
                }
            });
        }
        if (kind.fueled) {
            final int fuelSlot = slot;
            addSlot(new SlotItemHandler(machine.items(), slot++, 44, 53) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return machine.canPlace(fuelSlot, stack);
                }
            });
        }
        for (int i = 0; i < kind.outputs; i++) {
            final int outputSlot = slot;
            addSlot(new SlotItemHandler(machine.items(), slot++, 116 + i * 18, 35) {
                @Override
                public boolean mayPlace(ItemStack stack) {
                    return false;
                }
            });
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            addSlot(new Slot(inventory, col, 8 + col * 18, 142));
        }
        addDataSlots(data);
    }

    public int progress() {
        return data.get(0);
    }

    public int maxProgress() {
        return Math.max(1, data.get(1));
    }

    public MachineBlockEntity machine() {
        return machine;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = slots.get(index);
        if (slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();
            int machineSlots = machine.kind().slotCount();
            if (index < machineSlots) {
                if (!moveItemStackTo(stack, machineSlots, slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!moveItemStackTo(stack, 0, machine.kind().firstOutput(), false)) {
                return ItemStack.EMPTY;
            }
            if (stack.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return result;
    }

    @Override
    public boolean stillValid(Player player) {
        return machine.getLevel() != null && player.distanceToSqr(machine.getBlockPos().getCenter()) < 64;
    }
}
