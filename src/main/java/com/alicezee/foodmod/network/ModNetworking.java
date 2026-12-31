package com.alicezee.foodmod.network;

import com.alicezee.foodmod.player.Fitness;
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
                        ClientPayloadProxy.nutrition(payload);
                    }
                }));
        registrar.playToClient(SyncBodyPayload.TYPE, SyncBodyPayload.STREAM_CODEC, (payload, context) ->
                context.enqueueWork(() -> {
                    if (FMLEnvironment.dist == Dist.CLIENT) {
                        ClientPayloadProxy.body(payload);
                    }
                }));
    }

    public static void sync(ServerPlayer player) {
        PlayerNutrition data = player.getData(ModAttachments.NUTRITION);
        PacketDistributor.sendToPlayer(player, SyncNutritionPayload.of(data));
        data.dirty = false;
        data.lastSyncedCaffeine = data.caffeineMg;
    }

    public static void syncBody(ServerPlayer player) {
        PlayerNutrition data = player.getData(ModAttachments.NUTRITION);
        SyncBodyPayload payload = new SyncBodyPayload(player.getUUID(), data.bodyTier.id);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, payload);
        data.lastSyncedBody = data.bodyTier;
    }

    public static void syncBodyTo(ServerPlayer tracker, ServerPlayer target) {
        PlayerNutrition data = target.getData(ModAttachments.NUTRITION);
        PacketDistributor.sendToPlayer(tracker, new SyncBodyPayload(target.getUUID(), data.bodyTier.id));
    }

    /**
     * Client-only dispatch isolated so dedicated servers never load client classes
     * until a clientbound payload is actually handled.
     */
    public static final class ClientPayloadProxy {
        private ClientPayloadProxy() {}

        public static void nutrition(SyncNutritionPayload payload) {
            com.alicezee.foodmod.client.ClientNutrition.accept(payload.decode());
        }

        public static void body(SyncBodyPayload payload) {
            Fitness.BodyTier tier = Fitness.BodyTier.VERY_FIT;
            for (Fitness.BodyTier value : Fitness.BodyTier.values()) {
                if (value.id.equals(payload.tier())) {
                    tier = value;
                    break;
                }
            }
            com.alicezee.foodmod.client.ClientNutrition.setBody(payload.playerId(), tier);
        }
    }
}
