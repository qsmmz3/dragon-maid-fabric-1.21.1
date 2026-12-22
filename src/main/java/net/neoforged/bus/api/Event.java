package net.neoforged.bus.api;

/** Minimal compatibility base for NeoForge events. */
public abstract class Event {
    private boolean canceled;

    public boolean isCanceled() {
        return this.canceled;
    }

    public void setCanceled(boolean canceled) {
        this.canceled = canceled;
    }
}
