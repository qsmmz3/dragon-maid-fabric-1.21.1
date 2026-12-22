package com.example.dragonmaid.item;

import com.example.dragonmaid.recall.RecallContent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Tiers;
import net.neoforged.bus.api.IEventBus;
import net.minecraft.core.registries.BuiltInRegistries;
import com.example.dragonmaid.compat.RO;
import com.example.dragonmaid.compat.Reg;
import com.iafenvoy.iceandfire.registry.IafToolMaterials;
import com.iafenvoy.iceandfire.registry.IafItems;

        public class ModItems {
    public static final Reg<Item> ITEMS = Reg.create(BuiltInRegistries.ITEM, "dragonmaid");
    public static final RO<Item> TEST_EXECUTION_BLADE = ITEMS.register("test_execution_blade", TestExecutionBladeItem::new);
    public static final RO<Item> KAISHAKU_BLADE = ITEMS.register("kaishaku_blade", KaishakuBladeItem::new);
    public static final RO<PetrificationRemedyItem> PETRIFICATION_REMEDY = ITEMS.register("petrification_remedy", PetrificationRemedyItem::new);
    public static final RO<TrinityDragonGemItem> TRINITY_DRAGON_GEM = ITEMS.register("trinity_dragon_gem", TrinityDragonGemItem::new);
    public static final RO<ReinforcedDragonHornItem> REINFORCED_DRAGON_HORN = ITEMS.register(
        "reinforced_dragon_horn", ReinforcedDragonHornItem::new
    );
    public static final RO<GuardianTagItem> GUARDIAN_TAG = ITEMS.register("guardian_tag", GuardianTagItem::new);
    public static final RO<DragonBreathEmblemItem> DRAGON_BREATH_EMBLEM = ITEMS.register("dragon_breath_emblem", DragonBreathEmblemItem::new);
    public static final RO<SpeciesBreathAccessoryItem> LIGHTNING_DISCHARGE_DEVICE = ITEMS.register(
        "lightning_discharge_device", () -> new SpeciesBreathAccessoryItem(SpeciesBreathAccessoryItem.Species.LIGHTNING, "lightning_discharge_device")
    );
    public static final RO<SpeciesBreathAccessoryItem> STEAMING_DRINK = ITEMS.register(
        "steaming_drink", () -> new SpeciesBreathAccessoryItem(SpeciesBreathAccessoryItem.Species.FIRE, "steaming_drink")
    );
    public static final RO<SpeciesBreathAccessoryItem> ICY_DRINK = ITEMS.register(
        "icy_drink", () -> new SpeciesBreathAccessoryItem(SpeciesBreathAccessoryItem.Species.ICE, "icy_drink")
    );
    public static final RO<UltimateDragonBreathDeviceItem> ULTIMATE_DRAGON_BREATH_DEVICE = ITEMS.register(
        "ultimate_dragon_breath_device", UltimateDragonBreathDeviceItem::new
    );
    public static final RO<SustainingAccessoryItem> WARDING_EMBLEM = ITEMS.register(
        "warding_emblem", () -> new SustainingAccessoryItem(true, false)
    );
    public static final RO<SustainingAccessoryItem> NATURAL_DRAGON_HEART_NECKLACE = ITEMS.register(
        "natural_dragon_heart_necklace", () -> new SustainingAccessoryItem(false, true)
    );
    public static final RO<SustainingAccessoryItem> DRAGON_HEART_EMBLEM_NECKLACE = ITEMS.register(
        "dragon_heart_emblem_necklace", () -> new SustainingAccessoryItem(true, true)
    );
    public static final RO<ServiceDragonArmorItem> SERVICE_DRAGON_ARMOR_HEAD = ITEMS.register(
        "service_dragon_armor_head", () -> new ServiceDragonArmorItem(0)
    );
    public static final RO<ServiceDragonArmorItem> SERVICE_DRAGON_ARMOR_NECK = ITEMS.register(
        "service_dragon_armor_neck", () -> new ServiceDragonArmorItem(1)
    );
    public static final RO<ServiceDragonArmorItem> SERVICE_DRAGON_ARMOR_BODY = ITEMS.register(
        "service_dragon_armor_body", () -> new ServiceDragonArmorItem(2)
    );
    public static final RO<ServiceDragonArmorItem> SERVICE_DRAGON_ARMOR_TAIL = ITEMS.register(
        "service_dragon_armor_tail", () -> new ServiceDragonArmorItem(3)
    );
    public static final RO<Item> ICON_NEW_JOURNEY = ITEMS.register("icon_new_journey", () -> new Item(new Properties()));
    public static final RO<Item> ICON_CLOSER_COMPANION = ITEMS.register("icon_closer_companion", () -> new Item(new Properties()));
    public static final RO<Item> ICON_MAID_FOR_HUNTING = ITEMS.register("icon_maid_for_hunting", () -> new Item(new Properties()));
    public static final RO<Item> ICON_TRINITY_OF_DRAGONS = ITEMS.register(
        "icon_trinity_of_dragons", () -> new Item(new Properties().rarity(Rarity.EPIC))
    );
    public static final RO<Item> DRAGON_MAID_GUIDE = ITEMS.register(
        "dragon_maid_guide", () -> new DragonMaidGuideItem(new Properties().stacksTo(1))
    );
    public static final RO<SustainingAccessoryItem> GUARDIAN_PENDANT = ITEMS.register(
        "guardian_pendant", () -> new SustainingAccessoryItem(true, false, true)
    );
    public static final RO<Item> DRAGON_RECALL_ALTAR = RecallContent.item();
    // 1.2: 鎴樻枟楗板搧锛圕ombatAccessoryItem 鐨?9 涓?Kind锛?
        public static final RO<CombatAccessoryItem> MAJESTY_EYE_PENDANT = ITEMS.register(
        "majesty_eye_pendant", () -> new CombatAccessoryItem(CombatAccessoryItem.Kind.MAJESTY)
    );
    public static final RO<CombatAccessoryItem> THORNFEATHER_CHARM = ITEMS.register(
        "thornfeather_charm", () -> new CombatAccessoryItem(CombatAccessoryItem.Kind.THORNFEATHER)
    );
    public static final RO<CombatAccessoryItem> VENOMFANG_PENDANT = ITEMS.register(
        "venomfang_pendant", () -> new CombatAccessoryItem(CombatAccessoryItem.Kind.VENOMFANG)
    );
    public static final RO<CombatAccessoryItem> FROSTY_TAIL_FIN = ITEMS.register(
        "frosty_tail_fin", () -> new CombatAccessoryItem(CombatAccessoryItem.Kind.FROSTY_TAIL)
    );
    public static final RO<CombatAccessoryItem> WILD_PENDANT = ITEMS.register(
        "wild_pendant", () -> new CombatAccessoryItem(CombatAccessoryItem.Kind.WILD)
    );
    public static final RO<CombatAccessoryItem> RENDING_CLAW = ITEMS.register(
        "rending_claw", () -> new CombatAccessoryItem(CombatAccessoryItem.Kind.RENDING)
    );
    public static final RO<CombatAccessoryItem> GUARDIAN_THORNFEATHER_EMBLEM = ITEMS.register(
        "guardian_thornfeather_emblem", () -> new CombatAccessoryItem(CombatAccessoryItem.Kind.GUARDIAN_THORNFEATHER)
    );
    public static final RO<CombatAccessoryItem> HUNTER_KING_PENDANT = ITEMS.register(
        "hunter_king_pendant", () -> new CombatAccessoryItem(CombatAccessoryItem.Kind.HUNTER_KING)
    );
    public static final RO<CombatAccessoryItem> MINIATURE_CHARM = ITEMS.register(
        "miniaturization_charm", () -> new CombatAccessoryItem(CombatAccessoryItem.Kind.MINI)
    );
    // 1.2.9 鏂板鐗╁搧锛氬厛娉ㄥ唽鍗犱綅锛岃 Patchouli 鎵嬪唽鑳芥甯稿姞杞?
        public static final RO<Item> DRAGON_MIRROR = ITEMS.register("dragon_mirror", () -> new DragonMirrorItem());
    public static final RO<MaidBladeItem> IRON_JIAN = ITEMS.register("iron_jian", () -> new MaidBladeItem(Tiers.IRON, true, 0.4F, false));
    public static final RO<MaidBladeItem> IRON_KATANA = ITEMS.register("iron_katana", () -> new MaidBladeItem(Tiers.IRON, false, 0.0F, false));
    public static final RO<AncestralBoneSealItem> ANCESTRAL_BONE_SEAL = ITEMS.register("ancestral_bone_seal", AncestralBoneSealItem::new);
    public static final RO<LivingMemorySealItem> LIVING_BONE_SEAL = ITEMS.register("living_bone_seal", LivingMemorySealItem::new);
    public static final RO<OldWorldEnderSealItem> OLD_WORLD_ENDER_SEAL = ITEMS.register("old_world_ender_seal", OldWorldEnderSealItem::new);
    public static final RO<BuckthornDragonMealItem> WILD_DRAGON_TRIAL_BAIT = ITEMS.register("wild_dragon_trial_bait", () -> new BuckthornDragonMealItem());
    public static final RO<TestAffinityTreatItem> TEST_AFFINITY_TREAT = ITEMS.register("test_affinity_treat", TestAffinityTreatItem::new);
    public static final RO<CombatAccessoryItem> WING_GUARD_LEGEND = ITEMS.register(
        "wing_guard_legend", () -> new CombatAccessoryItem(CombatAccessoryItem.Kind.WING_GUARD)
    );
    // 1.2.9 鍒€鍓戯紙闀垮墤 jian / 澶垁 katana锛?
    public static final RO<MaidBladeItem> WOODEN_JIAN = ITEMS.register("wooden_jian", () -> new MaidBladeItem(Tiers.WOOD, true, 0.25F, false));
    public static final RO<MaidBladeItem> WOODEN_KATANA = ITEMS.register("wooden_katana", () -> new MaidBladeItem(Tiers.WOOD, false, 0.0F, false));
    public static final RO<MaidBladeItem> STONE_JIAN = ITEMS.register("stone_jian", () -> new MaidBladeItem(Tiers.STONE, true, 0.3F, false));
    public static final RO<MaidBladeItem> STONE_KATANA = ITEMS.register("stone_katana", () -> new MaidBladeItem(Tiers.STONE, false, 0.0F, false));
    public static final RO<MaidBladeItem> COPPER_JIAN = ITEMS.register("copper_jian", () -> new MaidBladeItem(IafToolMaterials.COPPER_TOOL_MATERIAL, true, 0.3F, false));
    public static final RO<MaidBladeItem> COPPER_KATANA = ITEMS.register("copper_katana", () -> new MaidBladeItem(IafToolMaterials.COPPER_TOOL_MATERIAL, false, 0.0F, false));
    public static final RO<MaidBladeItem> SILVER_JIAN = ITEMS.register("silver_jian", () -> new MaidBladeItem(Tiers.STONE, true, 0.3F, true));
    public static final RO<MaidBladeItem> SILVER_KATANA = ITEMS.register("silver_katana", () -> new MaidBladeItem(Tiers.STONE, false, 0.0F, true));
    public static final RO<MaidBladeItem> GOLDEN_JIAN = ITEMS.register("golden_jian", () -> new MaidBladeItem(Tiers.GOLD, true, 0.25F, false));
    public static final RO<MaidBladeItem> GOLDEN_KATANA = ITEMS.register("golden_katana", () -> new MaidBladeItem(Tiers.GOLD, false, 0.0F, false));
    public static final RO<MaidBladeItem> DIAMOND_JIAN = ITEMS.register("diamond_jian", () -> new MaidBladeItem(Tiers.DIAMOND, true, 0.5F, false));
    public static final RO<MaidBladeItem> DIAMOND_KATANA = ITEMS.register("diamond_katana", () -> new MaidBladeItem(Tiers.DIAMOND, false, 0.0F, false));
    public static final RO<MaidBladeItem> NETHERITE_JIAN = ITEMS.register("netherite_jian", () -> new MaidBladeItem(Tiers.NETHERITE, true, 0.6F, false));
    public static final RO<MaidBladeItem> NETHERITE_KATANA = ITEMS.register("netherite_katana", () -> new MaidBladeItem(Tiers.NETHERITE, false, 0.0F, false));
    public static final RO<MaidBladeItem> DRAGONBONE_JIAN = ITEMS.register("dragonbone_jian", () -> new MaidBladeItem(IafToolMaterials.DRAGONBONE_TOOL_MATERIAL, true, 0.6F, false));
    public static final RO<MaidBladeItem> DRAGONBONE_KATANA = ITEMS.register("dragonbone_katana", () -> new MaidBladeItem(IafToolMaterials.DRAGONBONE_TOOL_MATERIAL, false, 0.0F, false));
    public static final RO<MaidBladeItem> DRAGONBONE_JIAN_FIRE = ITEMS.register("dragonbone_jian_fire", () -> new MaidBladeItem(IafToolMaterials.BLOODED_DRAGONBONE_TOOL_MATERIAL, true, 0.6F, () -> IafItems.DRAGONBONE_SWORD_FIRE.get()));
    public static final RO<MaidBladeItem> DRAGONBONE_KATANA_FIRE = ITEMS.register("dragonbone_katana_fire", () -> new MaidBladeItem(IafToolMaterials.BLOODED_DRAGONBONE_TOOL_MATERIAL, false, 0.0F, () -> IafItems.DRAGONBONE_SWORD_FIRE.get()));
    public static final RO<MaidBladeItem> DRAGONBONE_JIAN_ICE = ITEMS.register("dragonbone_jian_ice", () -> new MaidBladeItem(IafToolMaterials.BLOODED_DRAGONBONE_TOOL_MATERIAL, true, 0.6F, () -> IafItems.DRAGONBONE_SWORD_ICE.get()));
    public static final RO<MaidBladeItem> DRAGONBONE_KATANA_ICE = ITEMS.register("dragonbone_katana_ice", () -> new MaidBladeItem(IafToolMaterials.BLOODED_DRAGONBONE_TOOL_MATERIAL, false, 0.0F, () -> IafItems.DRAGONBONE_SWORD_ICE.get()));
    public static final RO<MaidBladeItem> DRAGONBONE_JIAN_LIGHTNING = ITEMS.register("dragonbone_jian_lightning", () -> new MaidBladeItem(IafToolMaterials.BLOODED_DRAGONBONE_TOOL_MATERIAL, true, 0.6F, () -> IafItems.DRAGONBONE_SWORD_LIGHTNING.get()));
    public static final RO<MaidBladeItem> DRAGONBONE_KATANA_LIGHTNING = ITEMS.register("dragonbone_katana_lightning", () -> new MaidBladeItem(IafToolMaterials.BLOODED_DRAGONBONE_TOOL_MATERIAL, false, 0.0F, () -> IafItems.DRAGONBONE_SWORD_LIGHTNING.get()));
    public static final RO<MaidBladeItem> DRAGONSTEEL_FIRE_JIAN = ITEMS.register("dragonsteel_fire_jian", () -> new MaidBladeItem(IafToolMaterials.DRAGONSTEEL_FIRE, true, 0.8F, () -> IafItems.DRAGONSTEEL_FIRE_SWORD.get()));
    public static final RO<MaidBladeItem> DRAGONSTEEL_FIRE_KATANA = ITEMS.register("dragonsteel_fire_katana", () -> new MaidBladeItem(IafToolMaterials.DRAGONSTEEL_FIRE, false, 0.0F, () -> IafItems.DRAGONSTEEL_FIRE_SWORD.get()));
    public static final RO<MaidBladeItem> DRAGONSTEEL_ICE_JIAN = ITEMS.register("dragonsteel_ice_jian", () -> new MaidBladeItem(IafToolMaterials.DRAGONSTEEL_ICE, true, 0.8F, () -> IafItems.DRAGONSTEEL_ICE_SWORD.get()));
    public static final RO<MaidBladeItem> DRAGONSTEEL_ICE_KATANA = ITEMS.register("dragonsteel_ice_katana", () -> new MaidBladeItem(IafToolMaterials.DRAGONSTEEL_ICE, false, 0.0F, () -> IafItems.DRAGONSTEEL_ICE_SWORD.get()));
    public static final RO<MaidBladeItem> DRAGONSTEEL_LIGHTNING_JIAN = ITEMS.register("dragonsteel_lightning_jian", () -> new MaidBladeItem(IafToolMaterials.DRAGONSTEEL_LIGHTNING, true, 0.8F, () -> IafItems.DRAGONSTEEL_LIGHTNING_SWORD.get()));
    public static final RO<MaidBladeItem> DRAGONSTEEL_LIGHTNING_KATANA = ITEMS.register("dragonsteel_lightning_katana", () -> new MaidBladeItem(IafToolMaterials.DRAGONSTEEL_LIGHTNING, false, 0.0F, () -> IafItems.DRAGONSTEEL_LIGHTNING_SWORD.get()));
    // 1.2.9 榫欐湇楗板瑁?
        public static final RO<ServiceDragonArmorItem> KIMONO_ARMOR_HEAD = ITEMS.register("kimono_dragon_armor_head", () -> new ServiceDragonArmorItem(ServiceDragonArmorItem.Style.KIMONO, 0));
    public static final RO<ServiceDragonArmorItem> KIMONO_ARMOR_NECK = ITEMS.register("kimono_dragon_armor_neck", () -> new ServiceDragonArmorItem(ServiceDragonArmorItem.Style.KIMONO, 1));
    public static final RO<ServiceDragonArmorItem> KIMONO_ARMOR_BODY = ITEMS.register("kimono_dragon_armor_body", () -> new ServiceDragonArmorItem(ServiceDragonArmorItem.Style.KIMONO, 2));
    public static final RO<ServiceDragonArmorItem> KIMONO_ARMOR_TAIL = ITEMS.register("kimono_dragon_armor_tail", () -> new ServiceDragonArmorItem(ServiceDragonArmorItem.Style.KIMONO, 3));
    public static final RO<ServiceDragonArmorItem> XIA_ARMOR_HEAD = ITEMS.register("xia_dragon_armor_head", () -> new ServiceDragonArmorItem(ServiceDragonArmorItem.Style.XIA, 0));
    public static final RO<ServiceDragonArmorItem> XIA_ARMOR_NECK = ITEMS.register("xia_dragon_armor_neck", () -> new ServiceDragonArmorItem(ServiceDragonArmorItem.Style.XIA, 1));
    public static final RO<ServiceDragonArmorItem> XIA_ARMOR_BODY = ITEMS.register("xia_dragon_armor_body", () -> new ServiceDragonArmorItem(ServiceDragonArmorItem.Style.XIA, 2));
    public static final RO<ServiceDragonArmorItem> XIA_ARMOR_TAIL = ITEMS.register("xia_dragon_armor_tail", () -> new ServiceDragonArmorItem(ServiceDragonArmorItem.Style.XIA, 3));
    public static final RO<ServiceDragonArmorItem> VIKING_ARMOR_HEAD = ITEMS.register("viking_dragon_armor_head", () -> new ServiceDragonArmorItem(ServiceDragonArmorItem.Style.VIKING, 0));
    public static final RO<ServiceDragonArmorItem> VIKING_ARMOR_NECK = ITEMS.register("viking_dragon_armor_neck", () -> new ServiceDragonArmorItem(ServiceDragonArmorItem.Style.VIKING, 1));
    public static final RO<ServiceDragonArmorItem> VIKING_ARMOR_BODY = ITEMS.register("viking_dragon_armor_body", () -> new ServiceDragonArmorItem(ServiceDragonArmorItem.Style.VIKING, 2));
    public static final RO<ServiceDragonArmorItem> VIKING_ARMOR_TAIL = ITEMS.register("viking_dragon_armor_tail", () -> new ServiceDragonArmorItem(ServiceDragonArmorItem.Style.VIKING, 3));
    public static final RO<ServiceDragonArmorItem> FROSTSILVER_ARMOR_HEAD = ITEMS.register("frostsilver_dragon_armor_head", () -> new ServiceDragonArmorItem(ServiceDragonArmorItem.Style.FROSTSILVER, 0));
    public static final RO<ServiceDragonArmorItem> FROSTSILVER_ARMOR_NECK = ITEMS.register("frostsilver_dragon_armor_neck", () -> new ServiceDragonArmorItem(ServiceDragonArmorItem.Style.FROSTSILVER, 1));
    public static final RO<ServiceDragonArmorItem> FROSTSILVER_ARMOR_BODY = ITEMS.register("frostsilver_dragon_armor_body", () -> new ServiceDragonArmorItem(ServiceDragonArmorItem.Style.FROSTSILVER, 2));
    public static final RO<ServiceDragonArmorItem> FROSTSILVER_ARMOR_TAIL = ITEMS.register("frostsilver_dragon_armor_tail", () -> new ServiceDragonArmorItem(ServiceDragonArmorItem.Style.FROSTSILVER, 3));

    public ModItems() {
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
