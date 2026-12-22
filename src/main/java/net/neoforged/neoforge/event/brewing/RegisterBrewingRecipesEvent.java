package net.neoforged.neoforge.event.brewing;

import java.util.ArrayList;
import java.util.List;
import net.neoforged.bus.api.Event;
import net.neoforged.neoforge.common.brewing.BrewingRecipe;

public class RegisterBrewingRecipesEvent extends Event {
    private final Builder builder = new Builder();

    public Builder getBuilder() {
        return this.builder;
    }

    public static final class Builder {
        public static final List<BrewingRecipe> RECIPES = new ArrayList<>();

        public void addRecipe(BrewingRecipe recipe) {
            RECIPES.add(recipe);
        }
    }
}
