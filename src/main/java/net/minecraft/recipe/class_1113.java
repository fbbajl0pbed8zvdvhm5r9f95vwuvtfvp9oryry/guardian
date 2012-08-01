package net.minecraft.recipe;

import java.util.Comparator;

class class_1113 implements Comparator {
    class_1113(RecipeDispatcher var1) {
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

