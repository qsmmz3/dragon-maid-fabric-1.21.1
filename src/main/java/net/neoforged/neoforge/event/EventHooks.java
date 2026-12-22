package net.neoforged.neoforge.event;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Minimal hook shim: permissive defaults for griefing/healing. */
public final class EventHooks {
    private EventHooks() { }

    public static boolean canEntityGrief(Level level, Entity entity) {
        return true;
    }

    public static boolean onEntityDestroyBlock(Entity entity, BlockPos pos, BlockState state) {
        return true;
    }

    public static float onLivingHeal(LivingEntity entity, float amount) {
        return amount;
    }
}
