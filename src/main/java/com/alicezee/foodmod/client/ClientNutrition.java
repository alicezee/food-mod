package com.alicezee.foodmod.client;

import com.alicezee.foodmod.player.PlayerNutrition;

public final class ClientNutrition {
    private static PlayerNutrition data = new PlayerNutrition();

    private ClientNutrition() {}

    public static void set(PlayerNutrition value) {
        data = value;
    }

    public static PlayerNutrition get() {
        return data;
    }
}
