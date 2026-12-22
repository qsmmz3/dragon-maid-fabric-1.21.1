package com.example.dragonmaid.recipe;

import com.example.dragonmaid.compat.StackNbt;
import com.example.dragonmaid.item.ModItems;
import com.example.dragonmaid.mixin.ShapedRecipeAccessor;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;

public final class LivingMemorySealRecipe extends ShapedRecipe {
    private final ShapedRecipe base;

    private LivingMemorySealRecipe(ShapedRecipe recipe) {
        super(recipe.getGroup(), recipe.category(), ((ShapedRecipeAccessor) recipe).dragonmaid$getPattern(),
            recipe.getResultItem(RegistryAccess.EMPTY).copy(), recipe.showNotification());
        this.base = recipe;
    }

    public ShapedRecipe base() {
        return this.base;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        if (input.width() < 3 || input.height() < 3) {
            return ItemStack.EMPTY;
        }
        ItemStack seal = input.getItem(input.width() + 1);
        if (!seal.is(ModItems.ANCESTRAL_BONE_SEAL.get())) {
            return ItemStack.EMPTY;
        }
        ItemStack output = super.assemble(input, registries);
        CompoundTag tag = StackNbt.getTag(seal);
        if (tag != null) {
            StackNbt.setTag(output, tag.copy());
        }
        return output;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return super.matches(input, level);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.LIVING_MEMORY_SEAL.get();
    }

    public static final class Serializer implements RecipeSerializer<LivingMemorySealRecipe> {
        public static final MapCodec<LivingMemorySealRecipe> CODEC =
            RecipeSerializer.SHAPED_RECIPE.codec().xmap(LivingMemorySealRecipe::new, LivingMemorySealRecipe::base);
        public static final StreamCodec<RegistryFriendlyByteBuf, LivingMemorySealRecipe> STREAM_CODEC =
            RecipeSerializer.SHAPED_RECIPE.streamCodec().map(LivingMemorySealRecipe::new, LivingMemorySealRecipe::base);

        public Serializer() {
        }

        @Override
        public MapCodec<LivingMemorySealRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, LivingMemorySealRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
