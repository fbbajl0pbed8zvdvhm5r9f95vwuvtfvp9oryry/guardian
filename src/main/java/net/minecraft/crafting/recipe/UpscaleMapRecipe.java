package net.minecraft.crafting.recipe;

import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.DefaultedList;
import net.minecraft.world.World;
import net.minecraft.world.map.MapDecoration;
import net.minecraft.world.map.SavedMapData;

public class UpscaleMapRecipe extends ShapedRecipe {
    public UpscaleMapRecipe() {
        super(
            "",
            3,
            3,
            DefaultedList.of(
                Ingredient.EMPTY,
                Ingredient.of(new Item[]{Items.PAPER}),
                Ingredient.of(new Item[]{Items.PAPER}),
                Ingredient.of(new Item[]{Items.PAPER}),
                Ingredient.of(new Item[]{Items.PAPER}),
                Ingredient.of(Items.FILLED_MAP),
                Ingredient.of(new Item[]{Items.PAPER}),
                Ingredient.of(new Item[]{Items.PAPER}),
                Ingredient.of(new Item[]{Items.PAPER}),
                Ingredient.of(new Item[]{Items.PAPER})
            ),
            new ItemStack(Items.EMPTY_MAP)
        );
    }

    @Override
    public boolean matches(CraftingInventory craftingInventory, World world) {
        if (!super.matches(craftingInventory, world)) {
            return false;
        }

        ItemStack itemStack = ItemStack.EMPTY;

        for (int i = 0; i < craftingInventory.getSize() && itemStack.isEmpty(); i++) {
            ItemStack itemStack2 = craftingInventory.getItem(i);
            if (itemStack2.getItem() == Items.FILLED_MAP) {
                itemStack = itemStack2;
            }
        }

        if (itemStack.isEmpty()) {
            return false;
        } else {
            SavedMapData savedMapData = Items.FILLED_MAP.getSavedMapData(itemStack, world);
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
    public ItemStack getResult(CraftingInventory craftingInventory) {
        ItemStack itemStack = ItemStack.EMPTY;

        for (int i = 0; i < craftingInventory.getSize() && itemStack.isEmpty(); i++) {
            ItemStack itemStack2 = craftingInventory.getItem(i);
            if (itemStack2.getItem() == Items.FILLED_MAP) {
                itemStack = itemStack2;
            }
        }

        itemStack = itemStack.copy();
        itemStack.setSize(1);
        if (itemStack.getNbt() == null) {
            itemStack.setNbt(new NbtCompound());
        }

        itemStack.getNbt().putInt("map_scale_direction", 1);
        return itemStack;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }
}

