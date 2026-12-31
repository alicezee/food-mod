package com.alicezee.foodmod.client;

import com.alicezee.foodmod.config.FoodModConfig;
import com.alicezee.foodmod.nutrition.DailyValues;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

public final class HydrationHud {
    private HydrationHud() {}

    public static void render(GuiGraphics graphics) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui) {
            return;
        }
        int width = minecraft.getWindow().getGuiScaledWidth();
        int height = minecraft.getWindow().getGuiScaledHeight();
        int x = width / 2 + 91;
        int y = height - 49;
        switch (FoodModConfig.HYDRATION_HUD_POSITION.get()) {
            case BELOW_HUNGER -> y = height - 29;
            case TOP_LEFT -> {
                x = 10;
                y = 10;
            }
            case TOP_RIGHT -> {
                x = width - 90;
                y = 10;
            }
            default -> {
            }
        }
        float ratio = ClientNutrition.get().hydrationMl / DailyValues.HYDRATION_ML;
        int filled = Math.round(ratio * 10);
        for (int i = 0; i < 10; i++) {
            int dx = x - i * 8 - 9;
            int color = i < filled ? 0xFF3A7BD5 : 0xFF1B3A4B;
            graphics.fill(dx, y, dx + 7, y + 7, color);
            graphics.fill(dx + 2, y - 2, dx + 5, y, color);
        }
    }
}
