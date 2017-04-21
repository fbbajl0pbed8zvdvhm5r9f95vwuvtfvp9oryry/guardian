package net.minecraft.client.gui.recipebook;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public interface RecipeShownListener {
    void recipesShown(List<Identifier> list);
}

