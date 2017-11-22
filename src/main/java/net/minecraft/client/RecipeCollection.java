package net.minecraft.client;

import com.google.common.collect.Lists;
import java.util.BitSet;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.crafting.RecipeBook;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.StackedContents;

@Environment(EnvType.CLIENT)
public class RecipeCollection {
    private final List<Recipe> recipes = Lists.newArrayList();
    private final BitSet craftable = new BitSet();
    private final BitSet fitting = new BitSet();
    private final BitSet known = new BitSet();
    private boolean singleResultItem = true;

    public boolean hasKnownRecipes() {
        return !this.known.isEmpty();
    }

    public void updateKnownRecipes(RecipeBook recipeBook) {
        for (int i = 0; i < this.recipes.size(); i++) {
            this.known.set(i, recipeBook.contains(this.recipes.get(i)));
        }
    }

    public void updateCraftableAndFittingRecipes(StackedContents stackedContents, int i, int j, RecipeBook recipeBook) {
        for (int k = 0; k < this.recipes.size(); k++) {
            Recipe recipe = this.recipes.get(k);
            boolean bl = recipe.fits(i, j) && recipeBook.contains(recipe);
            this.fitting.set(k, bl);
            this.craftable.set(k, bl && stackedContents.canCraft(recipe, null));
        }
    }

    public boolean isCraftable(Recipe recipe) {
        return this.craftable.get(this.recipes.indexOf(recipe));
    }

    public boolean hasCraftableRecipes() {
        return !this.craftable.isEmpty();
    }

    public boolean hasFittingRecipes() {
        return !this.fitting.isEmpty();
    }

    public List<Recipe> getRecipes() {
        return this.recipes;
    }

    public List<Recipe> getRecipes(boolean bl) {
        List<Recipe> list = Lists.newArrayList();

        for (int i = this.known.nextSetBit(0); i >= 0; i = this.known.nextSetBit(i + 1)) {
            if ((bl ? this.craftable : this.fitting).get(i)) {
                list.add(this.recipes.get(i));
            }
        }

        return list;
    }

    public List<Recipe> getDisplayRecipes(boolean bl) {
        List<Recipe> list = Lists.newArrayList();

        for (int i = this.known.nextSetBit(0); i >= 0; i = this.known.nextSetBit(i + 1)) {
            if (this.fitting.get(i) && this.craftable.get(i) == bl) {
                list.add(this.recipes.get(i));
            }
        }

        return list;
    }

    public void add(Recipe recipe) {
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

