package net.minecraft.crafting.recipe;

import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;

public class ShapedRecipe implements Recipe {
    private int width;
    private int height;
    private ItemStack[] ingredients;
    private ItemStack result;
    public final int resultItem;

    public ShapedRecipe(int var1, int var2, ItemStack[] var3, ItemStack var4) {
        this.resultItem = var4.id;
        this.width = var1;
        this.height = var2;
        this.ingredients = var3;
        this.result = var4;
    }

    @Override
    public ItemStack getResult() {
        return this.result;
    }

    @Override
    public boolean matches(CraftingInventory var1) {
        for (int var2 = 0; var2 <= 3 - this.width; var2++) {
            for (int var3 = 0; var3 <= 3 - this.height; var3++) {
                if (this.matches(var1, var2, var3, true)) {
                    return true;
                }

                if (this.matches(var1, var2, var3, false)) {
                    return true;
                }
            }
        }

        return false;
    }

    private boolean matches(CraftingInventory var1, int var2, int var3, boolean var4) {
        for (int var5 = 0; var5 < 3; var5++) {
            for (int var6 = 0; var6 < 3; var6++) {
                int var7 = var5 - var2;
                int var8 = var6 - var3;
                ItemStack var9 = null;
                if (var7 >= 0 && var8 >= 0 && var7 < this.width && var8 < this.height) {
                    if (var4) {
                        var9 = this.ingredients[this.width - var7 - 1 + var8 * this.width];
                    } else {
                        var9 = this.ingredients[var7 + var8 * this.width];
                    }
                }

                ItemStack var10 = var1.getItem(var5, var6);
                if (var10 != null || var9 != null) {
                    if (var10 == null && var9 != null || var10 != null && var9 == null) {
                        return false;
                    }

                    if (var9.id != var10.id) {
                        return false;
                    }

                    if (var9.getMetadata() != -1 && var9.getMetadata() != var10.getMetadata()) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    @Override
    public ItemStack getResult(CraftingInventory var1) {
        return new ItemStack(this.result.id, this.result.size, this.result.getMetadata());
    }

    @Override
    public int size() {
        return this.width * this.height;
    }
}

