package com.alicezee.foodmod.datagen;

import com.alicezee.foodmod.FoodMod;
import com.alicezee.foodmod.registry.ModItems;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.BlockItem;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ModItemModels extends ItemModelProvider {
    public ModItemModels(PackOutput output, ExistingFileHelper helper) {
        super(output, FoodMod.MODID, helper);
    }

    @Override
    protected void registerModels() {
        ModItems.ITEMS.getEntries().forEach(entry -> {
            String path = entry.getId().getPath();
            if (entry.get() instanceof BlockItem blockItem) {
                String block = blockItem.getBlock().builtInRegistryHolder().key().location().getPath();
                if (block.endsWith("_crop") || block.contains("bush") || block.contains("sapling") || block.contains("plant") || block.contains("orchid") || block.contains("leaves")) {
                    withExistingParent(path, mcLoc("item/generated")).texture("layer0", modLoc("item/" + path));
                } else {
                    withExistingParent(path, modLoc("block/" + block));
                }
            } else {
                withExistingParent(path, mcLoc("item/generated")).texture("layer0", modLoc("item/" + path));
            }
        });
    }
}
