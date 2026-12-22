package com.example.dragonmaid.data;

import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;

/** 1.2.9: 龙与主人的羁绊值（好感度）。移植自 1.20.1 Forge 版。 */
public final class CompanionAffinity extends SavedData {
    public static final String ID = "dragonmaid_affinity";
    public static final int INITIAL = 100;
    public static final int MAX = 200;
    private static final int REPEAT_HIT_TICKS = 200;
    private static final int TOGETHER_RANGE = 32;
    private static final int TOGETHER_PERIOD = 24000;
    private static final int HEAL_AFFINITY = 120;
    private static final int HEAL_PERIOD = 200;
    private static final Bond NEW_BOND = new Bond();
    private final Map<UUID, Map<UUID, Bond>> dragons = new HashMap<>();
    private final Set<UUID> archived = new HashSet<>();

    private CompanionAffinity() {
    }

    public static CompanionAffinity get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage()
            .computeIfAbsent(new SavedData.Factory<>(CompanionAffinity::new, CompanionAffinity::load, net.minecraft.util.datafix.DataFixTypes.LEVEL), ID);
    }

    public static double value(DragonBaseEntity dragon) {
        return current(dragon).points;
    }

    /** Directly sets the bond value, clamped to the normal 0-200 range. */
    public static boolean setAffinity(DragonBaseEntity dragon, double points) {
        if (dragon == null || !dragon.isTame() || !(dragon.level() instanceof ServerLevel level)) {
            return false;
        }
        if (!(dragon.getOwner() instanceof Player owner)) {
            return false;
        }
        CompanionAffinity data = get(level);
        UUID id = dragon.getUUID();
        if (data.archived.contains(id)) {
            return false;
        }
        Bond bond = data.writableBond(id, owner.getUUID());
        data.update(bond, Mth.clamp(points, 0.0, MAX) - bond.points);
        return true;
    }

    public double value(UUID dragon, UUID owner) {
        return this.bond(dragon, owner).points;
    }

    public static boolean delaysPatrolReturn(DragonBaseEntity dragon) {
        return current(dragon).slowReturn;
    }

    public static boolean sleepsThroughOwnerDamage(DragonBaseEntity dragon) {
        return dragon.isSleeping() && current(dragon).deepSleep;
    }

    private static UUID ownerOf(DragonBaseEntity dragon) {
        return dragon.getOwner() instanceof Player player ? player.getUUID() : null;
    }

    private static Bond current(DragonBaseEntity dragon) {
        UUID owner = ownerOf(dragon);
        return owner != null && dragon.isTame() && dragon.level() instanceof ServerLevel level ? get(level).bond(dragon.getUUID(), owner) : NEW_BOND;
    }

    private Bond bond(UUID dragon, UUID owner) {
        Map<UUID, Bond> owners = this.dragons.get(dragon);
        return owners == null ? NEW_BOND : owners.getOrDefault(owner, NEW_BOND);
    }

    private Bond writableBond(UUID dragon, UUID owner) {
        return this.dragons.computeIfAbsent(dragon, ignored -> new HashMap<>()).computeIfAbsent(owner, ignored -> new Bond());
    }

    public static void tickTogether(DragonBaseEntity dragon, Player owner) {
        if (owner.isAlive() && !owner.isSpectator() && !(dragon.distanceToSqr(owner) > (double)(TOGETHER_RANGE * TOGETHER_RANGE))) {
            CompanionAffinity data = get((ServerLevel)dragon.level());
            UUID id = dragon.getUUID();
            if (!data.archived.contains(id)) {
                Bond bond = data.writableBond(id, owner.getUUID());
                if (bond.points < HEAL_AFFINITY || dragon.getHealth() >= dragon.getMaxHealth()) {
                    bond.healingTicks = 0;
                } else if (++bond.healingTicks >= HEAL_PERIOD) {
                    bond.healingTicks = 0;
                    dragon.heal(1.0F);
                }

                if (!(bond.points >= 200.0)) {
                    if (++bond.togetherTicks == TOGETHER_PERIOD) {
                        bond.togetherTicks = 0;
                        data.gain(dragon, bond, 2);
                    }

                    data.setDirty();
                }
            }
        }
    }

    public static void ownerHit(DragonBaseEntity dragon, UUID owner, float damage, float maxHealth, boolean inCombat, boolean enteredInjury) {
        if (Float.isFinite(damage) && !(damage < 0.5F) && dragon.level() instanceof ServerLevel level && dragon.isTame() && owner.equals(ownerOf(dragon))) {
            CompanionAffinity data = get(level);
            UUID id = dragon.getUUID();
            if (!data.archived.contains(id)) {
                Bond previous = data.writableBond(id, owner);
                long now = level.getGameTime();
                boolean repeated = previous.lastHit != Long.MIN_VALUE && now >= previous.lastHit && now - previous.lastHit < REPEAT_HIT_TICKS;
                double cost = 0.0;
                if (enteredInjury && !inCombat) {
                    cost = 10.0;
                } else if (enteredInjury || repeated || damage >= maxHealth * 0.1F) {
                    cost = damage / 10.0;
                }

                previous.lastHit = now;
                data.update(previous, -cost);
            }
        }
    }

    private void gain(DragonBaseEntity dragon, Bond bond, int amount) {
        if (bond.deepSleep && bond.points + amount >= 65.0 && dragon.isSleeping()) {
            DragonEvents.consumePendingOwnerDamage(dragon);
        }

        this.update(bond, amount);
    }

    private void update(Bond bond, double delta) {
        double points = Mth.clamp(bond.points + delta, 0.0, 200.0);
        bond.points = points;
        if (points < HEAL_AFFINITY) {
            bond.healingTicks = 0;
        }

        bond.slowReturn = points <= 85.0 || points < 90.0 && bond.slowReturn;
        bond.deepSleep = points <= 60.0 || points < 65.0 && bond.deepSleep;
        if (points >= 200.0) {
            bond.togetherTicks = 0;
        }

        this.setDirty();
    }

    public static void archive(DragonBaseEntity dragon) {
        if (dragon.level() instanceof ServerLevel level) {
            CompanionAffinity data = get(level);
            UUID id = dragon.getUUID();
            if (data.dragons.containsKey(id) && data.archived.add(id)) {
                data.setDirty();
            }
        }
    }

    private static CompanionAffinity load(CompoundTag root, HolderLookup.Provider registries) {
        CompanionAffinity data = new CompanionAffinity();

        for (Tag tag : root.getList("Bonds", 10)) {
            CompoundTag entry = (CompoundTag)tag;
            if (entry.hasUUID("Dragon") && entry.hasUUID("Owner")) {
                double points = entry.getDouble("Points");
                if (Double.isFinite(points)) {
                    UUID dragon = entry.getUUID("Dragon");
                    Bond bond = data.writableBond(dragon, entry.getUUID("Owner"));
                    bond.points = Mth.clamp(points, 0.0, 200.0);
                    bond.lastHit = entry.contains("LastHit") ? entry.getLong("LastHit") : Long.MIN_VALUE;
                    bond.slowReturn = entry.getBoolean("SlowReturn");
                    bond.deepSleep = entry.getBoolean("DeepSleep");
                    int ticks = entry.getInt("TogetherTicks");
                    bond.togetherTicks = points < 200.0 && ticks >= 0 && ticks < TOGETHER_PERIOD ? ticks : 0;
                    if (entry.getBoolean("Archived")) {
                        data.archived.add(dragon);
                    }
                }
            }
        }

        return data;
    }

    @Override
    public CompoundTag save(CompoundTag root, HolderLookup.Provider registries) {
        ListTag entries = new ListTag();
        this.dragons.forEach((dragon, owners) -> owners.forEach((owner, bond) -> {
            CompoundTag entry = new CompoundTag();
            entry.putUUID("Dragon", dragon);
            entry.putUUID("Owner", owner);
            entry.putDouble("Points", bond.points);
            entry.putLong("LastHit", bond.lastHit);
            entry.putBoolean("SlowReturn", bond.slowReturn);
            entry.putBoolean("DeepSleep", bond.deepSleep);
            entry.putInt("TogetherTicks", bond.togetherTicks);
            if (this.archived.contains(dragon)) {
                entry.putBoolean("Archived", true);
            }

            entries.add(entry);
        }));
        root.put("Bonds", entries);
        return root;
    }

    private static final class Bond {
        double points = 100.0;
        long lastHit = Long.MIN_VALUE;
        boolean slowReturn;
        boolean deepSleep;
        int togetherTicks;
        int healingTicks;
    }

    public record Meal(int growthBonus, int hunger, float health) {
        public static Meal meat(DragonBaseEntity dragon) {
            return new Meal(0, dragon.getHunger(), dragon.getHealth());
        }

        public static Meal grow(DragonBaseEntity dragon, int days) {
            int age = dragon.getAgeInDays();
            int hunger = dragon.getHunger();
            dragon.growDragon(days);
            return new Meal(dragon.getAgeInDays() > age ? 3 : 0, hunger, dragon.getHealth());
        }

        public void finish(DragonBaseEntity dragon) {
            UUID owner = ownerOf(dragon);
            if (owner != null && dragon.isTame() && dragon.level() instanceof ServerLevel level) {
                int points = Math.max(0, dragon.getHunger() - this.hunger) / 10
                    + (int)(Math.max(0.0F, dragon.getHealth() - this.health) / 10.0F) + this.growthBonus;
                if (points != 0) {
                    CompanionAffinity data = get(level);
                    UUID id = dragon.getUUID();
                    if (!data.archived.contains(id)) {
                        data.gain(dragon, data.writableBond(id, owner), points);
                    }
                }
            }
        }
    }
}
