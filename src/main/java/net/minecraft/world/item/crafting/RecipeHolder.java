package net.minecraft.world.item.crafting;

import net.minecraft.resources.ResourceLocation;

public record RecipeHolder<T extends Recipe<?>>(ResourceLocation id, T value) {
    @Override
    public boolean equals(Object object) {
        return this == object ? true : object instanceof RecipeHolder<?> recipeHolder && this.id.equals(recipeHolder.id);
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

