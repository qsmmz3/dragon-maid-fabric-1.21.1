package com.example.dragonmaid.mixin;

import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.DataSlot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AnvilMenu.class)
public interface AnvilMenuAccessor {
    @Accessor("cost")
    DataSlot dragonmaid$cost();

    @Accessor("repairItemCountCost")
    void dragonmaid$setRepairItemCountCost(int value);

    @Accessor("itemName")
    String dragonmaid$itemName();
}
