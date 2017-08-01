package net.minecraft.crafting;

import java.util.BitSet;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.crafting.recipe.Recipe;

public class RecipeBook {
    protected final BitSet recipes = new BitSet();
    protected final BitSet highlight = new BitSet();
    protected boolean guiOpen;
    protected boolean filteringCraftable;

    public void copyFrom(RecipeBook recipeBook) {
        this.recipes.clear();
        this.highlight.clear();
        this.recipes.or(recipeBook.recipes);
        this.highlight.or(recipeBook.highlight);
    }

    public void add(Recipe recipe) {
        if (!recipe.isSpecial()) {
            this.recipes.set(getRecipeId(recipe));
        }
    }

    public boolean contains(@Nullable Recipe recipe) {
        return this.recipes.get(getRecipeId(recipe));
    }

    public void remove(Recipe recipe) {
        int i = getRecipeId(recipe);
        this.recipes.clear(i);
        this.highlight.clear(i);
    }

    protected static int getRecipeId(@Nullable Recipe recipe) {
        return CraftingManager.REGISTRY.getId(recipe);
    }

    @Environment(EnvType.CLIENT)
    public boolean willHighlight(Recipe recipe) {
        return this.highlight.get(getRecipeId(recipe));
    }

    public void removeHighlight(Recipe recipe) {
        this.highlight.clear(getRecipeId(recipe));
    }

    public void addHighlight(Recipe recipe) {
        this.highlight.set(getRecipeId(recipe));
    }

    @Environment(EnvType.CLIENT)
    public boolean isGuiOpen() {
        return this.guiOpen;
    }

    public void setGuiOpen(boolean bl) {
        this.guiOpen = bl;
    }

    public void setFilteringCraftable(boolean bl) {
        this.filteringCraftable = bl;
    }

    @Environment(EnvType.CLIENT)
    public boolean isFilteringCraftable() {
        return this.filteringCraftable;
    }
}

