package net.minecraft.crafting.recipe;

import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class CloneBookRecipe implements Recipe {
    @Override
    public boolean matches(CraftingInventory var1, World var2) {
        int var3 = 0;
        ItemStack var4 = null;

        for (int var5 = 0; var5 < var1.getSize(); var5++) {
            ItemStack var6 = var1.getItem(var5);
            if (var6 != null) {
                if (var6.id == Item.FILLED_MAP.id) {
                    if (var4 != null) {
                        return false;
                    }

                    var4 = var6;
                } else {
                    if (var6.id != Item.EMPTY_MAP.id) {
                        return false;
                    }

                    var3++;
                }
            }
        }

        return var4 != null && var3 > 0;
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

        if (var3 != null && var2 >= 1) {
            ItemStack var6 = new ItemStack(Item.FILLED_MAP, var2 + 1, var3.getMetadata());
            if (var3.hasCustomHoverName()) {
                var6.setName(var3.getHoverName());
            }

            return var6;
        } else {
            return null;
        }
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

