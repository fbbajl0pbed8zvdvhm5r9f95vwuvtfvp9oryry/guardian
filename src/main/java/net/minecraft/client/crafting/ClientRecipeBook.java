package net.minecraft.client.crafting;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Table;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.RecipeCollection;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.crafting.RecipeBook;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.crafting.recipe.RecipeType;
import net.minecraft.inventory.menu.AbstractRecipeMenu;
import net.minecraft.inventory.menu.CraftingTableMenu;
import net.minecraft.inventory.menu.PlayerMenu;
import net.minecraft.item.BlockItem;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.FoodItem;
import net.minecraft.item.ItemStack;
import net.minecraft.unmapped.C_15220194;
import net.minecraft.unmapped.C_55596534;
import net.minecraft.unmapped.C_85402711;

@Environment(EnvType.CLIENT)
public class ClientRecipeBook extends RecipeBook {
    private final CraftingManager manager;
    private final Map<RecipeBookGroup, List<RecipeCollection>> COLLECTIONS_BY_TAB = Maps.newHashMap();
    private final List<RecipeCollection> COLLECTIONS = Lists.newArrayList();

    public ClientRecipeBook(CraftingManager craftingManager) {
        this.manager = craftingManager;
    }

    public void reload() {
        this.COLLECTIONS.clear();
        this.COLLECTIONS_BY_TAB.clear();
        Table<RecipeBookGroup, String, RecipeCollection> table = HashBasedTable.create();

        for (Recipe<?> recipe : this.manager.getRecipes()) {
            if (!recipe.isSpecial()) {
                RecipeBookGroup recipeBookGroup = getTab(recipe);
                String string = recipe.getGroup();
                RecipeCollection recipeCollection;
                if (string.isEmpty()) {
                    recipeCollection = this.setupTab(recipeBookGroup);
                } else {
                    recipeCollection = table.get(recipeBookGroup, string);
                    if (recipeCollection == null) {
                        recipeCollection = this.setupTab(recipeBookGroup);
                        table.put(recipeBookGroup, string, recipeCollection);
                    }
                }

                recipeCollection.add(recipe);
            }
        }
    }

    private RecipeCollection setupTab(RecipeBookGroup recipeBookGroup) {
        RecipeCollection recipeCollection = new RecipeCollection();
        this.COLLECTIONS.add(recipeCollection);
        this.COLLECTIONS_BY_TAB.computeIfAbsent(recipeBookGroup, recipeBookGroupx -> Lists.newArrayList()).add(recipeCollection);
        if (recipeBookGroup == RecipeBookGroup.FURNACE_BLOCKS
            || recipeBookGroup == RecipeBookGroup.FURNACE_FOOD
            || recipeBookGroup == RecipeBookGroup.FURNACE_MISC) {
            this.m_41722966(RecipeBookGroup.FURNACE_SEARCH, recipeCollection);
        } else if (recipeBookGroup == RecipeBookGroup.BLAST_FURNACE_BLOCKS || recipeBookGroup == RecipeBookGroup.BLAST_FURNACE_MISC) {
            this.m_41722966(RecipeBookGroup.BLAST_FURNACE_SEARCH, recipeCollection);
        } else if (recipeBookGroup == RecipeBookGroup.SMOKER_FOOD) {
            this.m_41722966(RecipeBookGroup.SMOKER_SEARCH, recipeCollection);
        } else if (recipeBookGroup == RecipeBookGroup.STONECUTTER) {
            this.m_41722966(RecipeBookGroup.STONECUTTER, recipeCollection);
        } else if (recipeBookGroup == RecipeBookGroup.CAMPFIRE) {
            this.m_41722966(RecipeBookGroup.CAMPFIRE, recipeCollection);
        } else {
            this.m_41722966(RecipeBookGroup.SEARCH, recipeCollection);
        }

        return recipeCollection;
    }

    private void m_41722966(RecipeBookGroup recipeBookGroup, RecipeCollection recipeCollection) {
        this.COLLECTIONS_BY_TAB.computeIfAbsent(recipeBookGroup, recipeBookGroupx -> Lists.newArrayList()).add(recipeCollection);
    }

    private static RecipeBookGroup getTab(Recipe<?> recipe) {
        RecipeType<?> recipeType = recipe.getRecipeType();
        if (recipeType == RecipeType.SMELTING) {
            if (recipe.getResult().getItem() instanceof FoodItem) {
                return RecipeBookGroup.FURNACE_FOOD;
            } else {
                return recipe.getResult().getItem() instanceof BlockItem ? RecipeBookGroup.FURNACE_BLOCKS : RecipeBookGroup.FURNACE_MISC;
            }
        } else if (recipeType == RecipeType.BLASTING) {
            return recipe.getResult().getItem() instanceof BlockItem ? RecipeBookGroup.BLAST_FURNACE_BLOCKS : RecipeBookGroup.BLAST_FURNACE_MISC;
        } else if (recipeType == RecipeType.SMOKING) {
            return RecipeBookGroup.SMOKER_FOOD;
        } else if (recipeType == RecipeType.STONECUTTER) {
            return RecipeBookGroup.STONECUTTER;
        } else if (recipeType == RecipeType.CAMPFIRE) {
            return RecipeBookGroup.CAMPFIRE;
        } else {
            ItemStack itemStack = recipe.getResult();
            CreativeModeTab creativeModeTab = itemStack.getItem().getCreativeModeTab();
            if (creativeModeTab == CreativeModeTab.BUILDING_BLOCKS) {
                return RecipeBookGroup.BUILDING_BLOCKS;
            } else if (creativeModeTab == CreativeModeTab.TOOLS || creativeModeTab == CreativeModeTab.COMBAT) {
                return RecipeBookGroup.EQUIPMENT;
            } else {
                return creativeModeTab == CreativeModeTab.REDSTONE ? RecipeBookGroup.REDSTONE : RecipeBookGroup.MISC;
            }
        }
    }

    public static List<RecipeBookGroup> getTabs(AbstractRecipeMenu<?> abstractRecipeMenu) {
        if (abstractRecipeMenu instanceof CraftingTableMenu || abstractRecipeMenu instanceof PlayerMenu) {
            return Lists.newArrayList(
                RecipeBookGroup.SEARCH, RecipeBookGroup.EQUIPMENT, RecipeBookGroup.BUILDING_BLOCKS, RecipeBookGroup.MISC, RecipeBookGroup.REDSTONE
            );
        } else if (abstractRecipeMenu instanceof C_55596534) {
            return Lists.newArrayList(
                RecipeBookGroup.FURNACE_SEARCH, RecipeBookGroup.FURNACE_FOOD, RecipeBookGroup.FURNACE_BLOCKS, RecipeBookGroup.FURNACE_MISC
            );
        } else if (abstractRecipeMenu instanceof C_15220194) {
            return Lists.newArrayList(RecipeBookGroup.BLAST_FURNACE_SEARCH, RecipeBookGroup.BLAST_FURNACE_BLOCKS, RecipeBookGroup.BLAST_FURNACE_MISC);
        } else {
            return abstractRecipeMenu instanceof C_85402711
                ? Lists.newArrayList(RecipeBookGroup.SMOKER_SEARCH, RecipeBookGroup.SMOKER_FOOD)
                : Lists.newArrayList();
        }
    }

    public List<RecipeCollection> getOrderedResults() {
        return this.COLLECTIONS;
    }

    public List<RecipeCollection> getResultsForGroup(RecipeBookGroup recipeBookGroup) {
        return this.COLLECTIONS_BY_TAB.getOrDefault(recipeBookGroup, Collections.emptyList());
    }
}

