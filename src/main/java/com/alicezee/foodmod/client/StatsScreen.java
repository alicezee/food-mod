package com.alicezee.foodmod.client;

import com.alicezee.foodmod.nutrition.Allergen;
import com.alicezee.foodmod.nutrition.DailyValues;
import com.alicezee.foodmod.player.Fitness;
import com.alicezee.foodmod.player.PlayerNutrition;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class StatsScreen extends Screen {
    private boolean fitnessTab;

    public StatsScreen() {
        super(Component.translatable("screen.foodmod.stats"));
    }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(Component.translatable("screen.foodmod.tab.nutrition"), b -> fitnessTab = false)
                .bounds(width / 2 - 154, 16, 150, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("screen.foodmod.tab.fitness"), b -> fitnessTab = true)
                .bounds(width / 2 + 4, 16, 150, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        PlayerNutrition data = ClientNutrition.get();
        if (fitnessTab) {
            renderFitness(graphics, data);
        } else {
            renderNutrition(graphics, data, mouseX, mouseY);
        }
    }

    private void renderNutrition(GuiGraphics graphics, PlayerNutrition data, int mouseX, int mouseY) {
        int left = width / 2 - 150;
        int right = width / 2 + 10;
        bar(graphics, left, 48, "Calories", data.calories, DailyValues.CALORIES, data.calories < 500, mouseX, mouseY, "No natural health regeneration");
        bar(graphics, left, 72, "Carbs", data.carbs, DailyValues.CARBS, data.carbs < DailyValues.CARBS * 0.25f, mouseX, mouseY, "Mining Fatigue I");
        bar(graphics, left, 96, "Hydration", data.hydrationMl, DailyValues.HYDRATION_ML, data.hydrationMl < 640, mouseX, mouseY, "Can't sprint");
        bar(graphics, right, 48, "Protein", data.proteinToday, DailyValues.PROTEIN, data.prevProtein < 25, mouseX, mouseY, "Weakness I");
        bar(graphics, right, 72, "Fat", data.fatToday, DailyValues.FAT, data.prevFat < 39, mouseX, mouseY, "Food restores 25% less saturation");
        bar(graphics, right, 96, "Sugar", data.sugarToday, DailyValues.SUGAR, data.prevSugar < 25, mouseX, mouseY, "-10% attack speed");
        bar(graphics, right, 120, "Fiber", data.fiberToday, DailyValues.FIBER, data.prevFiber < 14, mouseX, mouseY, "Hunger drains 10% faster");

        int caffeineY = 150;
        graphics.drawString(font, "Caffeine: " + Math.round(data.caffeineMg) + " mg", left, caffeineY, 0xFFFFFF);
        int barX = left;
        int barW = 200;
        graphics.fill(barX, caffeineY + 12, barX + barW, caffeineY + 22, 0xFF333333);
        int sweetStart = barX + Math.round(barW * DailyValues.CAFFEINE_SWEET_MIN / 500f);
        int sweetEnd = barX + Math.round(barW * DailyValues.CAFFEINE_LIMIT / 500f);
        graphics.fill(sweetStart, caffeineY + 12, sweetEnd, caffeineY + 22, 0xFF2E8B57);
        int limit = barX + Math.round(barW * DailyValues.CAFFEINE_LIMIT / 500f);
        graphics.fill(limit, caffeineY + 10, limit + 1, caffeineY + 24, 0xFFFF5555);
        int fill = barX + Math.round(barW * Math.min(1f, data.caffeineMg / 500f));
        graphics.fill(barX, caffeineY + 14, fill, caffeineY + 20, 0xFFD4A017);

        graphics.drawString(font, "Spice tolerance: " + "🌶".repeat(data.spiceTolerance), left, 180, 0xFF5555);
        String allergies = data.allergies.isEmpty() ? "None known" : data.allergies.stream().map(Allergen::getSerializedName).sorted().reduce((a, b) -> a + ", " + b).orElse("");
        graphics.drawString(font, "Allergies: " + allergies, left, 194, 0xFFFFFF);
        graphics.drawString(font, "Body: " + data.bodyTier.id.replace('_', ' '), left, 208, 0xFFFFFF);
    }

    private void renderFitness(GuiGraphics graphics, PlayerNutrition data) {
        graphics.drawString(font, "Last 7 days", width / 2 - 150, 48, 0xFFFFFF);
        int y = 64;
        float sum = 0;
        for (int i = 0; i < data.history.size(); i++) {
            Fitness.DayRecord day = data.history.get(i);
            sum += day.balance();
            graphics.drawString(font, "Day " + (i + 1) + ": eaten " + Math.round(day.eaten()) + " burned " + Math.round(day.burned())
                    + " P" + Math.round(day.protein()) + " F" + Math.round(day.fat()) + " S" + Math.round(day.sugar()) + " Fi" + Math.round(day.fiber()), width / 2 - 150, y, 0xDDDDDD);
            y += 12;
        }
        graphics.drawString(font, "7-day balance: " + Math.round(sum) + "  Look: " + data.bodyTier.id.replace('_', ' '), width / 2 - 150, y + 8, 0xFFFFFF);
    }

    private void bar(GuiGraphics graphics, int x, int y, String name, float value, float max, boolean low, int mouseX, int mouseY, String effect) {
        graphics.drawString(font, name, x, y, low ? 0xFF5555 : 0xFFFFFF);
        graphics.fill(x, y + 10, x + 140, y + 18, 0xFF222222);
        int w = Math.round(140 * Math.min(1f, value / max));
        graphics.fill(x, y + 10, x + w, y + 18, low ? 0xFFAA3333 : 0xFF3A7BD5);
        int bandStart = x + Math.round(140 * 0.80f);
        int bandEnd = x + Math.round(140 * 1.00f);
        graphics.fill(bandStart, y + 10, Math.min(bandEnd, x + 140), y + 11, 0xFF88FF88);
        graphics.drawString(font, Math.round(value) + "/" + Math.round(max), x + 90, y, 0xAAAAAA);
        if (low) {
            graphics.drawString(font, "!", x + 132, y, 0xFF5555);
            if (mouseX >= x && mouseX <= x + 140 && mouseY >= y && mouseY <= y + 18) {
                graphics.renderTooltip(font, Component.literal(effect), mouseX, mouseY);
            }
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
