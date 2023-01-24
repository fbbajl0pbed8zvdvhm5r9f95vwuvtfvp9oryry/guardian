package net.minecraft.client.gui.screens.recipebook;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import it.unimi.dsi.fastutil.ints.IntList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.RegistryAccess;
import net.minecraft.stats.RecipeBook;
import net.minecraft.world.entity.player.StackedContents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;

@Environment(EnvType.CLIENT)
public class RecipeCollection {
    private final RegistryAccess registryAccess;
    private final List<Recipe<?>> recipes;
    private final boolean singleResultItem;
    private final Set<Recipe<?>> craftable = Sets.newHashSet();
    private final Set<Recipe<?>> fitsDimensions = Sets.newHashSet();
    private final Set<Recipe<?>> known = Sets.newHashSet();

    public RecipeCollection(RegistryAccess registryAccess, List<Recipe<?>> list) {
        this.registryAccess = registryAccess;
        this.recipes = ImmutableList.copyOf((Collection)list);
        if (list.size() <= 1) {
            this.singleResultItem = true;
        } else {
            this.singleResultItem = allRecipesHaveSameResult(registryAccess, list);
        }

    }

    private static boolean allRecipesHaveSameResult(RegistryAccess registryAccess, List<Recipe<?>> list) {
        int i = list.size();
        ItemStack itemStack = ((Recipe)list.get(0)).getResultItem(registryAccess);

        for(int j = 1; j < i; ++j) {
            ItemStack itemStack2 = ((Recipe)list.get(j)).getResultItem(registryAccess);
            if (!ItemStack.isSame(itemStack, itemStack2) || !ItemStack.tagMatches(itemStack, itemStack2)) {
                return false;
            }
        }

        return true;
    }

    public RegistryAccess registryAccess() {
        return this.registryAccess;
    }

    public boolean hasKnownRecipes() {
        return !this.known.isEmpty();
    }

    public void updateKnownRecipes(RecipeBook recipeBook) {
        Iterator var2 = this.recipes.iterator();

        while(var2.hasNext()) {
            Recipe<?> recipe = (Recipe)var2.next();
            if (recipeBook.contains(recipe)) {
                this.known.add(recipe);
            }
        }

    }

    public void canCraft(StackedContents stackedContents, int i, int j, RecipeBook recipeBook) {
        Iterator var5 = this.recipes.iterator();

        while(true) {
            while(var5.hasNext()) {
                Recipe<?> recipe = (Recipe)var5.next();
                boolean bl = recipe.canCraftInDimensions(i, j) && recipeBook.contains(recipe);
                if (bl) {
                    this.fitsDimensions.add(recipe);
                } else {
                    this.fitsDimensions.remove(recipe);
                }

                if (bl && stackedContents.canCraft(recipe, (IntList)null)) {
                    this.craftable.add(recipe);
                } else {
                    this.craftable.remove(recipe);
                }
            }

            return;
        }
    }

    public boolean isCraftable(Recipe<?> recipe) {
        return this.craftable.contains(recipe);
    }

    public boolean hasCraftable() {
        return !this.craftable.isEmpty();
    }

    public boolean hasFitting() {
        return !this.fitsDimensions.isEmpty();
    }

    public List<Recipe<?>> getRecipes() {
        return this.recipes;
    }

    public List<Recipe<?>> getRecipes(boolean bl) {
        List<Recipe<?>> list = Lists.newArrayList();
        Set<Recipe<?>> set = bl ? this.craftable : this.fitsDimensions;
        Iterator var4 = this.recipes.iterator();

        while(var4.hasNext()) {
            Recipe<?> recipe = (Recipe)var4.next();
            if (set.contains(recipe)) {
                list.add(recipe);
            }
        }

        return list;
    }

    public List<Recipe<?>> getDisplayRecipes(boolean bl) {
        List<Recipe<?>> list = Lists.newArrayList();
        Iterator var3 = this.recipes.iterator();

        while(var3.hasNext()) {
            Recipe<?> recipe = (Recipe)var3.next();
            if (this.fitsDimensions.contains(recipe) && this.craftable.contains(recipe) == bl) {
                list.add(recipe);
            }
        }

        return list;
    }

    public boolean hasSingleResultItem() {
        return this.singleResultItem;
    }
}

