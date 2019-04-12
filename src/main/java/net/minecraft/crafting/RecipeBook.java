package net.minecraft.crafting;

import com.google.common.collect.Sets;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.inventory.menu.AbstractRecipeMenu;
import net.minecraft.resource.Identifier;
import net.minecraft.unmapped.C_3882954;
import net.minecraft.unmapped.C_8710623;
import net.minecraft.unmapped.C_9208451;

public class RecipeBook {
    protected final Set<Identifier> recipes = Sets.newHashSet();
    protected final Set<Identifier> highlight = Sets.newHashSet();
    protected boolean guiOpen;
    protected boolean filteringCraftable;
    protected boolean furnaceGuiOpen;
    protected boolean furnaceFilteringCraftable;
    protected boolean f_9016252;
    protected boolean f_7001528;
    protected boolean f_2169050;
    protected boolean f_0518044;

    public void copyFrom(RecipeBook recipeBook) {
        this.recipes.clear();
        this.highlight.clear();
        this.recipes.addAll(recipeBook.recipes);
        this.highlight.addAll(recipeBook.highlight);
    }

    public void add(Recipe<?> recipe) {
        if (!recipe.isSpecial()) {
            this.add(recipe.getId());
        }
    }

    protected void add(Identifier identifier) {
        this.recipes.add(identifier);
    }

    public boolean contains(@Nullable Recipe<?> recipe) {
        return recipe == null ? false : this.recipes.contains(recipe.getId());
    }

    @Environment(EnvType.CLIENT)
    public void remove(Recipe<?> recipe) {
        this.remove(recipe.getId());
    }

    protected void remove(Identifier identifier) {
        this.recipes.remove(identifier);
        this.highlight.remove(identifier);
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
    public boolean isFilteringCraftable(AbstractRecipeMenu<?> abstractRecipeMenu) {
        if (abstractRecipeMenu instanceof C_9208451) {
            return this.furnaceFilteringCraftable;
        } else if (abstractRecipeMenu instanceof C_8710623) {
            return this.f_7001528;
        } else {
            return abstractRecipeMenu instanceof C_3882954 ? this.f_0518044 : this.filteringCraftable;
        }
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

    @Environment(EnvType.CLIENT)
    public boolean m_3604097() {
        return this.f_9016252;
    }

    public void m_5796094(boolean bl) {
        this.f_9016252 = bl;
    }

    public void m_7944264(boolean bl) {
        this.f_7001528 = bl;
    }

    @Environment(EnvType.CLIENT)
    public boolean m_8014918() {
        return this.f_7001528;
    }

    @Environment(EnvType.CLIENT)
    public boolean m_3206173() {
        return this.f_2169050;
    }

    public void m_7012081(boolean bl) {
        this.f_2169050 = bl;
    }

    public void m_5200571(boolean bl) {
        this.f_0518044 = bl;
    }

    @Environment(EnvType.CLIENT)
    public boolean m_1237648() {
        return this.f_0518044;
    }
}

