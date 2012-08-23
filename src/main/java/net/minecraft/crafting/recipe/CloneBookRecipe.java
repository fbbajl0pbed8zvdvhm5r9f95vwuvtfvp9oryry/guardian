package net.minecraft.crafting.recipe;

import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class CloneBookRecipe implements Recipe {
    @Override
    public boolean matches(CraftingInventory var1) {
        int var2 = 0;
        ItemStack var3 = null;

        for (int var4 = 0; var4 < var1.getSize(); var4++) {
            ItemStack var5 = var1.getItem(var4);
            if (var5 != null) {
                if (var5.id == Item.FILLED_MAP.id) {
                    if (var3 != null) {
                        return false;
                    }

                    var3 = var5;
                } else {
                    if (var5.id != Item.EMPTY_MAP.id) {
                        return false;
                    }

                    var2++;
                }
            }
        }

        return var3 != null && var2 > 0;
    }

    @Override
    public ItemStack getResult(CraftingInventory var1) {
        int var2 = 0;
        ItemStack var3 = null;

        for (int var4 = 0; var4 < var1.getSize(); var4++) {
            ItemStack var5 = var1.getItem(var4);
            if (var5 != null) {
                if (var5.id == Item.FILLED_MAP.id) {
                    if (var3 != null) {
                        return null;
                    }

                    var3 = var5;
                } else {
                    if (var5.id != Item.EMPTY_MAP.id) {
                        return null;
                    }

                    var2++;
                }
            }
        }

        return var3 != null && var2 >= 1 ? new ItemStack(Item.FILLED_MAP, var2 + 1, var3.getMetadata()) : null;
    }

    @Override
    public int size() {
        return 9;
    }

    @Override
    public ItemStack getResult() {
        return null;
    }
}

