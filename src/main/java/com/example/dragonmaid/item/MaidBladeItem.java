package com.example.dragonmaid.item;

import com.example.dragonmaid.combat.BladeCombat;
import com.example.dragonmaid.combat.KatanaCharge;
import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.level.Level;

/** 1.2.9 的 jian（长刀）与 katana（太刀）：蓄力拔刀斩、长刀格挡弹反、银制/元素委托。 */
public class MaidBladeItem extends SwordItem {
    private static final int USE_DURATION = 72000;
    private static final ResourceLocation REACH_ID = ResourceLocation.fromNamespaceAndPath("dragonmaid", "longsword_reach");
    private final boolean longsword;
    private final boolean silver;
    private final float guardReduction;
    private final Supplier<Item> originalSword;

    public MaidBladeItem(Tier tier, boolean longsword, boolean silver) {
        this(tier, longsword, 0.0F, silver, (Supplier<Item>) null);
    }

    public MaidBladeItem(Tier tier, boolean longsword, float guardReduction, boolean silver) {
        this(tier, longsword, guardReduction, silver, (Supplier<Item>) null);
    }

    public MaidBladeItem(Tier tier, boolean longsword, float guardReduction, Item originalSword) {
        this(tier, longsword, guardReduction, false, originalSword);
    }

    public MaidBladeItem(Tier tier, boolean longsword, float guardReduction, Supplier<Item> originalSword) {
        this(tier, longsword, guardReduction, false, originalSword);
    }

    private MaidBladeItem(Tier tier, boolean longsword, float guardReduction, boolean silver, Item originalSword) {
        this(tier, longsword, guardReduction, silver, originalSword == null ? null : () -> originalSword);
    }

    private MaidBladeItem(Tier tier, boolean longsword, float guardReduction, boolean silver, Supplier<Item> originalSword) {
        super(tier, properties(tier, longsword));
        this.longsword = longsword;
        this.silver = silver;
        this.guardReduction = guardReduction;
        this.originalSword = originalSword;
    }

    private static Item.Properties properties(Tier tier, boolean longsword) {
        ItemAttributeModifiers base = SwordItem.createAttributes(tier, longsword ? 3 : 1, longsword ? -2.8F : -1.6F);
        if (longsword) {
            base = base.withModifierAdded(Attributes.ENTITY_INTERACTION_RANGE,
                    new AttributeModifier(REACH_ID, 1.0, AttributeModifier.Operation.ADD_VALUE),
                    EquipmentSlotGroup.MAINHAND);
        }
        Item.Properties properties = new Item.Properties().attributes(base);
        if (tier == net.minecraft.world.item.Tiers.NETHERITE) {
            properties.fireResistant();
        }
        return properties;
    }

    public boolean isLongsword() {
        return this.longsword;
    }

    public boolean isSilver() {
        return this.silver;
    }

    public float guardReduction() {
        return this.longsword ? this.guardReduction : 0.0F;
    }

    public Item originalSword() {
        return this.originalSword == null ? null : this.originalSword.get();
    }

    /** 触发元素剑自带命中效果（火焰/冰冻/雷击等），不重复结算额外加成。 */
    public boolean triggerPassive(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        Item sword = this.originalSword();
        if (sword != null) {
            return sword.hurtEnemy(stack, target, attacker);
        }
        return false;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResultHolder.pass(stack);
        }
        if (this.longsword) {
            if (BladeCombat.recovering(player)) {
                return InteractionResultHolder.fail(stack);
            }
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return this.longsword ? UseAnim.BLOCK : UseAnim.NONE;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return USE_DURATION;
    }

    @Override
    public void onUseTick(Level level, LivingEntity living, ItemStack stack, int remainingUseDuration) {
        if (!this.longsword && !level.isClientSide) {
            BladeCombat.chargeParticles(living, stack, USE_DURATION - remainingUseDuration);
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity living, int timeLeft) {
        int ticks = USE_DURATION - timeLeft;
        if (this.longsword) {
            return;
        }
        if (living instanceof Player player) {
            player.getCooldowns().addCooldown(this, BladeCombat.DRAW_COOLDOWN);
        }
        if (!level.isClientSide && living.isAlive() && !living.isSpectator()
                && living.getItemInHand(InteractionHand.MAIN_HAND) == stack) {
            BladeCombat.playerDraw(living, stack, ticks);
        }
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        boolean handled = this.triggerPassive(stack, target, attacker);
        if (!(attacker instanceof DragonBaseEntity) && attacker instanceof LivingEntity) {
            double extra = 0.0;
            if (!this.longsword) {
                int armor = target.getArmorValue();
                double bonus = KatanaCharge.lightArmorMultiplier(armor) - 1.0;
                if (bonus > 0.0) {
                    extra += attacker.getAttributeValue(Attributes.ATTACK_DAMAGE) * bonus;
                }
            }
            if (this.silver && target.isInvertedHealAndHarm()) {
                extra += 2.0;
            }
            if (extra > 0.0 && target.isAlive()) {
                int invulnerable = target.invulnerableTime;
                target.invulnerableTime = 0;
                target.hurt(attacker.damageSources().mobAttack(attacker), (float)extra);
                target.invulnerableTime = invulnerable;
            }
        }
        return handled || super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        if (this.silver) {
            tooltip.add(Component.translatable("silvertools.hurt").withStyle(ChatFormatting.GREEN));
        }
        Item sword = this.originalSword();
        if (sword != null) {
            sword.appendHoverText(stack, context, tooltip, flag);
        }
    }

    public void appendText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        this.appendHoverText(stack, context, tooltip, flag);
    }
}
