package com.example.dragonmaid.item;

import com.example.dragonmaid.accessory.BoneSealBonuses;
import com.example.dragonmaid.accessory.LivingSealImprint;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class BoneSealAnvil {
    public static final int TOO_EXPENSIVE = 40;
    private static final int FIRST_IMPRINT_COST = 5;

    private BoneSealAnvil() {
    }

    public record Result(ItemStack output, int cost, int materialCost) {
    }

    public static boolean capped(ItemStack seal, ItemStack material) {
        if (!acceptsDragonSkulls(seal) || AncestralBoneSealItem.skullStage(material) == 0) {
            return false;
        }
        BoneSealBonuses.Skull skull = AncestralBoneSealItem.skull(material);
        return skull != null && !BoneSealBonuses.read(seal).canUpgrade(skull);
    }

    public static Result update(ItemStack left, ItemStack right, String name) {
        if (left.is(ModItems.LIVING_BONE_SEAL.get()) || left.is(ModItems.OLD_WORLD_ENDER_SEAL.get())) {
            LivingSealImprint imprint = LivingSealImprint.skull(right);
            if (imprint != null) {
                if (!imprint.unlocked(left)) {
                    ItemStack output = left.copyWithCount(1);
                    imprint.unlock(output);
                    return setResult(output, left, 5 + LivingSealImprint.unlockedCount(left), 1, name);
                }
                return null;
            }
        }
        if (acceptsDragonSkulls(left)) {
            BoneSealBonuses.Skull skull = AncestralBoneSealItem.skull(right);
            int stage = AncestralBoneSealItem.skullStage(right);
            if (skull != null && stage != 0) {
                BoneSealBonuses bonuses = BoneSealBonuses.read(left);
                if (bonuses.canUpgrade(skull)) {
                    ItemStack output = left.copyWithCount(1);
                    bonuses.applyUpgrade(output, skull, stage);
                    return setResult(output, left, stage, 1, name);
                }
            }
        }
        return null;
    }

    private static boolean acceptsDragonSkulls(ItemStack seal) {
        return seal.is(ModItems.ANCESTRAL_BONE_SEAL.get()) || seal.is(ModItems.OLD_WORLD_ENDER_SEAL.get());
    }

    private static Result setResult(ItemStack output, ItemStack left, int cost, int materialCost, String name) {
        if (name != null && !name.isBlank() && !name.equals(left.getHoverName().getString())) {
            output.set(DataComponents.CUSTOM_NAME, Component.literal(name));
        } else if (name != null && name.isBlank() && left.has(DataComponents.CUSTOM_NAME)) {
            output.remove(DataComponents.CUSTOM_NAME);
        }
        return new Result(output, cost, materialCost);
    }
}
