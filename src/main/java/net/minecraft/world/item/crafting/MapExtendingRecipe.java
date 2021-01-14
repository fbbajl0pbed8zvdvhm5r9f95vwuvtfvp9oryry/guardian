package net.minecraft.world.item.crafting;

import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

public class MapExtendingRecipe extends ShapedRecipe {
    public MapExtendingRecipe(ResourceLocation id) {
        super(
            id,
            "",
            3,
            3,
            NonNullList.of(
                Ingredient.EMPTY,
                Ingredient.of(Items.PAPER),
                Ingredient.of(Items.PAPER),
                Ingredient.of(Items.PAPER),
                Ingredient.of(Items.PAPER),
                Ingredient.of(Items.FILLED_MAP),
                Ingredient.of(Items.PAPER),
                Ingredient.of(Items.PAPER),
                Ingredient.of(Items.PAPER),
                Ingredient.of(Items.PAPER)
            ),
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
        }

        ItemStack itemStack = ItemStack.EMPTY;

        for (int i = 0; i < inv.getContainerSize() && itemStack.isEmpty(); i++) {
            ItemStack itemStack2 = inv.getItem(i);
            if (itemStack2.getItem() == Items.FILLED_MAP) {
                itemStack = itemStack2;
            }
        }

        if (itemStack.isEmpty()) {
            return false;
        } else {
            MapItemSavedData mapItemSavedData = MapItem.getOrCreateSavedData(itemStack, level);
            if (mapItemSavedData == null) {
                return false;
            } else {
                return this.isExplorationMap(mapItemSavedData) ? false : mapItemSavedData.scale < 4;
            }
        }
    }

    private boolean isExplorationMap(MapItemSavedData mapItemSavedData) {
        if (mapItemSavedData.decorations != null) {
            for (MapDecoration mapDecoration : mapItemSavedData.decorations.values()) {
                if (mapDecoration.getType() == MapDecoration.Type.MANSION || mapDecoration.getType() == MapDecoration.Type.MONUMENT) {
                    return true;
                }
            }
        }

        return false;
    }

    /**
     * Returns an Item that is the result of this recipe
     */
    @Override
    public ItemStack assemble(CraftingContainer inv) {
        ItemStack itemStack = ItemStack.EMPTY;

        for (int i = 0; i < inv.getContainerSize() && itemStack.isEmpty(); i++) {
            ItemStack itemStack2 = inv.getItem(i);
            if (itemStack2.getItem() == Items.FILLED_MAP) {
                itemStack = itemStack2;
            }
        }

        itemStack = itemStack.copy();
        itemStack.setCount(1);
        itemStack.getOrCreateTag().putInt("map_scale_direction", 1);
        return itemStack;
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

