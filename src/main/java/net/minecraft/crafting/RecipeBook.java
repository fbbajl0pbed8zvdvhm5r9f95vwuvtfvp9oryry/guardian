package net.minecraft.crafting;

import java.util.HashSet;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.inventory.menu.AbstractRecipeMenu;
import net.minecraft.inventory.menu.FurnaceMenu;

public class RecipeBook {
    protected final Set<Recipe> recipes = new HashSet<>();
    protected final Set<Recipe> highlight = new HashSet<>();
    protected boolean guiOpen;
    protected boolean filteringCraftable;
    protected boolean furnaceGuiOpen;
    protected boolean furnaceFilteringCraftable;

    public void copyFrom(RecipeBook recipeBook) {
        this.recipes.clear();
        this.highlight.clear();
        this.recipes.addAll(recipeBook.recipes);
        this.highlight.addAll(recipeBook.highlight);
    }

    public void add(Recipe recipe) {
        if (!recipe.isSpecial()) {
            this.recipes.add(recipe);
        }
    }

    public boolean contains(@Nullable Recipe recipe) {
        return recipe == null ? false : this.recipes.contains(recipe);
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

    public void addHighlight(Recipe recipe) {
        this.highlight.add(recipe);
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
    public boolean isFilteringCraftable(AbstractRecipeMenu abstractRecipeMenu) {
        return abstractRecipeMenu instanceof FurnaceMenu ? this.furnaceFilteringCraftable : this.filteringCraftable;
    }

    @Environment(EnvType.CLIENT)
    public boolean isFilteringCraftable() {
        return this.filteringCraftable;
    }

    @Environment(EnvType.CLIENT)
    public boolean isFurnaceGuiOpen() {
        return this.furnaceGuiOpen;
    }

    public void setFurnaceGuiOpen(boolean bl) {
        this.furnaceGuiOpen = bl;
    }

    public void setFurnaceFilteringCraftable(boolean bl) {
        this.furnaceFilteringCraftable = bl;
    }

    @Environment(EnvType.CLIENT)
    public boolean isFurnaceFilteringCraftable() {
        return this.furnaceFilteringCraftable;
    }
}

