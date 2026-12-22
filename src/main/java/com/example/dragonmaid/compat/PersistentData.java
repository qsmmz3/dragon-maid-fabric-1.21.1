package com.example.dragonmaid.compat;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;

/** Per-entity persistent tag replacement for NeoForge's Entity#getPersistentData. */
public final class PersistentData {
    private static final Map<Entity, CompoundTag> FALLBACK = new WeakHashMap<>();

    public static CompoundTag get(Entity entity) {
        if (entity instanceof PersistentDataHolder holder) {
            return holder.dragonmaid$getPersistentData();
        }
        return FALLBACK.computeIfAbsent(entity, ignored -> new CompoundTag());
    }

    private PersistentData() {
    }
}
