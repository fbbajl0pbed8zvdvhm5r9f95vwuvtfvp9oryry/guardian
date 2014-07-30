package net.minecraft.crafting.recipe;

import net.minecraft.block.entity.BannerBlockEntity;
import net.minecraft.block.entity.BannerBlockEntity__Pattern;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.world.World;

class BannerRecipes__AddPattern implements Recipe {
    private BannerRecipes__AddPattern() {
    }

    @Override
    public boolean matches(CraftingInventory var1, World var2) {
        boolean var3 = false;

        for (int var4 = 0; var4 < var1.getSize(); var4++) {
            ItemStack var5 = var1.getItem(var4);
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

        return !var3 ? false : this.getPattern(var1) != null;
    }

    @Override
    public ItemStack getResult(CraftingInventory var1) {
        ItemStack var2 = null;

        for (int var3 = 0; var3 < var1.getSize(); var3++) {
            ItemStack var4 = var1.getItem(var3);
            if (var4 != null && var4.getItem() == Items.BANNER) {
                var2 = var4.copy();
                var2.size = 1;
                break;
            }
        }

        BannerBlockEntity__Pattern var8 = this.getPattern(var1);
        if (var8 != null) {
            int var9 = 0;

            for (int var5 = 0; var5 < var1.getSize(); var5++) {
                ItemStack var6 = var1.getItem(var5);
                if (var6 != null && var6.getItem() == Items.DYE) {
                    var9 = var6.getMetadata();
                    break;
                }
            }

            NbtCompound var10 = var2.getNbt("BlockEntityTag", true);
            NbtList var11 = null;
            if (var10.contains("Patterns", 9)) {
                var11 = var10.getList("Patterns", 10);
            } else {
                var11 = new NbtList();
                var10.put("Patterns", var11);
            }

            NbtCompound var7 = new NbtCompound();
            var7.putString("Pattern", var8.getHash());
            var7.putInt("Color", var9);
            var11.addElement(var7);
        }

        return var2;
    }

    @Override
    public int size() {
        return 10;
    }

    @Override
    public ItemStack getResult() {
        return null;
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

    private BannerBlockEntity__Pattern getPattern(CraftingInventory var1) {
        for (BannerBlockEntity__Pattern var5 : BannerBlockEntity__Pattern.values()) {
            if (var5.hasPattern()) {
                boolean var6 = true;
                if (var5.hasItem()) {
                    boolean var7 = false;
                    boolean var8 = false;

                    for (int var9 = 0; var9 < var1.getSize() && var6; var9++) {
                        ItemStack var10 = var1.getItem(var9);
                        if (var10 != null && var10.getItem() != Items.BANNER) {
                            if (var10.getItem() == Items.DYE) {
                                if (var8) {
                                    var6 = false;
                                    break;
                                }

                                var8 = true;
                            } else {
                                if (var7 || !var10.matchesItem(var5.getItem())) {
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
                } else if (var1.getSize() == var5.getPatterns().length * var5.getPatterns()[0].length()) {
                    int var12 = -1;

                    for (int var13 = 0; var13 < var1.getSize() && var6; var13++) {
                        int var14 = var13 / 3;
                        int var15 = var13 % 3;
                        ItemStack var11 = var1.getItem(var13);
                        if (var11 != null && var11.getItem() != Items.BANNER) {
                            if (var11.getItem() != Items.DYE) {
                                var6 = false;
                                break;
                            }

                            if (var12 != -1 && var12 != var11.getMetadata()) {
                                var6 = false;
                                break;
                            }

                            if (var5.getPatterns()[var14].charAt(var15) == ' ') {
                                var6 = false;
                                break;
                            }

                            var12 = var11.getMetadata();
                        } else if (var5.getPatterns()[var14].charAt(var15) != ' ') {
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

