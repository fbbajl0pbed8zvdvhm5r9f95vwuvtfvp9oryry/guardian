package net.minecraft;

import java.util.Comparator;
import net.minecraft.recipe.RecipeDispatcher;
import net.minecraft.recipe.RecipeType;
import net.minecraft.recipe.ShapedRecipeType;
import net.minecraft.recipe.ShapelessRecipeType;

class class_4598 implements Comparator {
    class_4598(RecipeDispatcher var1) {
        this.field_4436 = var1;
    }

    public int compare(RecipeType var1, RecipeType var2) {
        if (var1 instanceof ShapelessRecipeType && var2 instanceof ShapedRecipeType) {
            return 1;
        } else if (var2 instanceof ShapelessRecipeType && var1 instanceof ShapedRecipeType) {
            return -1;
        } else if (var2.getSize() < var1.getSize()) {
            return -1;
        } else {
            return var2.getSize() > var1.getSize() ? 1 : 0;
        }
    }
}

