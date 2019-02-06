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
import net.minecraft.unmapped.C_3882954;
import net.minecraft.unmapped.C_8710623;
import net.minecraft.unmapped.C_9208451;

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
            this.m_7647646(RecipeBookGroup.FURNACE_SEARCH, recipeCollection);
        } else if (recipeBookGroup == RecipeBookGroup.f_1399794 || recipeBookGroup == RecipeBookGroup.f_8326630) {
            this.m_7647646(RecipeBookGroup.f_3855748, recipeCollection);
        } else if (recipeBookGroup == RecipeBookGroup.f_7171159) {
            this.m_7647646(RecipeBookGroup.f_3179933, recipeCollection);
        } else if (recipeBookGroup == RecipeBookGroup.f_4974657) {
            this.m_7647646(RecipeBookGroup.f_4974657, recipeCollection);
        } else if (recipeBookGroup == RecipeBookGroup.f_8195303) {
            this.m_7647646(RecipeBookGroup.f_8195303, recipeCollection);
        } else {
            this.m_7647646(RecipeBookGroup.SEARCH, recipeCollection);
        }

        return recipeCollection;
    }

    private void m_7647646(RecipeBookGroup recipeBookGroup, RecipeCollection recipeCollection) {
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
            return recipe.getResult().getItem() instanceof BlockItem ? RecipeBookGroup.f_1399794 : RecipeBookGroup.f_8326630;
        } else if (recipeType == RecipeType.SMOKING) {
            return RecipeBookGroup.f_7171159;
        } else if (recipeType == RecipeType.STONECUTTER) {
            return RecipeBookGroup.f_4974657;
        } else if (recipeType == RecipeType.CAMPFIRE) {
            return RecipeBookGroup.f_8195303;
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
        } else if (abstractRecipeMenu instanceof C_9208451) {
            return Lists.newArrayList(
                RecipeBookGroup.FURNACE_SEARCH, RecipeBookGroup.FURNACE_FOOD, RecipeBookGroup.FURNACE_BLOCKS, RecipeBookGroup.FURNACE_MISC
            );
        } else if (abstractRecipeMenu instanceof C_8710623) {
            return Lists.newArrayList(RecipeBookGroup.f_3855748, RecipeBookGroup.f_1399794, RecipeBookGroup.f_8326630);
        } else {
            return abstractRecipeMenu instanceof C_3882954 ? Lists.newArrayList(RecipeBookGroup.f_3179933, RecipeBookGroup.f_7171159) : Lists.newArrayList();
        }
    }

    public List<RecipeCollection> getOrderedResults() {
        return this.COLLECTIONS;
    }

    public List<RecipeCollection> getResultsForGroup(RecipeBookGroup recipeBookGroup) {
        return this.COLLECTIONS_BY_TAB.getOrDefault(recipeBookGroup, Collections.emptyList());
    }
}

