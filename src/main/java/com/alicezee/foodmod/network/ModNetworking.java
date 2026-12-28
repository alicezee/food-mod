package com.alicezee.foodmod.network;

import com.alicezee.foodmod.client.ClientNutrition;
import com.alicezee.foodmod.player.PlayerNutrition;
import com.alicezee.foodmod.registry.ModAttachments;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ModNetworking {
    private ModNetworking() {}

    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(SyncNutritionPayload.TYPE, SyncNutritionPayload.STREAM_CODEC, (payload, context) ->
                context.enqueueWork(() -> {
                    if (FMLEnvironment.dist == Dist.CLIENT) {
                        ClientNutrition.set(payload.decode());
                    }
                }));
    }

    public static void sync(ServerPlayer player) {
        PlayerNutrition data = player.getData(ModAttachments.NUTRITION);
        PacketDistributor.sendToPlayer(player, SyncNutritionPayload.of(data));
        data.dirty = false;
    }
}
