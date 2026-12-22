package com.example.dragonmaid.combat;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult;

/** 1.2.9 太刀 240 度扇形判定。 */
public final class KatanaSweep {
    private final Vec3 forward;
    private final Vec3 side;
    private final Vec3 normal;
    private final double cosHalfArc;

    public KatanaSweep(float yaw, float pitch) {
        this.forward = Vec3.directionFromRotation(pitch, yaw);
        this.side = Vec3.directionFromRotation(0.0F, yaw + 90.0F);
        this.normal = this.side.cross(this.forward);
        this.cosHalfArc = Math.cos(Math.toRadians(KatanaCharge.ARC_DEGREES * 0.5));
    }

    public boolean hits(LivingEntity wielder, Vec3 origin, AABB target, double reach) {
        Vec3 toCenter = target.getCenter().subtract(origin);
        Vec3 centerOnPlane = toCenter.subtract(this.normal.scale(toCenter.dot(this.normal)));
        double centerLen = centerOnPlane.length();
        if (centerLen > 1.0E-6) {
            Vec3 nearest = origin.add(centerOnPlane.scale(Math.min(reach / centerLen, 1.0)));
            if (target.contains(nearest)) {
                return true;
            }
        }
        Vec3 clip = target.clip(origin, origin.add(this.forward.scale(reach))).orElse(null);
        if (clip != null && this.canStrike(wielder, origin, clip, reach)) {
            return true;
        }
        double minX = target.minX;
        double minY = target.minY;
        double minZ = target.minZ;
        double maxX = target.maxX;
        double maxY = target.maxY;
        double maxZ = target.maxZ;
        Vec3[] corners = new Vec3[]{
            new Vec3(minX, minY, minZ), new Vec3(maxX, minY, minZ),
            new Vec3(minX, maxY, minZ), new Vec3(maxX, maxY, minZ),
            new Vec3(minX, minY, maxZ), new Vec3(maxX, minY, maxZ),
            new Vec3(minX, maxY, maxZ), new Vec3(maxX, maxY, maxZ)
        };
        for (Vec3 corner : corners) {
            if (this.canStrike(wielder, origin, corner, reach)) {
                return true;
            }
        }
        return false;
    }

    private boolean canStrike(LivingEntity wielder, Vec3 origin, Vec3 point, double reach) {
        Vec3 delta = point.subtract(origin);
        if (delta.lengthSqr() > reach * reach) {
            return false;
        }
        if (Math.abs(delta.dot(this.normal)) > 1.0) {
            return false;
        }
        double ahead = delta.dot(this.forward);
        double sideways = delta.dot(this.side);
        double horizontal = Math.sqrt(ahead * ahead + sideways * sideways);
        if (ahead < this.cosHalfArc * horizontal) {
            return false;
        }
        Level level = wielder.level();
        HitResult hit = level.clip(new ClipContext(origin, point, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, wielder));
        return hit.getType() == HitResult.Type.MISS;
    }
}
