package com.example.dragonmaid.mixin;

import com.example.dragonmaid.compat.ForgeCooperation;
import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import com.iafenvoy.iceandfire.entity.util.dragon.IafDragonDestructionManager;
import com.iafenvoy.iceandfire.item.block.entity.DragonForgeInputBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = {IafDragonDestructionManager.class})
public abstract class DragonForgeBreathMixin {
    public DragonForgeBreathMixin() {
    }

    @Inject(method = {"lambda$destroyAreaBreath$0"}, at = @At("HEAD"), cancellable = true)
    private static void dragonmaid$youngForgeHit(
        Level level, boolean canBreakBlocks, DragonBaseEntity dragon, BlockPos pos, CallbackInfo ci
    ) {
        if (level.getBlockEntity(pos) instanceof DragonForgeInputBlockEntity input) {
            ForgeCooperation.fuelNative(input, dragon);
            ci.cancel();
        }
    }

    @Inject(method = {"lambda$destroyAreaBreath$1"}, at = @At("HEAD"), cancellable = true)
    private static void dragonmaid$adultForgeHit(
        Level level,
        boolean canBreakBlocks,
        BlockPos center,
        float radiusSquared,
        DragonBaseEntity dragon,
        BlockPos pos,
        CallbackInfo ci
    ) {
        if (level.getBlockEntity(pos) instanceof DragonForgeInputBlockEntity input) {
            ForgeCooperation.fuelNative(input, dragon);
            ci.cancel();
        }
    }
}
