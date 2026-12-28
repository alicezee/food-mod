package com.alicezee.foodmod.datagen;

import com.alicezee.foodmod.FoodMod;
import com.alicezee.foodmod.block.FoodCropBlock;
import com.alicezee.foodmod.block.HarvestBushBlock;
import com.alicezee.foodmod.machine.MachineBlock;
import com.alicezee.foodmod.registry.ModBlocks;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ModBlockStates extends BlockStateProvider {
    public ModBlockStates(PackOutput output, ExistingFileHelper helper) {
        super(output, FoodMod.MODID, helper);
    }

    @Override
    protected void registerStatesAndModels() {
        for (DeferredHolder<Block, ? extends Block> entry : ModBlocks.BLOCKS.getEntries()) {
            Block block = entry.get();
            String name = entry.getId().getPath();
            if (block instanceof CropBlock crop) {
                crop(name, crop);
            } else if (block instanceof HarvestBushBlock) {
                bush(name);
            } else if (block instanceof SaplingBlock) {
                simpleBlock(block, models().cross(name, modLoc("block/" + name)).renderType("cutout"));
            } else if (block instanceof MachineBlock) {
                simpleBlock(block, models().cubeAll(name, modLoc("block/" + name)));
            } else if (name.endsWith("_leaves")) {
                simpleBlock(block, models().cubeAll(name, modLoc("block/" + name)).renderType("cutout_mipped"));
            } else if (name.endsWith("_plant") || name.endsWith("_orchid")) {
                simpleBlock(block, models().cross(name, modLoc("block/" + name)).renderType("cutout"));
            } else {
                simpleBlock(block, models().cubeAll(name, modLoc("block/" + name)));
            }
        }
    }

    private void crop(String name, CropBlock crop) {
        getVariantBuilder(crop).forAllStates(state -> {
            int age = state.getValue(CropBlock.AGE);
            int stage = Math.min(3, age * 4 / Math.max(1, crop.getMaxAge() + 1) + (age == crop.getMaxAge() ? 0 : 0));
            stage = Math.min(3, (int) Math.floor(age / (double) crop.getMaxAge() * 3.0));
            return ConfiguredModel.builder()
                    .modelFile(models().crop(name + "_stage" + stage, modLoc("block/" + name + "_stage" + stage)).renderType("cutout"))
                    .build();
        });
    }

    private void bush(String name) {
        getVariantBuilder(ModBlocks.BLOCKS.getEntries().stream().filter(e -> e.getId().getPath().equals(name)).findFirst().orElseThrow().get())
                .forAllStates(state -> {
                    int age = state.getValue(HarvestBushBlock.AGE);
                    return ConfiguredModel.builder()
                            .modelFile(models().cross(name + "_stage" + age, modLoc("block/" + name + "_stage" + age)).renderType("cutout"))
                            .build();
                });
    }
}
