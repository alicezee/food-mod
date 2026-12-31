package com.alicezee.foodmod.registry;

import com.alicezee.foodmod.FoodMod;
import com.alicezee.foodmod.block.CinnamonLogBlock;
import com.alicezee.foodmod.block.FoodCropBlock;
import com.alicezee.foodmod.block.FruitLeavesBlock;
import com.alicezee.foodmod.block.HarvestBushBlock;
import com.alicezee.foodmod.block.MintPlantBlock;
import com.alicezee.foodmod.block.OnionCropBlock;
import com.alicezee.foodmod.block.VanillaOrchidBlock;
import com.alicezee.foodmod.block.WaterFilterBlock;
import com.alicezee.foodmod.machine.MachineBlock;
import com.alicezee.foodmod.machine.MachineKind;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Optional;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(FoodMod.MODID);

    public static final DeferredBlock<FoodCropBlock> JALAPENO_CROP = BLOCKS.register("jalapeno_crop", () -> new FoodCropBlock(ModItems.JALAPENO_SEEDS));
    public static final DeferredBlock<FoodCropBlock> COFFEE_CROP = BLOCKS.register("coffee_crop", () -> new FoodCropBlock(ModItems.COFFEE_SEEDS));
    public static final DeferredBlock<FoodCropBlock> TOMATO_CROP = BLOCKS.register("tomato_crop", () -> new FoodCropBlock(ModItems.TOMATO_SEEDS));
    public static final DeferredBlock<FoodCropBlock> LETTUCE_CROP = BLOCKS.register("lettuce_crop", () -> new FoodCropBlock(ModItems.LETTUCE_SEEDS));
    public static final DeferredBlock<FoodCropBlock> GARLIC_CROP = BLOCKS.register("garlic_crop", () -> new FoodCropBlock(ModItems.GARLIC_CLOVE));
    public static final DeferredBlock<OnionCropBlock> ONION_CROP = BLOCKS.register("onion_crop", OnionCropBlock::new);
    public static final DeferredBlock<FoodCropBlock> SOYBEAN_CROP = BLOCKS.register("soybean_crop", () -> new FoodCropBlock(ModItems.SOYBEAN_SEEDS));
    public static final DeferredBlock<FoodCropBlock> OAT_CROP = BLOCKS.register("oat_crop", () -> new FoodCropBlock(ModItems.OAT_SEEDS));
    public static final DeferredBlock<FoodCropBlock> RICE_CROP = BLOCKS.register("rice_crop", () -> new FoodCropBlock(ModItems.RICE_SEEDS, true));
    public static final DeferredBlock<FoodCropBlock> BASIL_CROP = BLOCKS.register("basil_crop", () -> new FoodCropBlock(ModItems.BASIL_SEEDS, false, 3));

    public static final DeferredBlock<HarvestBushBlock> WILD_PEPPER_BUSH = BLOCKS.register("wild_pepper_bush",
            () -> new HarvestBushBlock(() -> new ItemStack(ModItems.JALAPENO.get()), false));
    public static final DeferredBlock<HarvestBushBlock> PEPPERCORN_BUSH = BLOCKS.register("peppercorn_bush",
            () -> new HarvestBushBlock(() -> new ItemStack(ModItems.PEPPERCORN.get()), false));
    public static final DeferredBlock<HarvestBushBlock> TEA_BUSH = BLOCKS.register("tea_bush",
            () -> new HarvestBushBlock(() -> new ItemStack(ModItems.TEA_LEAVES.get()), false));
    public static final DeferredBlock<HarvestBushBlock> STRAWBERRY_BUSH = BLOCKS.register("strawberry_bush",
            () -> new HarvestBushBlock(() -> new ItemStack(ModItems.STRAWBERRY.get()), false));
    public static final DeferredBlock<MintPlantBlock> MINT_PLANT = BLOCKS.register("mint_plant", MintPlantBlock::new);
    public static final DeferredBlock<VanillaOrchidBlock> VANILLA_ORCHID = BLOCKS.register("vanilla_orchid", VanillaOrchidBlock::new);

    public static final DeferredBlock<FruitLeavesBlock> LEMON_LEAVES = BLOCKS.register("lemon_leaves",
            () -> new FruitLeavesBlock(() -> new ItemStack(ModItems.LEMON.get())));
    public static final DeferredBlock<FruitLeavesBlock> ORANGE_LEAVES = BLOCKS.register("orange_leaves",
            () -> new FruitLeavesBlock(() -> new ItemStack(ModItems.ORANGE.get())));
    public static final DeferredBlock<FruitLeavesBlock> CINNAMON_LEAVES = BLOCKS.register("cinnamon_leaves",
            () -> new FruitLeavesBlock(() -> new ItemStack(ModItems.CINNAMON_BARK.get())));

    public static final DeferredBlock<RotatedPillarBlock> LEMON_LOG = BLOCKS.register("lemon_log",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0f).sound(SoundType.WOOD)));
    public static final DeferredBlock<RotatedPillarBlock> ORANGE_LOG = BLOCKS.register("orange_log",
            () -> new RotatedPillarBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0f).sound(SoundType.WOOD)));
    public static final DeferredBlock<CinnamonLogBlock> CINNAMON_LOG = BLOCKS.register("cinnamon_log",
            () -> new CinnamonLogBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).strength(2.0f).sound(SoundType.WOOD)));

    public static final DeferredBlock<SaplingBlock> LEMON_SAPLING = BLOCKS.register("lemon_sapling",
            () -> new SaplingBlock(tree("lemon"), BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().randomTicks().instabreak().sound(SoundType.GRASS)));
    public static final DeferredBlock<SaplingBlock> ORANGE_SAPLING = BLOCKS.register("orange_sapling",
            () -> new SaplingBlock(tree("orange"), BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().randomTicks().instabreak().sound(SoundType.GRASS)));
    public static final DeferredBlock<SaplingBlock> CINNAMON_SAPLING = BLOCKS.register("cinnamon_sapling",
            () -> new SaplingBlock(tree("cinnamon"), BlockBehaviour.Properties.of().mapColor(MapColor.PLANT).noCollission().randomTicks().instabreak().sound(SoundType.GRASS)));

    public static final DeferredBlock<WaterFilterBlock> WATER_FILTER = BLOCKS.register("water_filter", WaterFilterBlock::new);
    public static final DeferredBlock<MachineBlock> SAND_GRAVEL_COLUMN = machine("sand_gravel_column", MachineKind.SAND_GRAVEL_COLUMN, MapColor.STONE);
    public static final DeferredBlock<MachineBlock> PURIFIER_TANK = machine("purifier_tank", MachineKind.PURIFIER_TANK, MapColor.METAL);
    public static final DeferredBlock<MachineBlock> MILLSTONE = machine("millstone", MachineKind.MILLSTONE, MapColor.STONE);
    public static final DeferredBlock<MachineBlock> COFFEE_GRINDER = machine("coffee_grinder", MachineKind.COFFEE_GRINDER, MapColor.WOOD);
    public static final DeferredBlock<MachineBlock> ROASTER = machine("roaster", MachineKind.ROASTER, MapColor.METAL);
    public static final DeferredBlock<MachineBlock> SALT_EVAPORATOR = machine("salt_evaporator", MachineKind.SALT_EVAPORATOR, MapColor.TERRACOTTA_ORANGE);
    public static final DeferredBlock<MachineBlock> CARBONATOR = machine("carbonator", MachineKind.CARBONATOR, MapColor.METAL);
    public static final DeferredBlock<MachineBlock> BUTTER_CHURN = machine("butter_churn", MachineKind.BUTTER_CHURN, MapColor.WOOD);
    public static final DeferredBlock<MachineBlock> CHEESE_PRESS = machine("cheese_press", MachineKind.CHEESE_PRESS, MapColor.WOOD);
    public static final DeferredBlock<MachineBlock> DRYING_RACK = machine("drying_rack", MachineKind.DRYING_RACK, MapColor.WOOD);
    public static final DeferredBlock<MachineBlock> ICE_BOX = machine("ice_box", MachineKind.ICE_BOX, MapColor.WOOD);

    private ModBlocks() {}

    private static DeferredBlock<MachineBlock> machine(String name, MachineKind kind, MapColor color) {
        return BLOCKS.register(name, () -> new MachineBlock(kind, BlockBehaviour.Properties.of().mapColor(color).strength(2.0f).sound(SoundType.WOOD).noOcclusion()));
    }

    private static TreeGrower tree(String name) {
        return new TreeGrower(FoodMod.MODID + ":" + name, Optional.empty(),
                Optional.of(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.CONFIGURED_FEATURE,
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(FoodMod.MODID, name + "_tree"))),
                Optional.empty());
    }
}
