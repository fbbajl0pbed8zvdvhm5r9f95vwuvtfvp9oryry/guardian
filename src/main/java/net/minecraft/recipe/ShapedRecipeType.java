package net.minecraft.recipe;

import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.world.World;

public class ShapedRecipeType implements RecipeType {
    private int width;
    private int height;
    private ItemStack[] ingredients;
    private ItemStack result;
    public final int field_4437;
    private boolean copyIngredientsNbt = false;

    public ShapedRecipeType(int var1, int var2, ItemStack[] var3, ItemStack var4) {
        this.field_4437 = var4.id;
        this.width = var1;
        this.height = var2;
        this.ingredients = var3;
        this.result = var4;
    }

    @Override
    public ItemStack getOutput() {
        return this.result;
    }

    @Override
    public boolean matches(CraftingInventory var1, World var2) {
        for (int var3 = 0; var3 <= 3 - this.width; var3++) {
            for (int var4 = 0; var4 <= 3 - this.height; var4++) {
                if (this.method_3503(var1, var3, var4, true)) {
                    return true;
                }

                if (this.method_3503(var1, var3, var4, false)) {
                    return true;
                }
            }
        }

        return false;
    }

    private boolean method_3503(CraftingInventory var1, int var2, int var3, boolean var4) {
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

                ItemStack var10 = var1.getStackAt(var5, var6);
                if (var10 != null || var9 != null) {
                    if (var10 == null && var9 != null || var10 != null && var9 == null) {
                        return false;
                    }

                    if (var9.id != var10.id) {
                        return false;
                    }

                    if (var9.getData() != 32767 && var9.getData() != var10.getData()) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    @Override
    public ItemStack getResult(CraftingInventory var1) {
        ItemStack var2 = this.getOutput().copy();
        if (this.copyIngredientsNbt) {
            for (int var3 = 0; var3 < var1.getInvSize(); var3++) {
                ItemStack var4 = var1.getInvStack(var3);
                if (var4 != null && var4.hasNbt()) {
                    var2.setNbt((NbtCompound)var4.nbt.copy());
                }
            }
        }

        return var2;
    }

    @Override
    public int getSize() {
        return this.width * this.height;
    }

    public ShapedRecipeType method_4641() {
        this.copyIngredientsNbt = true;
        return this;
    }
}

