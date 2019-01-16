package net.minecraft.client.gui.recipebook;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.crafting.recipe.Recipe;

@Environment(EnvType.CLIENT)
public interface RecipeShownListener {
    void recipesShown(List<Recipe<?>> list);
}

