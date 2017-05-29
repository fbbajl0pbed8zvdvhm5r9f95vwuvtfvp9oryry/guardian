package net.minecraft.client.crafting;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Table;
import java.util.ArrayList;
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
    public static final Map<CreativeModeTab, List<RecipeCollection>> COLLECTIONS_BY_TAB = Maps.newHashMap();
    public static final List<RecipeCollection> COLLECTIONS = Lists.newArrayList();

    private static RecipeCollection setupTab(CreativeModeTab creativeModeTab) {
        RecipeCollection recipeCollection = new RecipeCollection();
        COLLECTIONS.add(recipeCollection);
        COLLECTIONS_BY_TAB.computeIfAbsent(creativeModeTab, creativeModeTabx -> new ArrayList<>()).add(recipeCollection);
        COLLECTIONS_BY_TAB.computeIfAbsent(CreativeModeTab.SEARCH, creativeModeTabx -> new ArrayList<>()).add(recipeCollection);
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

    static {
        Table<CreativeModeTab, String, RecipeCollection> table = HashBasedTable.create();

        for (Recipe recipe : CraftingManager.REGISTRY) {
            if (!recipe.isSpecial()) {
                CreativeModeTab creativeModeTab = getTab(recipe.getResult());
                String string = recipe.getGroup();
                RecipeCollection recipeCollection;
                if (string.isEmpty()) {
                    recipeCollection = setupTab(creativeModeTab);
                } else {
                    recipeCollection = table.get(creativeModeTab, string);
                    if (recipeCollection == null) {
                        recipeCollection = setupTab(creativeModeTab);
                        table.put(creativeModeTab, string, recipeCollection);
                    }
                }

                recipeCollection.add(recipe);
            }
        }
    }
}

