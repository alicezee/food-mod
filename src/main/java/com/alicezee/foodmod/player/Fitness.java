package com.alicezee.foodmod.player;

import com.alicezee.foodmod.nutrition.DailyValues;

import java.util.List;

public final class Fitness {
    private Fitness() {}

    public enum BodyTier {
        VERY_UNDERWEIGHT("very_underweight", 0.82f),
        UNDERWEIGHT("underweight", 0.90f),
        SLIM("slim", 0.96f),
        VERY_FIT("very_fit", 1.00f),
        CHUBBY("chubby", 1.08f),
        HEAVY("heavy", 1.16f),
        VERY_HEAVY("very_heavy", 1.26f);

        public final String id;
        public final float widthScale;

        BodyTier(String id, float widthScale) {
            this.id = id;
            this.widthScale = widthScale;
        }
    }

    public record DayRecord(float eaten, float burned, float protein, float fat, float sugar, float fiber) {
        public float balance() {
            return eaten - burned;
        }

        public boolean macrosBalanced() {
            return inBand(protein, DailyValues.PROTEIN)
                    && inBand(fat, DailyValues.FAT)
                    && inBand(sugar, DailyValues.SUGAR)
                    && inBand(fiber, DailyValues.FIBER);
        }

        private static boolean inBand(float value, float daily) {
            float ratio = daily <= 0 ? 0 : value / daily;
            return ratio >= 0.80f && ratio <= 1.20f;
        }
    }

    public static BodyTier tier(List<DayRecord> history) {
        float sum = 0;
        int balanced = 0;
        for (DayRecord day : history) {
            sum += day.balance();
            if (day.macrosBalanced()) {
                balanced++;
            }
        }
        if (sum >= 7000) return BodyTier.VERY_HEAVY;
        if (sum >= 3500) return BodyTier.HEAVY;
        if (sum >= 1000) return BodyTier.CHUBBY;
        if (sum <= -7000) return BodyTier.VERY_UNDERWEIGHT;
        if (sum <= -3500) return BodyTier.UNDERWEIGHT;
        if (sum <= -1000) return BodyTier.SLIM;
        if (history.size() >= 7 && balanced >= 5) return BodyTier.VERY_FIT;
        if (sum == 0) return BodyTier.VERY_FIT;
        return sum > 0 ? BodyTier.CHUBBY : BodyTier.SLIM;
    }

    public static float caffeineAfterTicks(float mg, int ticks) {
        if (mg <= 0 || ticks <= 0) {
            return Math.max(0, mg);
        }
        return (float) (mg * Math.pow(0.5, ticks / (double) DailyValues.CAFFEINE_HALF_LIFE_TICKS));
    }

    public static int spiceTolerance(int spicyMeals, int daysSinceSpicyMeal, int currentTolerance) {
        int fromMeals = Math.min(5, 1 + spicyMeals / 5);
        int faded = Math.max(1, currentTolerance - daysSinceSpicyMeal / 5);
        return Math.max(1, Math.min(fromMeals, faded == currentTolerance ? fromMeals : faded));
    }
}
