package net.minecraft.crafting.recipe;

import net.minecraft.inventory.CraftingInventory;

public interface CraftingRecipe extends Recipe<CraftingInventory> {
    @Override
    default RecipeType<?> getRecipeType() {
        return RecipeType.CRAFTING;
    }
}

