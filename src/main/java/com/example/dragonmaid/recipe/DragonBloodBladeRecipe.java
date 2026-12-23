package com.example.dragonmaid.recipe;

import com.example.dragonmaid.item.MaidBladeItem;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapelessRecipe;

/** 1.2.9 dragon_blood_blade：把普通刀/剑与龙血合成，保留原物品的附魔等组件。 */
public final class DragonBloodBladeRecipe extends ShapelessRecipe {
    private final ShapelessRecipe base;

    private DragonBloodBladeRecipe(ShapelessRecipe recipe) {
        super(recipe.getGroup(), recipe.category(), recipe.getResultItem(RegistryAccess.EMPTY).copy(), recipe.getIngredients());
        this.base = recipe;
    }

    public ShapelessRecipe base() {
        return this.base;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        for (int slot = 0; slot < input.size(); slot++) {
            ItemStack original = input.getItem(slot);
            if (original.getItem() instanceof MaidBladeItem blade && blade.originalSword() == null) {
                ItemStack output = super.assemble(input, registries);
                if (output.isEmpty()) {
                    return ItemStack.EMPTY;
                }
                output.setCount(1);
                output.applyComponents(original.getComponentsPatch());
                return output;
            }
        }
        return ItemStack.EMPTY;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.DRAGON_BLOOD_BLADE.get();
    }

    public static final class Serializer implements RecipeSerializer<DragonBloodBladeRecipe> {
        public static final MapCodec<DragonBloodBladeRecipe> CODEC =
            RecipeSerializer.SHAPELESS_RECIPE.codec().xmap(DragonBloodBladeRecipe::new, DragonBloodBladeRecipe::base);
        public static final StreamCodec<RegistryFriendlyByteBuf, DragonBloodBladeRecipe> STREAM_CODEC =
            RecipeSerializer.SHAPELESS_RECIPE.streamCodec().map(DragonBloodBladeRecipe::new, DragonBloodBladeRecipe::base);

        public Serializer() {
        }

        @Override
        public MapCodec<DragonBloodBladeRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, DragonBloodBladeRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
