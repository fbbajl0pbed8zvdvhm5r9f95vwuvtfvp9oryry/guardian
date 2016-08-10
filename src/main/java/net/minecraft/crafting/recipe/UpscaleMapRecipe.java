package net.minecraft.crafting.recipe;

import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;
import net.minecraft.world.map.SavedMapData;

public class UpscaleMapRecipe extends ShapedRecipe {
    public UpscaleMapRecipe() {
        super(
            3,
            3,
            new ItemStack[]{
                new ItemStack(Items.PAPER),
                new ItemStack(Items.PAPER),
                new ItemStack(Items.PAPER),
                new ItemStack(Items.PAPER),
                new ItemStack(Items.FILLED_MAP, 1, 32767),
                new ItemStack(Items.PAPER),
                new ItemStack(Items.PAPER),
                new ItemStack(Items.PAPER),
                new ItemStack(Items.PAPER)
            },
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
        }

        SavedMapData savedMapData = Items.FILLED_MAP.getSavedMapData(itemStack, world);
        return savedMapData == null ? false : savedMapData.scale < 4;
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
}

