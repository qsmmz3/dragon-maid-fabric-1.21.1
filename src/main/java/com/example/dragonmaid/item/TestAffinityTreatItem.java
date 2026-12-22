package com.example.dragonmaid.item;

import com.example.dragonmaid.data.CompanionAffinity;
import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** Test-only food: feeding it to a tamed, owned dragon maxes out its bond affinity. */
public final class TestAffinityTreatItem extends Item {
    public TestAffinityTreatItem() {
        super(new Properties());
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!(target instanceof DragonBaseEntity dragon) || !dragon.isTame() || !dragon.isOwnedBy(player)) {
            return InteractionResult.PASS;
        }
        if (player.level() instanceof ServerLevel level) {
            if (!CompanionAffinity.setAffinity(dragon, CompanionAffinity.MAX)) {
                return InteractionResult.FAIL;
            }
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            level.sendParticles(ParticleTypes.HEART, dragon.getX(), dragon.getY() + dragon.getBbHeight() * 0.7, dragon.getZ(), 12, dragon.getBbWidth() * 0.5, dragon.getBbHeight() * 0.3, dragon.getBbWidth() * 0.5, 0.03);
            level.playSound(null, dragon.getX(), dragon.getY(), dragon.getZ(), SoundEvents.PLAYER_LEVELUP, SoundSource.NEUTRAL, 0.8F, 1.1F);
            player.swing(hand, true);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.dragonmaid.test_affinity_treat.desc").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.dragonmaid.test_affinity_treat.warning").withStyle(ChatFormatting.DARK_GRAY));
    }
}
