package com.example.dragonmaid.client;

import com.example.dragonmaid.data.DragonForms;
import com.example.dragonmaid.item.ModItems;
import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import com.iafenvoy.iceandfire.registry.IafItems;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;

/**
 * 1.2.9 伙伴界面的右侧页签（移植自 1.20.1 Forge 版）。
 * 关系页与战斗页在 1.21.1 Fabric 版后端尚未移植，显示为“开发中”锁定页签。
 */
public final class DragonScreenTabs {
    public static final int WIDTH = 66;
    public static final int DETAILS = 8;
    public static final int KNOWLEDGE = 32;
    public static final int EQUIPMENT = 56;
    public static final int TRANSFORM = 80;
    public static final int RELATIONSHIP = 104;
    public static final int BATTLE = 128;
    public static final String DEVELOPMENT = "message.dragonmaid.in_development";
    static final String COMBAT_TITLE = "menu.dragonmaid.combat_list";

    private DragonScreenTabs() {
    }

    public static int x(int panelLeft, int panelWidth) {
        return panelLeft + panelWidth + 2;
    }

    public static PageButton button(int x, int y, String label, OnPress action) {
        return new PageButton(x, y, Component.translatable(label), action).icon((ItemLike)(switch (label) {
            case "button.dragonmaid.equipment" -> (Item)IafItems.DRAGONARMOR_IRON_HEAD.get();
            case "button.dragonmaid.knowledge" -> (Item)ModItems.DRAGON_MAID_GUIDE.get();
            case "button.dragonmaid.accessories" -> (Item)IafItems.DRAGONARMOR_IRON_BODY.get();
            case "button.dragonmaid.to_human", "button.dragonmaid.to_dragon" -> (Item)IafItems.DRAGON_HORN.get();
            case "menu.dragonmaid.combat_list" -> Items.IRON_SWORD;
            case "menu.dragonmaid.relationship" -> (Item)IafItems.DRAGON_MEAL.get();
            default -> null;
        }));
    }

    public static PageButton currentPage(int x, int y, String label) {
        return button(x, y, label, ignored -> {}).current();
    }

    public static PageButton relationship(int x, int y, OnPress action) {
        return button(x, y, "menu.dragonmaid.relationship", action);
    }

    public static PageButton battle(int x, int y, Supplier<DragonBaseEntity> dragon) {
        return button(x, y, COMBAT_TITLE, ignored -> {
            Minecraft mc = Minecraft.getInstance();
            DragonBaseEntity entity = dragon.get();
            if (mc.screen != null && entity != null) {
                mc.setScreen(new CombatSettingsScreen(mc.screen, () -> entity));
            }
        });
    }

    public static void updateTransform(Button button, DragonBaseEntity dragon) {
        Minecraft mc = Minecraft.getInstance();
        boolean human = dragon != null && DragonForms.isHumanoid(dragon);
        button.setMessage(Component.translatable(human ? "button.dragonmaid.to_dragon" : "button.dragonmaid.to_human"));
        boolean valid = DragonForms.canManage(dragon, mc.player);
        boolean unlocked = human || dragon != null && DragonForms.unlocked(dragon);
        button.active = valid && unlocked;
        button.setTooltip(
            !valid
                ? Tooltip.create(Component.translatable("message.dragonmaid.cannot_manage"))
                : (!unlocked ? Tooltip.create(Component.translatable("message.dragonmaid.locked")) : null)
        );
    }

    public static class PageButton extends Button {
        private ItemStack icon = ItemStack.EMPTY;
        private boolean selected;
        private boolean locked;

        public PageButton(int x, int y, Component label, OnPress action) {
            super(x, y, 66, 20, label, action, DEFAULT_NARRATION);
        }

        public PageButton icon(ItemLike item) {
            this.icon = item == null ? ItemStack.EMPTY : new ItemStack(item);
            return this;
        }

        public PageButton current() {
            this.selected = true;
            this.active = false;
            return this;
        }

        public PageButton locked() {
            this.locked = true;
            this.setTooltip(Tooltip.create(Component.translatable("message.dragonmaid.in_development")));
            return this;
        }

        PageButton copyForNavigation(int x, int y, Runnable returnToParent) {
            PageButton copy = new PageButton(x, y, this.getMessage(), ignored -> {
                returnToParent.run();
                if (this.active) {
                    this.onPress();
                }
            });
            copy.active = this.active || this.selected;
            copy.visible = this.visible;
            copy.icon = this.icon;
            copy.locked = this.locked;
            copy.setTooltip(this.getTooltip());
            return copy;
        }

        private Component caption() {
            if (this.getMessage().getContents() instanceof TranslatableContents t) {
                String key = t.getKey();
                String tab = switch (key) {
                    case "button.dragonmaid.equipment" -> "details";
                    case "button.dragonmaid.knowledge" -> "knowledge";
                    case "button.dragonmaid.accessories" -> "gear";
                    case "menu.dragonmaid.relationship" -> "bond";
                    case "menu.dragonmaid.combat_list" -> "combat";
                    default -> null;
                };
                return tab == null ? this.getMessage() : Component.translatable("label.dragonmaid.partner.tab." + tab);
            }
            return this.getMessage();
        }

        @Override
        protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
            int x = this.getX();
            int y = this.getY();
            int state = this.selected ? 2 : (this.active && this.isHovered() ? 1 : (!this.locked && this.active ? 0 : 3));
            PartnerArt.row(g, PartnerArt.TAB, x, y, this.getWidth(), this.getHeight(), state, 4);
            if (!this.icon.isEmpty()) {
                g.pose().pushPose();
                g.pose().translate((float)(x + 3), (float)(y + 3), 0.0F);
                g.pose().scale(0.875F, 0.875F, 1.0F);
                g.renderItem(this.icon, 0, 0);
                g.pose().popPose();
            }

            if (this.locked) {
                g.pose().pushPose();
                g.pose().translate((float)(x + 50), (float)(y + 4), 0.0F);
                g.pose().scale(0.75F, 0.75F, 1.0F);
                DragonPanel.lock(g, 0, 0);
                g.pose().popPose();
            }

            Font font = Minecraft.getInstance().font;
            DragonPanel.centered(
                g, font, this.caption(), x + (this.locked ? 34 : 40), y + 6, this.locked ? 32 : 42, this.selected ? 1138249 : (state == 3 ? 4343637 : 2437699)
            );
        }
    }
}
