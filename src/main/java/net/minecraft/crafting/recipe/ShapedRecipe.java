package net.minecraft.crafting.recipe;

import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

public class ShapedRecipe implements Recipe {
    private final int width;
    private final int height;
    private final ItemStack[] ingredients;
    private final ItemStack result;
    private boolean copyNbt;

    public ShapedRecipe(int var1, int var2, ItemStack[] var3, ItemStack var4) {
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
    public ItemStack[] getRemainder(CraftingInventory var1) {
        ItemStack[] var2 = new ItemStack[var1.getSize()];

        for (int var3 = 0; var3 < var2.length; var3++) {
            ItemStack var4 = var1.getItem(var3);
            if (var4 != null && var4.getItem().hasRecipeRemainder()) {
                var2[var3] = new ItemStack(var4.getItem().getRecipeRemainder());
            }
        }

        return var2;
    }

    @Override
    public boolean matches(CraftingInventory var1, World var2) {
        for (int var3 = 0; var3 <= 3 - this.width; var3++) {
            for (int var4 = 0; var4 <= 3 - this.height; var4++) {
                if (this.matches(var1, var3, var4, true)) {
                    return true;
                }

                if (this.matches(var1, var3, var4, false)) {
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

                    if (var9.getItem() != var10.getItem()) {
                        return false;
                    }

                    if (var9.getMetadata() != 32767 && var9.getMetadata() != var10.getMetadata()) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    @Override
    public ItemStack getResult(CraftingInventory var1) {
        ItemStack var2 = this.getResult().copy();
        if (this.copyNbt) {
            for (int var3 = 0; var3 < var1.getSize(); var3++) {
                ItemStack var4 = var1.getItem(var3);
                if (var4 != null && var4.hasNbt()) {
                    var2.setNbt((NbtCompound)var4.getNbt().copy());
                }
            }
        }

        return var2;
    }

    @Override
    public int size() {
        return this.width * this.height;
    }

    public ShapedRecipe setCopyNbt() {
        this.copyNbt = true;
        return this;
    }
}

