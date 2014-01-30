package net.minecraft.crafting.recipe;

import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public interface Recipe {
    boolean matches(CraftingInventory craftingInventory, World world);

    ItemStack getResult(CraftingInventory craftingInventory);

    int size();

    ItemStack getResult();

    ItemStack[] getRemainder(CraftingInventory craftingInventory);
}

