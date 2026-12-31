package com.alicezee.foodmod.client;

import com.alicezee.foodmod.config.FoodModConfig;
import com.alicezee.foodmod.player.Fitness;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class BodyRender {
    private static final Map<UUID, Float> CURRENT = new ConcurrentHashMap<>();

    private BodyRender() {}

    public static void apply(RenderPlayerEvent.Pre event) {
        if (!FoodModConfig.BODY_LOOKS_ENABLED.get()) {
            return;
        }
        Player player = event.getEntity();
        Fitness.BodyTier tier = ClientNutrition.body(player.getUUID());
        float target = tier.widthScale;
        float current = CURRENT.getOrDefault(player.getUUID(), target);
        current += (target - current) * 0.08f;
        CURRENT.put(player.getUUID(), current);
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.scale(current, 1.0f, current);
    }

    public static void forget(UUID playerId) {
        CURRENT.remove(playerId);
    }

    public static void reset(RenderPlayerEvent.Post event) {
        if (!FoodModConfig.BODY_LOOKS_ENABLED.get()) {
            return;
        }
        event.getPoseStack().popPose();
    }
}
