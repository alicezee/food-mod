package com.alicezee.foodmod.client;

import com.alicezee.foodmod.player.Fitness;
import com.alicezee.foodmod.player.PlayerNutrition;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class ClientNutrition {
    private static PlayerNutrition data = new PlayerNutrition();
    private static final Map<UUID, Fitness.BodyTier> BODIES = new ConcurrentHashMap<>();

    private ClientNutrition() {}

    public static void set(PlayerNutrition value) {
        data = value;
    }

    public static void accept(PlayerNutrition value) {
        data = value;
        var player = net.minecraft.client.Minecraft.getInstance().player;
        if (player != null) {
            BODIES.put(player.getUUID(), value.bodyTier);
        }
    }

    public static PlayerNutrition get() {
        return data;
    }

    public static void setBody(UUID playerId, Fitness.BodyTier tier) {
        BODIES.put(playerId, tier);
    }

    public static Fitness.BodyTier body(UUID playerId) {
        return BODIES.getOrDefault(playerId, Fitness.BodyTier.VERY_FIT);
    }

    public static void clearBodies() {
        BODIES.clear();
    }
}
