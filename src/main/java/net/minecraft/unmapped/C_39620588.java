package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.recipebook.RecipeBookGui;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.crafting.recipe.ShapedRecipe;
import net.minecraft.crafting.recipe.ShapelessRecipe;

@Environment(EnvType.CLIENT)
public class C_39620588 extends RecipeBookGui {
    @Override
    protected boolean m_59290545(Recipe recipe) {
        if (recipe instanceof ShapedRecipe) {
            ShapedRecipe shapedRecipe = (ShapedRecipe)recipe;
            return shapedRecipe.getWidth() <= 2 && shapedRecipe.getHeight() <= 2;
        } else {
            return recipe instanceof ShapelessRecipe && recipe.size() <= 4;
        }
    }
}

