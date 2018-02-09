package net.minecraft.crafting.recipe;

import net.minecraft.item.StackedContents;

public interface RecipeInputProvider {
    void fill(StackedContents stackedContents);
}

