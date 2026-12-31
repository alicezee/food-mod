package com.alicezee.foodmod.datagen;

import com.alicezee.foodmod.FoodMod;
import com.alicezee.foodmod.registry.ModBlocks;
import com.alicezee.foodmod.registry.ModItems;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.LanguageProvider;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ModLang extends LanguageProvider {
    public ModLang(PackOutput output) {
        super(output, FoodMod.MODID, "en_us");
    }

    @Override
    protected void addTranslations() {
        add("itemGroup.foodmod", "Food Mod");
        add("key.foodmod.stats", "Open Nutrition Stats");
        add("key.categories.foodmod", "Food Mod");
        add("screen.foodmod.stats", "Nutrition");
        add("screen.foodmod.tab.nutrition", "Nutrition");
        add("screen.foodmod.tab.fitness", "Last 7 Days");
        add("tooltip.foodmod.nutrition", "%s kcal  C%s P%s F%s S%s Fi%s");
        add("tooltip.foodmod.hydration", "Hydration: %s mL");
        add("tooltip.foodmod.caffeine", "Caffeine: %s mg");
        add("tooltip.foodmod.heat", "Heat: %s");
        add("tooltip.foodmod.allergens", "Allergens: %s");
        add("message.foodmod.allergies", "You have %s allergies.");
        add("message.foodmod.too_awake", "You are too awake to sleep.");
        add("commands.foodmod.reset", "Reset nutrition data for %s");
        add("foodmod.configuration.title", "Food Mod Config");

        ModItems.ITEMS.getEntries().forEach(item -> addItemName(item));
        ModBlocks.BLOCKS.getEntries().forEach(block -> add(block.get(), pretty(block.getId().getPath())));
    }

    private void addItemName(DeferredHolder<Item, ? extends Item> item) {
        if (item.getId().getPath().equals("allergy_relief")) {
            add(item.get(), "Potion of Allergy Relief");
            return;
        }
        if (item.get() instanceof BlockItem) {
            return;
        }
        add(item.get(), pretty(item.getId().getPath()));
    }

    private static String pretty(String path) {
        String[] parts = path.split("_");
        StringBuilder builder = new StringBuilder();
        for (String part : parts) {
            if (!builder.isEmpty()) builder.append(' ');
            builder.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return builder.toString();
    }
}
