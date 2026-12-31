package com.alicezee.foodmod.mixin;

import com.alicezee.foodmod.config.FoodModConfig;
import com.alicezee.foodmod.nutrition.DailyValues;
import com.alicezee.foodmod.player.NutritionEvents;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Player.class)
public class PlayerMixin {
    @ModifyVariable(method = "causeFoodExhaustion", at = @At("HEAD"), argsOnly = true)
    private float foodmod$fiberExhaustion(float exhaustion) {
        Player player = (Player) (Object) this;
        if (player.level().isClientSide) {
            return exhaustion;
        }
        NutritionEvents.data(player).drainFromExhaustion(exhaustion, FoodModConfig.EXHAUSTION_TO_KCAL.get().floatValue());
        if (NutritionEvents.data(player).prevFiber < DailyValues.FIBER * 0.50f) {
            return exhaustion * 1.10f;
        }
        return exhaustion;
    }
}
