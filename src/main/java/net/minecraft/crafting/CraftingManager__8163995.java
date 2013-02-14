package net.minecraft.crafting;

import java.util.Comparator;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.crafting.recipe.ShapedRecipe;
import net.minecraft.crafting.recipe.ShapelessRecipe;

class CraftingManager__8163995 implements Comparator<Recipe> {
    CraftingManager__8163995(CraftingManager var1) {
        this.f_9662701 = var1;
    }

    public int compare(Recipe var1, Recipe var2) {
        if (var1 instanceof ShapelessRecipe && var2 instanceof ShapedRecipe) {
            return 1;
        } else if (var2 instanceof ShapelessRecipe && var1 instanceof ShapedRecipe) {
            return -1;
        } else if (var2.size() < var1.size()) {
            return -1;
        } else {
            return var2.size() > var1.size() ? 1 : 0;
        }
    }
}

