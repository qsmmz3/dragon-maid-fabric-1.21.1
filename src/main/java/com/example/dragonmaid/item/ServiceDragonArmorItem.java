package com.example.dragonmaid.item;

import com.iafenvoy.iceandfire.data.DragonArmorMaterial;
import com.iafenvoy.iceandfire.data.DragonArmorPart;
import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import com.iafenvoy.iceandfire.entity.FireDragonEntity;
import com.iafenvoy.iceandfire.entity.IceDragonEntity;
import com.iafenvoy.iceandfire.item.DragonArmorItem;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;

public final class ServiceDragonArmorItem extends DragonArmorItem {
    private final Style style;

    public ServiceDragonArmorItem(int dragonSlot) {
        this(Style.SERVICE, dragonSlot);
    }

    public ServiceDragonArmorItem(Style style, int dragonSlot) {
        super(DragonArmorMaterial.SILVER, requireSlot(dragonSlot));
        this.style = style;
    }

    private static DragonArmorPart requireSlot(int slot) {
        DragonArmorPart[] parts = DragonArmorPart.values();
        if (slot >= 0 && slot < parts.length) {
            return parts[slot];
        } else {
            throw new IllegalArgumentException("Dragon armor slot must be between 0 and 3: " + slot);
        }
    }

    public String getDescriptionId() {
        return this.getOrCreateDescriptionId();
    }

    public static boolean isService(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof ServiceDragonArmorItem;
    }

    public static Style styleOf(ItemStack stack) {
        return stack.getItem() instanceof ServiceDragonArmorItem armor ? armor.style : null;
    }

    public static Style styleOf(ItemStack stack, DragonBaseEntity dragon) {
        Style style = styleOf(stack);
        if (style == null) {
            return null;
        }
        return switch (style) {
            case VIKING -> dragon instanceof FireDragonEntity ? style : null;
            case FROSTSILVER -> dragon instanceof IceDragonEntity ? style : null;
            default -> style;
        };
    }

    public static int dyeColor(ItemStack stack) {
        return stack.isEmpty() ? 16777215 : DyedItemColor.getOrDefault(stack, 16777215) & 16777215;
    }

    public static boolean isSpecialtyArmor(ItemStack stack) {
        return stack.getItem() instanceof ServiceDragonArmorItem armor && armor.style != Style.SERVICE;
    }

    public enum Style {
        SERVICE,
        KIMONO,
        XIA,
        VIKING,
        FROSTSILVER
    }
}
