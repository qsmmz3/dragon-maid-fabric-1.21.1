package com.example.dragonmaid.client;

import com.example.dragonmaid.combat.CombatLists;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.ClientLanguage;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.locale.Language;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

final class CombatCatalog {
    private static Language loadedLanguage;
    private static List<Entry> index;
    private final List<Entry> entries;
    final List<String> mods;

    CombatCatalog(CombatLists lists) {
        if (loadedLanguage != Language.getInstance()) {
            ResourceManager resources = Minecraft.getInstance().getResourceManager();
            String lang = Minecraft.getInstance().getLanguageManager().getSelected();
            Language en = lang.equals("en_us") ? Language.getInstance() : ClientLanguage.loadFrom(resources, List.of("en_us"), false);
            Language zh = lang.equals("zh_cn") ? Language.getInstance() : ClientLanguage.loadFrom(resources, List.of("zh_cn"), false);
            List<Entry> all = new ArrayList<>();

            for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
                if (CombatLists.selectable(type)) {
                    ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
                    if (id != null) {
                        String key = type.getDescriptionId();
                        String name = type.getDescription().getString();
                        String mod = modName(id.getNamespace());
                        String keys = String.join("\n", name, en.getOrDefault(key, ""), zh.getOrDefault(key, ""), id.toString(), mod);
                        all.add(new Entry(id, name, mod, group(type), keys.toLowerCase(Locale.ROOT)));
                    }
                }
            }

            all.sort(Comparator.comparing(e -> e.id().toString()));
            index = List.copyOf(all);
            loadedLanguage = Language.getInstance();
        }

        this.entries = new ArrayList<>(index);
        this.mods = index.stream()
            .map(e -> e.id.getNamespace())
            .distinct()
            .sorted(Comparator.comparing(CombatCatalog::modName, String.CASE_INSENSITIVE_ORDER))
            .toList();

        for (ResourceLocation id : lists.entries().keySet()) {
            if (!BuiltInRegistries.ENTITY_TYPE.containsKey(id)) {
                this.entries.add(new Entry(id, id.getPath(), id.getNamespace(), Group.OTHER, id.toString()));
            }
        }
    }

    static String modName(String namespace) {
        return FabricLoader.getInstance().getModContainer(namespace).map(c -> c.getMetadata().getName()).orElse(namespace);
    }

    private static Group group(EntityType<?> type) {
        if (type != EntityType.VILLAGER
            && type != EntityType.WANDERING_TRADER
            && (type.getCategory() == MobCategory.MONSTER || !type.getDescriptionId().contains("villager") && !type.getDescriptionId().endsWith(".npc"))) {
            return switch (type.getCategory()) {
                case MONSTER -> Group.MONSTERS;
                case CREATURE, AMBIENT -> Group.ANIMALS;
                case WATER_CREATURE, WATER_AMBIENT, UNDERGROUND_WATER_CREATURE, AXOLOTLS -> Group.WATER;
                default -> Group.OTHER;
            };
        }
        return Group.NPC;
    }

    List<Entry> search(String value, Group group, String mod, CombatLists lists, CombatLists.Rule tab, boolean adding) {
        String query = value.strip().toLowerCase(Locale.ROOT);
        boolean hash = query.startsWith("#");
        String key = hash ? query.substring(1).strip() : query;
        ResourceLocation id = ResourceLocation.tryParse(key);
        Set<ResourceLocation> members = new HashSet<>();
        if (hash && id != null) {
            TagKey<EntityType<?>> tag = TagKey.create(Registries.ENTITY_TYPE, id);
            Optional<HolderSet.Named<EntityType<?>>> named = BuiltInRegistries.ENTITY_TYPE.getTag(tag);
            if (named.isPresent()) {
                for (net.minecraft.core.Holder<EntityType<?>> holder : named.get()) {
                    holder.unwrapKey().ifPresent(k -> members.add(k.location()));
                }
            }
        }

        boolean exact = id != null && key.contains(":") && BuiltInRegistries.ENTITY_TYPE.containsKey(id);
        Map<ResourceLocation, CombatLists.Rule> rules = lists.entries();
        return this.entries
            .stream()
            .filter(e -> {
                if (adding) {
                    if (!BuiltInRegistries.ENTITY_TYPE.containsKey(e.id)
                        || group != Group.ALL && group != e.group
                        || mod != null && !e.id.getNamespace().equals(mod)) {
                        return false;
                    }
                } else if (rules.get(e.id) != tab) {
                    return false;
                }

                return !exact && members.isEmpty() ? e.keys.contains(key) : e.id.equals(id) || members.contains(e.id);
            })
            .toList();
    }

    record Entry(ResourceLocation id, String name, String mod, Group group, String keys) {
    }

    enum Group {
        ALL,
        MONSTERS,
        ANIMALS,
        WATER,
        NPC,
        OTHER;
    }
}
