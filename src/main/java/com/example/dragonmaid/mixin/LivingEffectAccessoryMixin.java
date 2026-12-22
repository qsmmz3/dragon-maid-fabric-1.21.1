package com.example.dragonmaid.mixin;

import com.example.dragonmaid.accessory.DragonAccessories;
import com.example.dragonmaid.accessory.DragonAccessoryBehavior;
import com.iafenvoy.iceandfire.entity.FireDragonEntity;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Forge 的 MobEffectEvent.Applicable 在 Fabric 端没有事件桥接，直接用 Mixin 拦截新效果。 */
@Mixin(LivingEntity.class)
public abstract class LivingEffectAccessoryMixin {
    @Inject(method = "canBeAffected(Lnet/minecraft/world/effect/MobEffectInstance;)Z", at = @At("HEAD"), cancellable = true)
    private void dragonmaid$canBeAffectedPoison(MobEffectInstance effect, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity living = (LivingEntity)(Object)this;
        if (!living.level().isClientSide
            && effect.is(MobEffects.POISON)
            && living instanceof FireDragonEntity dragon
            && DragonAccessories.hasEffect(dragon, DragonAccessoryBehavior.FIRE_FANG)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z", at = @At("HEAD"), cancellable = true)
    private void dragonmaid$denyPoison(MobEffectInstance effect, Entity source, CallbackInfoReturnable<Boolean> cir) {
        LivingEntity living = (LivingEntity)(Object)this;
        if (!living.level().isClientSide
            && effect.is(MobEffects.POISON)
            && living instanceof FireDragonEntity dragon
            && DragonAccessories.hasEffect(dragon, DragonAccessoryBehavior.FIRE_FANG)) {
            cir.setReturnValue(false);
        }
    }
}
