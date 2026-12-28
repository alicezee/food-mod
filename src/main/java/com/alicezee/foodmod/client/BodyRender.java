package com.alicezee.foodmod.client;

import com.alicezee.foodmod.config.FoodModConfig;
import com.alicezee.foodmod.player.Fitness;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class BodyRender {
    private static final Map<UUID, Float> CURRENT = new HashMap<>();

    private BodyRender() {}

    public static void apply(RenderPlayerEvent.Pre event) {
        if (!FoodModConfig.BODY_LOOKS_ENABLED.get()) {
            return;
        }
        Player player = event.getEntity();
        Fitness.BodyTier tier = Fitness.BodyTier.VERY_FIT;
        if (Minecraft.getInstance().player != null && player.getUUID().equals(Minecraft.getInstance().player.getUUID())) {
            tier = ClientNutrition.get().bodyTier;
        }
        float target = tier.widthScale;
        float current = CURRENT.getOrDefault(player.getUUID(), 1.0f);
        current += (target - current) * 0.08f;
        CURRENT.put(player.getUUID(), current);
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.scale(current, 1.0f, current);
    }

    public static void reset(RenderPlayerEvent.Post event) {
        if (!FoodModConfig.BODY_LOOKS_ENABLED.get()) {
            return;
        }
        event.getPoseStack().popPose();
    }
}
