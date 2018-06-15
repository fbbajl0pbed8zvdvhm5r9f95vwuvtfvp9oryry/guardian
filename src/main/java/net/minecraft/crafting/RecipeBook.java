package net.minecraft.crafting;

import com.google.common.collect.Sets;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.inventory.menu.AbstractRecipeMenu;
import net.minecraft.inventory.menu.FurnaceMenu;
import net.minecraft.resource.Identifier;

public class RecipeBook {
    protected final Set<Identifier> recipes = Sets.newHashSet();
    protected final Set<Identifier> highlight = Sets.newHashSet();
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
            this.add(recipe.getId());
        }
    }

    protected void add(Identifier identifier) {
        this.recipes.add(identifier);
    }

    public boolean contains(@Nullable Recipe recipe) {
        return recipe == null ? false : this.recipes.contains(recipe.getId());
    }

    @Environment(EnvType.CLIENT)
    public void remove(Recipe recipe) {
        this.remove(recipe.getId());
    }

    protected void remove(Identifier identifier) {
        this.recipes.remove(identifier);
        this.highlight.remove(identifier);
    }

    public void removeHighlight(Recipe recipe) {
        this.highlight.remove(recipe.getId());
    }

    @Environment(EnvType.CLIENT)
    public boolean willHighlight(Recipe recipe) {
        return this.highlight.contains(recipe.getId());
    }

    public void addHighlight(Recipe recipe) {
        this.addHighlight(recipe.getId());
    }

    protected void addHighlight(Identifier identifier) {
        this.highlight.add(identifier);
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

