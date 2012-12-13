package net.minecraft.crafting.recipe;

import java.util.ArrayList;
import net.minecraft.inventory.CraftingInventory;
import net.minecraft.item.DyeItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.world.World;

public class FireworksRecipe implements Recipe {
    private ItemStack result;

    @Override
    public boolean matches(CraftingInventory var1, World var2) {
        this.result = null;
        int var3 = 0;
        int var4 = 0;
        int var5 = 0;
        int var6 = 0;
        int var7 = 0;
        int var8 = 0;

        for (int var9 = 0; var9 < var1.getSize(); var9++) {
            ItemStack var10 = var1.getItem(var9);
            if (var10 != null) {
                if (var10.id == Item.GUNPOWDER.id) {
                    var4++;
                } else if (var10.id == Item.FIREWORKS_CHARGE.id) {
                    var6++;
                } else if (var10.id == Item.DYE.id) {
                    var5++;
                } else if (var10.id == Item.PAPER.id) {
                    var3++;
                } else if (var10.id == Item.GLOWSTONE_DUST.id) {
                    var7++;
                } else if (var10.id == Item.DIAMOND.id) {
                    var7++;
                } else if (var10.id == Item.FIRE_CHARGE.id) {
                    var8++;
                } else if (var10.id == Item.FEATHER.id) {
                    var8++;
                } else if (var10.id == Item.GOLD_NUGGET.id) {
                    var8++;
                } else {
                    if (var10.id != Item.SKULL.id) {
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
            this.result = new ItemStack(Item.FIREWORKS);
            if (var6 > 0) {
                NbtCompound var18 = new NbtCompound();
                NbtCompound var22 = new NbtCompound("Fireworks");
                NbtList var26 = new NbtList("Explosions");

                for (int var27 = 0; var27 < var1.getSize(); var27++) {
                    ItemStack var29 = var1.getItem(var27);
                    if (var29 != null && var29.id == Item.FIREWORKS_CHARGE.id && var29.hasNbt() && var29.getNbt().contains("Explosion")) {
                        var26.addElement(var29.getNbt().getCompound("Explosion"));
                    }
                }

                var22.put("Explosions", var26);
                var22.putByte("Flight", (byte)var4);
                var18.put("Fireworks", var22);
                this.result.setNbt(var18);
            }

            return true;
        } else if (var4 == 1 && var3 == 0 && var6 == 0 && var5 > 0 && var8 <= 1) {
            this.result = new ItemStack(Item.FIREWORKS_CHARGE);
            NbtCompound var17 = new NbtCompound();
            NbtCompound var21 = new NbtCompound("Explosion");
            byte var25 = 0;
            ArrayList var12 = new ArrayList();

            for (int var13 = 0; var13 < var1.getSize(); var13++) {
                ItemStack var14 = var1.getItem(var13);
                if (var14 != null) {
                    if (var14.id == Item.DYE.id) {
                        var12.add(DyeItem.COLORS[var14.getMetadata()]);
                    } else if (var14.id == Item.GLOWSTONE_DUST.id) {
                        var21.putBoolean("Flicker", true);
                    } else if (var14.id == Item.DIAMOND.id) {
                        var21.putBoolean("Trail", true);
                    } else if (var14.id == Item.FIRE_CHARGE.id) {
                        var25 = 1;
                    } else if (var14.id == Item.FEATHER.id) {
                        var25 = 4;
                    } else if (var14.id == Item.GOLD_NUGGET.id) {
                        var25 = 2;
                    } else if (var14.id == Item.SKULL.id) {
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
            this.result.setNbt(var17);
            return true;
        } else if (var4 == 0 && var3 == 0 && var6 == 1 && var5 > 0 && var5 == var7) {
            ArrayList var16 = new ArrayList();

            for (int var19 = 0; var19 < var1.getSize(); var19++) {
                ItemStack var11 = var1.getItem(var19);
                if (var11 != null) {
                    if (var11.id == Item.DYE.id) {
                        var16.add(DyeItem.COLORS[var11.getMetadata()]);
                    } else if (var11.id == Item.FIREWORKS_CHARGE.id) {
                        this.result = var11.copy();
                        this.result.size = 1;
                    }
                }
            }

            int[] var20 = new int[var16.size()];

            for (int var23 = 0; var23 < var20.length; var23++) {
                var20[var23] = (Integer)var16.get(var23);
            }

            if (this.result != null && this.result.hasNbt()) {
                NbtCompound var24 = this.result.getNbt().getCompound("Explosion");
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
        return this.result.copy();
    }

    @Override
    public int size() {
        return 10;
    }

    @Override
    public ItemStack getResult() {
        return this.result;
    }
}

