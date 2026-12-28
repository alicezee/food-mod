package com.alicezee.foodmod.mixin;

import com.alicezee.foodmod.config.FoodModConfig;
import com.alicezee.foodmod.nutrition.DailyValues;
import com.alicezee.foodmod.player.NutritionEvents;
import com.alicezee.foodmod.player.PlayerNutrition;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public class PlayerMixin {
    @ModifyVariable(method = "causeFoodExhaustion", at = @At("HEAD"), argsOnly = true)
    private float foodmod$fiberExhaustion(float exhaustion) {
        Player player = (Player) (Object) this;
        if (player.level().isClientSide) {
            return exhaustion;
        }
        if (NutritionEvents.data(player).prevFiber < DailyValues.FIBER * 0.50f) {
            return exhaustion * 1.10f;
        }
        return exhaustion;
    }

    @Inject(method = "causeFoodExhaustion", at = @At("HEAD"))
    private void foodmod$drain(float exhaustion, CallbackInfo ci) {
        Player player = (Player) (Object) this;
        if (player.level().isClientSide) {
            return;
        }
        PlayerNutrition data = NutritionEvents.data(player);
        data.drainFromExhaustion(exhaustion, FoodModConfig.EXHAUSTION_TO_KCAL.get().floatValue());
    }
}
