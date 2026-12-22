package com.example.dragonmaid.mixin;

import com.example.dragonmaid.data.DragonForms;
import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class HumanoidRiddenMixin {
    @Inject(method = {"getRiddenInput"}, at = {@At("HEAD")}, cancellable = true)
    private void dragonmaid$groundRiddenInput(Player rider, Vec3 travelVector, CallbackInfoReturnable<Vec3> cir) {
        if ((Object)this instanceof DragonBaseEntity dragon && DragonForms.isHumanoid(dragon)) {
            cir.setReturnValue(new Vec3(rider.xxa, 0.0, rider.zza));
        }
    }

    @Inject(method = {"getRiddenSpeed"}, at = {@At("HEAD")}, cancellable = true)
    private void dragonmaid$groundRiddenSpeed(Player rider, CallbackInfoReturnable<Float> cir) {
        if ((Object)this instanceof DragonBaseEntity dragon && DragonForms.isHumanoid(dragon)) {
            cir.setReturnValue((float)dragon.getAttributeValue(Attributes.MOVEMENT_SPEED));
        }
    }

    @Inject(method = {"tickRidden"}, at = {@At("TAIL")})
    private void dragonmaid$groundRiddenTick(Player rider, Vec3 travelVector, CallbackInfo ci) {
        if ((Object)this instanceof DragonBaseEntity dragon && DragonForms.isHumanoid(dragon)) {
            float yaw = rider.getYRot();
            dragon.setYRot(yaw);
            dragon.setYBodyRot(yaw);
            dragon.setYHeadRot(yaw);
            dragon.setXRot(0.0F);
            if (rider instanceof LivingEntityJumpAccessor accessor && accessor.dragonmaid$isJumping() && dragon.onGround()) {
                dragon.jumpFromGround();
            }
        }
    }
}
