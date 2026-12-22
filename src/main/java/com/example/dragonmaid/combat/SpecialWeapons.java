package com.example.dragonmaid.combat;

import com.example.dragonmaid.accessory.DragonAccessories;
import com.example.dragonmaid.accessory.DragonAccessoryBehavior;
import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import com.iafenvoy.iceandfire.entity.LightningDragonEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

@EventBusSubscriber(modid = "dragonmaid")
public final class SpecialWeapons {
    private static final float WING_GUARD_CHANCE = 0.5F;

    private SpecialWeapons() {
    }

    public static boolean wingGuard(DragonBaseEntity dragon) {
        return dragon instanceof LightningDragonEntity
            && dragon.isTame()
            && DragonAccessories.hasEffect(dragon, DragonAccessoryBehavior.WING_GUARD);
    }

    @SubscribeEvent
    public static void wingGuardProjectile(LivingDamageEvent.Pre event) {
        if (event.getEntity() instanceof LightningDragonEntity dragon
            && !dragon.level().isClientSide
            && event.getSource().getDirectEntity() instanceof Projectile
            && wingGuard(dragon)
            && dragon.getRandom().nextFloat() < WING_GUARD_CHANCE) {
            event.setNewDamage(0.0F);
        }
    }
}
