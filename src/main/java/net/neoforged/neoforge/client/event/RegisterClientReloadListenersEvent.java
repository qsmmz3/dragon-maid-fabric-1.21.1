package net.neoforged.neoforge.client.event;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.neoforged.bus.api.Event;

public class RegisterClientReloadListenersEvent extends Event {
    public static final List<PreparableReloadListener> LISTENERS = new ArrayList<>();

    public void registerReloadListener(PreparableReloadListener listener) {
        LISTENERS.add(listener);
    }
}
