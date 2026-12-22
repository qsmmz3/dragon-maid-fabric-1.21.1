package net.neoforged.fml;

import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.NeoForgeConfigRegistry;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.config.IConfigSpec;

public class ModContainer {
    private final String modId;

    public ModContainer(String modId) {
        this.modId = modId;
    }

    public String getModId() {
        return this.modId;
    }

    public void registerConfig(ModConfig.Type type, IConfigSpec spec, String fileName) {
        NeoForgeConfigRegistry.INSTANCE.register(this.modId, type, spec, fileName);
    }
}
