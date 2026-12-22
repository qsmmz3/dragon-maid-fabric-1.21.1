package com.example.dragonmaid.combat;

import com.example.dragonmaid.DragonMaidConfig;
import com.example.dragonmaid.compat.PersistentData;
import com.example.dragonmaid.data.CompanionAffinity;
import com.example.dragonmaid.data.DragonForms;
import com.example.dragonmaid.data.HumanoidLife;
import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;

public final class BondRescueGoal extends Goal {
    private static final float CRITICAL = 0.1F;
    private static final String NEXT_RESCUE = "DragonMaidNextBondRescue";
    private static final String RESCUE_WEAKNESS = "DragonMaidRescueWeakness";
    private static final int COOLDOWN_TICKS = 12000;
    private static final double REACH = 6.0;
    private static final ResourceLocation RESCUE_CAPACITY = ResourceLocation.fromNamespaceAndPath("dragonmaid", "bond_rescue_capacity");
    private static final Map<DragonBaseEntity, BondRescueGoal.Alert> ALERTS = new WeakHashMap<>();
    private final DragonBaseEntity dragon;
    private BondRescueGoal.Alert alert;
    private long started;
    private float yaw;
    private boolean human;
    private boolean struck;

    public BondRescueGoal(DragonBaseEntity dragon) {
        this.dragon = dragon;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK, Flag.JUMP));
    }

    private static boolean canShare(DragonBaseEntity dragon, ServerPlayer owner, long now) {
        return dragon.isTame()
                && dragon.isOwnedBy(owner)
                && dragon.isAlive()
                && !dragon.isModelDead()
                && !(dragon.getHealth() <= 0.0F)
                && !dragon.isNoAi()
                && now >= PersistentData.get(dragon).getLong(NEXT_RESCUE)
                && !(CompanionAffinity.value(dragon) < 200.0)
            ? owner.getVehicle() == dragon || dragon.getVehicle() == owner || dragon.hasLineOfSight(owner)
            : false;
    }

    private static boolean canSweep(DragonBaseEntity dragon) {
        return CompanionDefense.canRespond(dragon)
            && !HumanoidLife.isInjured(dragon)
            && !dragon.isPassenger()
            && !dragon.isFlying()
            && !dragon.isHovering()
            && !dragon.isInWaterOrBubble()
            && !dragon.isInLava();
    }

    public static float protect(ServerPlayer owner, DamageSource source, float absorptionBefore, float damage) {
        if (owner.isAlive() && !owner.isSpectator() && Float.isFinite(damage) && !(damage < 0.0F)) {
            float limit = owner.getMaxHealth() * 0.1F;
            float health = owner.getHealth();
            float remaining = owner.getAbsorptionAmount();
            if (!(health + absorptionBefore <= limit) && !(health + remaining - damage > limit)) {
                long now = owner.level().getGameTime();
                double range = (Double)DragonMaidConfig.GUARD_COMBAT_RADIUS.get();
                DragonBaseEntity dragon = owner.level()
                    .getEntitiesOfClass(
                        DragonBaseEntity.class,
                        owner.getBoundingBox().inflate(range),
                        d -> d.distanceToSqr(owner) <= range * range && canShare(d, owner, now)
                    )
                    .stream()
                    .min(Comparator.<DragonBaseEntity>comparingDouble(d -> d.distanceToSqr(owner)).thenComparing(Entity::getUUID))
                    .orElse(null);
                if (dragon == null) {
                    return damage;
                }

                PersistentData.get(dragon).putLong(NEXT_RESCUE, now + 12000L);
                double attack = dragon.getAttributeValue(Attributes.ATTACK_DAMAGE);
                float gift = dragon.getHealth() * 0.5F;
                dragon.setHealth(gift);
                float toLine = Math.max(0.0F, health + remaining - limit);
                float absorbed = Math.min(gift, Math.max(0.0F, damage - toLine));
                ensureRescueCapacity(owner);
                owner.setAbsorptionAmount(remaining + (gift - absorbed));
                syncWeakness(dragon);
                pulse(owner.serverLevel(), owner);
                pulse(owner.serverLevel(), dragon);
                owner.level()
                    .playSound(null, owner.getX(), owner.getY(), owner.getZ(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.6F, 0.8F);
                dragon.playSound(dragon.getRoarSound(), 2.5F, dragon.getVoicePitch());
                if (canSweep(dragon)) {
                    LivingEntity attacker = source.getEntity() instanceof LivingEntity enemy && HumanoidTargetGoal.isEnemy(dragon, enemy) ? enemy : null;
                    LivingEntity focus = attacker == null ? owner : attacker;
                    float yaw = (float)Math.toDegrees(Math.atan2(dragon.getX() - focus.getX(), focus.getZ() - dragon.getZ()));
                    UUID sourceId = source.getEntity() instanceof LivingEntity living ? living.getUUID() : null;
                    ALERTS.put(dragon, new BondRescueGoal.Alert(owner.getUUID(), sourceId, now, yaw, attack));
                    DragonForms.state(dragon).dragonmaid$wakeForCompanionDamage(attacker);
                }

                return damage - absorbed;
            } else {
                return damage;
            }
        } else {
            return damage;
        }
    }

    /** 1.21.1 caps absorption by MAX_ABSORPTION (0 without an Absorption effect). */
    private static void ensureRescueCapacity(ServerPlayer owner) {
        AttributeInstance max = owner.getAttribute(Attributes.MAX_ABSORPTION);
        if (max != null && max.getModifier(RESCUE_CAPACITY) == null) {
            max.addTransientModifier(new AttributeModifier(RESCUE_CAPACITY, 1_000_000.0, AttributeModifier.Operation.ADD_VALUE));
        }
    }

    public static void syncWeakness(DragonBaseEntity dragon) {
        CompoundTag data = PersistentData.get(dragon);
        long deadline = data.getLong(NEXT_RESCUE);
        if (deadline != 0L) {
            long remaining = deadline - dragon.level().getGameTime();
            if (remaining <= 0L) {
                data.remove(NEXT_RESCUE);
            }

            MobEffectInstance active = dragon.getEffect(MobEffects.WEAKNESS);
            boolean marker = data.getBoolean(RESCUE_WEAKNESS);
            if (remaining <= 0L) {
                data.remove(RESCUE_WEAKNESS);
            }

            if (active != null) {
                if (!marker || !active.isAmbient() || active.getAmplifier() != 0 || active.isVisible() || active.getDuration() > 12000) {
                    return;
                }

                if (remaining > 0L && Math.abs((long)active.getDuration() - remaining) <= 1L) {
                    return;
                }

                dragon.removeEffect(MobEffects.WEAKNESS);
            }

            if (remaining > 0L && dragon.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, (int)Math.min(remaining, 12000L), 0, true, true, true))) {
                data.putBoolean(RESCUE_WEAKNESS, true);
            }
        }
    }

    private static void pulse(ServerLevel level, LivingEntity entity) {
        double width = Math.min(1.8, Math.max(0.32, entity.getBbWidth() * 0.4));
        double height = Math.min(1.5, entity.getBbHeight() * 0.28);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, entity.getX(), entity.getY(height * 0.55), entity.getZ(), 40, width, height, width, 0.16);
    }

    public static boolean sweeping(DragonBaseEntity dragon) {
        if (dragon.level().isClientSide) {
            return false;
        }

        BondRescueGoal.Alert a = ALERTS.get(dragon);
        if (a == null) {
            return false;
        }

        long elapsed = dragon.level().getGameTime() - a.tick;
        if (elapsed >= 0L && elapsed <= 52L) {
            return true;
        }

        ALERTS.remove(dragon);
        return false;
    }

    @Override
    public boolean canUse() {
        if (!sweeping(this.dragon)) {
            return false;
        }

        this.alert = ALERTS.get(this.dragon);
        if (this.dragon.level().getGameTime() - this.alert.tick <= 10L && canSweep(this.dragon)) {
            return this.valid();
        }

        ALERTS.remove(this.dragon);
        return false;
    }

    private boolean valid() {
        return this.alert.owner.equals(this.dragon.getOwnerUUID())
            && canSweep(this.dragon)
            && !this.dragon.isSleeping()
            && !this.dragon.isOrderedToSit()
            && this.dragon.getCommand() != 1;
    }

    @Override
    public boolean isInterruptable() {
        return true;
    }

    @Override
    public void start() {
        this.started = this.dragon.level().getGameTime();
        this.human = DragonForms.isHumanoid(this.dragon);
        this.struck = false;
        this.dragon.getNavigation().stop();
        HumanoidCombat.stopBreath(this.dragon);
        this.yaw = this.aim(this.alert.yaw).yaw();
        if (this.human) {
            TailSweepSync.begin(this.dragon, this.yaw, 37);
        } else {
            this.dragon.setAnimation(DragonBaseEntity.ANIMATION_TAILWHACK);
        }
    }

    private RescueArc aim(float fallback) {
        double radius = this.human ? 6.0 : Math.max(6.0, NativeTailReach.radius(this.dragon));
        return RescueArc.aim(this.dragon, radius, this.alert.attacker, fallback);
    }

    @Override
    public boolean canContinueToUse() {
        long elapsed = this.dragon.level().getGameTime() - this.started;
        return elapsed >= 0L
            && elapsed < 42L
            && this.alert == ALERTS.get(this.dragon)
            && this.valid()
            && DragonForms.isHumanoid(this.dragon) == this.human;
    }

    @Override
    public void tick() {
        this.dragon.getNavigation().stop();
        this.dragon.setSpeed(0.0F);
        long elapsed = this.dragon.level().getGameTime() - this.started;
        int hitTick = this.human ? 23 : 21;
        boolean contact = !this.struck && elapsed >= hitTick;
        if (elapsed == hitTick - 5) {
            this.dragon.playSound(SoundEvents.ENDER_DRAGON_FLAP, 1.8F, 0.85F);
        }

        RescueArc arc = !contact && (this.struck || elapsed <= 0L || elapsed % 6L != 0L) ? null : this.aim(this.yaw);
        if (arc != null) {
            this.yaw = arc.yaw();
        }

        this.dragon.setYRot(this.yaw);
        this.dragon.yBodyRot = this.yaw;
        this.dragon.yHeadRot = this.yaw;
        if (contact) {
            this.struck = true;
            this.dragon.playSound(SoundEvents.PLAYER_ATTACK_SWEEP, 3.0F, 0.65F);
            ServerLevel level = (ServerLevel)this.dragon.level();
            double radius = this.human ? 6.0 : Math.max(6.0, NativeTailReach.radius(this.dragon));
            for (int offset = -120; offset <= 120; offset += 15) {
                double angle = Math.toRadians(this.yaw + offset);
                double x = this.dragon.getX() - Math.sin(angle) * radius;
                double z = this.dragon.getZ() + Math.cos(angle) * radius;
                level.sendParticles(ParticleTypes.SWEEP_ATTACK, x, this.dragon.getY() + 0.75, z, 1, 0.0, 0.0, 0.0, 0.0);
            }

            float damage = (float)(this.alert.attackBeforeWeakness * (Double)DragonMaidConfig.RESCUE_SWEEP_DAMAGE.get());
            float knockback = ((Double)DragonMaidConfig.RESCUE_SWEEP_KNOCKBACK.get()).floatValue();
            for (LivingEntity target : arc.targets()) {
                boolean primary = this.alert.attacker == null ? target == this.dragon.getTarget() : target.getUUID().equals(this.alert.attacker);
                if (DragonCombatAccessories.humanoidTail(this.dragon, target, level.damageSources().mobAttack(this.dragon), damage, primary, false, knockback)) {
                    level.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY(target.getBbHeight() * 0.5), target.getZ(), 9, 0.2, 0.2, 0.2, 0.1);
                }
            }
        }
    }

    @Override
    public void stop() {
        ALERTS.remove(this.dragon, this.alert);
        if (this.human) {
            TailSweepSync.cancel(this.dragon);
        } else if (this.dragon.getAnimation() == DragonBaseEntity.ANIMATION_TAILWHACK) {
            this.dragon.setAnimation(null);
        }

        this.alert = null;
    }

    private record Alert(UUID owner, UUID attacker, long tick, float yaw, double attackBeforeWeakness) {
    }
}
