package net.neoforged.neoforge.client.event;

import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.neoforged.bus.api.Event;

public class RegisterParticleProvidersEvent extends Event {
    public interface SpriteParticleRegistration<T extends ParticleOptions> {
        ParticleProvider<T> create(SpriteSet spriteSet);
    }

    private static final java.util.Map<ParticleType<?>, SpriteParticleRegistration<?>> PROVIDERS =
        new java.util.LinkedHashMap<>();

    public <T extends ParticleOptions> void registerSpriteSet(
        ParticleType<T> type, SpriteParticleRegistration<T> registration
    ) {
        PROVIDERS.put(type, registration);
    }

    public static java.util.Map<ParticleType<?>, SpriteParticleRegistration<?>> providers() {
        return PROVIDERS;
    }
}
