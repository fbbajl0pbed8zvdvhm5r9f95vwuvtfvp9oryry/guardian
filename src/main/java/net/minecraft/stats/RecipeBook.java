package net.minecraft.stats;

import com.google.common.collect.Sets;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.item.crafting.Recipe;

public class RecipeBook {
    protected final Set<ResourceLocation> known = Sets.newHashSet();
    protected final Set<ResourceLocation> highlight = Sets.newHashSet();
    private final RecipeBookSettings bookSettings = new RecipeBookSettings();

    public void copyOverData(RecipeBook that) {
        this.known.clear();
        this.highlight.clear();
        this.bookSettings.replaceFrom(that.bookSettings);
        this.known.addAll(that.known);
        this.highlight.addAll(that.highlight);
    }

    public void add(Recipe<?> recipe) {
        if (!recipe.isSpecial()) {
            this.add(recipe.getId());
        }
    }

    protected void add(ResourceLocation resourceLocation) {
        this.known.add(resourceLocation);
    }

    public boolean contains(@Nullable Recipe<?> recipe) {
        return recipe == null ? false : this.known.contains(recipe.getId());
    }

    public boolean contains(ResourceLocation id) {
        return this.known.contains(id);
    }

    @Environment(EnvType.CLIENT)
    public void remove(Recipe<?> recipe) {
        this.remove(recipe.getId());
    }

    protected void remove(ResourceLocation resourceLocation) {
        this.known.remove(resourceLocation);
        this.highlight.remove(resourceLocation);
    }

    public void removeHighlight(Recipe<?> recipe) {
        this.highlight.remove(recipe.getId());
    }

    @Environment(EnvType.CLIENT)
    public boolean willHighlight(Recipe<?> recipe) {
        return this.highlight.contains(recipe.getId());
    }

    public void addHighlight(Recipe<?> recipe) {
        this.addHighlight(recipe.getId());
    }

    protected void addHighlight(ResourceLocation resourceLocation) {
        this.highlight.add(resourceLocation);
    }

    @Environment(EnvType.CLIENT)
    public boolean isOpen(RecipeBookType type) {
        return this.bookSettings.isOpen(type);
    }

    @Environment(EnvType.CLIENT)
    public void setOpen(RecipeBookType type, boolean isVisible) {
        this.bookSettings.setOpen(type, isVisible);
    }

    @Environment(EnvType.CLIENT)
    public boolean isFiltering(RecipeBookMenu<?> menu) {
        return this.isFiltering(menu.getRecipeBookType());
    }

    @Environment(EnvType.CLIENT)
    public boolean isFiltering(RecipeBookType type) {
        return this.bookSettings.isFiltering(type);
    }

    @Environment(EnvType.CLIENT)
    public void setFiltering(RecipeBookType type, boolean shouldFilterCraftable) {
        this.bookSettings.setFiltering(type, shouldFilterCraftable);
    }

    public void setBookSettings(RecipeBookSettings bookSettings) {
        this.bookSettings.replaceFrom(bookSettings);
    }

    public RecipeBookSettings getBookSettings() {
        return this.bookSettings.copy();
    }

    public void setBookSetting(RecipeBookType type, boolean isVisible, boolean shouldFilterCraftable) {
        this.bookSettings.setOpen(type, isVisible);
        this.bookSettings.setFiltering(type, shouldFilterCraftable);
    }
}

