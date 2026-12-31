package com.alicezee.foodmod.mixin;

import com.alicezee.foodmod.config.FoodModConfig;
import com.alicezee.foodmod.player.NutritionEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Witch;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Witch.class)
public class WitchMixin {
    @Inject(method = "performRangedAttack", at = @At("HEAD"))
    private void foodmod$allergenThrow(LivingEntity target, float velocity, CallbackInfo ci) {
        Witch witch = (Witch) (Object) this;
        if (witch.level().isClientSide || !FoodModConfig.ALLERGIES_ENABLED.get()) {
            return;
        }
        if (target instanceof ServerPlayer player && witch.getRandom().nextFloat() < 0.10f) {
            NutritionEvents.data(player).gainRandomAllergy(player.getRandom());
        }
    }
}
