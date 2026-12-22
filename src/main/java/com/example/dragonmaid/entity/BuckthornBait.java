package com.example.dragonmaid.entity;

import com.example.dragonmaid.combat.BuckthornLure;
import com.example.dragonmaid.item.BuckthornDragonMealItem;
import com.example.dragonmaid.item.ModItems;
import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.UUID;

/** 1.2.9 放置在地面的鼠李香龙食。 */
public final class BuckthornBait extends PathfinderMob {
    public static final int RANGE = 64;
    public static final float MODEL_SCALE = 3.25F;
    private UUID placer;
    private UUID eater;

    public BuckthornBait(EntityType<? extends BuckthornBait> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
            .add(Attributes.MAX_HEALTH, 1.0)
            .add(Attributes.MOVEMENT_SPEED, 0.0);
    }

    public void place(BlockPos pos, Player player) {
        this.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, player.getYRot(), 0.0F);
        this.placer = player.getUUID();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level() instanceof ServerLevel level && this.tickCount % 20 == 1) {
            this.pulse(level);
        }
    }

    @Override
    public boolean isEffectiveAi() {
        return !this.level().isClientSide;
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (hand == InteractionHand.MAIN_HAND
            && player.getMainHandItem().isEmpty()
            && !player.isSpectator()
            && this.isAlive()) {
            if (!this.level().isClientSide) {
                this.removeBait();
                player.setItemInHand(hand, new ItemStack(ModItems.WILD_DRAGON_TRIAL_BAIT.get()));
            }
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        return InteractionResult.PASS;
    }

    private void pulse(ServerLevel level) {
        if (!level.hasChunkAt(this.blockPosition())) {
            return;
        }
        AABB area = this.getBoundingBox().inflate(RANGE);
        for (DragonBaseEntity dragon : level.getEntitiesOfClass(
            DragonBaseEntity.class,
            area,
            d -> d.distanceToSqr(this) <= (double) RANGE * RANGE && level.hasChunkAt(d.blockPosition())
        )) {
            BuckthornLure.offer(dragon, this);
        }
    }

    public boolean claim(DragonBaseEntity dragon) {
        if (this.isAlive() && this.eater == null) {
            this.eater = dragon.getUUID();
            return true;
        }
        return false;
    }

    public void release(DragonBaseEntity dragon) {
        if (dragon.getUUID().equals(this.eater)) {
            this.eater = null;
        }
    }

    public boolean eat(DragonBaseEntity dragon) {
        if (this.level() instanceof ServerLevel level && this.isAlive() && dragon.getUUID().equals(this.eater)) {
            this.removeBait();
            level.playSound(null, this.blockPosition(), SoundEvents.GENERIC_EAT, SoundSource.HOSTILE, 1.15F, 0.85F);
            level.sendParticles(
                new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(ModItems.WILD_DRAGON_TRIAL_BAIT.get())),
                this.getX(),
                this.getY() + 0.2,
                this.getZ(),
                24,
                0.35,
                0.22,
                0.35,
                0.15
            );
            if (dragon.getDragonStage() < 5) {
                Player player = this.placer == null ? null : level.getPlayerByUUID(this.placer);
                BuckthornDragonMealItem.grow(dragon, player);
                dragon.setHunger(Math.min(100, dragon.getHunger() + 20));
                dragon.heal(dragon.getMaxHealth() * 0.75F);
            }
            return true;
        }
        return false;
    }

    private void removeBait() {
        this.discard();
        BuckthornLure.releaseFollowers(this);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return false;
    }

    @Override
    public boolean canBeAffected(MobEffectInstance effect) {
        return false;
    }

    @Override
    public void heal(float amount) {
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public void push(Entity entity) {
    }

    @Override
    public boolean startRiding(Entity entity, boolean force) {
        return false;
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (this.placer != null) {
            tag.putUUID("Placer", this.placer);
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setNoAi(false);
        if (!this.getActiveEffects().isEmpty()) {
            this.removeAllEffects();
        }
        this.placer = tag.hasUUID("Placer") ? tag.getUUID("Placer") : null;
    }
}
