package net.minecraft.world.item.crafting;

import java.util.Iterator;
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
    public MapExtendingRecipe(ResourceLocation resourceLocation) {
        super(resourceLocation, "", 3, 3, NonNullList.of(Ingredient.EMPTY, Ingredient.of(Items.PAPER), Ingredient.of(Items.PAPER), Ingredient.of(Items.PAPER), Ingredient.of(Items.PAPER), Ingredient.of(Items.FILLED_MAP), Ingredient.of(Items.PAPER), Ingredient.of(Items.PAPER), Ingredient.of(Items.PAPER), Ingredient.of(Items.PAPER)), new ItemStack(Items.MAP));
    }

    public boolean matches(CraftingContainer craftingContainer, Level level) {
        if (!super.matches(craftingContainer, level)) {
            return false;
        } else {
            ItemStack itemStack = ItemStack.EMPTY;

            for(int i = 0; i < craftingContainer.getContainerSize() && itemStack.isEmpty(); ++i) {
                ItemStack itemStack2 = craftingContainer.getItem(i);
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
                } else if (this.isExplorationMap(mapItemSavedData)) {
                    return false;
                } else {
                    return mapItemSavedData.scale < 4;
                }
            }
        }
    }

    private boolean isExplorationMap(MapItemSavedData mapItemSavedData) {
        if (mapItemSavedData.decorations != null) {
            Iterator var2 = mapItemSavedData.decorations.values().iterator();

            while(var2.hasNext()) {
                MapDecoration mapDecoration = (MapDecoration)var2.next();
                if (mapDecoration.getType() == MapDecoration.Type.MANSION || mapDecoration.getType() == MapDecoration.Type.MONUMENT) {
                    return true;
                }
            }
        }

        return false;
    }

    public ItemStack assemble(CraftingContainer craftingContainer) {
        ItemStack itemStack = ItemStack.EMPTY;

        for(int i = 0; i < craftingContainer.getContainerSize() && itemStack.isEmpty(); ++i) {
            ItemStack itemStack2 = craftingContainer.getItem(i);
            if (itemStack2.getItem() == Items.FILLED_MAP) {
                itemStack = itemStack2;
            }
        }

        itemStack = itemStack.copy();
        itemStack.setCount(1);
        itemStack.getOrCreateTag().putInt("map_scale_direction", 1);
        return itemStack;
    }

    public boolean isSpecial() {
        return true;
    }

    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializer.MAP_EXTENDING;
    }
}

