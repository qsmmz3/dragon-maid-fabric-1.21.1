package net.neoforged.neoforge.event.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.Event;

public class EntityMountEvent extends Event {
    private final Entity entityMounting;
    private final Entity entityBeingMounted;
    private final Level level;
    private final boolean mounting;

    public EntityMountEvent(Entity entityMounting, Entity entityBeingMounted, Level level, boolean mounting) {
        this.entityMounting = entityMounting;
        this.entityBeingMounted = entityBeingMounted;
        this.level = level;
        this.mounting = mounting;
    }

    public Entity getEntityMounting() {
        return this.entityMounting;
    }

    public Entity getEntityBeingMounted() {
        return this.entityBeingMounted;
    }

    public Level getLevel() {
        return this.level;
    }

    public boolean isMounting() {
        return this.mounting;
    }
}
