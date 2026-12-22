package com.example.dragonmaid.combat;

import com.example.dragonmaid.compat.CompanionRelations;
import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;

/** 1.2.9: 伙伴战斗清单（规则来自 1.20.1 Forge 版）。 */
public final class CombatLists {
    private final Map<ResourceLocation, Rule> entries = new HashMap<>();
    private boolean exclusive;

    public static CombatLists of(DragonBaseEntity dragon) {
        return ((Holder)dragon).dragonmaid$combatLists();
    }

    public static boolean selectable(EntityType<?> type) {
        return type != null
            && type != EntityType.PLAYER
            && type != EntityType.ARMOR_STAND
            && DefaultAttributes.hasSupplier(type);
    }

    public Map<ResourceLocation, Rule> entries() {
        return Collections.unmodifiableMap(this.entries);
    }

    public boolean exclusive() {
        return this.exclusive;
    }

    public void exclusive(boolean value) {
        this.exclusive = value;
    }

    public void set(ResourceLocation id, Rule rule) {
        if (id == null) {
            return;
        }
        if (rule == Rule.DEFAULT) {
            this.entries.remove(id);
        } else {
            this.entries.put(id, rule);
        }
    }

    public Rule rule(LivingEntity target) {
        return this.entries.isEmpty() ? Rule.DEFAULT
            : this.entries.getOrDefault(BuiltInRegistries.ENTITY_TYPE.getKey(target.getType()), Rule.DEFAULT);
    }

    public void save(CompoundTag state) {
        if (this.exclusive) {
            state.putBoolean("OnlyListed", true);
        }

        if (!this.entries.isEmpty()) {
            CompoundTag data = new CompoundTag();
            this.entries.forEach((id, rule) -> data.putString(id.toString(), rule.name()));
            state.put("CombatLists", data);
        }
    }

    public void load(CompoundTag state) {
        this.entries.clear();
        this.exclusive = state.getBoolean("OnlyListed");
        CompoundTag data = state.getCompound("CombatLists");

        for (String key : data.getAllKeys()) {
            ResourceLocation id = ResourceLocation.tryParse(key);
            if (id != null) {
                for (Rule rule : Rule.values()) {
                    if (rule.name().equals(data.getString(key))) {
                        this.set(id, rule);
                    }
                }
            }
        }
    }

    public static boolean rejects(DragonBaseEntity dragon, LivingEntity target) {
        if (target != null && dragon.isTame() && !dragon.level().isClientSide) {
            CombatLists list = of(dragon);
            return (list.exclusive || list.rule(target) != Rule.DEFAULT) && !HumanoidTargetGoal.isEnemy(dragon, target);
        } else {
            return false;
        }
    }

    public static boolean protectedFrom(DragonBaseEntity dragon, LivingEntity target) {
        return dragon.isTame() && (of(dragon).rule(target) == Rule.NEVER || CompanionRelations.isAlly(dragon, target));
    }

    public interface Holder {
        CombatLists dragonmaid$combatLists();
    }

    public enum Rule {
        DEFAULT,
        ATTACK,
        COUNTER,
        NEVER;
    }
}
