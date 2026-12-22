package com.example.dragonmaid.combat;

import com.example.dragonmaid.accessory.BoneSealBonuses;

/** Minimal helpers kept for tooltips; player-side Enigmatic Legacy integration is optional. */
public final class OldWorldEnderCombat {
    private OldWorldEnderCombat() {
    }

    public static double rangedDamagePercent(BoneSealBonuses bonuses) {
        return (bonuses.percent(BoneSealBonuses.Stat.FIRE_BREATH)
            + bonuses.percent(BoneSealBonuses.Stat.ICE_BREATH)
            + bonuses.percent(BoneSealBonuses.Stat.LIGHTNING_BREATH)) / 5.0;
    }

    public static double dragonMatchupPercent(BoneSealBonuses bonuses, BoneSealBonuses.Stat stat) {
        return bonuses.percent(stat) / 2.0;
    }
}
