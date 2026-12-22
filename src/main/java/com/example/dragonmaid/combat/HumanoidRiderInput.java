package com.example.dragonmaid.combat;

import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import java.util.Map;
import java.util.WeakHashMap;

/** Server-side flags sent by the mounted player: attack, use (breath), shift. */
public final class HumanoidRiderInput {
    public static final int ATTACK = 1;
    public static final int USE = 2;
    public static final int SHIFT = 4;
    public static final int DESCEND = 8;
    private static final Map<DragonBaseEntity, Integer> FLAGS = new WeakHashMap<>();

    private HumanoidRiderInput() {
    }

    public static void set(DragonBaseEntity dragon, int flags) {
        FLAGS.put(dragon, flags);
    }

    public static int get(DragonBaseEntity dragon) {
        return FLAGS.getOrDefault(dragon, 0);
    }

    public static void clear(DragonBaseEntity dragon) {
        FLAGS.remove(dragon);
    }

    public static boolean isDescending(DragonBaseEntity dragon) {
        return (get(dragon) & DESCEND) != 0;
    }
}
