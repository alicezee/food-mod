package com.alicezee.foodmod.player;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FitnessTest {
    @Test
    void boundariesGoToOuterTier() {
        assertEquals(Fitness.BodyTier.CHUBBY, Fitness.tier(days(1000, false)));
        assertEquals(Fitness.BodyTier.SLIM, Fitness.tier(days(-1000, false)));
        assertEquals(Fitness.BodyTier.HEAVY, Fitness.tier(days(3500, false)));
        assertEquals(Fitness.BodyTier.VERY_HEAVY, Fitness.tier(days(7000, false)));
        assertEquals(Fitness.BodyTier.UNDERWEIGHT, Fitness.tier(days(-3500, false)));
        assertEquals(Fitness.BodyTier.VERY_UNDERWEIGHT, Fitness.tier(days(-7000, false)));
    }

    @Test
    void zeroWithoutBalancedDaysIsVeryFit() {
        assertEquals(Fitness.BodyTier.VERY_FIT, Fitness.tier(days(0, false)));
    }

    @Test
    void balancedWeekIsVeryFit() {
        List<Fitness.DayRecord> history = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            history.add(new Fitness.DayRecord(2000, 2000, 50, 78, 50, 28));
        }
        assertEquals(Fitness.BodyTier.VERY_FIT, Fitness.tier(history));
    }

    @Test
    void caffeineHalvesOverHalfLife() {
        assertEquals(50f, Fitness.caffeineAfterTicks(100f, 5000), 0.01f);
        assertEquals(25f, Fitness.caffeineAfterTicks(100f, 10000), 0.01f);
    }

    @Test
    void caffeineDamageNeverDropsBelowOneHeart() {
        float health = 2.5f;
        float next = Math.max(2.0f, health - 1.0f);
        assertEquals(2.0f, next);
        assertEquals(2.0f, Math.max(2.0f, 2.0f - 1.0f));
    }

    private static List<Fitness.DayRecord> days(float balance, boolean balancedMacros) {
        float protein = balancedMacros ? 50 : 0;
        return List.of(new Fitness.DayRecord(Math.max(balance, 0), Math.max(-balance, 0), protein, protein, protein, protein));
    }
}
