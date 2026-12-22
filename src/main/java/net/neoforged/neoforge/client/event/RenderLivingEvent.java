package net.neoforged.neoforge.client.event;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.Event;

public abstract class RenderLivingEvent<T extends LivingEntity, M> extends Event {
    private final T entity;
    private final EntityRenderer<? super T> renderer;
    private final float partialTick;
    private final PoseStack poseStack;
    private final MultiBufferSource multiBufferSource;
    private final int packedLight;
    private boolean canceled;

    protected RenderLivingEvent(
        T entity,
        EntityRenderer<? super T> renderer,
        float partialTick,
        PoseStack poseStack,
        MultiBufferSource multiBufferSource,
        int packedLight
    ) {
        this.entity = entity;
        this.renderer = renderer;
        this.partialTick = partialTick;
        this.poseStack = poseStack;
        this.multiBufferSource = multiBufferSource;
        this.packedLight = packedLight;
    }

    public T getEntity() {
        return this.entity;
    }

    public EntityRenderer<? super T> getRenderer() {
        return this.renderer;
    }

    public float getPartialTick() {
        return this.partialTick;
    }

    public PoseStack getPoseStack() {
        return this.poseStack;
    }

    public MultiBufferSource getMultiBufferSource() {
        return this.multiBufferSource;
    }

    public int getPackedLight() {
        return this.packedLight;
    }

    public boolean isCanceled() {
        return this.canceled;
    }

    public void setCanceled(boolean canceled) {
        this.canceled = canceled;
    }

    public static class Pre<T extends LivingEntity, M> extends RenderLivingEvent<T, M> {
        public Pre(
            T entity,
            EntityRenderer<? super T> renderer,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource multiBufferSource,
            int packedLight
        ) {
            super(entity, renderer, partialTick, poseStack, multiBufferSource, packedLight);
        }
    }
}
