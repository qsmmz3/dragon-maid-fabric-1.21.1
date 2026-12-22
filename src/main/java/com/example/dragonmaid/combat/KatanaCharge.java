package com.example.dragonmaid.combat;

import net.minecraft.util.Mth;

/** 1.2.9 太刀蓄力拔刀斩的数值。 */
public final class KatanaCharge {
    public static final int STAGE_COUNT = 3;
    public static final int STAGE_TICKS = 20;
    public static final int FULL_TICKS = STAGE_TICKS * STAGE_COUNT;
    public static final double MIN_RADIUS = 3.0;
    public static final double REACH_PER_STAGE = 0.5;
    public static final float ARC_DEGREES = 240.0F;

    private KatanaCharge() {
    }

    public static float progress(int ticks, int stageTicks) {
        int full = stageTicks * STAGE_COUNT;
        return (float)Mth.clamp(ticks, 0, full) / (float)full;
    }

    public static int stage(int ticks, int stageTicks) {
        int full = stageTicks * STAGE_COUNT;
        return (int)(Mth.clamp(ticks, 0, full - 1) / (float)stageTicks);
    }

    public static double radius(double charge) {
        return MIN_RADIUS + stage(Mth.floor(charge * FULL_TICKS), STAGE_TICKS) * REACH_PER_STAGE;
    }

    public static double lightArmorMultiplier(int armor) {
        int missing = Math.max(0, 10 - Math.max(0, armor));
        return 1.0 + missing * 0.05;
    }
}
