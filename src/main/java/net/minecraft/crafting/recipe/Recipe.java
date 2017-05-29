package net.minecraft.crafting.recipe;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DefaultedList;
import net.minecraft.world.World;

public interface Recipe {
    boolean matches(CraftingInventory craftingInventory, World world);

    ItemStack getResult(CraftingInventory craftingInventory);

    @Environment(EnvType.CLIENT)
    boolean fits(int i, int j);

    ItemStack getResult();

    DefaultedList<ItemStack> getRemainder(CraftingInventory craftingInventory);

    @Environment(EnvType.CLIENT)
    default DefaultedList<Ingredient> getIngredients() {
        return DefaultedList.ofNull();
    }

    default boolean isSpecial() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    default String getGroup() {
        return "";
    }
}

