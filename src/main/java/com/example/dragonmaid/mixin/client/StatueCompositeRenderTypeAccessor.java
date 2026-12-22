package com.example.dragonmaid.mixin.client;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.RenderType.CompositeState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RenderType.CompositeRenderType.class)
public interface StatueCompositeRenderTypeAccessor {
    @Accessor("state")
    CompositeState dragonmaid$statueCompositeState();
}
