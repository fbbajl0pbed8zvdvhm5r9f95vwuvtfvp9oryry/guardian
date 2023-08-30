package net.minecraft.recipe;

import net.minecraft.util.Identifier;

public record RecipeEntry<T extends Recipe<?>>(Identifier id, T value) {
    @Override
    public boolean equals(Object o) {
        return this == o ? true : o instanceof RecipeEntry<?> recipeEntry && this.id.equals(recipeEntry.id);
    }

    @Override
    public int hashCode() {
        return this.id.hashCode();
    }

    @Override
    public String toString() {
        return this.id.toString();
    }
}

