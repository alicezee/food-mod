package com.alicezee.foodmod.client;

import com.alicezee.foodmod.FoodMod;
import com.alicezee.foodmod.registry.ModMenus;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import org.lwjgl.glfw.GLFW;

@Mod(value = FoodMod.MODID, dist = Dist.CLIENT)
public class FoodModClient {
    public static final KeyMapping STATS_KEY = new KeyMapping("key.foodmod.stats", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_N, "key.categories.foodmod");

    public FoodModClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @EventBusSubscriber(modid = FoodMod.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    public static class ModBus {
        @SubscribeEvent
        public static void keys(RegisterKeyMappingsEvent event) {
            event.register(STATS_KEY);
        }

        @SubscribeEvent
        public static void screens(RegisterMenuScreensEvent event) {
            event.register(ModMenus.MACHINE.get(), MachineScreen::new);
        }
    }

    @EventBusSubscriber(modid = FoodMod.MODID, value = Dist.CLIENT)
    public static class GameBus {
        @SubscribeEvent
        public static void tick(ClientTickEvent.Post event) {
            Minecraft minecraft = Minecraft.getInstance();
            while (STATS_KEY.consumeClick()) {
                if (minecraft.player != null) {
                    minecraft.setScreen(new StatsScreen());
                }
            }
        }

        @SubscribeEvent
        public static void hud(RenderGuiLayerEvent.Post event) {
            if (event.getName().equals(VanillaGuiLayers.FOOD_LEVEL)) {
                HydrationHud.render(event.getGuiGraphics());
            }
        }

        @SubscribeEvent
        public static void body(RenderPlayerEvent.Pre event) {
            BodyRender.apply(event);
        }

        @SubscribeEvent
        public static void bodyPost(RenderPlayerEvent.Post event) {
            BodyRender.reset(event);
        }

        @SubscribeEvent
        public static void logout(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut event) {
            if (event.getPlayer() != null) {
                BodyRender.forget(event.getPlayer().getUUID());
            }
            ClientNutrition.clearBodies();
        }
    }
}
