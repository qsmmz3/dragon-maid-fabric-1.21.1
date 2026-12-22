package com.example.dragonmaid.mixin.client;

import net.minecraft.client.renderer.entity.EntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = {EntityRenderer.class})
public interface RendererAccessor {
    @Accessor(value = "shadowRadius")
    void dragonmaid$setShadowRadius(float var1);
}
