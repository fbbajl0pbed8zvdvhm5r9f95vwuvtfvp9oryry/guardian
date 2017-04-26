package net.minecraft.crafting;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.List;
import java.util.SortedSet;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.crafting.recipe.Recipe;

public class RecipeBook {
    protected final List<Recipe> highlight = Lists.newArrayList();
    protected final SortedSet<Recipe> recipes = Sets.newTreeSet();
    protected boolean guiOpen;
    protected boolean filteringCraftable;

    public SortedSet<Recipe> getRecipes() {
        return this.recipes;
    }

    public void copyFrom(RecipeBook recipeBook) {
        this.recipes.clear();
        this.highlight.clear();
        this.recipes.addAll(recipeBook.getRecipes());
        this.highlight.addAll(recipeBook.getHighlight());
    }

    public List<Recipe> getHighlight() {
        return this.highlight;
    }

    public boolean add(Recipe recipe) {
        if (recipe.isSpecial()) {
            return false;
        }

        if (this.recipes.contains(recipe)) {
            return false;
        }

        this.recipes.add(recipe);
        return true;
    }

    public void remove(Recipe recipe) {
        this.recipes.remove(recipe);
        this.highlight.remove(recipe);
    }

    @Environment(EnvType.CLIENT)
    public boolean willHighlight(Recipe recipe) {
        return this.highlight.contains(recipe);
    }

    public void removeHighlight(Recipe recipe) {
        this.highlight.remove(recipe);
    }

    public void setGuiOpen(boolean bl) {
        this.guiOpen = bl;
    }

    @Environment(EnvType.CLIENT)
    public void addHighlight(Recipe recipe) {
        this.highlight.add(recipe);
    }

    @Environment(EnvType.CLIENT)
    public boolean isGuiOpen() {
        return this.guiOpen;
    }

    @Environment(EnvType.CLIENT)
    public boolean isFilteringCraftable() {
        return this.filteringCraftable;
    }

    public void setFilteringCraftable(boolean bl) {
        this.filteringCraftable = bl;
    }

    public boolean contains(Recipe recipe) {
        return this.recipes.contains(recipe);
    }
}

