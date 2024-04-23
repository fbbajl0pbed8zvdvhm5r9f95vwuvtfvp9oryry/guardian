package net.minecraft.world.item.crafting;

import java.util.Map;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.item.component.MapPostProcessing;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

public class MapExtendingRecipe extends ShapedRecipe {
    public MapExtendingRecipe(CraftingBookCategory category) {
        super(
            "",
            category,
            ShapedRecipePattern.of(Map.of('#', Ingredient.of(Items.PAPER), 'x', Ingredient.of(Items.FILLED_MAP)), "###", "#x#", "###"),
            new ItemStack(Items.MAP)
        );
    }

    /**
     * Used to check if a recipe matches current crafting inventory
     */
    @Override
    public boolean matches(CraftingContainer inv, Level level) {
        if (!super.matches(inv, level)) {
            return false;
        } else {
            ItemStack itemStack = findFilledMap(inv);
            if (itemStack.isEmpty()) {
                return false;
            } else {
                MapItemSavedData mapItemSavedData = MapItem.getSavedData(itemStack, level);
                if (mapItemSavedData == null) {
                    return false;
                } else {
                    return mapItemSavedData.isExplorationMap() ? false : mapItemSavedData.scale < 4;
                }
            }
        }
    }

    @Override
    public ItemStack assemble(CraftingContainer craftingContainer, HolderLookup.Provider registries) {
        ItemStack itemStack = findFilledMap(craftingContainer).copyWithCount(1);
        itemStack.set(DataComponents.MAP_POST_PROCESSING, MapPostProcessing.SCALE);
        return itemStack;
    }

    private static ItemStack findFilledMap(CraftingContainer container) {
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack itemStack = container.getItem(i);
            if (itemStack.is(Items.FILLED_MAP)) {
                return itemStack;
            }
        }

        return ItemStack.EMPTY;
    }

    /**
     * If true, this recipe does not appear in the recipe book and does not respect recipe unlocking (and the doLimitedCrafting gamerule)
     */
    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializer.MAP_EXTENDING;
    }
}

