package com.example.dragonmaid.mixin;

import com.iafenvoy.iceandfire.entity.DragonBaseEntity;
import com.iafenvoy.iceandfire.screen.handler.DragonScreenHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = {DragonScreenHandler.class})
public interface DragonMenuAccessor {
    @Accessor(value = "dragon")
    DragonBaseEntity dragonmaid$getDragon();
}
