package com.example.dragonmaid.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

final class WardrobeThanksScreen extends Screen {
    private final Screen parent;

    WardrobeThanksScreen(Screen parent) {
        super(WardrobeControls.text("thanks"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.addRenderableWidget(
            new WardrobeControls.PartButton(this.width / 2 - 58, this.height - 30, 116, 20, WardrobeControls.text("back"), null, b -> this.onClose())
        );
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(this.parent);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        g.fill(0, 0, this.width, this.height, -451340261);
        g.drawCenteredString(this.font, this.title, this.width / 2, 24, 16777215);
        g.drawCenteredString(this.font, WardrobeControls.text("thanks_note"), this.width / 2, this.height / 2 - 10, 16768938);
        super.render(g, mouseX, mouseY, partial);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partial) {
        // 同 WardrobeScreen：跳过父类的整屏模糊。
    }
}
