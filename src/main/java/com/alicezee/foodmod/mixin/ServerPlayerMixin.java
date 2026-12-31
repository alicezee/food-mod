package com.alicezee.foodmod.mixin;

import com.alicezee.foodmod.config.FoodModConfig;
import com.alicezee.foodmod.nutrition.DailyValues;
import com.alicezee.foodmod.player.NutritionEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayer.class)
public class ServerPlayerMixin {
    @Inject(method = "startSleepInBed", at = @At("HEAD"), cancellable = true)
    private void foodmod$caffeineSleep(BlockPos pos, CallbackInfoReturnable<com.mojang.datafixers.util.Either<Player.BedSleepingProblem, net.minecraft.util.Unit>> cir) {
        ServerPlayer player = (ServerPlayer) (Object) this;
        if (FoodModConfig.CAFFEINE_EFFECTS_ENABLED.get() && NutritionEvents.data(player).caffeineMg >= DailyValues.CAFFEINE_SLEEP_BLOCK) {
            player.displayClientMessage(Component.translatable("message.foodmod.too_awake"), true);
            cir.setReturnValue(com.mojang.datafixers.util.Either.left(Player.BedSleepingProblem.OTHER_PROBLEM));
        }
    }
}
