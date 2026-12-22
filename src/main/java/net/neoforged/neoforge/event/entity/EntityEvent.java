package net.neoforged.neoforge.event.entity;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.Event;

public class EntityEvent extends Event {
    private final Entity entity;

    public EntityEvent(Entity entity) {
        this.entity = entity;
    }

    public Entity getEntity() {
        return this.entity;
    }

    public Level getLevel() {
        return this.entity.level();
    }

    public static class EnteringSection extends EntityEvent {
        private final boolean didChunkChange;

        public EnteringSection(Entity entity, boolean didChunkChange) {
            super(entity);
            this.didChunkChange = didChunkChange;
        }

        public boolean didChunkChange() {
            return this.didChunkChange;
        }
    }
}
