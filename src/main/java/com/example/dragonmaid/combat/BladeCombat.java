package com.example.dragonmaid.combat;

import com.example.dragonmaid.accessory.DragonHands;
import com.example.dragonmaid.compat.CompanionRelations;
import com.example.dragonmaid.item.MaidBladeItem;
import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import com.iafenvoy.iceandfire.registry.IafSounds;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** 1.2.9 太刀蓄力拔刀斩与长刀格挡/弹反的共用结算逻辑。 */
public final class BladeCombat {
    public static final int DRAW_COOLDOWN = 18;
    private static final int[] STAGE_COLORS = new int[]{4303615, 11760383, 16748595};

    private BladeCombat() {
    }

    public static boolean recovering(LivingEntity wielder) {
        return LongswordGuard.recovering(wielder);
    }

    public static void chargeParticles(LivingEntity wielder, ItemStack stack, int ticks) {
        if (!(wielder.level() instanceof ServerLevel level)) {
            return;
        }
        int stage = KatanaCharge.stage(ticks, KatanaCharge.STAGE_TICKS);
        if (ticks == 0 || ticks == KatanaCharge.STAGE_TICKS || ticks == KatanaCharge.STAGE_TICKS * 2) {
            float pitch = 0.8F + 0.2F * stage;
            level.playSound(null, wielder.getX(), wielder.getY(), wielder.getZ(), SoundEvents.TRIDENT_RIPTIDE_3.value(), SoundSource.PLAYERS, 0.45F, pitch);
        }
        int full = KatanaCharge.FULL_TICKS;
        int period = ticks >= full ? 12 : 5;
        if (ticks % period == 0) {
            showChargeParticles(level, wielder, KatanaCharge.progress(ticks, KatanaCharge.STAGE_TICKS));
        }
    }

    public static void showChargeParticles(ServerLevel level, LivingEntity wielder, double charge) {
        int stage = KatanaCharge.stage((int)(charge * KatanaCharge.FULL_TICKS), KatanaCharge.STAGE_TICKS);
        int color = STAGE_COLORS[Math.max(0, Math.min(STAGE_COLORS.length - 1, stage))];
        Vector3f rgb = new Vector3f(((color >> 16) & 255) / 255.0F, ((color >> 8) & 255) / 255.0F, (color & 255) / 255.0F);
        Vec3 forward = wielder.getLookAngle();
        double x = wielder.getX() + forward.x * 0.36;
        double y = wielder.getEyeY() + 0.1;
        double z = wielder.getZ() + forward.z * 0.36;
        level.sendParticles(new DustParticleOptions(rgb, 1.0F), x, y, z, 2, 0.08, 0.08, 0.08, 0.0);
    }

    public static void playerDraw(LivingEntity player, ItemStack stack, int ticks) {
        if (player.level() instanceof ServerLevel level && stack.getItem() instanceof MaidBladeItem katana && !katana.isLongsword()) {
            double charge = KatanaCharge.progress(ticks, KatanaCharge.STAGE_TICKS);
            draw(player, stack, charge);
            level.playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.85F, 1.2F - 0.35F * (float)charge);
        }
    }

    /** 释放拔刀斩：对前方扇形范围内所有可命中目标造成一次伤害。 */
    public static void draw(LivingEntity wielder, ItemStack blade, double charge) {
        if (!(wielder.level() instanceof ServerLevel level)) {
            return;
        }
        double reach = KatanaCharge.radius(charge);
        double bonus = 1.0 + charge;
        Vec3 eye = wielder.getEyePosition().add(0.0, -0.25, 0.0);
        Vec3 origin = eye.add(wielder.getLookAngle().scale(0.45));
        KatanaSweep sweep = new KatanaSweep(wielder.getYRot(), wielder.getXRot());
        AABB box = wielder.getBoundingBox().inflate(reach, reach, reach);
        double base = wielder.getAttributeValue(Attributes.ATTACK_DAMAGE);
        float enchantment = EnchantmentHelper.modifyDamage(level, blade, wielder, level.damageSources().mobAttack(wielder), (float)base) - (float)base;
        if (enchantment < 0.0F || !Float.isFinite(enchantment)) {
            enchantment = 0.0F;
        }
        Set<Entity> hit = new HashSet<>();
        boolean any = false;
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, box, e -> mayHit(wielder, e))) {
            if (hit.contains(target) || !sweep.hits(wielder, origin, target.getBoundingBox().inflate(0.15), reach)) {
                continue;
            }
            float armorMultiplier = target.getArmorValue() > 0 ? (float)KatanaCharge.lightArmorMultiplier(target.getArmorValue()) : 1.0F;
            float damage = (float)((base + enchantment) * bonus * armorMultiplier);
            if (blade.getItem() instanceof MaidBladeItem maid && maid.isSilver() && target.isInvertedHealAndHarm()) {
                damage += 2.0F;
            }
            if (target.hurt(wielder.damageSources().mobAttack(wielder), damage)) {
                hit.add(target);
                any = true;
                wieldHit(wielder, blade, target);
            }
        }
        if (any) {
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, origin.x, origin.y, origin.z, 1, 0.0, 0.0, 0.0, 0.0);
        }
    }

    public static boolean mayHit(LivingEntity wielder, LivingEntity target) {
        if (target == wielder || !target.isAlive() || target.isSpectator() || target.isRemoved()) {
            return false;
        }
        if (wielder instanceof DragonBaseEntity dragon) {
            if (!HumanoidTargetGoal.isEnemy(dragon, target) || !GuardEscort.reachableTarget(dragon, target)) {
                return false;
            }
        } else {
            if (wielder.getUUID().equals(target.getUUID())) {
                return false;
            }
            if (CompanionRelations.protectedOwners(target).contains(wielder.getUUID())) {
                return false;
            }
            if (wielder instanceof Player player && target instanceof Player other) {
                return player.canHarmPlayer(other);
            }
            if (target.isAlliedTo(wielder)) {
                return false;
            }
            if (wielder.isAlliedTo(target)) {
                return false;
            }
        }
        return true;
    }

    public static void wieldHit(LivingEntity wielder, ItemStack blade, LivingEntity victim) {
        boolean handled = false;
        if (blade.getItem() instanceof MaidBladeItem maid) {
            handled = maid.triggerPassive(blade, victim, wielder);
        }
        if (wielder instanceof DragonBaseEntity dragon) {
            DragonHands hands = DragonHands.inventory(dragon);
            if (!blade.isEmpty() && hands.getItem(0) == blade) {
                int before = blade.getDamageValue();
                if (blade.isDamageableItem() && blade.getDamageValue() == before) {
                    blade.hurtAndBreak(1, dragon, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
                }
                hands.setChanged();
            }
        } else {
            victim.setLastHurtByMob(wielder);
            if (blade.isDamageableItem()) {
                blade.hurtAndBreak(1, wielder, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
            }
        }
    }

    public static boolean isIaiTarget(LivingEntity wielder, LivingEntity target) {
        if (wielder instanceof Player player && target instanceof Player other) {
            return player.canHarmPlayer(other);
        }
        return true;
    }

    public static double baseDamage(LivingEntity wielder, ItemStack weapon) {
        double base = wielder.getAttributeValue(Attributes.ATTACK_DAMAGE);
        if (wielder instanceof DragonBaseEntity) {
            return Math.max(base, HumanoidCombat.armedDamage(base, weapon));
        }
        return base;
    }

    public static void longswordSweepVisual(ServerLevel level, LivingEntity wielder, Vec3 forward, double reach) {
        level.sendParticles(ParticleTypes.SWEEP_ATTACK,
                wielder.getX() + forward.x, wielder.getY() + wielder.getBbHeight() * 0.55, wielder.getZ() + forward.z,
                1, 0.0, 0.0, 0.0, 0.0);
    }

    public static void playSound(ServerLevel level, double x, double y, double z, SoundEvent sound, float volume, float pitch) {
        level.playSound(null, x, y, z, sound, SoundSource.PLAYERS, volume, pitch);
    }
}
