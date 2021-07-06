package net.minecraft.stats;

import com.google.common.collect.Sets;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.item.crafting.Recipe;

public class RecipeBook {
    protected final Set<ResourceLocation> known = Sets.newHashSet();
    protected final Set<ResourceLocation> highlight = Sets.newHashSet();
    private final RecipeBookSettings bookSettings = new RecipeBookSettings();

    public void copyOverData(RecipeBook other) {
        this.known.clear();
        this.highlight.clear();
        this.bookSettings.replaceFrom(other.bookSettings);
        this.known.addAll(other.known);
        this.highlight.addAll(other.highlight);
    }

    public void add(Recipe<?> recipe) {
        if (!recipe.isSpecial()) {
            this.add(recipe.getId());
        }
    }

    protected void add(ResourceLocation recipeId) {
        this.known.add(recipeId);
    }

    public boolean contains(@Nullable Recipe<?> recipe) {
        return recipe == null ? false : this.known.contains(recipe.getId());
    }

    public boolean contains(ResourceLocation recipeId) {
        return this.known.contains(recipeId);
    }

    public void remove(Recipe<?> recipe) {
        this.remove(recipe.getId());
    }

    protected void remove(ResourceLocation recipeId) {
        this.known.remove(recipeId);
        this.highlight.remove(recipeId);
    }

    public boolean willHighlight(Recipe<?> recipe) {
        return this.highlight.contains(recipe.getId());
    }

    public void removeHighlight(Recipe<?> recipe) {
        this.highlight.remove(recipe.getId());
    }

    public void addHighlight(Recipe<?> recipe) {
        this.addHighlight(recipe.getId());
    }

    protected void addHighlight(ResourceLocation recipeId) {
        this.highlight.add(recipeId);
    }

    public boolean isOpen(RecipeBookType bookType) {
        return this.bookSettings.isOpen(bookType);
    }

    public void setOpen(RecipeBookType bookType, boolean open) {
        this.bookSettings.setOpen(bookType, open);
    }

    public boolean isFiltering(RecipeBookMenu<?> bookMenu) {
        return this.isFiltering(bookMenu.getRecipeBookType());
    }

    public boolean isFiltering(RecipeBookType bookType) {
        return this.bookSettings.isFiltering(bookType);
    }

    public void setFiltering(RecipeBookType bookType, boolean filtering) {
        this.bookSettings.setFiltering(bookType, filtering);
    }

    public void setBookSettings(RecipeBookSettings settings) {
        this.bookSettings.replaceFrom(settings);
    }

    public RecipeBookSettings getBookSettings() {
        return this.bookSettings.copy();
    }

    public void setBookSetting(RecipeBookType bookType, boolean open, boolean filtering) {
        this.bookSettings.setOpen(bookType, open);
        this.bookSettings.setFiltering(bookType, filtering);
    }
}

