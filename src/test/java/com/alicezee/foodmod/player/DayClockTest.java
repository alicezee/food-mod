package com.alicezee.foodmod.player;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DayClockTest {
    @Test
    void dawnCrossDetectsSleepAndNaturalRollover() {
        assertTrue(DayClock.crossedDawn(23990, 0));
        assertTrue(DayClock.crossedDawn(18000, 10));
        assertFalse(DayClock.crossedDawn(10, 11));
        assertFalse(DayClock.crossedDawn(-1, 0));
    }

    @Test
    void offlineDaysAreSkippedWithoutRollover() {
        assertTrue(DayClock.skippedOfflineDays(3, 8, false));
        assertFalse(DayClock.skippedOfflineDays(3, 8, true));
        assertTrue(DayClock.shouldRollover(3, 4));
        assertFalse(DayClock.shouldRollover(4, 4));
    }
}
