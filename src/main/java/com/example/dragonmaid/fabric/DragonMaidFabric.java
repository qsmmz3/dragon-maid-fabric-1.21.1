package com.example.dragonmaid.fabric;

import com.example.dragonmaid.DragonMaid;
import com.example.dragonmaid.config.CompanionBalanceConfig;
import com.example.dragonmaid.learning.KnowledgeUpgrades;
import fuzs.forgeconfigapiport.fabric.api.neoforge.v4.NeoForgeModConfigEvents;
import java.io.IOException;
import java.io.InputStream;
import java.lang.annotation.Annotation;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.stream.Stream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Fabric entrypoint: boots the NeoForge-shaped mod core and wires its annotated subscribers. */
public final class DragonMaidFabric implements ModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("dragonmaid-fabric");

    @Override
    public void onInitialize() {
        LOGGER.info("Dragon Maid Fabric entrypoint starting");
        NeoForgeModConfigEvents.loading(DragonMaid.MODID).register(CompanionBalanceConfig::onConfigLoading);
        NeoForgeModConfigEvents.unloading(DragonMaid.MODID).register(CompanionBalanceConfig::onConfigUnloading);
        ServerLifecycleEvents.SERVER_STARTING.register(ServerLifecycleHooks::setCurrentServer);
        ServerLifecycleEvents.SERVER_STARTED.register(ServerLifecycleHooks::setCurrentServer);
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> ServerLifecycleHooks.setCurrentServer(null));
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_SERVER_TICK.register(
            com.example.dragonmaid.combat.LongswordGuard::tick);
        net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.END_WORLD_TICK.register(world -> {
            for (net.minecraft.world.entity.Entity entity : world.getAllEntities()) {
                if (entity instanceof net.minecraft.world.entity.LivingEntity living) {
                    com.example.dragonmaid.combat.LivingSealCombat.tick(living);
                }
            }
        });
        net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents.ALLOW_DAMAGE.register((entity, source, amount) -> {
            if (entity instanceof net.minecraft.world.entity.LivingEntity target
                && source.getEntity() instanceof com.iafenvoy.iceandfire.entity.DragonBaseEntity dragon
                && target != dragon
                && com.example.dragonmaid.combat.CombatLists.protectedFrom(dragon, target)) {
                return false;
            }
            return true;
        });
        new DragonMaid(EventBus.MOD, new ModContainer(DragonMaid.MODID));
        net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry.register(
            com.example.dragonmaid.entity.ModEntities.BUCKTHORN_BAIT.get(),
            com.example.dragonmaid.entity.BuckthornBait.createAttributes()
        );
        com.example.dragonmaid.combat.BuckthornLure.registerEvents();
        com.example.dragonmaid.network.DragonNetwork.registerPayloads();
        registerAnnotatedSubscribers();
        EventBus.MOD.post(new FMLCommonSetupEvent());
        KnowledgeUpgrades.registerDefaults();
        LOGGER.info("Dragon Maid Fabric entrypoint finished");
    }

    static void registerAnnotatedSubscribers() {
        boolean client = FabricLoader.getInstance().getEnvironmentType() == EnvType.CLIENT;
        int registered = 0;
        List<Path> roots = FabricLoader.getInstance().getModContainer(DragonMaid.MODID).map(c -> c.getRootPaths()).orElse(List.of());
        List<String> names = new ArrayList<>(new LinkedHashSet<>(scanClassNames()));
        LOGGER.info("Subscriber scan: roots={} names={}", roots, names.size());
        for (String name : names) {
            if (name.startsWith("com.example.dragonmaid.mixin.")) {
                continue;
            }
            if (!client && name.startsWith("com.example.dragonmaid.client.")) {
                continue;
            }
            try {
                Class<?> type = Class.forName(name, false, DragonMaidFabric.class.getClassLoader());
                EventBusSubscriber ann = type.getAnnotation(EventBusSubscriber.class);
                if (ann == null) {
                    continue;
                }
                Dist env = client ? Dist.CLIENT : Dist.DEDICATED_SERVER;
                boolean allowed = false;
                for (Dist d : ann.value()) {
                    if (d == env) {
                        allowed = true;
                    }
                }
                if (!allowed) {
                    continue;
                }
                if (ann.bus() == EventBusSubscriber.Bus.MOD) {
                    EventBus.MOD.register(type);
                } else {
                    EventBus.GAME.register(type);
                }
                registered++;
            } catch (Throwable t) {
                LOGGER.error("Failed to scan/register subscriber {}", name, t);
            }
        }
        LOGGER.info("Registered {} annotated event subscriber classes", registered);
    }

    private static List<String> scanClassNames() {
        List<String> names = new ArrayList<>();
        Set<Path> roots = new LinkedHashSet<>();
        for (Path root : FabricLoader.getInstance().getModContainer(DragonMaid.MODID).map(c -> c.getRootPaths()).orElse(List.of())) {
            roots.add(root.toAbsolutePath().normalize());
        }
        try {
            URL codeSource = DragonMaidFabric.class.getProtectionDomain().getCodeSource().getLocation();
            if (codeSource != null) {
                Path codePath = Path.of(codeSource.toURI());
                roots.add(codePath.toAbsolutePath().normalize());
            }
        } catch (Exception e) {
            LOGGER.error("Failed to resolve code source for class scan", e);
        }
        for (Path root : roots) {
            try {
                if (Files.isDirectory(root)) {
                    try (Stream<Path> walk = Files.walk(root)) {
                        walk.filter(p -> p.toString().endsWith(".class")).forEach(p -> {
                            String rel = root.relativize(p).toString().replace('\\', '/');
                            if (rel.startsWith("com/example/dragonmaid/") && !rel.contains("$")) {
                                names.add(rel.substring(0, rel.length() - 6).replace('/', '.'));
                            }
                        });
                    }
                } else if (Files.isRegularFile(root)) {
                    try (JarFile jar = new JarFile(root.toFile())) {
                        Enumeration<JarEntry> entries = jar.entries();
                        while (entries.hasMoreElements()) {
                            JarEntry e = entries.nextElement();
                            String n = e.getName();
                            if (n.startsWith("com/example/dragonmaid/") && n.endsWith(".class") && !n.contains("$")) {
                                names.add(n.substring(0, n.length() - 6).replace('/', '.'));
                            }
                        }
                    }
                }
            } catch (IOException e) {
                LOGGER.error("Failed scanning mod root {}", root, e);
            }
        }
        return names;
    }
}
