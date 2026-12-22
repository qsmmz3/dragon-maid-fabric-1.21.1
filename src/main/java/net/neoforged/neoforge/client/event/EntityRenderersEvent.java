package net.neoforged.neoforge.client.event;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.EntityType;
import net.neoforged.bus.api.Event;
import java.util.LinkedHashMap;
import java.util.Map;

public class EntityRenderersEvent extends Event {
    public static class AddLayers extends EntityRenderersEvent {
        private final EntityRendererProvider.Context context;

        public AddLayers(EntityRendererProvider.Context context) {
            this.context = context;
        }

        public EntityRendererProvider.Context getContext() {
            return this.context;
        }
    }

    public static class RegisterRenderers extends EntityRenderersEvent {
        public static final Map<EntityType<?>, EntityRendererProvider<?>> RENDERERS = new LinkedHashMap<>();

        public <T extends net.minecraft.world.entity.Entity> void registerEntityRenderer(
            EntityType<? extends T> type, EntityRendererProvider<T> provider
        ) {
            RENDERERS.put(type, provider);
        }
    }
}
