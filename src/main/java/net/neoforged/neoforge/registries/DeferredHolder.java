package net.neoforged.neoforge.registries;

import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

public class DeferredHolder<T, R extends T> implements Supplier<R> {
    private final ResourceKey<? extends Registry<T>> registryKey;
    private final ResourceLocation id;
    private final Supplier<? extends R> supplier;
    private volatile R value;

    public DeferredHolder(ResourceKey<? extends Registry<T>> registryKey, ResourceLocation id, Supplier<? extends R> supplier) {
        this.registryKey = registryKey;
        this.id = id;
        this.supplier = supplier;
    }

    @Override
    @SuppressWarnings("unchecked")
    public R get() {
        R current = this.value;
        if (current != null) {
            return current;
        }
        Registry<T> registry = (Registry<T>) BuiltInRegistries.REGISTRY.get(this.registryKey.location());
        if (registry != null) {
            T registered = registry.containsKey(this.id) ? registry.get(this.id) : null;
            if (registered != null) {
                this.value = (R) registered;
                return this.value;
            }
        }
        R created = this.supplier.get();
        this.value = created;
        return created;
    }

    public R value() {
        return this.get();
    }

    public ResourceLocation getId() {
        return this.id;
    }

    public ResourceKey<T> getKey() {
        return ResourceKey.create(this.registryKey, this.id);
    }

    public boolean isBound() {
        @SuppressWarnings({"unchecked","rawtypes"}) Registry<T> registry = (Registry<T>)(Registry)BuiltInRegistries.REGISTRY.get(this.registryKey.location());
        return this.value != null || (registry != null && registry.containsKey(this.id));
    }

    public boolean isPresent() {
        return this.isBound();
    }
}
