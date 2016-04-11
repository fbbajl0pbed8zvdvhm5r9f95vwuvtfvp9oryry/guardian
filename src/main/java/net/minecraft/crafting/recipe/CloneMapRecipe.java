package net.minecraft.crafting.recipe;

import javax.annotation.Nullable;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.World;

public class CloneMapRecipe implements Recipe {
    @Override
    public boolean matches(CraftingInventory craftingInventory, World world) {
        int i = 0;
        ItemStack itemStack = null;

        for (int j = 0; j < craftingInventory.getSize(); j++) {
            ItemStack itemStack2 = craftingInventory.getItem(j);
            if (itemStack2 != null) {
                if (itemStack2.getItem() == Items.FILLED_MAP) {
                    if (itemStack != null) {
                        return false;
                    }

                    itemStack = itemStack2;
                } else {
                    if (itemStack2.getItem() != Items.EMPTY_MAP) {
                        return false;
                    }

                    i++;
                }
            }
        }

        return itemStack != null && i > 0;
    }

    @Nullable
    @Override
    public ItemStack getResult(CraftingInventory craftingInventory) {
        int i = 0;
        ItemStack itemStack = null;

        for (int j = 0; j < craftingInventory.getSize(); j++) {
            ItemStack itemStack2 = craftingInventory.getItem(j);
            if (itemStack2 != null) {
                if (itemStack2.getItem() == Items.FILLED_MAP) {
                    if (itemStack != null) {
                        return null;
                    }

                    itemStack = itemStack2;
                } else {
                    if (itemStack2.getItem() != Items.EMPTY_MAP) {
                        return null;
                    }

                    i++;
                }
            }
        }

        if (itemStack != null && i >= 1) {
            ItemStack itemStack3 = new ItemStack(Items.FILLED_MAP, i + 1, itemStack.getMetadata());
            if (itemStack.hasCustomHoverName()) {
                itemStack3.setHoverName(itemStack.getHoverName());
            }

            return itemStack3;
        } else {
            return null;
        }
    }

    @Override
    public int size() {
        return 9;
    }

    @Nullable
    @Override
    public ItemStack getResult() {
        return null;
    }

    @Override
    public ItemStack[] getRemainder(CraftingInventory craftingInventory) {
        ItemStack[] itemStacks = new ItemStack[craftingInventory.getSize()];

        for (int i = 0; i < itemStacks.length; i++) {
            ItemStack itemStack = craftingInventory.getItem(i);
            if (itemStack != null && itemStack.getItem().hasRecipeRemainder()) {
                itemStacks[i] = new ItemStack(itemStack.getItem().getRecipeRemainder());
            }
        }

        return itemStacks;
    }
}

