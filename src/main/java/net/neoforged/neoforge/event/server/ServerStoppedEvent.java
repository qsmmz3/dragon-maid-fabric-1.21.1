package net.neoforged.neoforge.event.server;

import net.minecraft.server.MinecraftServer;

public class ServerStoppedEvent extends ServerEvent {
    public ServerStoppedEvent(MinecraftServer server) {
        super(server);
    }
}
