package com.alicezee.foodmod.network;

import com.alicezee.foodmod.FoodMod;
import com.alicezee.foodmod.player.PlayerNutrition;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SyncNutritionPayload(CompoundTag tag) implements CustomPacketPayload {
    public static final Type<SyncNutritionPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(FoodMod.MODID, "sync_nutrition"));

    public static final StreamCodec<RegistryFriendlyByteBuf, SyncNutritionPayload> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.COMPOUND_TAG, SyncNutritionPayload::tag, SyncNutritionPayload::new);

    public static SyncNutritionPayload of(PlayerNutrition data) {
        CompoundTag tag = (CompoundTag) PlayerNutrition.CODEC.encodeStart(NbtOps.INSTANCE, data).getOrThrow();
        return new SyncNutritionPayload(tag);
    }

    public PlayerNutrition decode() {
        return PlayerNutrition.CODEC.parse(NbtOps.INSTANCE, tag).result().orElseGet(PlayerNutrition::new);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
