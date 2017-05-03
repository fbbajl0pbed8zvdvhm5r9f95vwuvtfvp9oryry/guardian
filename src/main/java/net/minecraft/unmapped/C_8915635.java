package net.minecraft.unmapped;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.crafting.recipe.ShapedRecipe;
import net.minecraft.crafting.recipe.ShapelessRecipe;

@Environment(EnvType.CLIENT)
public class C_8915635 extends C_5487241 {
    @Override
    protected boolean m_3016974(Recipe recipe) {
        if (recipe instanceof ShapedRecipe) {
            ShapedRecipe shapedRecipe = (ShapedRecipe)recipe;
            return shapedRecipe.getWidth() <= 2 && shapedRecipe.getHeight() <= 2;
        } else {
            return recipe instanceof ShapelessRecipe && recipe.size() <= 4;
        }
    }
}

