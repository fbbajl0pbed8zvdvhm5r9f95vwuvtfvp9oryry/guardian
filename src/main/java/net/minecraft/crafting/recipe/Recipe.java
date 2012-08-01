package net.minecraft.crafting.recipe;

import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;

public interface Recipe {
    boolean matches(CraftingInventory craftingInventory);

    ItemStack getResult(CraftingInventory craftingInventory);

    int size();

    ItemStack getResult();
}

