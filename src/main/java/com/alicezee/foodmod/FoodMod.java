package com.alicezee.foodmod;

import com.alicezee.foodmod.command.FoodModCommands;
import com.alicezee.foodmod.config.FoodModConfig;
import com.alicezee.foodmod.network.ModNetworking;
import com.alicezee.foodmod.player.NutritionEvents;
import com.alicezee.foodmod.registry.ModAttachments;
import com.alicezee.foodmod.registry.ModBlockEntities;
import com.alicezee.foodmod.registry.ModBlocks;
import com.alicezee.foodmod.registry.ModCreativeTabs;
import com.alicezee.foodmod.registry.ModItems;
import com.alicezee.foodmod.registry.ModMenus;
import com.alicezee.foodmod.registry.ModRecipes;
import com.alicezee.foodmod.registry.ModSounds;
import com.alicezee.foodmod.worldgen.ModFeatures;
import com.mojang.logging.LogUtils;
import net.minecraft.world.level.GameRules;
import net.neoforged.bus.api.IEventBus;
import com.alicezee.foodmod.nutrition.NutritionRegistry;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;

@Mod(FoodMod.MODID)
public class FoodMod {
    public static final String MODID = "foodmod";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final GameRules.Key<GameRules.BooleanValue> DAY_ROLLOVER =
            GameRules.register("foodmodDayRollover", GameRules.Category.PLAYER, GameRules.BooleanValue.create(true));

    public FoodMod(IEventBus modBus, ModContainer container) {
        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModMenus.MENUS.register(modBus);
        ModCreativeTabs.TABS.register(modBus);
        ModAttachments.ATTACHMENT_TYPES.register(modBus);
        ModSounds.SOUNDS.register(modBus);
        ModRecipes.RECIPE_TYPES.register(modBus);
        ModRecipes.RECIPE_SERIALIZERS.register(modBus);
        ModFeatures.FEATURES.register(modBus);

        modBus.addListener(ModNetworking::register);
        modBus.addListener(NutritionEvents::registerCapabilities);
        modBus.addListener(this::commonSetup);

        container.registerConfig(ModConfig.Type.COMMON, FoodModConfig.SPEC);

        NeoForge.EVENT_BUS.register(NutritionEvents.class);
        NeoForge.EVENT_BUS.register(com.alicezee.foodmod.player.WorldLootEvents.class);
        NeoForge.EVENT_BUS.register(FoodModCommands.class);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(NutritionRegistry::registerModItems);
    }
}
