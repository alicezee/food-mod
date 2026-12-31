package com.alicezee.foodmod.registry;

import com.alicezee.foodmod.FoodMod;
import com.alicezee.foodmod.machine.MachineBlockEntity;
import com.alicezee.foodmod.machine.MachineKind;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, FoodMod.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MachineBlockEntity>> MILLSTONE = machine("millstone", MachineKind.MILLSTONE, () -> ModBlocks.MILLSTONE.get());
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MachineBlockEntity>> COFFEE_GRINDER = machine("coffee_grinder", MachineKind.COFFEE_GRINDER, () -> ModBlocks.COFFEE_GRINDER.get());
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MachineBlockEntity>> ROASTER = machine("roaster", MachineKind.ROASTER, () -> ModBlocks.ROASTER.get());
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MachineBlockEntity>> CARBONATOR = machine("carbonator", MachineKind.CARBONATOR, () -> ModBlocks.CARBONATOR.get());
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MachineBlockEntity>> CHEESE_PRESS = machine("cheese_press", MachineKind.CHEESE_PRESS, () -> ModBlocks.CHEESE_PRESS.get());
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MachineBlockEntity>> DRYING_RACK = machine("drying_rack", MachineKind.DRYING_RACK, () -> ModBlocks.DRYING_RACK.get());
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MachineBlockEntity>> ICE_BOX = machine("ice_box", MachineKind.ICE_BOX, () -> ModBlocks.ICE_BOX.get());
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MachineBlockEntity>> SALT_EVAPORATOR = machine("salt_evaporator", MachineKind.SALT_EVAPORATOR, () -> ModBlocks.SALT_EVAPORATOR.get());
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MachineBlockEntity>> BUTTER_CHURN = machine("butter_churn", MachineKind.BUTTER_CHURN, () -> ModBlocks.BUTTER_CHURN.get());
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MachineBlockEntity>> SAND_GRAVEL_COLUMN = machine("sand_gravel_column", MachineKind.SAND_GRAVEL_COLUMN, () -> ModBlocks.SAND_GRAVEL_COLUMN.get());
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MachineBlockEntity>> PURIFIER_TANK = machine("purifier_tank", MachineKind.PURIFIER_TANK, () -> ModBlocks.PURIFIER_TANK.get());

    private ModBlockEntities() {}

    public static DeferredHolder<BlockEntityType<?>, BlockEntityType<MachineBlockEntity>> typeFor(MachineKind kind) {
        return switch (kind) {
            case MILLSTONE -> MILLSTONE;
            case COFFEE_GRINDER -> COFFEE_GRINDER;
            case ROASTER -> ROASTER;
            case CARBONATOR -> CARBONATOR;
            case CHEESE_PRESS -> CHEESE_PRESS;
            case DRYING_RACK -> DRYING_RACK;
            case ICE_BOX -> ICE_BOX;
            case SALT_EVAPORATOR -> SALT_EVAPORATOR;
            case BUTTER_CHURN -> BUTTER_CHURN;
            case SAND_GRAVEL_COLUMN -> SAND_GRAVEL_COLUMN;
            case PURIFIER_TANK -> PURIFIER_TANK;
        };
    }

    private static DeferredHolder<BlockEntityType<?>, BlockEntityType<MachineBlockEntity>> machine(
            String name, MachineKind kind, java.util.function.Supplier<net.minecraft.world.level.block.Block> block) {
        return BLOCK_ENTITIES.register(name, () -> BlockEntityType.Builder.of((pos, state) -> new MachineBlockEntity(pos, state, kind), block.get()).build(null));
    }
}
