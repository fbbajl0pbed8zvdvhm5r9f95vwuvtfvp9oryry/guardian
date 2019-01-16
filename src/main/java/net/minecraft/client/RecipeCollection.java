package net.minecraft.client;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.crafting.RecipeBook;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.StackedContents;

@Environment(EnvType.CLIENT)
public class RecipeCollection {
    private final List<Recipe<?>> recipes = Lists.newArrayList();
    private final Set<Recipe<?>> craftable = Sets.newHashSet();
    private final Set<Recipe<?>> fitting = Sets.newHashSet();
    private final Set<Recipe<?>> known = Sets.newHashSet();
    private boolean singleResultItem = true;

    public boolean hasKnownRecipes() {
        return !this.known.isEmpty();
    }

    public void updateKnownRecipes(RecipeBook recipeBook) {
        for (Recipe<?> recipe : this.recipes) {
            if (recipeBook.contains(recipe)) {
                this.known.add(recipe);
            }
        }
    }

    public void updateCraftableAndFittingRecipes(StackedContents stackedContents, int i, int j, RecipeBook recipeBook) {
        for (int k = 0; k < this.recipes.size(); k++) {
            Recipe<?> recipe = this.recipes.get(k);
            boolean bl = recipe.fits(i, j) && recipeBook.contains(recipe);
            if (bl) {
                this.fitting.add(recipe);
            } else {
                this.fitting.remove(recipe);
            }

            if (bl && stackedContents.canCraft(recipe, null)) {
                this.craftable.add(recipe);
            } else {
                this.craftable.remove(recipe);
            }
        }
    }

    public boolean isCraftable(Recipe<?> recipe) {
        return this.craftable.contains(recipe);
    }

    public boolean hasCraftableRecipes() {
        return !this.craftable.isEmpty();
    }

    public boolean hasFittingRecipes() {
        return !this.fitting.isEmpty();
    }

    public List<Recipe<?>> getRecipes() {
        return this.recipes;
    }

    public List<Recipe<?>> getRecipes(boolean bl) {
        List<Recipe<?>> list = Lists.newArrayList();
        Set<Recipe<?>> set = bl ? this.craftable : this.fitting;

        for (Recipe<?> recipe : this.recipes) {
            if (set.contains(recipe)) {
                list.add(recipe);
            }
        }

        return list;
    }

    public List<Recipe<?>> getDisplayRecipes(boolean bl) {
        List<Recipe<?>> list = Lists.newArrayList();

        for (Recipe<?> recipe : this.recipes) {
            if (this.fitting.contains(recipe) && this.craftable.contains(recipe) == bl) {
                list.add(recipe);
            }
        }

        return list;
    }

    public void add(Recipe<?> recipe) {
        this.recipes.add(recipe);
        if (this.singleResultItem) {
            ItemStack itemStack = this.recipes.get(0).getResult();
            ItemStack itemStack2 = recipe.getResult();
            this.singleResultItem = ItemStack.matchesItem(itemStack, itemStack2) && ItemStack.matchesNbt(itemStack, itemStack2);
        }
    }

    public boolean hasSingleResultItem() {
        return this.singleResultItem;
    }
}

