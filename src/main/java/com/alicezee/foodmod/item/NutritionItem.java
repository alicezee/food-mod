package com.alicezee.foodmod.item;

import com.alicezee.foodmod.nutrition.Allergen;
import com.alicezee.foodmod.nutrition.Nutrition;
import com.alicezee.foodmod.nutrition.NutritionRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;

public class NutritionItem extends Item {
    public NutritionItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        Nutrition nutrition = NutritionRegistry.get(stack);
        tooltip.add(Component.translatable("tooltip.foodmod.nutrition",
                fmt(nutrition.kcal()), fmt(nutrition.carbs()), fmt(nutrition.protein()),
                fmt(nutrition.fat()), fmt(nutrition.sugar()), fmt(nutrition.fiber())).withStyle(ChatFormatting.GRAY));
        if (nutrition.hydrationMl() > 0) {
            tooltip.add(Component.translatable("tooltip.foodmod.hydration", fmt(nutrition.hydrationMl())).withStyle(ChatFormatting.AQUA));
        }
        if (nutrition.caffeineMg() > 0) {
            tooltip.add(Component.translatable("tooltip.foodmod.caffeine", fmt(nutrition.caffeineMg())).withStyle(ChatFormatting.GOLD));
        }
        if (nutrition.heat() > 0) {
            tooltip.add(Component.translatable("tooltip.foodmod.heat", "🌶".repeat(nutrition.heat())).withStyle(ChatFormatting.RED));
        }
        if (!nutrition.allergens().isEmpty()) {
            String names = nutrition.allergens().stream().map(Allergen::getSerializedName).sorted().reduce((a, b) -> a + ", " + b).orElse("");
            tooltip.add(Component.translatable("tooltip.foodmod.allergens", names).withStyle(ChatFormatting.DARK_RED));
        }
    }

    private static String fmt(float value) {
        return value == (int) value ? Integer.toString((int) value) : String.format("%.1f", value);
    }
}
