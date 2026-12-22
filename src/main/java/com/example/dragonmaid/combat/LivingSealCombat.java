package com.example.dragonmaid.combat;

import com.example.dragonmaid.accessory.DragonAccessories;
import com.example.dragonmaid.accessory.LivingSealImprint;
import com.example.dragonmaid.compat.OldWorldEnderCompat;
import com.example.dragonmaid.data.DragonForms;
import com.example.dragonmaid.data.HumanoidLife;
import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

@EventBusSubscriber(modid = "dragonmaid")
public final class LivingSealCombat {
    private static final int OFFENSIVE = LivingSealImprint.SEA_SERPENT.bit()
        | LivingSealImprint.HIPPOGRYPH.bit()
        | LivingSealImprint.STYMPHALIAN.bit();
    private static final Attack UNENHANCED = new Attack(0, 0.0F, 0.0F, 0.0F);
    private static final Map<LivingEntity, State> STATES = new WeakHashMap<>();
    private static final Map<Projectile, Shot> SHOTS = new WeakHashMap<>();
    private static final ThreadLocal<ScopedAttack> CURRENT = new ThreadLocal<>();

    private LivingSealCombat() {
    }

    public static Attack beginAttack(LivingEntity wearer) {
        int imprints = imprints(wearer);
        int offensive = imprints & OFFENSIVE;
        if (offensive == 0) {
            return UNENHANCED;
        }
        State state = state(wearer);
        Attack attack = new Attack(offensive, state.wave / 160.0F, state.dive / 600.0F, state.rhythm / 100.0F);
        if (LivingSealImprint.SEA_SERPENT.in(offensive)) {
            state.wave = 0;
        }
        if (LivingSealImprint.HIPPOGRYPH.in(offensive)) {
            state.dive = 0;
            state.diveSpent = state.descending;
        }
        return attack;
    }

    public static void rememberShot(LivingEntity wearer, Projectile projectile) {
        if (projectile.getOwner() != null) {
            SHOTS.put(projectile, new Shot(wearer.getUUID(), beginAttack(wearer)));
        }
    }

    private static Attack shot(Projectile projectile) {
        Shot shot = SHOTS.get(projectile);
        return shot != null && projectile.getOwner() != null && shot.owner().equals(projectile.getOwner().getUUID())
            ? shot.attack() : null;
    }

    public static boolean hit(LivingEntity wearer, Attack attack, java.util.function.BooleanSupplier damage) {
        if (attack == null) {
            return damage.getAsBoolean();
        }
        ScopedAttack previous = CURRENT.get();
        CURRENT.set(new ScopedAttack(wearer, attack));
        try {
            return damage.getAsBoolean();
        } finally {
            if (previous == null) {
                CURRENT.remove();
            } else {
                CURRENT.set(previous);
            }
        }
    }

    public static void beginPlayerMelee(Player player) {
        int imprints = imprints(player);
        if ((imprints & OFFENSIVE) != 0) {
            State state = state(player);
            state.strike = beginAttack(player);
            state.lastStrike = clock(player);
        }
    }

    public static boolean hasFlightSwiftness(Player player) {
        return LivingSealImprint.AMPHITHERE.in(imprints(player));
    }

    public static void tick(LivingEntity wearer) {
        if (wearer.level().isClientSide || !(wearer instanceof Player
            || wearer instanceof DragonBaseEntity dragon && dragon.isTame())) {
            return;
        }
        int equipped = imprints(wearer);
        State state = STATES.get(wearer);
        if (state == null && (LivingSealImprint.SEA_SERPENT.in(equipped) || LivingSealImprint.HIPPOGRYPH.in(equipped))) {
            state = state(wearer);
        }
        if (state == null) {
            return;
        }
        if (!wearer.isAlive() || wearer instanceof DragonBaseEntity dragon && (dragon.isModelDead() || HumanoidLife.isInjured(dragon))) {
            STATES.remove(wearer);
            return;
        }
        if (state.healTicks > 0) {
            if (state.healPerTick > 0.0D) {
                wearer.heal((float) state.healPerTick);
            }
            state.healTicks--;
        }
        long now = clock(wearer);
        if (LivingSealImprint.SEA_SERPENT.in(equipped)
            && (wearer.isInWater() || wearer.level().isRainingAt(wearer.blockPosition()))) {
            state.wave = Math.min(160, state.wave + 1);
            state.lastWet = now;
        } else if (!LivingSealImprint.SEA_SERPENT.in(equipped)) {
            state.wave = 0;
        } else if (now - state.lastWet > 200L) {
            state.wave = Math.max(0, state.wave - 1);
        }
        if (LivingSealImprint.HIPPOGRYPH.in(equipped)) {
            boolean flying = wearer instanceof Player player && player.isFallFlying();
            boolean down = !flying && !wearer.onGround() && !wearer.isPassenger() && !wearer.isInWater()
                && wearer.getDeltaMovement().y < -0.01D;
            if (!down) {
                state.diveSpent = false;
                if (wearer.onGround()) {
                    state.dive = Math.max(0, state.dive - 10);
                }
            } else if (!state.diveSpent) {
                state.dive = state.descending ? Math.min(600, state.dive + 3) : Math.max(300, state.dive);
            }
            state.descending = down;
        } else {
            state.dive = 0;
            state.descending = false;
            state.diveSpent = false;
        }
        if (!LivingSealImprint.STYMPHALIAN.in(equipped)) {
            state.rhythm = 0;
        } else if (now - state.lastRhythmHit > 30L) {
            state.rhythm = Math.max(0, state.rhythm - 1);
        }
    }

    @SubscribeEvent
    public static void modifyDamage(LivingDamageEvent.Pre event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide || event.getAmount() <= 0.0F) {
            return;
        }
        DamageSource source = event.getSource();
        float amount = event.getAmount();
        LivingEntity wearer = creditedWearer(source);
        Attack attack = null;
        if (wearer != null && wearer != target) {
            int equipped = imprints(wearer);
            attack = forDamage(wearer, source, equipped);
            if (attack != null) {
                int applicable = wearer instanceof DragonBaseEntity && source.getDirectEntity() instanceof Projectile
                    ? attack.imprints : equipped;
                amount = (float) Math.min(Float.MAX_VALUE, amount * (1.0D + attack.bonus(applicable)));
            }
        }
        if (isProjectile(source) && LivingSealImprint.TROLL.in(imprints(target))) {
            amount *= 0.7F;
        }
        event.setNewDamage(amount);
        if (amount > 0.0F && target.isAlive()) {
            int equipped = imprints(target);
            if (wearer != null && wearer != target && attack != null
                && LivingSealImprint.STYMPHALIAN.in(equipped) && LivingSealImprint.STYMPHALIAN.in(attack.imprints)
                && !attack.hit) {
                attack.hit = true;
                State state = state(wearer);
                state.rhythm = Math.min(40, state.rhythm + 8);
                state.lastRhythmHit = clock(wearer);
            }
            if (wearer != null && wearer != target) {
                State attackerState = state(wearer);
                long now = clock(wearer);
                if (LivingSealImprint.CYCLOPS.in(equipped) && now >= attackerState.cyclopsReady
                    && wearer.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 2), target)) {
                    attackerState.cyclopsReady = now + 90L;
                }
                if (LivingSealImprint.COCKATRICE.in(equipped) && now >= attackerState.cockatriceReady
                    && wearer.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 2), target)) {
                    attackerState.cockatriceReady = now + 90L;
                }
            }
            if (LivingSealImprint.HYDRA.in(equipped)) {
                State state = state(target);
                state.healPerTick += Math.min(target.getHealth(), amount) * 0.15D / 20.0D;
                state.healTicks = 20;
            }
        }
    }

    private static Attack forDamage(LivingEntity wearer, DamageSource source, int equipped) {
        int offensive = equipped & OFFENSIVE;
        if (offensive == 0) {
            return null;
        }
        ScopedAttack scope = CURRENT.get();
        if (scope != null && scope.owner() == wearer) {
            return scope.attack();
        }
        if (source.getDirectEntity() instanceof Projectile projectile) {
            Attack attack = shot(projectile);
            if (attack == null && wearer instanceof DragonBaseEntity) {
                rememberShot(wearer, projectile);
                return shot(projectile);
            }
            return attack;
        }
        State state = state(wearer);
        long now = clock(wearer);
        if (state.lastStrike != now || state.strike == null || state.strike.imprints != offensive) {
            state.strike = beginAttack(wearer);
            state.lastStrike = now;
        }
        return state.strike;
    }

    private static boolean isProjectile(DamageSource source) {
        return source.getDirectEntity() instanceof Projectile;
    }

    private static LivingEntity creditedWearer(DamageSource source) {
        DragonBaseEntity dragon = CompanionDamage.creditedDragon(source);
        if (dragon != null) {
            return dragon;
        }
        net.minecraft.world.entity.Entity entity = source.getEntity();
        if (entity == null) {
            entity = source.getDirectEntity();
        }
        if (entity instanceof Projectile projectile) {
            entity = projectile.getOwner();
        }
        return entity instanceof Player player ? player : null;
    }

    private static int imprints(LivingEntity wearer) {
        if (wearer instanceof DragonBaseEntity dragon) {
            return DragonAccessories.livingSeal(dragon);
        }
        return wearer instanceof Player player ? LivingSealImprint.unlockedMask(OldWorldEnderCompat.equippedSeal(player)) : 0;
    }

    private static State state(LivingEntity wearer) {
        return STATES.computeIfAbsent(wearer, ignored -> new State());
    }

    private static long clock(LivingEntity wearer) {
        return wearer.level().getGameTime();
    }

    public static final class Attack {
        private final int imprints;
        private final float wave;
        private final float dive;
        private final float rhythm;
        private boolean hit;

        private Attack(int imprints, float wave, float dive, float rhythm) {
            this.imprints = imprints;
            this.wave = wave;
            this.dive = dive;
            this.rhythm = rhythm;
        }

        private float bonus(int equipped) {
            int active = this.imprints & equipped;
            return (LivingSealImprint.SEA_SERPENT.in(active) ? this.wave : 0.0F)
                + (LivingSealImprint.HIPPOGRYPH.in(active) ? this.dive : 0.0F)
                + (LivingSealImprint.STYMPHALIAN.in(active) ? this.rhythm : 0.0F);
        }
    }

    private record ScopedAttack(LivingEntity owner, Attack attack) {
    }

    private record Shot(UUID owner, Attack attack) {
    }

    private static final class State {
        private long cyclopsReady;
        private long cockatriceReady;
        private long lastWet;
        private long lastRhythmHit;
        private long lastStrike = Long.MIN_VALUE;
        private Attack strike;
        private int rhythm;
        private int wave;
        private int dive;
        private boolean descending;
        private boolean diveSpent;
        private double healPerTick;
        private int healTicks;
    }
}
