package com.example.dragonmaid.combat;

import com.example.dragonmaid.data.DragonForms;
import com.example.dragonmaid.entity.BuckthornBait;
import com.iafenvoy.iceandfire.data.component.ChainData;
import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

/** 1.2.9 野生龙被地面鼠李香龙食吸引、走近并咬食的行为。 */
public final class BuckthornLure extends Goal {
    private static final int BITE_TICK = 15;
    private static final int NO_PROGRESS_TICKS = 240;
    private static final Map<DragonBaseEntity, Chase> CHASES = new WeakHashMap<>();
    private static final Map<DragonBaseEntity, Unreachable> UNREACHABLE = new WeakHashMap<>();
    private final DragonBaseEntity dragon;

    public BuckthornLure(DragonBaseEntity dragon) {
        this.dragon = dragon;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    public static void registerEvents() {
        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            CHASES.clear();
            UNREACHABLE.clear();
        });
        ServerEntityEvents.ENTITY_UNLOAD.register((entity, world) -> {
            if (entity instanceof DragonBaseEntity dragon) {
                Chase chase = CHASES.remove(dragon);
                if (chase != null) {
                    chase.bait.release(dragon);
                }
                UNREACHABLE.remove(dragon);
            } else if (entity instanceof BuckthornBait bait) {
                releaseFollowers(bait);
            }
        });
    }

    public static void offer(DragonBaseEntity dragon, BuckthornBait bait) {
        if (eligible(dragon) && bait.isAlive() && inRange(dragon, bait)) {
            Unreachable failed = UNREACHABLE.get(dragon);
            if (failed == null || !failed.bait().equals(bait.getUUID()) || !failed.position().equals(bait.blockPosition())) {
                Chase existing = CHASES.get(dragon);
                if (!valid(dragon, existing)) {
                    if (existing != null) {
                        end(dragon);
                    }
                    LivingEntity oldTarget = dragon.getTarget();
                    Chase chase = new Chase(bait, oldTarget == null ? null : oldTarget.getUUID(), dragon);
                    CHASES.put(dragon, chase);
                    dragon.setInSittingPose(false);
                    dragon.setOrderedToSit(false);
                    dragon.lookingForRoostAIFlag = false;
                    dragon.burningTarget = null;
                    dragon.setBreathingFire(false);
                    dragon.setTackling(false);
                    dragon.getNavigation().stop();
                    dragon.setTarget(bait);
                }
            }
        }
    }

    public static LivingEntity target(DragonBaseEntity dragon, LivingEntity requested) {
        if (dragon.level().isClientSide) {
            return requested;
        }
        Chase chase = CHASES.get(dragon);
        if (valid(dragon, chase)) {
            return chase.bait;
        }
        return requested instanceof BuckthornBait ? null : requested;
    }

    public static boolean isChasing(DragonBaseEntity dragon) {
        return valid(dragon, CHASES.get(dragon));
    }

    public static boolean approachOverridesAttack(DragonBaseEntity dragon, LivingEntity target) {
        if (!(target instanceof BuckthornBait bait)) {
            return false;
        }
        double range = jawOffset(dragon) + jawTolerance(dragon) + 3.0;
        if (dragon.isFlying() || dragon.isHovering()) {
            range = Math.max(range, 12.0);
        }
        return dragon.distanceToSqr(bait) <= range * range;
    }

    public static void check(DragonBaseEntity dragon) {
        if (dragon.level().isClientSide) {
            return;
        }
        Chase chase = CHASES.get(dragon);
        if (chase == null) {
            return;
        }
        if (!valid(dragon, chase) || dragon.getTarget() != chase.bait) {
            end(dragon);
            return;
        }
        if (dragon.tickCount % 20 == 0) {
            long now = dragon.level().getGameTime();
            BlockPos baitPos = chase.bait.blockPosition();
            double remaining = dragon.position().distanceTo(chase.standingPoint());
            if (baitPos.equals(chase.lastBaitBlock) && !(remaining <= chase.bestDistance - 0.65)) {
                if (now - chase.lastProgress >= NO_PROGRESS_TICKS) {
                    UNREACHABLE.put(dragon, new Unreachable(chase.bait.getUUID(), baitPos));
                    end(dragon);
                }
            } else {
                chase.lastBaitBlock = baitPos;
                chase.bestDistance = remaining;
                chase.lastProgress = now;
            }
        }
    }

    public static void releaseFollowers(BuckthornBait bait) {
        for (DragonBaseEntity dragon : new ArrayList<>(CHASES.keySet())) {
            Chase chase = CHASES.get(dragon);
            if (chase != null && chase.bait == bait) {
                end(dragon);
            }
        }
        UNREACHABLE.values().removeIf(failed -> failed.bait().equals(bait.getUUID()));
    }

    private static void end(DragonBaseEntity dragon) {
        Chase chase = CHASES.remove(dragon);
        if (chase == null) {
            return;
        }
        chase.bait.release(dragon);
        dragon.getNavigation().stop();
        dragon.setBreathingFire(false);
        dragon.setTackling(false);
        dragon.flightManager.setFlightTarget(null);
        if (dragon.getTarget() == chase.bait && dragon.level() instanceof ServerLevel level) {
            LivingEntity previous = null;
            if (chase.previousTarget != null && level.getEntity(chase.previousTarget) instanceof LivingEntity living
                && dragon.canAttack(living) && living.isAlive()) {
                previous = living;
            }
            dragon.setTarget(previous);
        }
    }

    private static boolean valid(DragonBaseEntity dragon, Chase chase) {
        return chase != null && chase.bait.isAlive() && eligible(dragon) && inRange(dragon, chase.bait);
    }

    private static boolean inRange(DragonBaseEntity dragon, BuckthornBait bait) {
        return dragon.level() == bait.level() && dragon.distanceToSqr(bait) <= (double) BuckthornBait.RANGE * BuckthornBait.RANGE;
    }

    private static boolean eligible(DragonBaseEntity dragon) {
        return WildDragonCombat.isLivingWildDragon(dragon)
            && !DragonForms.isHumanoid(dragon)
            && !dragon.isNoAi()
            && !dragon.isPassenger()
            && !dragon.isVehicle()
            && ChainData.get(dragon).getChainedTo().isEmpty();
    }

    @Override
    public boolean canUse() {
        return isChasing(this.dragon);
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse();
    }

    @Override
    public boolean isInterruptable() {
        return true;
    }

    @Override
    public void tick() {
        Chase chase = CHASES.get(this.dragon);
        if (!valid(this.dragon, chase) || this.dragon.isFlying() || this.dragon.isHovering()) {
            return;
        }
        BuckthornBait bait = chase.bait;
        double distance = horizontalDistance(this.dragon.position(), bait.position());
        double reach = jawOffset(this.dragon);
        if (this.dragon.onGround()
            && distance <= reach + jawTolerance(this.dragon)
            && Math.abs(this.dragon.getY() - bait.getY()) <= 1.5
            && this.dragon.hasLineOfSight(bait)) {
            faceBait(this.dragon, bait);
            boolean atJaw = canReachWithJaw(this.dragon, bait);
            if (atJaw) {
                this.dragon.getNavigation().stop();
            }
            if (chase.biting) {
                if (this.dragon.getAnimation() == DragonBaseEntity.ANIMATION_EAT && atJaw) {
                    if (this.dragon.getAnimationTick() >= BITE_TICK) {
                        bait.eat(this.dragon);
                    }
                    return;
                }
                this.cancelBite(chase);
            } else if (atJaw && bait.claim(this.dragon)) {
                chase.biting = true;
                this.dragon.setBreathingFire(false);
                this.dragon.setTackling(false);
                this.dragon.setAnimation(DragonBaseEntity.ANIMATION_EAT);
                this.dragon.setAnimationTick(0);
            }
            if (atJaw) {
                return;
            }
        }
        if (chase.biting) {
            this.cancelBite(chase);
        }
        Vec3 stand = chase.standingPoint();
        if (this.dragon.onGround()
            && distance <= reach + 4.0
            && Math.abs(this.dragon.getY() - stand.y) <= 0.5
            && this.dragon.getNavigation().isDone()
            && this.dragon.level().noCollision(this.dragon, this.dragon.getBoundingBox().move(stand.subtract(this.dragon.position())))) {
            this.dragon.getLookControl().setLookAt(stand.x, stand.y, stand.z, 1.0F, (float) this.dragon.getMaxHeadXRot());
        } else {
            long now = this.dragon.level().getGameTime();
            if (now >= chase.nextPath) {
                chase.nextPath = now + 12L;
                if (!this.dragon.getNavigation().moveTo(stand.x, stand.y, stand.z, 1.1)) {
                    this.dragon.getNavigation().moveTo(bait, 1.1);
                }
            }
        }
    }

    private void cancelBite(Chase chase) {
        chase.bait.release(this.dragon);
        chase.biting = false;
        if (this.dragon.getAnimation() == DragonBaseEntity.ANIMATION_EAT) {
            this.dragon.setAnimation(DragonBaseEntity.NO_ANIMATION);
        }
    }

    public static void approachFlight(DragonBaseEntity dragon) {
        Chase chase = CHASES.get(dragon);
        if (!valid(dragon, chase) || (!dragon.isFlying() && !dragon.isHovering())) {
            return;
        }
        Vec3 stand = chase.standingPoint();
        BlockPos ground = BlockPos.containing(stand).below();
        Level level = dragon.level();
        if (level.hasChunkAt(ground)
            && level.getBlockState(ground).isFaceSturdy(level, ground, Direction.UP)
            && level.noCollision(dragon, dragon.getBoundingBox().move(stand.subtract(dragon.position())))) {
            double above = dragon.getY() - stand.y;
            if (above >= 0.0
                && above <= 2.5
                && horizontalDistance(dragon.position(), stand) <= 1.6
                && level.noCollision(dragon, dragon.getBoundingBox().move(0.0, -above + 0.01, 0.0))) {
                dragon.setFlying(false);
                dragon.setHovering(false);
                dragon.setTackling(false);
                Vec3 velocity = dragon.getDeltaMovement();
                dragon.setDeltaMovement(velocity.x * 0.2, Math.min(0.0, velocity.y), velocity.z * 0.2);
            } else {
                dragon.flightManager.setFlightTarget(stand.add(0.0, 1.2, 0.0));
            }
        }
    }

    private static void faceBait(DragonBaseEntity dragon, BuckthornBait bait) {
        float yaw = (float) (Mth.atan2(bait.getZ() - dragon.getZ(), bait.getX() - dragon.getX()) * 180.0F / (float) Math.PI) - 90.0F;
        dragon.setYRot(yaw);
        dragon.setYHeadRot(yaw);
        dragon.setYBodyRot(yaw);
    }

    private static boolean canReachWithJaw(DragonBaseEntity dragon, BuckthornBait bait) {
        return horizontalDistance(dragon.getHeadPosition(), bait.position()) <= jawTolerance(dragon);
    }

    private static double jawOffset(DragonBaseEntity dragon) {
        return Math.max(0.65, dragon.getRenderSize() * 0.56);
    }

    private static double jawTolerance(DragonBaseEntity dragon) {
        return Math.max(1.1, 0.65 + dragon.getBbWidth() * 0.25);
    }

    private static double horizontalDistance(Vec3 a, Vec3 b) {
        return Math.hypot(a.x - b.x, a.z - b.z);
    }

    private static final class Chase {
        final BuckthornBait bait;
        final UUID previousTarget;
        final Vec3 approachOffset;
        BlockPos lastBaitBlock;
        double bestDistance;
        long lastProgress;
        long nextPath;
        boolean biting;

        Chase(BuckthornBait bait, UUID previousTarget, DragonBaseEntity dragon) {
            this.bait = bait;
            this.previousTarget = previousTarget;
            Vec3 origin = dragon.position();
            Vec3 side = new Vec3(origin.x - bait.getX(), 0.0, origin.z - bait.getZ()).normalize();
            if (side.lengthSqr() < 0.01) {
                side = new Vec3(0.0, 0.0, 1.0);
            }
            this.approachOffset = side.scale(jawOffset(dragon));
            this.lastBaitBlock = bait.blockPosition();
            this.bestDistance = origin.distanceTo(this.standingPoint());
            this.lastProgress = dragon.level().getGameTime();
        }

        Vec3 standingPoint() {
            return this.bait.position().add(this.approachOffset);
        }
    }

    private record Unreachable(UUID bait, BlockPos position) {
    }
}
