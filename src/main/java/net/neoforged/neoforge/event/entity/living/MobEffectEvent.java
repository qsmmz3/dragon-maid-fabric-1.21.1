package net.neoforged.neoforge.event.entity.living;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

public class MobEffectEvent extends LivingEvent {
    private final MobEffectInstance effectInstance;

    public MobEffectEvent(LivingEntity entity, MobEffectInstance effectInstance) {
        super(entity);
        this.effectInstance = effectInstance;
    }

    public MobEffectInstance getEffectInstance() {
        return this.effectInstance;
    }

    public static class Applicable extends MobEffectEvent {
        private Result result = Result.DEFAULT;

        public Applicable(LivingEntity entity, MobEffectInstance effectInstance) {
            super(entity, effectInstance);
        }

        public Result getResult() {
            return this.result;
        }

        public void setResult(Result result) {
            this.result = result;
        }

        public enum Result {
            ALLOW,
            DEFAULT,
            DO_NOT_APPLY,
            DENY
        }
    }
}
