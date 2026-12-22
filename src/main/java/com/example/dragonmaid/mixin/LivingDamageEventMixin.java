package com.example.dragonmaid.mixin;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.EventBus;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntity.class)
public abstract class LivingDamageEventMixin {
    @ModifyVariable(method = "actuallyHurt", at = @At("HEAD"), argsOnly = true, ordinal = 0)
    private float dragonmaid$postLivingDamage(float amount, DamageSource source) {
        LivingEntity living = (LivingEntity) (Object) this;
        if (living.level() == null) {
            return amount;
        }
        LivingDamageEvent.Pre event = new LivingDamageEvent.Pre(living, source, amount);
        EventBus.GAME.post(event);
        return event.getNewDamage();
    }
}
