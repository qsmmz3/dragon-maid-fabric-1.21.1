package com.example.dragonmaid.recipe;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * 1.2: 自定义合成原料“力量药水”（普通/喷溅/滞留，含 strong/long 变体）。
 * 1.21.1: Forge 的 AbstractIngredient/IIngredientSerializer 已移除，改用 NeoForge 的
 * ICustomIngredient + IngredientType（registry: neoforge:ingredient_serializer）。
 * 数据包 JSON 写法不变：{"type": "dragonmaid:strength_potion"}。
 */
public final class StrengthPotionIngredient {
    private static final List<Holder<Potion>> POTIONS = List.of(Potions.STRENGTH, Potions.LONG_STRENGTH, Potions.STRONG_STRENGTH);

    private StrengthPotionIngredient() {
    }

    public static Ingredient get() {
        List<ItemStack> stacks = new ArrayList<>();
        for (Holder<Potion> potion : POTIONS) {
            stacks.add(PotionContents.createItemStack(net.minecraft.world.item.Items.POTION, potion));
        }
        return Ingredient.of(stacks.toArray(new ItemStack[0]));
    }
}
