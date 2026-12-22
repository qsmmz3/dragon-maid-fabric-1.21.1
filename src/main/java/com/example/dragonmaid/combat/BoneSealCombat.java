package com.example.dragonmaid.combat;

import com.example.dragonmaid.accessory.BoneSealBonuses;
import com.example.dragonmaid.accessory.DragonAccessories;
import com.example.dragonmaid.data.CompanionGrowth;
import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import com.iafenvoy.iceandfire.entity.FireDragonEntity;
import com.iafenvoy.iceandfire.entity.IceDragonEntity;
import com.iafenvoy.iceandfire.entity.LightningDragonEntity;
import com.iafenvoy.iceandfire.registry.IafDamageTypes;
import java.util.UUID;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;

public final class BoneSealCombat {
    private BoneSealCombat() {
    }

    public static double outgoing(DragonBaseEntity attacker, LivingEntity target, DamageSource source) {
        BoneSealBonuses bonuses = DragonAccessories.boneSeal(attacker);
        if (bonuses == BoneSealBonuses.EMPTY) {
            return 1.0;
        }
        double damage = 1.0;
        if (source.is(IafDamageTypes.DRAGON_FIRE_TYPE)) {
            damage += bonuses.fraction(BoneSealBonuses.Stat.FIRE_BREATH);
        } else if (source.is(IafDamageTypes.DRAGON_ICE_TYPE)) {
            damage += bonuses.fraction(BoneSealBonuses.Stat.ICE_BREATH);
        } else if (source.is(IafDamageTypes.DRAGON_LIGHTNING_TYPE)) {
            damage += bonuses.fraction(BoneSealBonuses.Stat.LIGHTNING_BREATH);
        } else if (source.is(DamageTypes.MOB_ATTACK)) {
            damage += bonuses.fraction(BoneSealBonuses.Stat.MELEE);
        }
        if (target instanceof DragonBaseEntity other && opposing(attacker, other)) {
            if (other instanceof FireDragonEntity) {
                damage *= 1.0 + bonuses.fraction(BoneSealBonuses.Stat.AGAINST_FIRE);
            } else if (other instanceof IceDragonEntity) {
                damage *= 1.0 + bonuses.fraction(BoneSealBonuses.Stat.AGAINST_ICE);
            }
        }
        return damage;
    }

    public static double incoming(DragonBaseEntity defender, DamageSource source) {
        if (!CompanionGrowth.owned(defender)) {
            return 1.0;
        }
        BoneSealBonuses bonuses = DragonAccessories.boneSeal(defender);
        if (bonuses == BoneSealBonuses.EMPTY) {
            return 1.0;
        }
        double damage = 1.0 - bonuses.fraction(BoneSealBonuses.Stat.DAMAGE_REDUCTION);
        DragonBaseEntity attacker = CompanionDamage.creditedDragon(source);
        if (attacker != null && opposing(defender, attacker)) {
            if (attacker instanceof FireDragonEntity) {
                damage *= 1.0 - bonuses.fraction(BoneSealBonuses.Stat.FIRE_RESISTANCE);
            } else if (attacker instanceof IceDragonEntity) {
                damage *= 1.0 - bonuses.fraction(BoneSealBonuses.Stat.ICE_RESISTANCE);
            } else if (attacker instanceof LightningDragonEntity) {
                damage *= 1.0 - bonuses.fraction(BoneSealBonuses.Stat.LIGHTNING_RESISTANCE);
            }
        }
        return damage;
    }

    public static boolean opposing(DragonBaseEntity dragon, DragonBaseEntity other) {
        UUID owner = dragon.getOwnerUUID();
        return dragon != other
            && dragon.level() == other.level()
            && (owner == null || !owner.equals(other.getOwnerUUID()))
            && !dragon.isAlliedTo(other);
    }

    public static int recoverySpeed(DragonBaseEntity dragon) {
        return CompanionGrowth.owned(dragon) ? DragonAccessories.boneSeal(dragon).percent(BoneSealBonuses.Stat.BREATH_RECOVERY) : 0;
    }

    public static int recoveryTicks(DragonBaseEntity dragon, int baseTicks) {
        int rate = 100 + recoverySpeed(dragon);
        return (int)((baseTicks * 100L + rate - 1L) / rate);
    }
}
