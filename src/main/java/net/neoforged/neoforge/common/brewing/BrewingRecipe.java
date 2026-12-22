package net.neoforged.neoforge.common.brewing;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

public class BrewingRecipe {
    protected final Ingredient input;
    protected final Ingredient ingredient;
    protected final ItemStack output;

    public BrewingRecipe(Ingredient input, Ingredient ingredient, ItemStack output) {
        this.input = input;
        this.ingredient = ingredient;
        this.output = output;
    }

    public boolean isInput(ItemStack stack) {
        return this.input.test(stack);
    }

    public boolean isIngredient(ItemStack stack) {
        return this.ingredient.test(stack);
    }

    public ItemStack getOutput(ItemStack input, ItemStack ingredient) {
        return this.output.copy();
    }
}
