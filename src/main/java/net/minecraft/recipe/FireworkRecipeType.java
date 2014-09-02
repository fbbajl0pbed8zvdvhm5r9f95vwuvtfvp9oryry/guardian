package net.minecraft.recipe;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.DyeItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.world.World;

public class FireworkRecipeType implements RecipeType {
    private ItemStack ingredient;

    @Override
    public boolean matches(CraftingInventory var1, World var2) {
        this.ingredient = null;
        int var3 = 0;
        int var4 = 0;
        int var5 = 0;
        int var6 = 0;
        int var7 = 0;
        int var8 = 0;

        for (int var9 = 0; var9 < var1.getInvSize(); var9++) {
            ItemStack var10 = var1.getInvStack(var9);
            if (var10 != null) {
                if (var10.getItem() == Items.GUNPOWDER) {
                    var4++;
                } else if (var10.getItem() == Items.FIREWORK_CHARGE) {
                    var6++;
                } else if (var10.getItem() == Items.DYE) {
                    var5++;
                } else if (var10.getItem() == Items.PAPER) {
                    var3++;
                } else if (var10.getItem() == Items.GLOWSTONE_DUST) {
                    var7++;
                } else if (var10.getItem() == Items.DIAMOND) {
                    var7++;
                } else if (var10.getItem() == Items.FIRE_CHARGE) {
                    var8++;
                } else if (var10.getItem() == Items.FEATHER) {
                    var8++;
                } else if (var10.getItem() == Items.GOLD_NUGGET) {
                    var8++;
                } else {
                    if (var10.getItem() != Items.SKULL) {
                        return false;
                    }

                    var8++;
                }
            }
        }

        var7 += var5 + var8;
        if (var4 > 3 || var3 > 1) {
            return false;
        }

        if (var4 >= 1 && var3 == 1 && var7 == 0) {
            this.ingredient = new ItemStack(Items.FIREWORKS);
            if (var6 > 0) {
                NbtCompound var18 = new NbtCompound();
                NbtCompound var22 = new NbtCompound();
                NbtList var26 = new NbtList();

                for (int var27 = 0; var27 < var1.getInvSize(); var27++) {
                    ItemStack var29 = var1.getInvStack(var27);
                    if (var29 != null && var29.getItem() == Items.FIREWORK_CHARGE && var29.hasNbt() && var29.getNbt().contains("Explosion", 10)) {
                        var26.add(var29.getNbt().getCompound("Explosion"));
                    }
                }

                var22.put("Explosions", var26);
                var22.putByte("Flight", (byte)var4);
                var18.put("Fireworks", var22);
                this.ingredient.setNbt(var18);
            }

            return true;
        } else if (var4 == 1 && var3 == 0 && var6 == 0 && var5 > 0 && var8 <= 1) {
            this.ingredient = new ItemStack(Items.FIREWORK_CHARGE);
            NbtCompound var17 = new NbtCompound();
            NbtCompound var21 = new NbtCompound();
            byte var25 = 0;
            ArrayList var12 = Lists.newArrayList();

            for (int var13 = 0; var13 < var1.getInvSize(); var13++) {
                ItemStack var14 = var1.getInvStack(var13);
                if (var14 != null) {
                    if (var14.getItem() == Items.DYE) {
                        var12.add(DyeItem.COLORS[var14.getData() & 15]);
                    } else if (var14.getItem() == Items.GLOWSTONE_DUST) {
                        var21.putBoolean("Flicker", true);
                    } else if (var14.getItem() == Items.DIAMOND) {
                        var21.putBoolean("Trail", true);
                    } else if (var14.getItem() == Items.FIRE_CHARGE) {
                        var25 = 1;
                    } else if (var14.getItem() == Items.FEATHER) {
                        var25 = 4;
                    } else if (var14.getItem() == Items.GOLD_NUGGET) {
                        var25 = 2;
                    } else if (var14.getItem() == Items.SKULL) {
                        var25 = 3;
                    }
                }
            }

            int[] var28 = new int[var12.size()];

            for (int var30 = 0; var30 < var28.length; var30++) {
                var28[var30] = (Integer)var12.get(var30);
            }

            var21.putIntArray("Colors", var28);
            var21.putByte("Type", var25);
            var17.put("Explosion", var21);
            this.ingredient.setNbt(var17);
            return true;
        } else if (var4 == 0 && var3 == 0 && var6 == 1 && var5 > 0 && var5 == var7) {
            ArrayList var16 = Lists.newArrayList();

            for (int var19 = 0; var19 < var1.getInvSize(); var19++) {
                ItemStack var11 = var1.getInvStack(var19);
                if (var11 != null) {
                    if (var11.getItem() == Items.DYE) {
                        var16.add(DyeItem.COLORS[var11.getData() & 15]);
                    } else if (var11.getItem() == Items.FIREWORK_CHARGE) {
                        this.ingredient = var11.copy();
                        this.ingredient.count = 1;
                    }
                }
            }

            int[] var20 = new int[var16.size()];

            for (int var23 = 0; var23 < var20.length; var23++) {
                var20[var23] = (Integer)var16.get(var23);
            }

            if (this.ingredient != null && this.ingredient.hasNbt()) {
                NbtCompound var24 = this.ingredient.getNbt().getCompound("Explosion");
                if (var24 == null) {
                    return false;
                }

                var24.putIntArray("FadeColors", var20);
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    @Override
    public ItemStack getResult(CraftingInventory var1) {
        return this.ingredient.copy();
    }

    @Override
    public int getSize() {
        return 10;
    }

    @Override
    public ItemStack getOutput() {
        return this.ingredient;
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
}

