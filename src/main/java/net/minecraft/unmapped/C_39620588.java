package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.crafting.recipe.ShapedRecipe;
import net.minecraft.crafting.recipe.ShapelessRecipe;

@Environment(EnvType.CLIENT)
public class C_39620588 extends C_04160649 {
    @Override
    protected boolean m_59290545(Recipe recipe) {
        if (recipe instanceof ShapedRecipe) {
            ShapedRecipe shapedRecipe = (ShapedRecipe)recipe;
            if (shapedRecipe.getWidth() <= 2 && shapedRecipe.getHeight() <= 2) {
                return true;
            }
        } else if (recipe instanceof ShapelessRecipe) {
            ShapelessRecipe shapelessRecipe = (ShapelessRecipe)recipe;
            if (shapelessRecipe.m_36691583() <= 4) {
                return true;
            }
        }

        return false;
    }
}

