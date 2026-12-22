package com.example.dragonmaid.menu;

import com.example.dragonmaid.data.CompanionAffinity;
import com.example.dragonmaid.data.DragonForms;
import com.example.dragonmaid.network.AccessoryMenuAction;
import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

public final class RelationshipMenu extends AbstractContainerMenu {
    public static final int OPEN = 6;
    private final DragonBaseEntity dragon;
    private final Player viewer;
    private int hundredths = -1;

    public RelationshipMenu(int id, Inventory inventory, FriendlyByteBuf buffer) {
        this(id, inventory, readDragon(inventory, buffer));
    }

    public RelationshipMenu(int id, Inventory inventory, DragonBaseEntity dragon) {
        super((MenuType<?>)ModMenus.RELATIONSHIP.get(), id);
        this.dragon = dragon;
        this.viewer = inventory.player;
        this.addDataSlot(new DataSlot() {
            @Override
            public int get() {
                return RelationshipMenu.this.viewer instanceof ServerPlayer && RelationshipMenu.this.stillValid(RelationshipMenu.this.viewer)
                    ? (int)Math.round(CompanionAffinity.value(dragon) * 100.0)
                    : RelationshipMenu.this.hundredths;
            }

            @Override
            public void set(int value) {
                RelationshipMenu.this.hundredths = value;
            }
        });
    }

    private static DragonBaseEntity readDragon(Inventory inventory, FriendlyByteBuf buffer) {
        int id = buffer.readVarInt();
        UUID uuid = buffer.readUUID();
        return inventory.player.level().getEntity(id) instanceof DragonBaseEntity dragon && dragon.getUUID().equals(uuid) ? dragon : null;
    }

    public DragonBaseEntity dragon() {
        return this.dragon;
    }

    public int hundredths() {
        return this.hundredths;
    }

    @Override
    public boolean stillValid(Player player) {
        return player == this.viewer && DragonForms.canManage(this.dragon, player);
    }

    @Override
    public boolean clickMenuButton(Player player, int button) {
        if (player instanceof ServerPlayer serverPlayer && player.containerMenu == this && this.stillValid(player)) {
            switch (button) {
                case 1:
                    com.example.dragonmaid.compat.DragonScreens.open(serverPlayer, this.dragon);
                    return true;
                case 2:
                    return AccessoryMenuAction.openKnowledge(serverPlayer, this.dragon);
                case 3:
                    return AccessoryMenuAction.open(serverPlayer, this.dragon);
                case 4:
                    return AccessoryMenuAction.transform(serverPlayer, this.dragon);
                default:
                    return false;
            }
        }
        return false;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }
}
