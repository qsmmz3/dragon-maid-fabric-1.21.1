package com.example.dragonmaid.item;

import com.example.dragonmaid.accessory.BoneSealBonuses;
import com.example.dragonmaid.compat.StackNbt;
import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public class AncestralBoneSealItem extends DragonAccessoryItem {
    private static final Set<ResourceLocation> EFFECTS = Set.of(ResourceLocation.fromNamespaceAndPath("dragonmaid", "ancestral_bone_seal"));

    public AncestralBoneSealItem() {
        super(new Item.Properties().stacksTo(1));
    }

    protected AncestralBoneSealItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public Set<ResourceLocation> exclusiveEffects(ItemStack stack, DragonBaseEntity dragon) {
        return EFFECTS;
    }

    public static BoneSealBonuses.Skull skull(ItemStack stack) {
        ResourceLocation key = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (key != null && "iceandfire".equals(key.getNamespace())) {
            return switch (key.getPath()) {
                case "dragon_skull_fire" -> BoneSealBonuses.Skull.FIRE;
                case "dragon_skull_ice" -> BoneSealBonuses.Skull.ICE;
                case "dragon_skull_lightning" -> BoneSealBonuses.Skull.LIGHTNING;
                default -> null;
            };
        }
        return null;
    }

    public static int skullStage(ItemStack stack) {
        CompoundTag tag = StackNbt.getTag(stack);
        if (tag != null && tag.contains("Stage", 3)) {
            int stage = tag.getInt("Stage");
            return stage >= 1 && stage <= 5 ? stage : 0;
        }
        return 0;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.dragonmaid.ancestral_bone_seal.anvil").withStyle(ChatFormatting.GRAY));
        if (!showDetails()) {
            tooltip.add(Component.translatable("tooltip.dragonmaid.ancestral_bone_seal.details").withStyle(ChatFormatting.DARK_GRAY));
        } else {
            appendBonuses(stack, tooltip);
        }
    }

    protected static boolean showDetails() {
        return FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT && Screen.hasShiftDown();
    }

    protected static void appendBonuses(ItemStack stack, List<Component> tooltip) {
        BoneSealBonuses bonuses = BoneSealBonuses.read(stack);
        if (bonuses.values().isEmpty()) {
            tooltip.add(Component.translatable("tooltip.dragonmaid.ancestral_bone_seal.empty").withStyle(ChatFormatting.GRAY));
        } else {
            for (BoneSealBonuses.Stat stat : BoneSealBonuses.Stat.values()) {
                int value = bonuses.percent(stat);
                if (value > 0) {
                    tooltip.add(Component.translatable("tooltip.dragonmaid.ancestral_bone_seal." + stat.key, value)
                        .withStyle(ChatFormatting.AQUA));
                }
            }
        }
    }
}
