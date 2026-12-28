package com.alicezee.foodmod.block;

import com.alicezee.foodmod.registry.ModItems;
import net.minecraft.world.level.ItemLike;

/**
 * Onion crop adapted from Kaleidoscope Grilling OnionCropBlock
 * (https://github.com/breezeth-CN/KaleidoscopeGrilling), BSD-3-Clause.
 * Changed: points at this mod's onion seeds and uses 4 visible growth stages via age 7 mapping in models.
 */
public class OnionCropBlock extends FoodCropBlock {
    public OnionCropBlock() {
        super(ModItems.ONION_SEEDS);
    }

    @Override
    protected ItemLike getBaseSeedId() {
        return ModItems.ONION_SEEDS.get();
    }
}
