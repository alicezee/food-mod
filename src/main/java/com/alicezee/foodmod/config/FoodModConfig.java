package com.alicezee.foodmod.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class FoodModConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue DIRTY_WATER_ENABLED = BUILDER
            .comment("Turns dirty water and purifying on or off.")
            .define("dirtyWaterEnabled", true);

    public static final ModConfigSpec.BooleanValue SPICE_FIRE_ENABLED = BUILDER
            .comment("Turns the spice fire effect on or off.")
            .define("spiceFireEnabled", true);

    public static final ModConfigSpec.BooleanValue ALLERGIES_ENABLED = BUILDER
            .comment("Turns allergies on or off.")
            .define("allergiesEnabled", true);

    public static final ModConfigSpec.BooleanValue CAFFEINE_EFFECTS_ENABLED = BUILDER
            .comment("Turns caffeine effects on or off.")
            .define("caffeineEffectsEnabled", true);

    public static final ModConfigSpec.BooleanValue BODY_LOOKS_ENABLED = BUILDER
            .comment("Shows or hides body looks.")
            .define("bodyLooksEnabled", true);

    public static final ModConfigSpec.BooleanValue BODY_EFFECTS_ENABLED = BUILDER
            .comment("Turns body effects on or off.")
            .define("bodyEffectsEnabled", true);

    public static final ModConfigSpec.EnumValue<HydrationHudPosition> HYDRATION_HUD_POSITION = BUILDER
            .comment("Moves the hydration bar. Default is above the hunger bar.")
            .defineEnum("hydrationHudPosition", HydrationHudPosition.ABOVE_HUNGER);

    public static final ModConfigSpec.DoubleValue EXHAUSTION_TO_KCAL = BUILDER
            .comment("Locked calibration. Changing it breaks the locked balance.")
            .defineInRange("exhaustionToKcal", 25.0, 0.0, 1000.0);

    public static final ModConfigSpec SPEC = BUILDER.build();

    private FoodModConfig() {}

    public enum HydrationHudPosition {
        ABOVE_HUNGER,
        BELOW_HUNGER,
        TOP_LEFT,
        TOP_RIGHT
    }
}
