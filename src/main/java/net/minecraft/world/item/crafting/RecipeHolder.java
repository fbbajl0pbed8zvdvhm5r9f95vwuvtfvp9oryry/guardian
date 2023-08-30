package net.minecraft.world.item.crafting;

import net.minecraft.resources.ResourceLocation;

public record RecipeHolder<T extends Recipe<?>>(ResourceLocation id, T value) {
    public RecipeHolder(ResourceLocation resourceLocation, T recipe) {
        this.id = resourceLocation;
        this.value = recipe;
    }

    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else {
            boolean var10000;
            if (object instanceof RecipeHolder) {
                RecipeHolder<?> recipeHolder = (RecipeHolder)object;
                if (this.id.equals(recipeHolder.id)) {
                    var10000 = true;
                    return var10000;
                }
            }

            var10000 = false;
            return var10000;
        }
    }

    public int hashCode() {
        return this.id.hashCode();
    }

    public String toString() {
        return this.id.toString();
    }

    public ResourceLocation id() {
        return this.id;
    }

    public T value() {
        return this.value;
    }
}

