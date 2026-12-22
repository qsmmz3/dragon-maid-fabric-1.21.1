package com.example.dragonmaid.accessory;

import com.example.dragonmaid.compat.StackNbt;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public enum LivingSealImprint {
    CYCLOPS("cyclops"),
    TROLL("troll"),
    HYDRA("hydra"),
    COCKATRICE("cockatrice"),
    SEA_SERPENT("seaserpent"),
    HIPPOGRYPH("hippogryph"),
    AMPHITHERE("amphithere"),
    STYMPHALIAN("stymphalian");

    private static final LivingSealImprint[] IMPRINTS = values();
    private static final String DATA = "DragonMaidLivingSeal";
    private final String id;

    LivingSealImprint(String id) {
        this.id = id;
    }

    public String translationKey() {
        return "tooltip.dragonmaid.living_bone_seal." + this.id;
    }

    public static LivingSealImprint skull(ItemStack item) {
        ResourceLocation key = BuiltInRegistries.ITEM.getKey(item.getItem());
        if (key != null && "iceandfire".equals(key.getNamespace())) {
            for (LivingSealImprint imprint : IMPRINTS) {
                if (key.getPath().equals(imprint.id + "_skull")) {
                    return imprint;
                }
            }
        }
        return null;
    }

    public static int unlockedMask(ItemStack stack) {
        CompoundTag data = StackNbt.getTagElement(stack, DATA);
        int mask = 0;
        if (data != null) {
            for (LivingSealImprint imprint : IMPRINTS) {
                if (data.getBoolean(imprint.id)) {
                    mask |= imprint.bit();
                }
            }
        }
        return mask;
    }

    public int bit() {
        return 1 << this.ordinal();
    }

    public boolean in(int mask) {
        return (mask & this.bit()) != 0;
    }

    public boolean unlocked(ItemStack stack) {
        CompoundTag data = StackNbt.getTagElement(stack, DATA);
        return data != null && data.getBoolean(this.id);
    }

    public boolean unlock(ItemStack stack) {
        if (this.unlocked(stack)) {
            return false;
        }
        CompoundTag root = StackNbt.getTag(stack);
        if (root == null) {
            root = new CompoundTag();
        }
        CompoundTag data = root.contains(DATA, 10) ? root.getCompound(DATA) : new CompoundTag();
        data.putBoolean(this.id, true);
        data.remove("Active");
        root.put(DATA, data);
        StackNbt.setTag(stack, root);
        return true;
    }

    public static int unlockedCount(ItemStack stack) {
        return Integer.bitCount(unlockedMask(stack));
    }

    public static int appearanceStage(ItemStack stack) {
        return Math.min(3, 1 + 3 * unlockedCount(stack) / IMPRINTS.length);
    }
}
