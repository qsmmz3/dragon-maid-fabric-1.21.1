package com.example.dragonmaid.item;

import com.example.dragonmaid.combat.WildDragonCombat;
import com.example.dragonmaid.entity.BuckthornBait;
import com.example.dragonmaid.entity.ModEntities;
import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.food.Foods;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import org.joml.Vector3f;

import java.util.List;

/** 1.2.9 鼠李香龙食 / 野生龙试炼诱饵。 */
public final class BuckthornDragonMealItem extends Item {
    private static final int GROWTH_DAYS = 25;
    private static final DustParticleOptions GOLD = new DustParticleOptions(new Vector3f(1.0F, 0.68F, 0.18F), 1.5F);

    public BuckthornDragonMealItem() {
        super(new Properties());
    }

    public static boolean isBeingUsed(Player player, InteractionHand hand) {
        ItemStack main = player.getMainHandItem();
        return (main.isEmpty() ? player.getItemInHand(hand) : main).is(ModItems.WILD_DRAGON_TRIAL_BAIT.get());
    }

    public static boolean canFeed(Player player, DragonBaseEntity dragon) {
        return !player.isSpectator()
            && player.level() == dragon.level()
            && WildDragonCombat.isLivingWildDragon(dragon)
            && dragon.getDragonStage() < 5;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || player.isSpectator() || !player.isSecondaryUseActive() || context.getClickedFace() != Direction.UP) {
            return InteractionResult.PASS;
        }
        Level level = context.getLevel();
        BlockPos support = context.getClickedPos();
        BlockPos pos = support.above();
        AABB bounds = ModEntities.BUCKTHORN_BAIT.get().getDimensions()
            .makeBoundingBox(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        if (!player.mayUseItemAt(pos, Direction.UP, context.getItemInHand())
            || !level.mayInteract(player, pos)
            || !level.getBlockState(pos).canBeReplaced()
            || !level.getBlockState(support).isFaceSturdy(level, support, Direction.UP)
            || !level.getEntitiesOfClass(BuckthornBait.class, bounds).isEmpty()) {
            return InteractionResult.FAIL;
        }
        if (level instanceof ServerLevel server) {
            BuckthornBait bait = ModEntities.BUCKTHORN_BAIT.get().create(server);
            if (bait == null) {
                return InteractionResult.FAIL;
            }
            bait.place(pos, player);
            if (!server.addFreshEntity(bait)) {
                return InteractionResult.FAIL;
            }
            if (!player.getAbilities().instabuild) {
                context.getItemInHand().shrink(1);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public static void grow(DragonBaseEntity dragon, Player player) {
        dragon.setAgeInTicks(dragon.getAgeInTicks() + 600000);
        dragon.updateAttributes();
        dragon.setPersistenceRequired();
        if (dragon.isSleeping()) {
            dragon.setInSittingPose(false);
        }
        if (dragon.level() instanceof ServerLevel level) {
            for (FoodProperties.PossibleEffect entry : Foods.BEEF.effects()) {
                if (entry.effect() != null && dragon.getRandom().nextFloat() < entry.probability()) {
                    dragon.addEffect(new MobEffectInstance(entry.effect()), player);
                }
            }
            celebrateGrowth(level, dragon);
        }
    }

    private static void celebrateGrowth(ServerLevel level, DragonBaseEntity dragon) {
        double x = dragon.getX();
        double y = dragon.getY();
        double z = dragon.getZ();
        double radius = Math.max(1.0, dragon.getBbWidth() * 0.65);
        double height = dragon.getBbHeight();
        level.playSound(null, x, y, z, SoundEvents.GENERIC_EAT, SoundSource.HOSTILE, 1.15F, 1.2F);
        level.playSound(null, x, y, z, SoundEvents.PLAYER_LEVELUP, SoundSource.HOSTILE, 1.4F, 0.85F);
        level.sendParticles(ParticleTypes.HAPPY_VILLAGER, x, y + height * 0.65, z, 42, radius * 0.45, height * 0.3, radius * 0.45, 0.28);
        level.sendParticles(ParticleTypes.FIREWORK, x, y + height * 0.55, z, 24, radius * 0.4, height * 0.2, radius * 0.4, 0.15);
        for (int i = 0; i < 16; i++) {
            double angle = i * Math.PI / 4.0;
            level.sendParticles(GOLD, x + radius * Math.cos(angle), y + height * i / 16.0, z + radius * Math.sin(angle), 3, 0.18, 0.15, 0.18, 0.0);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("tooltip.dragonmaid.wild_dragon_trial_bait.quote").withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        tooltip.add(Component.translatable("tooltip.dragonmaid.wild_dragon_trial_bait.speaker").withStyle(ChatFormatting.DARK_GRAY));
        if (FMLEnvironment.dist == Dist.CLIENT && ClientTooltip.shiftDown()) {
            tooltip.add(Component.translatable("tooltip.dragonmaid.wild_dragon_trial_bait.growth", GROWTH_DAYS).withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("tooltip.dragonmaid.wild_dragon_trial_bait.effects").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("tooltip.dragonmaid.wild_dragon_trial_bait.wild").withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("tooltip.dragonmaid.wild_dragon_trial_bait.place", BuckthornBait.RANGE).withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("tooltip.dragonmaid.wild_dragon_trial_bait.retrieve").withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(Component.translatable("tooltip.dragonmaid.wild_dragon_trial_bait.details").withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    private static final class ClientTooltip {
        private static boolean shiftDown() {
            return Screen.hasShiftDown();
        }
    }
}
