package com.example.dragonmaid.mixin;

import com.example.dragonmaid.combat.LongswordGuard;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** 在主伤害结算之前应用长刀格挡减伤与弹反窗口。 */
@Mixin(LivingEntity.class)
public abstract class LivingEntityLongswordMixin {
    @ModifyVariable(method = "hurt", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float dragonmaid$longswordGuard(float amount, DamageSource source) {
        return LongswordGuard.handleIncoming((LivingEntity)(Object)this, source, amount);
    }
}
