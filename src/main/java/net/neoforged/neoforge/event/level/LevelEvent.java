package net.neoforged.neoforge.event.level;

import net.minecraft.world.level.Level;
import net.neoforged.bus.api.Event;

public class LevelEvent extends Event {
    private final Level level;

    public LevelEvent(Level level) {
        this.level = level;
    }

    public Level getLevel() {
        return this.level;
    }

    public static class Unload extends LevelEvent {
        public Unload(Level level) {
            super(level);
        }
    }
}
