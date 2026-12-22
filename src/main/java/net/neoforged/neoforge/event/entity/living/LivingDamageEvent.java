package net.neoforged.neoforge.event.entity.living;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;

public class LivingDamageEvent extends LivingEvent {
    private final DamageSource source;
    private float newDamage;

    public LivingDamageEvent(LivingEntity entity, DamageSource source, float amount) {
        super(entity);
        this.source = source;
        this.newDamage = amount;
    }

    public DamageSource getSource() {
        return this.source;
    }

    public float getNewDamage() {
        return this.newDamage;
    }

    public void setNewDamage(float newDamage) {
        this.newDamage = newDamage;
    }

    public float getAmount() {
        return this.newDamage;
    }

    public void setAmount(float amount) {
        this.newDamage = amount;
    }

    public static class Pre extends LivingEvent {
        private final DamageSource source;
        private float newDamage;

        public Pre(LivingEntity entity, DamageSource source, float amount) {
            super(entity);
            this.source = source;
            this.newDamage = amount;
        }

        public DamageSource getSource() {
            return this.source;
        }

        public float getNewDamage() {
            return this.newDamage;
        }

        public void setNewDamage(float newDamage) {
            this.newDamage = newDamage;
        }

        public float getAmount() {
            return this.newDamage;
        }

        public void setAmount(float amount) {
            this.newDamage = amount;
        }
    }
}
