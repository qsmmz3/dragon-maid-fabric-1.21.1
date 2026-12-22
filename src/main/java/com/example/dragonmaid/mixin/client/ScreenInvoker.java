package com.example.dragonmaid.mixin.client;

import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.narration.NarratableEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = Screen.class)
public interface ScreenInvoker {
    @Invoker(value = "addRenderableWidget")
    <T extends GuiEventListener & Renderable & NarratableEntry> T dragonmaid$addRenderableWidget(T widget);
}
