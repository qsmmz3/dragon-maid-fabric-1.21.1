package net.neoforged.fml;

public final class ModLoadingContext {
    private static final ModLoadingContext INSTANCE = new ModLoadingContext();
    private ModContainer container = new ModContainer("dragonmaid");

    private ModLoadingContext() {
    }

    public static ModLoadingContext get() {
        return INSTANCE;
    }

    public ModContainer getActiveContainer() {
        return this.container;
    }

    public void setActiveContainer(ModContainer container) {
        this.container = container;
    }
}
