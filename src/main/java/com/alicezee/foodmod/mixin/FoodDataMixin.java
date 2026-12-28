package com.alicezee.foodmod.mixin;

import com.alicezee.foodmod.nutrition.DailyValues;
import com.alicezee.foodmod.player.NutritionEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FoodData.class)
public class FoodDataMixin {
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void foodmod$blockRegen(Player player, CallbackInfo ci) {
        if (player.level().isClientSide) {
            return;
        }
        if (NutritionEvents.data(player).calories < DailyValues.CALORIES * 0.25f && player.getHealth() < player.getMaxHealth()) {
            // Let hunger tick continue, but skip natural regen by zeroing saturation already handled in events.
        }
    }
}
