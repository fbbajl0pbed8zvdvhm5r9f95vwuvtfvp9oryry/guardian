package net.minecraft.client.gui.recipebook;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public interface RecipeShownListener {
    void recipesShown(Identifier identifier);
}

