package net.minecraft.client.crafting;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Table;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.RecipeCollection;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.crafting.RecipeBook;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;

@Environment(EnvType.CLIENT)
public class ClientRecipeBook extends RecipeBook {
    private final CraftingManager manager;
    private final Map<CreativeModeTab, List<RecipeCollection>> COLLECTIONS_BY_TAB = Maps.newHashMap();
    private final List<RecipeCollection> COLLECTIONS = Lists.newArrayList();

    public ClientRecipeBook(CraftingManager craftingManager) {
        this.manager = craftingManager;
    }

    public void reload() {
        this.COLLECTIONS.clear();
        this.COLLECTIONS_BY_TAB.clear();
        Table<CreativeModeTab, String, RecipeCollection> table = HashBasedTable.create();

        for (Recipe recipe : this.manager.getRecipes()) {
            if (!recipe.isSpecial()) {
                CreativeModeTab creativeModeTab = getTab(recipe.getResult());
                String string = recipe.getGroup();
                RecipeCollection recipeCollection;
                if (string.isEmpty()) {
                    recipeCollection = this.setupTab(creativeModeTab);
                } else {
                    recipeCollection = table.get(creativeModeTab, string);
                    if (recipeCollection == null) {
                        recipeCollection = this.setupTab(creativeModeTab);
                        table.put(creativeModeTab, string, recipeCollection);
                    }
                }

                recipeCollection.add(recipe);
            }
        }
    }

    private RecipeCollection setupTab(CreativeModeTab creativeModeTab) {
        RecipeCollection recipeCollection = new RecipeCollection();
        this.COLLECTIONS.add(recipeCollection);
        this.COLLECTIONS_BY_TAB.computeIfAbsent(creativeModeTab, creativeModeTabx -> new ArrayList<>()).add(recipeCollection);
        this.COLLECTIONS_BY_TAB.computeIfAbsent(CreativeModeTab.SEARCH, creativeModeTabx -> new ArrayList<>()).add(recipeCollection);
        return recipeCollection;
    }

    private static CreativeModeTab getTab(ItemStack itemStack) {
        CreativeModeTab creativeModeTab = itemStack.getItem().getCreativeModeTab();
        if (creativeModeTab == CreativeModeTab.BUILDING_BLOCKS || creativeModeTab == CreativeModeTab.TOOLS || creativeModeTab == CreativeModeTab.REDSTONE) {
            return creativeModeTab;
        } else {
            return creativeModeTab == CreativeModeTab.COMBAT ? CreativeModeTab.TOOLS : CreativeModeTab.MISC;
        }
    }

    public List<RecipeCollection> getOrderedResults() {
        return this.COLLECTIONS;
    }

    public List<RecipeCollection> getResultsForGroup(CreativeModeTab creativeModeTab) {
        return this.COLLECTIONS_BY_TAB.getOrDefault(creativeModeTab, Collections.emptyList());
    }
}

