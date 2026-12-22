package com.example.dragonmaid.mixin;

import com.example.dragonmaid.compat.PersistentDataHolder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Fabric port of NeoForge's Entity#getPersistentData: stores the per-entity tag under
 * "NeoForgeData" (same key Read/Write paths and RecallTracking expect) and persists it with the
 * entity NBT so recall tokens survive chunk saves and reloads.
 *
 * addAdditionalSaveData/readAdditionalSaveData are abstract on Entity, so we hook the concrete
 * saveWithoutId/load entry points instead (both call the abstract data methods).
 */
@Mixin(Entity.class)
public abstract class EntityPersistentDataMixin implements PersistentDataHolder {
    @Unique
    private CompoundTag dragonmaid$persistentData;

    @Override
    public CompoundTag dragonmaid$getPersistentData() {
        if (this.dragonmaid$persistentData == null) {
            this.dragonmaid$persistentData = new CompoundTag();
        }
        return this.dragonmaid$persistentData;
    }

    @Inject(method = {"saveWithoutId"}, at = {@At("TAIL")})
    private void dragonmaid$savePersistentData(CompoundTag tag, CallbackInfoReturnable<CompoundTag> cir) {
        if (this.dragonmaid$persistentData != null && !this.dragonmaid$persistentData.isEmpty()) {
            tag.put("NeoForgeData", this.dragonmaid$persistentData.copy());
        }
    }

    @Inject(method = {"load"}, at = {@At("TAIL")})
    private void dragonmaid$loadPersistentData(CompoundTag tag, CallbackInfo ci) {
        if (tag.contains("NeoForgeData", Tag.TAG_COMPOUND)) {
            CompoundTag loaded = tag.getCompound("NeoForgeData").copy();
            if (this.dragonmaid$persistentData == null) {
                this.dragonmaid$persistentData = loaded;
            } else {
                this.dragonmaid$persistentData.merge(loaded);
            }
        }
    }
}
