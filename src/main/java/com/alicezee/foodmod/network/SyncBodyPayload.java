package com.alicezee.foodmod.network;

import com.alicezee.foodmod.FoodMod;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.UUID;

public record SyncBodyPayload(UUID playerId, String tier) implements CustomPacketPayload {
    public static final Type<SyncBodyPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(FoodMod.MODID, "sync_body"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncBodyPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8.map(UUID::fromString, UUID::toString), SyncBodyPayload::playerId,
                    ByteBufCodecs.STRING_UTF8, SyncBodyPayload::tier,
                    SyncBodyPayload::new
            );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
