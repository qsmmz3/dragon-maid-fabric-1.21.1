package net.neoforged.neoforge.event.entity;

import net.minecraft.world.entity.Entity;

public class EntityJoinLevelEvent extends EntityEvent {
    public EntityJoinLevelEvent(Entity entity) {
        super(entity);
    }
}
