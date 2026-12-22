package com.example.dragonmaid.mixin;

import com.example.dragonmaid.item.BoneSealAnvil;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilMenu.class)
abstract class AnvilMenuMixin {
    @Inject(method = "createResult", at = @At("HEAD"), cancellable = true)
    private void dragonmaid$boneSealAnvil(CallbackInfo ci) {
        AnvilMenu menu = (AnvilMenu) (Object) this;
        Container input = ((ItemCombinerMenuAccessor) this).dragonmaid$inputSlots();
        ResultContainer result = ((ItemCombinerMenuAccessor) this).dragonmaid$resultSlots();
        ItemStack left = input.getItem(0);
        ItemStack right = input.getItem(1);
        if (BoneSealAnvil.capped(left, right)) {
            result.setItem(0, ItemStack.EMPTY);
            ((AnvilMenuAccessor) this).dragonmaid$cost().set(BoneSealAnvil.TOO_EXPENSIVE);
            ci.cancel();
            return;
        }
        BoneSealAnvil.Result outcome = BoneSealAnvil.update(left, right, ((AnvilMenuAccessor) this).dragonmaid$itemName());
        if (outcome != null) {
            result.setItem(0, outcome.output());
            ((AnvilMenuAccessor) this).dragonmaid$cost().set(outcome.cost());
            ((AnvilMenuAccessor) this).dragonmaid$setRepairItemCountCost(outcome.materialCost());
            ci.cancel();
        }
    }
}
