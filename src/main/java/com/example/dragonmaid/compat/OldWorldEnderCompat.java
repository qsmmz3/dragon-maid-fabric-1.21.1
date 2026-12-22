package com.example.dragonmaid.compat;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Enigmatic Legacy / Curios integration is optional; the Fabric build ships without those mods. */
public final class OldWorldEnderCompat {
    private OldWorldEnderCompat() {
    }

    public static boolean available() {
        return false;
    }

    public static ItemStack equippedSeal(Player player) {
        return ItemStack.EMPTY;
    }
}
