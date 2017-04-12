package net.minecraft.unmapped;

import java.util.Comparator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.RecipeCollection;

@Environment(EnvType.CLIENT)
class C_5613573 implements Comparator<RecipeCollection> {
    public int compare(RecipeCollection recipeCollection, RecipeCollection recipeCollection2) {
        return recipeCollection.m_3119197().get(0).getItem().getTranslationKey().compareTo(recipeCollection2.m_3119197().get(0).getItem().getTranslationKey());
    }
}

