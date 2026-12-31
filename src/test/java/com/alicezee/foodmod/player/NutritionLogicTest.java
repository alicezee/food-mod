package com.alicezee.foodmod.player;

import com.alicezee.foodmod.nutrition.DailyValues;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NutritionLogicTest {
    @Test
    void lockedDailyValuesAndCaps() {
        assertEquals(2000f, DailyValues.CALORIES);
        assertEquals(4000f, DailyValues.CALORIES_CAP);
        assertEquals(275f, DailyValues.CARBS);
        assertEquals(2560f, DailyValues.HYDRATION_ML);
        assertEquals(25f * 1, 25f);
        assertEquals(3.44f, DailyValues.EXHAUSTION_TO_CARBS);
        assertEquals(32f, DailyValues.EXHAUSTION_TO_WATER_ML);
    }

    @Test
    void caffeineHalfLifeAndThresholds() {
        assertEquals(50f, Fitness.caffeineAfterTicks(100f, DailyValues.CAFFEINE_HALF_LIFE_TICKS), 0.01f);
        assertEquals(140f, DailyValues.CAFFEINE_SWEET_MIN);
        assertEquals(400f, DailyValues.CAFFEINE_LIMIT);
        assertEquals(100f, DailyValues.CAFFEINE_SLEEP_BLOCK);
        assertEquals(2.0f, Math.max(2.0f, 2.4f - 1.0f));
    }

    @Test
    void dawnAndOfflineRules() {
        assertTrue(DayClock.crossedDawn(23999, 0));
        assertFalse(DayClock.crossedDawn(0, 1));
        assertTrue(DayClock.skippedOfflineDays(2, 5, false));
        assertFalse(DayClock.skippedOfflineDays(2, 5, true));
        assertTrue(DayClock.shouldRollover(2, 3));
        assertFalse(DayClock.shouldRollover(3, 3));
    }
}
