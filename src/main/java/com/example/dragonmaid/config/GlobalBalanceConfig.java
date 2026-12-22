package com.example.dragonmaid.config;

import net.neoforged.fml.common.EventBusSubscriber;

/** Fabric port: configuration values are defined once with their defaults. */
@EventBusSubscriber(modid = "dragonmaid")
public final class GlobalBalanceConfig {
    private GlobalBalanceConfig() {
    }

    public static void register() {
    }

    public static void applyForNextSession() {
        CompanionBalanceConfig.capture();
    }
}
