package net.minecraft;

import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.recipe.RecipeType;
import net.minecraft.world.World;

class class_2160 implements RecipeType {
    private class_2160() {
    }

    @Override
    public boolean matches(CraftingInventory var1, World var2) {
        ItemStack var3 = null;
        ItemStack var4 = null;

        for (int var5 = 0; var5 < var1.getInvSize(); var5++) {
            ItemStack var6 = var1.getInvStack(var5);
            if (var6 != null) {
                if (var6.getItem() != Items.BANNER) {
                    return false;
                }

                if (var3 != null && var4 != null) {
                    return false;
                }

                int var7 = BannerBlockEntity.getBase(var6);
                boolean var8 = BannerBlockEntity.getPatternCount(var6) > 0;
                if (var3 != null) {
                    if (var8) {
                        return false;
                    }

                    if (var7 != BannerBlockEntity.getBase(var3)) {
                        return false;
                    }

                    var4 = var6;
                } else if (var4 != null) {
                    if (!var8) {
                        return false;
                    }

                    if (var7 != BannerBlockEntity.getBase(var4)) {
                        return false;
                    }

                    var3 = var6;
                } else if (var8) {
                    var3 = var6;
                } else {
                    var4 = var6;
                }
            }
        }

        return var3 != null && var4 != null;
    }

    @Override
    public ItemStack getResult(CraftingInventory var1) {
        for (int var2 = 0; var2 < var1.getInvSize(); var2++) {
            ItemStack var3 = var1.getInvStack(var2);
            if (var3 != null && BannerBlockEntity.getPatternCount(var3) > 0) {
                ItemStack var4 = var3.copy();
                var4.count = 1;
                return var4;
            }
        }

        return null;
    }

    @Override
    public int getSize() {
        return 2;
    }

    @Override
    public ItemStack getOutput() {
        return null;
    }

    @Override
    public ItemStack[] getRemainders(CraftingInventory var1) {
        ItemStack[] var2 = new ItemStack[var1.getInvSize()];

        for (int var3 = 0; var3 < var2.length; var3++) {
            ItemStack var4 = var1.getInvStack(var3);
            if (var4 != null) {
                if (var4.getItem().isFood()) {
                    var2[var3] = new ItemStack(var4.getItem().getRecipeRemainder());
                } else if (var4.hasNbt() && BannerBlockEntity.getPatternCount(var4) > 0) {
                    var2[var3] = var4.copy();
                    var2[var3].count = 1;
                }
            }
        }

        return var2;
    }
}

