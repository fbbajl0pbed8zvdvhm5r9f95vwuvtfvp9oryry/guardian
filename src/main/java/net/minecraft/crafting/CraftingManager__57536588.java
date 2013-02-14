package net.minecraft.crafting;

import java.util.Comparator;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.crafting.recipe.ShapedRecipe;
import net.minecraft.crafting.recipe.ShapelessRecipe;

class CraftingManager__57536588 implements Comparator<Recipe> {
    CraftingManager__57536588(CraftingManager var1) {
        this.f_17833278 = var1;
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

