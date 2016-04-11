package net.minecraft.crafting.recipe;

import javax.annotation.Nullable;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public interface Recipe {
    boolean matches(CraftingInventory craftingInventory, World world);

    @Nullable
    ItemStack getResult(CraftingInventory craftingInventory);

    int size();

    @Nullable
    ItemStack getResult();

    ItemStack[] getRemainder(CraftingInventory craftingInventory);
}

