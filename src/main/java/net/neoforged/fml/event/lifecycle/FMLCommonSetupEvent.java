package net.neoforged.fml.event.lifecycle;

import java.util.function.Supplier;
import net.neoforged.bus.api.Event;

public class FMLCommonSetupEvent extends Event {
    public void enqueueWork(Runnable runnable) {
        runnable.run();
    }

    public <T> T enqueueWork(Supplier<T> supplier) {
        return supplier.get();
    }
}
