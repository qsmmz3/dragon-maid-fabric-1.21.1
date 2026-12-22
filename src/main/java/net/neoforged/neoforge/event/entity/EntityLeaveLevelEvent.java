package net.neoforged.neoforge.event.entity;

import net.minecraft.world.entity.Entity;

public class EntityLeaveLevelEvent extends EntityEvent {
    public EntityLeaveLevelEvent(Entity entity) {
        super(entity);
    }
}
