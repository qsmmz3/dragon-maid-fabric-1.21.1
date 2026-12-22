package net.neoforged.neoforge.event.entity.living;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

public class LivingShieldBlockEvent extends LivingEvent {
    private final DamageSource damageSource;

    public LivingShieldBlockEvent(LivingEntity entity, DamageSource damageSource) {
        super(entity);
        this.damageSource = damageSource;
    }

    public float getBlockedDamage() {
        return 0.0F;
    }

    public DamageSource getDamageSource() {
        return this.damageSource;
    }
}
