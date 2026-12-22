package com.example.dragonmaid.combat;

import com.example.dragonmaid.item.MaidBladeItem;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.WeakHashMap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** 长刀格挡、弹反窗口与反击（1.2.9 LongswordParry / BladeCombat 的 Fabric 版）。 */
public final class LongswordGuard {
    private static final int PARRY_WINDOW = 15;
    private static final int PARRY_COOLDOWN = 20;
    private static final double COUNTER_REACH = 4.0;
    private static final double SWEEP_RATIO = 0.8;
    private static final int[] HIT_COOLDOWN = new int[1];
    private static final WeakHashMap<LivingEntity, Long> RECOVERY = new WeakHashMap<>();
    private static final List<Counter> PENDING = new ArrayList<>();

    private record Counter(LivingEntity defender, LivingEntity attacker) {
    }

    private LongswordGuard() {
    }

    public static boolean recovering(LivingEntity wielder) {
        Long until = RECOVERY.get(wielder);
        return until != null && wielder.level().getGameTime() < until;
    }

    private static void beginRecovery(LivingEntity defender) {
        RECOVERY.put(defender, defender.level().getGameTime() + PARRY_COOLDOWN);
    }

    public static boolean isGuarding(LivingEntity defender) {
        if (!(defender.getMainHandItem().getItem() instanceof MaidBladeItem blade) || !blade.isLongsword()) {
            return false;
        }
        return defender.isUsingItem() && defender.getUsedItemHand() == net.minecraft.world.InteractionHand.MAIN_HAND
                && !recovering(defender);
    }

    /** 在主伤害结算前调用：返回减伤后的伤害值，并在成功弹反时排入下一 tick 的反击。 */
    public static float handleIncoming(LivingEntity defender, DamageSource source, float amount) {
        if (!(defender.level() instanceof ServerLevel level)) {
            return amount;
        }
        if (!isGuarding(defender)) {
            return amount;
        }
        if (!blocksPhysicalHit(defender, source)) {
            return amount;
        }
        MaidBladeItem blade = (MaidBladeItem)defender.getMainHandItem().getItem();
        LivingEntity attacker = eligibleCounterAttacker(defender, source);
        int elapsed = defender.getTicksUsingItem();
        boolean timedParry = attacker != null && elapsed < PARRY_WINDOW;
        float factor = timedParry ? 0.1F : Math.max(0.0F, 1.0F - blade.guardReduction());
        if (attacker != null) {
            beginRecovery(defender);
            PENDING.add(new Counter(defender, attacker));
            defenseSound(level, defender, true, true);
        } else {
            defenseSound(level, defender, false, elapsed == 0);
        }
        return amount * factor;
    }

    private static boolean blocksPhysicalHit(LivingEntity defender, DamageSource source) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || source.is(DamageTypeTags.IS_EXPLOSION)
                || source.is(DamageTypeTags.IS_FIRE) || source.is(DamageTypeTags.IS_FALL)
                || source.is(DamageTypeTags.IS_FREEZING) || source.is(DamageTypeTags.IS_LIGHTNING)) {
            return false;
        }
        boolean melee = source.getDirectEntity() instanceof LivingEntity;
        boolean projectile = source.is(DamageTypeTags.IS_PROJECTILE);
        if (!melee && !projectile) {
            return false;
        }
        Vec3 sourcePos = source.getSourcePosition();
        if (sourcePos == null) {
            return false;
        }
        Vec3 direction = sourcePos.subtract(defender.position());
        if (direction.lengthSqr() < 1.0E-6) {
            return true;
        }
        return defender.getViewVector(1.0F).dot(direction.normalize()) >= 0.5;
    }

    private static LivingEntity eligibleCounterAttacker(LivingEntity defender, DamageSource source) {
        if (!(source.getDirectEntity() instanceof LivingEntity attacker) || attacker == defender) {
            return null;
        }
        if (source.is(DamageTypeTags.IS_PROJECTILE)) {
            return null;
        }
        if (!BladeCombat.mayHit(defender, attacker)) {
            return null;
        }
        double reach = COUNTER_REACH;
        if (defender.distanceToSqr(attacker) > reach * reach) {
            return null;
        }
        Vec3 eye = defender.getEyePosition();
        Vec3 toAttacker = attacker.getEyePosition().subtract(eye);
        HitResult hit = defender.level().clip(new ClipContext(eye, eye.add(toAttacker), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, defender));
        return hit.getType() == HitResult.Type.MISS ? attacker : null;
    }

    private static void defenseSound(ServerLevel level, LivingEntity defender, boolean parry, boolean firstTick) {
        if (parry) {
            level.playSound(null, defender.getX(), defender.getY(), defender.getZ(), SoundEvents.SHIELD_BREAK, SoundSource.PLAYERS, 0.7F, 1.15F);
        } else if (firstTick) {
            level.playSound(null, defender.getX(), defender.getY(), defender.getZ(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 0.65F, 1.2F);
        }
    }

    /** 每 tick 执行已排队的反击。由 DragonMaidFabric 的 END_SERVER_TICK 调用。 */
    public static void tick(MinecraftServer server) {
        for (LivingEntity defender : new ArrayList<>(RECOVERY.keySet())) {
            // 自然过期即可，这里只保留单次清理机会
            Long until = RECOVERY.get(defender);
            if (until == null || defender.level().getGameTime() >= until) {
                RECOVERY.remove(defender);
            }
        }
        if (PENDING.isEmpty()) {
            return;
        }
        Iterator<Counter> it = PENDING.iterator();
        while (it.hasNext()) {
            Counter counter = it.next();
            it.remove();
            LivingEntity defender = counter.defender();
            LivingEntity attacker = counter.attacker();
            if (!defender.isAlive() || !attacker.isAlive() || defender.level() != attacker.level()) {
                continue;
            }
            ItemStack blade = defender.getMainHandItem();
            if (!(blade.getItem() instanceof MaidBladeItem maid) || !maid.isLongsword()) {
                continue;
            }
            counter(defender, blade, attacker);
        }
    }

    public static void counter(LivingEntity defender, ItemStack blade, LivingEntity attacker) {
        if (!(defender.level() instanceof ServerLevel level)) {
            return;
        }
        double base = BladeCombat.baseDamage(defender, blade);
        float enchant = EnchantmentHelper.modifyDamage(level, blade, defender, level.damageSources().mobAttack(defender), (float)base) - (float)base;
        if (!Float.isFinite(enchant) || enchant < 0.0F) {
            enchant = 0.0F;
        }
        float primary = (float)((base + enchant) * 1.5);
        if (blade.getItem() instanceof MaidBladeItem maid && maid.isSilver() && attacker.isInvertedHealAndHarm()) {
            primary += 2.0F;
        }
        DamageSource source = defender instanceof Player player
                ? level.damageSources().playerAttack(player)
                : level.damageSources().mobAttack(defender);
        attacker.invulnerableTime = 0;
        if (attacker.hurt(source, primary)) {
            defender.setLastHurtMob(attacker);
            if (!blade.isEmpty()) {
                int before = blade.getDamageValue();
                boolean handled = blade.getItem().hurtEnemy(blade, attacker, defender);
                if (!handled && blade.isDamageableItem() && blade.getDamageValue() == before) {
                    blade.hurtAndBreak(1, defender, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
                }
            }
            sweepCounter(level, defender, attacker, primary, source, blade);
            level.playSound(null, defender.getX(), defender.getY(), defender.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.8F, 1.0F);
            BladeCombat.longswordSweepVisual(level, defender, defender.getLookAngle(), COUNTER_REACH);
        }
    }

    private static void sweepCounter(ServerLevel level, LivingEntity defender, LivingEntity exclude, float primary, DamageSource source, ItemStack blade) {
        Vec3 forward = defender.getLookAngle();
        Vec3 flatForward = new Vec3(forward.x, 0.0, forward.z);
        if (flatForward.lengthSqr() < 1.0E-6) {
            return;
        }
        flatForward = flatForward.normalize();
        for (LivingEntity other : level.getEntitiesOfClass(LivingEntity.class,
                defender.getBoundingBox().inflate(COUNTER_REACH, 2.0, COUNTER_REACH),
                e -> e != exclude && BladeCombat.mayHit(defender, e))) {
            Vec3 delta = other.position().subtract(defender.position());
            double distSqr = delta.x * delta.x + delta.z * delta.z;
            if (distSqr > COUNTER_REACH * COUNTER_REACH) {
                continue;
            }
            Vec3 flat = new Vec3(delta.x, 0.0, delta.z);
            if (flat.lengthSqr() > 1.0E-6 && flat.normalize().dot(flatForward) < 0.5) {
                continue;
            }
            float damage = (float)(primary * SWEEP_RATIO);
            if (other.hurt(source, damage) && !blade.isEmpty()) {
                blade.getItem().hurtEnemy(blade, other, defender);
            }
        }
    }
}
