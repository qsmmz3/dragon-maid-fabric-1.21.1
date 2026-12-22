package com.example.dragonmaid.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.resource.IdentifiableResourceReloadListener;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Entity;
import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import com.iafenvoy.iceandfire.render.entity.feature.DragonRiderFeatureRenderer;
import com.example.dragonmaid.data.DragonForms;
import net.neoforged.bus.api.EventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

/** Fabric client entrypoint: boots the NeoForge-shaped client core and bridges Fabric client events into it. */
public final class DragonMaidFabricClient implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("dragonmaid-fabric-client");
    private static boolean renderersReady;
    private static Entity shownHumanoidRider;

    @Override
    public void onInitializeClient() {
        LOGGER.info("Dragon Maid Fabric client entrypoint starting");
        com.example.dragonmaid.client.BuckthornBaitRenderer.registerModel();
        EventBus.MOD.post(new FMLClientSetupEvent());
        EventBus.MOD.post(new RegisterMenuScreensEvent());
        registerEntityRenderers();
        RegisterClientReloadListenersEvent reloadEvent = new RegisterClientReloadListenersEvent();
        RegisterClientReloadListenersEvent.LISTENERS.clear();
        EventBus.MOD.post(reloadEvent);
        int index = 0;
        for (PreparableReloadListener listener : RegisterClientReloadListenersEvent.LISTENERS) {
            String name = listener.getClass().getName() + "_" + (index++);
            ResourceLocation id = ResourceLocation.fromNamespaceAndPath("dragonmaid", "reload_" + index);
            ResourceManagerHelper.get(PackType.CLIENT_RESOURCES).registerReloadListener(new IdentifiableResourceReloadListener() {
                @Override
                public ResourceLocation getFabricId() {
                    return id;
                }

                @Override
                public CompletableFuture<Void> reload(PreparationBarrier barrier, ResourceManager resourceManager,
                                                      ProfilerFiller preparationsProfiler, ProfilerFiller reloadProfiler,
                                                      Executor backgroundExecutor, Executor gameExecutor) {
                    return listener.reload(barrier, resourceManager, preparationsProfiler, reloadProfiler, backgroundExecutor, gameExecutor);
                }
            });
            LOGGER.info("Registered client reload listener {}", name);
        }

        // Fabric -> NeoForge shaped client events (the mod core subscribes through @EventBusSubscriber).
        ClientTickEvents.START_CLIENT_TICK.register(client -> ensureRenderLayers());
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            Entity rider = client.player;
            boolean humanoidRide = rider != null && rider.getVehicle() instanceof DragonBaseEntity dragon
                && DragonForms.isHumanoid(dragon);
            if (shownHumanoidRider != null && shownHumanoidRider != rider) {
                DragonRiderFeatureRenderer.RENDERING_RIDERS.remove(shownHumanoidRider);
                shownHumanoidRider = null;
            }
            if (humanoidRide) {
                if (!DragonRiderFeatureRenderer.RENDERING_RIDERS.contains(rider)) {
                    DragonRiderFeatureRenderer.RENDERING_RIDERS.add(rider);
                }
                shownHumanoidRider = rider;
            } else if (rider != null) {
                DragonRiderFeatureRenderer.RENDERING_RIDERS.remove(rider);
            }
            HumanoidRiderInputClient.tick(client);
            EventBus.GAME.post(new ClientTickEvent.Post());
        });
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
            if (client.player != null) {
                EventBus.GAME.post(new ClientPlayerNetworkEvent.LoggingOut(client.player));
            }
        });
        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            EventBus.GAME.post(new ScreenEvent.Init.Post(screen));
            ScreenEvents.beforeRender(screen).register((s, graphics, mouseX, mouseY, tickDelta) ->
                EventBus.GAME.post(new ScreenEvent.Render(s, graphics, mouseX, mouseY)));
            ScreenEvents.afterRender(screen).register((s, graphics, mouseX, mouseY, tickDelta) ->
                EventBus.GAME.post(new ScreenEvent.Render.Post(s, graphics, mouseX, mouseY)));
        });
        WorldRenderEvents.START.register(context -> {
            ensureRenderLayers();
            EventBus.GAME.post(new RenderFrameEvent.Pre());
        });
        WorldRenderEvents.END.register(context -> EventBus.GAME.post(new RenderFrameEvent.Post()));
        LOGGER.info("Dragon Maid Fabric client entrypoint finished");
    }

    /**
     * NeoForge posts EntityRenderersEvent.RegisterRenderers during client setup; Fabric needs every
     * entity renderer registered through EntityRendererRegistry during client init. Without this our
     * two custom entities (reinforced horn projectile / mini lightning) render with a null renderer and
     * crash EntityRenderDispatcher.shouldRender as soon as they get tracked by the client.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void registerEntityRenderers() {
        EntityRenderersEvent.RegisterRenderers event = new EntityRenderersEvent.RegisterRenderers();
        EntityRenderersEvent.RegisterRenderers.RENDERERS.clear();
        EventBus.MOD.post(event);
        for (var entry : EntityRenderersEvent.RegisterRenderers.RENDERERS.entrySet()) {
            EntityRendererRegistry.register((EntityType) entry.getKey(), (EntityRendererProvider) entry.getValue());
            LOGGER.info("Registered entity renderer for {}", entry.getKey());
        }
    }

    /**
     * NeoForge posts EntityRenderersEvent.AddLayers once the renderer context exists.
     * Fabric has no equivalent, so build the same context from the Minecraft instance and post it ourselves.
     */
    private static void ensureRenderLayers() {
        if (renderersReady) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        // Wait until the loading overlay is gone: EntityModelSet layers (player / player_slim) are only
        // rebuilt and baked during the resource reload, so firing earlier fails with "No model for layer".
        if (minecraft == null || minecraft.screen == null) {
            return;
        }
        if (minecraft == null || minecraft.getEntityRenderDispatcher() == null || minecraft.getItemRenderer() == null
            || minecraft.getBlockRenderer() == null || minecraft.getResourceManager() == null
            || minecraft.getEntityModels() == null || minecraft.font == null) {
            return;
        }
        // During a resource reload EntityModelSet is rebuilt and player layers are missing; wait
        // quietly instead of posting AddLayers (which would fail and spam the log every tick).
        try {
            minecraft.getEntityModels().bakeLayer(ModelLayers.PLAYER_SLIM);
        } catch (IllegalArgumentException notBakedYet) {
            return;
        }
        EntityRendererProvider.Context context = new EntityRendererProvider.Context(
            minecraft.getEntityRenderDispatcher(),
            minecraft.getItemRenderer(),
            minecraft.getBlockRenderer(),
            minecraft.getEntityRenderDispatcher().getItemInHandRenderer(),
            minecraft.getResourceManager(),
            minecraft.getEntityModels(),
            minecraft.font
        );
        // NeoForge fires EntityRenderersEvent.AddLayers on the MOD bus (ClientRegistration subscribes with bus = Bus.MOD).
        EventBus.MOD.post(new EntityRenderersEvent.AddLayers(context));
        if (!com.example.dragonmaid.client.ClientRegistration.dragonRenderersReady()) {
            return;
        }
        renderersReady = true;
        LOGGER.info("Posted EntityRenderersEvent.AddLayers");
    }
}
