package net.minecraft.crafting.recipe;

import net.minecraft.inventory.Inventory;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;
import net.minecraft.util.DefaultedList;
import net.minecraft.world.World;
import net.minecraft.world.map.MapDecoration;
import net.minecraft.world.map.SavedMapData;

public class UpscaleMapRecipe extends ShapedRecipe {
    public UpscaleMapRecipe(Identifier identifier) {
        super(
            identifier,
            "",
            3,
            3,
            DefaultedList.of(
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
            new ItemStack(Items.EMPTY_MAP)
        );
    }

    @Override
    public boolean matches(Inventory inventory, World world) {
        if (!super.matches(inventory, world)) {
            return false;
        }

        ItemStack itemStack = ItemStack.EMPTY;

        for (int i = 0; i < inventory.getSize() && itemStack.isEmpty(); i++) {
            ItemStack itemStack2 = inventory.getItem(i);
            if (itemStack2.getItem() == Items.FILLED_MAP) {
                itemStack = itemStack2;
            }
        }

        if (itemStack.isEmpty()) {
            return false;
        } else {
            SavedMapData savedMapData = FilledMapItem.getSavedMapData(itemStack, world);
            if (savedMapData == null) {
                return false;
            } else {
                return this.isExplorationMap(savedMapData) ? false : savedMapData.scale < 4;
            }
        }
    }

    private boolean isExplorationMap(SavedMapData savedMapData) {
        if (savedMapData.decorations != null) {
            for (MapDecoration mapDecoration : savedMapData.decorations.values()) {
                if (mapDecoration.getDecorationType() == MapDecoration.Type.MANSION || mapDecoration.getDecorationType() == MapDecoration.Type.MONUMENT) {
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public ItemStack getResult(Inventory inventory) {
        ItemStack itemStack = ItemStack.EMPTY;

        for (int i = 0; i < inventory.getSize() && itemStack.isEmpty(); i++) {
            ItemStack itemStack2 = inventory.getItem(i);
            if (itemStack2.getItem() == Items.FILLED_MAP) {
                itemStack = itemStack2;
            }
        }

        itemStack = itemStack.copy();
        itemStack.setSize(1);
        itemStack.getOrCreateNbt().putInt("map_scale_direction", 1);
        return itemStack;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializers.UPSCALE_MAP;
    }
}

