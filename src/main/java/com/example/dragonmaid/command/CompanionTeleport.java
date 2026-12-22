package com.example.dragonmaid.command;

import com.example.dragonmaid.compat.PersistentData;
import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import net.minecraft.world.entity.player.Player;

/** 1.2: /dragonmaid teleport on|off — per-player switch disabling automatic companion teleport. */
public final class CompanionTeleport {
    private static final String KEY = "DragonMaidDisableAutoTeleport";

    private CompanionTeleport() {
    }

    public static boolean enabled(Player player) {
        return !PersistentData.get(player).getBoolean(KEY);
    }

    public static boolean allowed(DragonBaseEntity dragon) {
        if (dragon.getOwner() instanceof Player player && !enabled(player)) {
            return false;
        }
        return true;
    }

    public static void set(Player player, boolean enabled) {
        if (enabled) {
            PersistentData.get(player).remove(KEY);
        } else {
            PersistentData.get(player).putBoolean(KEY, true);
        }
    }
}