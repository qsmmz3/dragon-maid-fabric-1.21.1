package net.neoforged.fml;

import java.util.Optional;
import net.fabricmc.loader.api.FabricLoader;

public final class ModList {
    private static final ModList INSTANCE = new ModList();

    private ModList() {
    }

    public static ModList get() {
        return INSTANCE;
    }

    public boolean isLoaded(String modId) {
        return FabricLoader.getInstance().isModLoaded(modId);
    }

    public Optional<ModContainer> getModContainerById(String modId) {
        return this.isLoaded(modId) ? Optional.of(new ModContainer(modId)) : Optional.empty();
    }
}
