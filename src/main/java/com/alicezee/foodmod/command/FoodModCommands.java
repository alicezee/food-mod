package com.alicezee.foodmod.command;

import com.alicezee.foodmod.network.ModNetworking;
import com.alicezee.foodmod.player.NutritionEvents;
import com.alicezee.foodmod.player.PlayerNutrition;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

public final class FoodModCommands {
    private FoodModCommands() {}

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("foodmod")
                .requires(source -> source.hasPermission(2))
                .then(Commands.literal("view")
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> view(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("reset")
                        .then(Commands.argument("player", EntityArgument.player())
                                .executes(ctx -> reset(ctx.getSource(), EntityArgument.getPlayer(ctx, "player"))))));
    }

    private static int view(CommandSourceStack source, ServerPlayer player) {
        PlayerNutrition data = NutritionEvents.data(player);
        source.sendSuccess(() -> Component.literal(player.getGameProfile().getName()
                + " kcal=" + data.calories
                + " carbs=" + data.carbs
                + " hydration=" + data.hydrationMl
                + " caffeine=" + data.caffeineMg
                + " spice=" + data.spiceTolerance
                + " allergies=" + data.allergyIds()
                + " body=" + data.bodyTier.id), false);
        return 1;
    }

    private static int reset(CommandSourceStack source, ServerPlayer player) {
        NutritionEvents.data(player).resetAll();
        ModNetworking.sync(player);
        source.sendSuccess(() -> Component.translatable("commands.foodmod.reset", player.getGameProfile().getName()), true);
        return 1;
    }
}
