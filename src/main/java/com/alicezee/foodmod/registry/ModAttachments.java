package com.alicezee.foodmod.registry;

import com.alicezee.foodmod.FoodMod;
import com.alicezee.foodmod.player.PlayerNutrition;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public final class ModAttachments {
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, FoodMod.MODID);

    public static final Supplier<AttachmentType<PlayerNutrition>> NUTRITION = ATTACHMENT_TYPES.register(
            "nutrition",
            () -> AttachmentType.builder(PlayerNutrition::new)
                    .serialize(PlayerNutrition.CODEC)
                    .copyOnDeath()
                    .build()
    );

    private ModAttachments() {}
}
