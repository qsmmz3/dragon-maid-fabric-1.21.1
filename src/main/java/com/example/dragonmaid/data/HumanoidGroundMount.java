package com.example.dragonmaid.data;

import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import com.iafenvoy.iceandfire.entity.GorgonEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.DismountHelper;
import net.minecraft.world.phys.Vec3;

/** Ground-only riding support for humanoid-form companions. Port of the 1.2.9 feature. */
public final class HumanoidGroundMount {
    private static final ThreadLocal<RestoringRider> RESTORING = new ThreadLocal<>();

    private HumanoidGroundMount() {
    }

    public static boolean restoreRider(ServerPlayer player, Entity vehicle, boolean force) {
        if (vehicle instanceof DragonBaseEntity dragon && DragonForms.isHumanoid(dragon)) {
            RestoringRider previous = RESTORING.get();
            RESTORING.set(new RestoringRider(player, dragon));
            try {
                return player.startRiding(dragon, force);
            } finally {
                if (previous == null) {
                    RESTORING.remove();
                } else {
                    RESTORING.set(previous);
                }
            }
        }
        return player.startRiding(vehicle, force);
    }

    public static boolean isRestoringRider(Player player, DragonBaseEntity dragon) {
        RestoringRider restoring = RESTORING.get();
        return restoring != null && restoring.player() == player && restoring.dragon() == dragon;
    }

    public static boolean eligible(DragonBaseEntity dragon, Entity passenger) {
        return passenger instanceof Player player
            && canRemainMounted(dragon, player)
            && DragonForms.withinManagementReach(dragon, player);
    }

    public static boolean canRemainMounted(DragonBaseEntity dragon, Entity passenger) {
        return passenger instanceof Player player
            && DragonForms.isHumanoid(dragon)
            && DragonForms.hasManagementPermission(dragon, player)
            && dragon.getDragonStage() >= 3
            && !dragon.isPassenger()
            && !dragon.isNoAi()
            && !GorgonEntity.isStoneMob(dragon);
    }

    public static boolean active(DragonBaseEntity dragon) {
        return DragonForms.isHumanoid(dragon) && dragon.getFirstPassenger() instanceof Player;
    }

    public static boolean mount(DragonBaseEntity dragon, Player player) {
        if (!eligible(dragon, player) || !dragon.onGround() || dragon.isVehicle() || player.isPassenger()) {
            return false;
        }
        if (!player.startRiding(dragon)) {
            return false;
        }
        dragon.setOrderedToSit(false);
        dragon.setInSittingPose(false);
        dragon.sleepProgress = 0.0F;
        dragon.prevAnimationProgresses[1] = 0.0F;
        dragon.setControlState((byte) 0);
        dragon.getNavigation().stop();
        dragon.setTarget(null);
        dragon.burningTarget = null;
        return true;
    }

    public static double seatHeight(DragonBaseEntity dragon) {
        return DragonForms.height(dragon) * 0.58;
    }

    public static Vec3 dismount(DragonBaseEntity dragon, LivingEntity passenger) {
        double distance = (dragon.getBbWidth() + passenger.getBbWidth()) * 0.5 + 0.2;
        for (int quarterTurn : new int[]{1, -1, 2, 0}) {
            Vec3 offset = Vec3.directionFromRotation(0.0F, dragon.getYRot() + quarterTurn * 90.0F).scale(distance);
            BlockPos position = BlockPos.containing(dragon.getX() + offset.x, dragon.getY(), dragon.getZ() + offset.z);
            Vec3 landing = DismountHelper.findSafeDismountLocation(
                EntityType.PLAYER, dragon.level(), position, true
            );
            if (landing != null) {
                return landing;
            }
        }
        return dragon.position();
    }

    private record RestoringRider(ServerPlayer player, DragonBaseEntity dragon) {
    }
}
