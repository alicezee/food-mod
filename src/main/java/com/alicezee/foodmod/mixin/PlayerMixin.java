package com.alicezee.foodmod.mixin;

import com.alicezee.foodmod.config.FoodModConfig;
import com.alicezee.foodmod.nutrition.DailyValues;
import com.alicezee.foodmod.player.NutritionEvents;
import com.alicezee.foodmod.player.PlayerNutrition;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public class PlayerMixin {
    @Inject(method = "causeFoodExhaustion", at = @At("HEAD"))
    private void foodmod$drain(float exhaustion, CallbackInfo ci) {
        Player player = (Player) (Object) this;
        if (player.level().isClientSide) {
            return;
        }
        PlayerNutrition data = NutritionEvents.data(player);
        float amount = exhaustion;
        if (data.prevFiber < DailyValues.FIBER * 0.50f) {
            amount *= 1.10f;
        }
        data.drainFromExhaustion(amount, FoodModConfig.EXHAUSTION_TO_KCAL.get().floatValue());
    }
}
