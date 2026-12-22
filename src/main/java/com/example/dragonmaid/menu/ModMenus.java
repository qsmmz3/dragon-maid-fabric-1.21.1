package com.example.dragonmaid.menu;

import com.example.dragonmaid.recall.RecallContent;
import dev.architectury.registry.menu.MenuRegistry;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.core.registries.BuiltInRegistries;
import com.example.dragonmaid.compat.RO;
import com.example.dragonmaid.compat.Reg;

public final class ModMenus {
    public static final Reg<MenuType<?>> MENUS = Reg.create(BuiltInRegistries.MENU, "dragonmaid");
    public static final RO<MenuType<KnowledgeMenu>> KNOWLEDGE = MENUS.register("knowledge", () -> MenuRegistry.ofExtended(KnowledgeMenu::new));
    public static final RO<MenuType<AccessoryMenu>> ACCESSORIES = MENUS.register("accessories", () -> MenuRegistry.ofExtended(AccessoryMenu::new));
    public static final RO<MenuType<?>> RECALL = RecallContent.menu();
    public static final RO<MenuType<RelationshipMenu>> RELATIONSHIP = MENUS.register("relationship", () -> MenuRegistry.ofExtended(RelationshipMenu::new));

    private ModMenus() {
    }
}
