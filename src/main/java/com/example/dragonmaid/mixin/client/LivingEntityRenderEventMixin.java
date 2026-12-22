package com.example.dragonmaid.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.EventBus;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Bridges Fabric's living-entity render pass into the NeoForge-shaped RenderLivingEvent used by ClientEvents. */
@Mixin(value = LivingEntityRenderer.class)
public abstract class LivingEntityRenderEventMixin {
    @SuppressWarnings({"rawtypes", "unchecked"})
    @Inject(method = {"render"}, at = {@At("HEAD")}, cancellable = true)
    private void dragonmaid$renderPre(
        LivingEntity entity, float entityYaw, float partialTicks, PoseStack poseStack,
        MultiBufferSource bufferSource, int packedLight, CallbackInfo ci
    ) {
        RenderLivingEvent.Pre event = new RenderLivingEvent.Pre(
            entity, (EntityRenderer) (Object) this, partialTicks, poseStack, bufferSource, packedLight
        );
        EventBus.GAME.post(event);
        if (event.isCanceled()) {
            ci.cancel();
        }
    }
}
