package com.alicezee.foodmod.player;

public final class DayClock {
    private DayClock() {}

    public static boolean crossedDawn(long previousDayTime, long currentDayTime) {
        if (previousDayTime < 0) {
            return false;
        }
        long previous = Math.floorMod(previousDayTime, 24000L);
        long current = Math.floorMod(currentDayTime, 24000L);
        return previous > current && current < 100L;
    }

    public static boolean shouldRollover(long lastSeenDay, long currentDay) {
        return lastSeenDay >= 0 && lastSeenDay < currentDay;
    }

    public static boolean skippedOfflineDays(long lastSeenDay, long currentDay, boolean dawnThisTick) {
        return lastSeenDay >= 0 && lastSeenDay < currentDay && !dawnThisTick;
    }
}
