package net.neoforged.neoforge.registries;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DeferredRegister<T> {
    private static final Logger LOGGER = LoggerFactory.getLogger("dragonmaid-compat-registry");

    private final ResourceKey<? extends Registry<T>> registryKey;
    private final String modid;
    private final List<Entry<T>> entries = new ArrayList<>();
    private boolean registered;

    private DeferredRegister(ResourceKey<? extends Registry<T>> registryKey, String modid) {
        this.registryKey = registryKey;
        this.modid = modid;
    }

    public static <T> DeferredRegister<T> create(Registry<T> registry, String modid) {
        return new DeferredRegister<>(registry.key(), modid);
    }

    public static <T> DeferredRegister<T> create(ResourceKey<? extends Registry<T>> key, String modid) {
        return new DeferredRegister<>(key, modid);
    }

    public <V extends T> DeferredHolder<T, V> register(String name, Supplier<? extends V> supplier) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(this.modid, name);
        DeferredHolder<T, V> holder = new DeferredHolder<>(this.registryKey, id, supplier);
        this.entries.add(new Entry<>(id, holder));
        if (this.registered) {
            this.registerOne(id, holder);
        }
        return holder;
    }

    public void register(IEventBus bus) {
        if (this.registered) {
            return;
        }
        this.registered = true;
        for (Entry<T> entry : this.entries) {
            this.registerOne(entry.id, entry.holder);
        }
    }

    @SuppressWarnings("unchecked")
    private <V extends T> void registerOne(ResourceLocation id, DeferredHolder<T, V> holder) {
        Registry<T> registry = (Registry<T>) BuiltInRegistries.REGISTRY.get(this.registryKey.location());
        if (registry == null) {
            LOGGER.error("No registry available for {} ({})", this.registryKey.location(), id);
            return;
        }
        V value = holder.get();
        if (!registry.containsKey(id)) {
            Registry.register(registry, id, value);
        }
    }

    private record Entry<T>(ResourceLocation id, DeferredHolder<T, ?> holder) {
    }
}
