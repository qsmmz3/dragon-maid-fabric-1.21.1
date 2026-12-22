package com.example.dragonmaid.mixin.client;

import com.example.dragonmaid.client.DragonPanel;
import com.example.dragonmaid.client.PartnerArt;
import com.example.dragonmaid.menu.DragonDetailsMenu;
import com.iafenvoy.iceandfire.screen.gui.DragonScreen;
import com.iafenvoy.iceandfire.screen.handler.DragonScreenHandler;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * IAF CE 2.0锛欸uiDragon 鈫?DragonScreen锛坮enamed/moved锛夈€? * CE 鐨?DragonScreen.renderBg 鐩存帴鐢?((DragonScreenHandler)this.menu).getDragon() 鍙栭緳锛? * 涓嶅啀鏈?CommonProxy.getReferencedMob()锛屽洜姝?1.20.1 鐨?@Redirect 鍏煎鍧楁暣浣撳垹闄ゃ€? */
@Mixin(value = {DragonScreen.class})
public abstract class DragonDetailsScreenMixin extends AbstractContainerScreen<DragonScreenHandler> {
    protected DragonDetailsScreenMixin(DragonScreenHandler menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Inject(
        method = {"renderBg"},
        at = {@At(
            value = "INVOKE",
            shift = Shift.AFTER,
            target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIIIII)V"
        )}
    )
    private void dragonmaid$drawPartnerFrame(GuiGraphics graphics, float partial, int mouseX, int mouseY, CallbackInfo ci) {
        if (this.menu instanceof DragonDetailsMenu details) {
            PartnerArt.details(graphics, this.leftPos, this.topPos, this.menu, details);
        }
    }

    @Inject(method = {"renderBg"},
        at = {@At("TAIL")})
    private void dragonmaid$drawAccessorySlots(GuiGraphics graphics, float partial, int mouseX, int mouseY, CallbackInfo ci) {
        if (this.menu instanceof DragonDetailsMenu) {
            graphics.drawManaged(() -> {
                for (int i = 41; i < 46; i++) {
                    Slot slot = ((DragonScreenHandler)this.menu).getSlot(i);
                    int j = this.leftPos + slot.x;
                    int k = this.topPos + slot.y;
                    if (slot.isActive()) {
                        DragonPanel.accessorySlot(graphics, j, k, !slot.hasItem());
                    } else {
                        DragonPanel.lockedSlot(graphics, j, k);
                    }
                }
            });
        }
    }
}
