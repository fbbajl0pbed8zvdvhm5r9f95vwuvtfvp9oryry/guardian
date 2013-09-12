package net.minecraft.crafting.recipe;

import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

public class CloneBookRecipe implements Recipe {
    @Override
    public boolean matches(CraftingInventory var1, World var2) {
        int var3 = 0;
        ItemStack var4 = null;

        for (int var5 = 0; var5 < var1.getSize(); var5++) {
            ItemStack var6 = var1.getItem(var5);
            if (var6 != null) {
                if (var6.getItem() == Items.WRITTEN_BOOK) {
                    if (var4 != null) {
                        return false;
                    }

                    var4 = var6;
                } else {
                    if (var6.getItem() != Items.WRITABLE_BOOK) {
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
                if (var5.getItem() == Items.WRITTEN_BOOK) {
                    if (var3 != null) {
                        return null;
                    }

                    var3 = var5;
                } else {
                    if (var5.getItem() != Items.WRITABLE_BOOK) {
                        return null;
                    }

                    var2++;
                }
            }
        }

        if (var3 != null && var2 >= 1) {
            ItemStack var6 = new ItemStack(Items.WRITTEN_BOOK, var2 + 1);
            var6.setNbt((NbtCompound)var3.getNbt().copy());
            if (var3.hasCustomHoverName()) {
                var6.setHoverName(var3.getHoverName());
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

