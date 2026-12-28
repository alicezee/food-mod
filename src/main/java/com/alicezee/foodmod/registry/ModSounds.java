package com.alicezee.foodmod.registry;

import com.alicezee.foodmod.FoodMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, FoodMod.MODID);

    public static final DeferredHolder<SoundEvent, SoundEvent> MACHINE_WORK = sound("machine_work");
    public static final DeferredHolder<SoundEvent, SoundEvent> MACHINE_FINISH = sound("machine_finish");
    public static final DeferredHolder<SoundEvent, SoundEvent> MACHINE_INSERT = sound("machine_insert");

    private ModSounds() {}

    private static DeferredHolder<SoundEvent, SoundEvent> sound(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath(FoodMod.MODID, name)));
    }
}
