package com.example.dragonmaid.compat;

import net.minecraft.nbt.CompoundTag;

/** Implemented on Entity by mixin so persistent data survives save/load. */
public interface PersistentDataHolder {
    CompoundTag dragonmaid$getPersistentData();
}
