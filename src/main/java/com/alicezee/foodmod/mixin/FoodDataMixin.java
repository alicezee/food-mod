package com.alicezee.foodmod.mixin;

import com.alicezee.foodmod.nutrition.DailyValues;
import com.alicezee.foodmod.player.NutritionEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(FoodData.class)
public class FoodDataMixin {
    @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;heal(F)V"))
    private void foodmod$blockLowCalorieRegen(Player player, float amount) {
        if (player.level().isClientSide || NutritionEvents.data(player).calories >= DailyValues.CALORIES * 0.25f) {
            player.heal(amount);
        }
    }
}
