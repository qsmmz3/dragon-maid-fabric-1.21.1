package net.neoforged.neoforge.event.entity.living;

import net.minecraft.world.entity.LivingEntity;

public class LivingKnockBackEvent extends LivingEvent {
    private float strength;

    public LivingKnockBackEvent(LivingEntity entity, float strength) {
        super(entity);
        this.strength = strength;
    }

    public float getStrength() {
        return this.strength;
    }

    public void setStrength(float strength) {
        this.strength = strength;
    }
}
