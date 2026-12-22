package net.neoforged.neoforge.client.event;

import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.Event;

public class ClientPlayerNetworkEvent extends Event {
    private final Player player;

    public ClientPlayerNetworkEvent(Player player) {
        this.player = player;
    }

    public Player getPlayer() {
        return this.player;
    }

    public static class LoggingOut extends ClientPlayerNetworkEvent {
        public LoggingOut(Player player) {
            super(player);
        }
    }
}
