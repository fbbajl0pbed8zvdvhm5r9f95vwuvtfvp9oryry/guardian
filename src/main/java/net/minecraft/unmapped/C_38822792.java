package net.minecraft.unmapped;

import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.crafting.recipe.Recipe;

@Environment(EnvType.CLIENT)
class C_38822792 implements Comparator<Recipe> {
    public int compare(Recipe recipe, Recipe recipe2) {
        return recipe.getLocation().compareTo(recipe2.getLocation());
    }
}

