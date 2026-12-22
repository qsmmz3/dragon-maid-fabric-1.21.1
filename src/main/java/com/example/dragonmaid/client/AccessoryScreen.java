package com.example.dragonmaid.client;

import com.example.dragonmaid.data.DragonForms;
import com.example.dragonmaid.menu.AccessoryMenu;
import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import com.iafenvoy.iceandfire.registry.IafItems;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * 装备/仓库页（移植自 1.2.9）。
 */
public final class AccessoryScreen extends AbstractContainerScreen<AccessoryMenu> {
    private static final String[] PICKUP_KEYS = new String[]{"all", "off", "matching"};
    private Button knowledge;
    private Button transform;
    private Button pickup;

    public AccessoryScreen(AccessoryMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 252;
        this.imageHeight = 232;
    }

    protected void init() {
        super.init();
        this.leftPos = Math.max(0, (this.width - this.imageWidth - 66 - 2) / 2);
        this.topPos = Math.max(0, (this.height - this.imageHeight) / 2);
        int i = DragonScreenTabs.x(this.leftPos, this.imageWidth);
        this.addRenderableWidget(
            DragonScreenTabs.button(
                i, this.topPos + 8, "button.dragonmaid.equipment", b -> this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 1)
            )
        );
        this.knowledge = this.addRenderableWidget(
            DragonScreenTabs.button(
                i, this.topPos + 32, "button.dragonmaid.knowledge", b -> this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 2)
            )
        );
        this.addRenderableWidget(DragonScreenTabs.currentPage(i, this.topPos + 56, "button.dragonmaid.accessories"));
        this.addRenderableWidget(
            DragonScreenTabs.relationship(
                i, this.topPos + 104, b -> this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 6)
            )
        );
        this.addRenderableWidget(DragonScreenTabs.battle(i, this.topPos + 128, this.menu::dragon));
        this.transform = this.addRenderableWidget(
            DragonScreenTabs.button(
                i, this.topPos + 80, "button.dragonmaid.to_human", b -> this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 3)
            )
        );
        this.pickup = this.addRenderableWidget(
            PartnerArt.pickup(
                this.leftPos + 176,
                this.topPos + 57,
                Component.translatable("button.dragonmaid.pickup.off"),
                b -> this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 4)
            )
        );
        this.updateButtons();
    }

    private void updateButtons() {
        this.knowledge.active = this.minecraft != null && DragonForms.canManage(this.menu.dragon(), this.minecraft.player);
        this.knowledge.setTooltip(this.knowledge.active ? null : Tooltip.create(Component.translatable("message.dragonmaid.cannot_manage")));
        DragonScreenTabs.updateTransform(this.transform, this.menu.dragon());
        this.pickup.active = this.menu.storageSlots() > 0;
        int i = this.menu.pickupMode();
        this.pickup.setMessage(Component.translatable("button.dragonmaid.pickup." + PICKUP_KEYS[i >= 0 && i < PICKUP_KEYS.length ? i : 1]));
        this.pickup.visible = true;
    }

    protected void containerTick() {
        super.containerTick();
        this.updateButtons();
    }

    protected void renderBg(GuiGraphics g, float partial, int mouseX, int mouseY) {
        DragonBaseEntity dragon = this.menu.dragon();
        PartnerArt.image(g, PartnerArt.of(dragon).gear, this.leftPos, this.topPos, this.imageWidth, this.imageHeight);
        if (dragon != null) {
            g.enableScissor(this.leftPos + 8, this.topPos + 23, this.leftPos + 72, this.topPos + 104);
            int scale = DragonForms.isHumanoid(dragon) ? 31 : Math.max(1, (int)(6.8F / Math.max(0.4F, dragon.getScale())));
            InventoryScreen.renderEntityInInventoryFollowsMouse(
                g,
                this.leftPos + 8,
                this.topPos + 23,
                this.leftPos + 72,
                this.topPos + 104,
                scale,
                0.0F,
                (float)mouseX,
                (float)mouseY,
                dragon
            );
            g.disableScissor();
        }

        for (int j = 0; j < 5; j++) {
            Slot slot = this.menu.getSlot(j);
            DragonPanel.gearSlot(g, this.leftPos + slot.x, this.topPos + slot.y, j, !slot.hasItem());
        }

        g.drawManaged(() -> {
            for (int k = 5; k < 37; k++) {
                Slot slot = this.menu.getSlot(k);
                int l = this.leftPos + slot.x;
                int i1 = this.topPos + slot.y;
                if (!slot.isActive()) {
                    DragonPanel.lockedSlot(g, l, i1);
                } else if (k < 10) {
                    DragonPanel.accessorySlot(g, l, i1, !slot.hasItem());
                } else {
                    DragonPanel.slot(g, l, i1);
                }
            }

            for (int k = 37; k < 73; k++) {
                Slot slot = this.menu.getSlot(k);
                DragonPanel.slot(g, this.leftPos + slot.x, this.topPos + slot.y);
            }

            for (int k = 73; k < 75; k++) {
                Slot slot = this.menu.getSlot(k);
                int l = this.leftPos + slot.x;
                int i1 = this.topPos + slot.y;
                if (!slot.isActive()) {
                    DragonPanel.lockedSlot(g, l, i1);
                } else {
                    DragonPanel.slot(g, l, i1);
                    if (!slot.hasItem()) {
                        drawHandOutline(g, l, i1, k == 73);
                    }
                }
            }
        });
    }

    private static void drawHandOutline(GuiGraphics g, int x, int y, boolean main) {
        int shade = -10329502;
        if (main) {
            for (int j = 2; j <= 12; j++) {
                g.fill(x + j, y + 14 - j, x + j + 2, y + 16 - j, shade);
            }
            g.fill(x + 3, y + 8, x + 5, y + 10, shade);
            g.fill(x + 7, y + 12, x + 9, y + 14, shade);
        } else {
            g.fill(x + 3, y + 2, x + 13, y + 4, shade);
            g.fill(x + 3, y + 4, x + 5, y + 10, shade);
            g.fill(x + 11, y + 4, x + 13, y + 10, shade);
            g.fill(x + 5, y + 10, x + 7, y + 12, shade);
            g.fill(x + 9, y + 10, x + 11, y + 12, shade);
            g.fill(x + 7, y + 12, x + 9, y + 14, shade);
        }
    }

    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        DragonBaseEntity dragon = this.menu.dragon();
        PartnerArt.heading(
            g,
            this.font,
            0,
            0,
            this.imageWidth,
            this.title,
            new ItemStack(IafItems.DRAGONARMOR_IRON_BODY.get()),
            dragon
        );
        if (dragon != null) {
            this.gauge(g, "health", 163, (int)Math.ceil(dragon.getHealth()), (int)Math.ceil(dragon.getMaxHealth()), -4761511);
            this.gauge(g, "hunger", 188, dragon.getHunger(), 100, -5343693);
        }

        g.drawString(this.font, Component.translatable("label.dragonmaid.equipment.armor"), 82, 21, 2437699, false);
        g.drawString(this.font, Component.translatable("label.dragonmaid.equipment.accessories"), 82, 49, 2437699, false);
        g.drawString(this.font, Component.translatable("label.dragonmaid.equipment.pickup"), 176, 47, 2437699, false);
        DragonPanel.centered(g, this.font, Component.translatable("label.dragonmaid.equipment.hands"), 40, 110, 64, 2437699);
        g.drawString(this.font, Component.translatable("label.dragonmaid.dragon_storage"), 82, 77, 2437699, false);
        String capacity = this.menu.storageSlots() + " / 27";
        g.drawString(this.font, capacity, 242 - this.font.width(capacity), 77, 5464663, false);
        g.drawString(this.font, this.playerInventoryTitle, 82, 145, 2437699, false);
        DragonPanel.centered(
            g,
            this.font,
            Component.translatable("label.dragonmaid.accessory_knowledge", new Object[]{this.menu.knowledgeLevel()}),
            40,
            141,
            64,
            4210752
        );
    }

    private void gauge(GuiGraphics g, String key, int y, int value, int max, int color) {
        DragonPanel.centered(g, this.font, Component.translatable("label.dragonmaid.partner." + key, new Object[]{value, max}), 40, y, 62, 2437699);
        int amount = Math.max(0, Math.min(58, value * 58 / Math.max(1, max)));
        g.fill(10, y + 11, 70, y + 16, -9141614);
        g.fill(11, y + 12, 69, y + 15, -1576713);
        g.fill(11, y + 12, 11 + amount, y + 15, color);
    }

    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        this.renderBackground(g, mouseX, mouseY, partial);
        super.render(g, mouseX, mouseY, partial);
        this.renderTooltip(g, mouseX, mouseY);

        for (int i = this.menu.unlockedSlots(); i < 5; i++) {
            Slot slot = this.menu.getSlot(5 + i);
            if (DragonPanel.hovering(mouseX, mouseY, this.leftPos + slot.x, this.topPos + slot.y)) {
                g.renderTooltip(this.font, Component.translatable("label.dragonmaid.accessory_locked"), mouseX, mouseY);
            }
        }

        for (int ix = this.menu.storageSlots(); ix < 27; ix++) {
            Slot slot = this.menu.getSlot(10 + ix);
            if (DragonPanel.hovering(mouseX, mouseY, this.leftPos + slot.x, this.topPos + slot.y)) {
                g.renderTooltip(this.font, Component.translatable("label.dragonmaid.storage_locked"), mouseX, mouseY);
            }
        }

        for (int ixx = 73; ixx < 75; ixx++) {
            Slot slot = this.menu.getSlot(ixx);
            if (!slot.hasItem() && DragonPanel.hovering(mouseX, mouseY, this.leftPos + slot.x, this.topPos + slot.y)) {
                MutableComponent hint = Component.translatable(ixx == 73 ? "label.dragonmaid.hand_weapon" : "label.dragonmaid.hand_shield");
                if (!slot.isActive()) {
                    hint.append(" · ").append(Component.translatable("label.dragonmaid.hands_locked"));
                }
                g.renderTooltip(this.font, hint, mouseX, mouseY);
            }
        }
    }
}
