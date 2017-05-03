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
        return recipe.isSpecial() ? false : this.recipes.add(recipe);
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

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (object instanceof RecipeBook) {
            RecipeBook recipeBook = (RecipeBook)object;
            if (this.guiOpen != recipeBook.guiOpen) {
                return false;
            } else if (this.filteringCraftable != recipeBook.filteringCraftable) {
                return false;
            } else {
                return !this.highlight.equals(recipeBook.highlight) ? false : this.recipes.equals(recipeBook.recipes);
            }
        } else {
            return false;
        }
    }

    @Override
    public int hashCode() {
        int i = this.highlight.hashCode();
        i = 31 * i + this.recipes.hashCode();
        i = 31 * i + (this.guiOpen ? 1 : 0);
        return 31 * i + (this.filteringCraftable ? 1 : 0);
    }
}

