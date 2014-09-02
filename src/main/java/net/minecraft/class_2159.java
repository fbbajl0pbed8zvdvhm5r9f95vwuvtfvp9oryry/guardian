package net.minecraft;

import net.minecraft.block.BannerPattern;
import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.recipe.RecipeType;
import net.minecraft.world.World;

class class_2159 implements RecipeType {
    private class_2159() {
    }

    @Override
    public boolean matches(CraftingInventory var1, World var2) {
        boolean var3 = false;

        for (int var4 = 0; var4 < var1.getInvSize(); var4++) {
            ItemStack var5 = var1.getInvStack(var4);
            if (var5 != null && var5.getItem() == Items.BANNER) {
                if (var3) {
                    return false;
                }

                if (BannerBlockEntity.getPatternCount(var5) >= 6) {
                    return false;
                }

                var3 = true;
            }
        }

        return !var3 ? false : this.method_8442(var1) != null;
    }

    @Override
    public ItemStack getResult(CraftingInventory var1) {
        ItemStack var2 = null;

        for (int var3 = 0; var3 < var1.getInvSize(); var3++) {
            ItemStack var4 = var1.getInvStack(var3);
            if (var4 != null && var4.getItem() == Items.BANNER) {
                var2 = var4.copy();
                var2.count = 1;
                break;
            }
        }

        BannerPattern var8 = this.method_8442(var1);
        if (var8 != null) {
            int var9 = 0;

            for (int var5 = 0; var5 < var1.getInvSize(); var5++) {
                ItemStack var6 = var1.getInvStack(var5);
                if (var6 != null && var6.getItem() == Items.DYE) {
                    var9 = var6.getData();
                    break;
                }
            }

            NbtCompound var10 = var2.getSubNbt("BlockEntityTag", true);
            NbtList var11 = null;
            if (var10.contains("Patterns", 9)) {
                var11 = var10.getList("Patterns", 10);
            } else {
                var11 = new NbtList();
                var10.put("Patterns", var11);
            }

            NbtCompound var7 = new NbtCompound();
            var7.putString("Pattern", var8.getId());
            var7.putInt("Color", var9);
            var11.add(var7);
        }

        return var2;
    }

    @Override
    public int getSize() {
        return 10;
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
            if (var4 != null && var4.getItem().isFood()) {
                var2[var3] = new ItemStack(var4.getItem().getRecipeRemainder());
            }
        }

        return var2;
    }

    private BannerPattern method_8442(CraftingInventory var1) {
        for (BannerPattern var5 : BannerPattern.values()) {
            if (var5.hasRecipeOrItem()) {
                boolean var6 = true;
                if (var5.hasRecipeItem()) {
                    boolean var7 = false;
                    boolean var8 = false;

                    for (int var9 = 0; var9 < var1.getInvSize() && var6; var9++) {
                        ItemStack var10 = var1.getInvStack(var9);
                        if (var10 != null && var10.getItem() != Items.BANNER) {
                            if (var10.getItem() == Items.DYE) {
                                if (var8) {
                                    var6 = false;
                                    break;
                                }

                                var8 = true;
                            } else {
                                if (var7 || !var10.equalsIgnoreNbt(var5.getRecipeItem())) {
                                    var6 = false;
                                    break;
                                }

                                var7 = true;
                            }
                        }
                    }

                    if (!var7) {
                        var6 = false;
                    }
                } else if (var1.getInvSize() == var5.getRecipeString().length * var5.getRecipeString()[0].length()) {
                    int var12 = -1;

                    for (int var13 = 0; var13 < var1.getInvSize() && var6; var13++) {
                        int var14 = var13 / 3;
                        int var15 = var13 % 3;
                        ItemStack var11 = var1.getInvStack(var13);
                        if (var11 != null && var11.getItem() != Items.BANNER) {
                            if (var11.getItem() != Items.DYE) {
                                var6 = false;
                                break;
                            }

                            if (var12 != -1 && var12 != var11.getData()) {
                                var6 = false;
                                break;
                            }

                            if (var5.getRecipeString()[var14].charAt(var15) == ' ') {
                                var6 = false;
                                break;
                            }

                            var12 = var11.getData();
                        } else if (var5.getRecipeString()[var14].charAt(var15) != ' ') {
                            var6 = false;
                            break;
                        }
                    }
                } else {
                    var6 = false;
                }

                if (var6) {
                    return var5;
                }
            }
        }

        return null;
    }
}

