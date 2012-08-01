package net.minecraft.recipe;

import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;

public interface RecipeType {
    boolean method_3500(CraftingInventory craftingInventory);

    ItemStack getResult(CraftingInventory inventory);

    int getSize();

    ItemStack getOutput();
}

