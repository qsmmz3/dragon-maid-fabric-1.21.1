package com.example.dragonmaid.compat;

import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import dev.architectury.registry.menu.MenuRegistry;
import net.minecraft.server.level.ServerPlayer;

/** Opens the Ice and Fire dragon screen from the server on Fabric. */
public final class DragonScreens {
    private DragonScreens() { }

    public static void open(ServerPlayer player, DragonBaseEntity dragon) {
        MenuRegistry.openExtendedMenu(player, dragon);
    }
}
