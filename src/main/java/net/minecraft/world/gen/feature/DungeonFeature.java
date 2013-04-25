package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class DungeonFeature extends Feature {
    @Override
    public boolean place(World var1, Random var2, int var3, int var4, int var5) {
        byte var6 = 3;
        int var7 = var2.nextInt(2) + 2;
        int var8 = var2.nextInt(2) + 2;
        int var9 = 0;

        for (int var10 = var3 - var7 - 1; var10 <= var3 + var7 + 1; var10++) {
            for (int var11 = var4 - 1; var11 <= var4 + var6 + 1; var11++) {
                for (int var12 = var5 - var8 - 1; var12 <= var5 + var8 + 1; var12++) {
                    Material var13 = var1.getMaterial(var10, var11, var12);
                    if (var11 == var4 - 1 && !var13.isSolid()) {
                        return false;
                    }

                    if (var11 == var4 + var6 + 1 && !var13.isSolid()) {
                        return false;
                    }

                    if ((var10 == var3 - var7 - 1 || var10 == var3 + var7 + 1 || var12 == var5 - var8 - 1 || var12 == var5 + var8 + 1)
                        && var11 == var4
                        && var1.isAir(var10, var11, var12)
                        && var1.isAir(var10, var11 + 1, var12)) {
                        var9++;
                    }
                }
            }
        }

        if (var9 >= 1 && var9 <= 5) {
            for (int var19 = var3 - var7 - 1; var19 <= var3 + var7 + 1; var19++) {
                for (int var22 = var4 + var6; var22 >= var4 - 1; var22--) {
                    for (int var24 = var5 - var8 - 1; var24 <= var5 + var8 + 1; var24++) {
                        if (var19 != var3 - var7 - 1
                            && var22 != var4 - 1
                            && var24 != var5 - var8 - 1
                            && var19 != var3 + var7 + 1
                            && var22 != var4 + var6 + 1
                            && var24 != var5 + var8 + 1) {
                            var1.removeBlock(var19, var22, var24);
                        } else if (var22 >= 0 && !var1.getMaterial(var19, var22 - 1, var24).isSolid()) {
                            var1.removeBlock(var19, var22, var24);
                        } else if (var1.getMaterial(var19, var22, var24).isSolid()) {
                            if (var22 == var4 - 1 && var2.nextInt(4) != 0) {
                                var1.setBlockWithMetadata(var19, var22, var24, Block.MOSSY_COBBLESTONE.id, 0, 2);
                            } else {
                                var1.setBlockWithMetadata(var19, var22, var24, Block.COBBLESTONE.id, 0, 2);
                            }
                        }
                    }
                }
            }

            for (int var20 = 0; var20 < 2; var20++) {
                for (int var23 = 0; var23 < 3; var23++) {
                    int var25 = var3 + var2.nextInt(var7 * 2 + 1) - var7;
                    int var26 = var4;
                    int var14 = var5 + var2.nextInt(var8 * 2 + 1) - var8;
                    if (var1.isAir(var25, var26, var14)) {
                        int var15 = 0;
                        if (var1.getMaterial(var25 - 1, var26, var14).isSolid()) {
                            var15++;
                        }

                        if (var1.getMaterial(var25 + 1, var26, var14).isSolid()) {
                            var15++;
                        }

                        if (var1.getMaterial(var25, var26, var14 - 1).isSolid()) {
                            var15++;
                        }

                        if (var1.getMaterial(var25, var26, var14 + 1).isSolid()) {
                            var15++;
                        }

                        if (var15 == 1) {
                            var1.setBlockWithMetadata(var25, var26, var14, Block.CHEST.id, 0, 2);
                            ChestBlockEntity var16 = (ChestBlockEntity)var1.getBlockEntity(var25, var26, var14);
                            if (var16 != null) {
                                for (int var17 = 0; var17 < 8; var17++) {
                                    ItemStack var18 = this.pickLoot(var2);
                                    if (var18 != null) {
                                        var16.setItem(var2.nextInt(var16.getSize()), var18);
                                    }
                                }
                            }
                            break;
                        }
                    }
                }
            }

            var1.setBlockWithMetadata(var3, var4, var5, Block.MOB_SPAWNER.id, 0, 2);
            MobSpawnerBlockEntity var21 = (MobSpawnerBlockEntity)var1.getBlockEntity(var3, var4, var5);
            if (var21 != null) {
                var21.getSpawner().setType(this.pickDungeonType(var2));
            } else {
                System.err.println("Failed to fetch mob spawner entity at (" + var3 + ", " + var4 + ", " + var5 + ")");
            }

            return true;
        } else {
            return false;
        }
    }

    private ItemStack pickLoot(Random var1) {
        int var2 = var1.nextInt(13);
        if (var2 == 0) {
            return new ItemStack(Item.SADDLE);
        } else if (var2 == 1) {
            return new ItemStack(Item.IRON_INGOT, var1.nextInt(4) + 1);
        } else if (var2 == 2) {
            return new ItemStack(Item.BREAD);
        } else if (var2 == 3) {
            return new ItemStack(Item.WHEAT, var1.nextInt(4) + 1);
        } else if (var2 == 4) {
            return new ItemStack(Item.GUNPOWDER, var1.nextInt(4) + 1);
        } else if (var2 == 5) {
            return new ItemStack(Item.STRING, var1.nextInt(4) + 1);
        } else if (var2 == 6) {
            return new ItemStack(Item.BUCKET);
        } else if (var2 == 7 && var1.nextInt(100) == 0) {
            return new ItemStack(Item.GOLDEN_APPLE);
        } else if (var2 == 8 && var1.nextInt(2) == 0) {
            return new ItemStack(Item.REDSTONE, var1.nextInt(4) + 1);
        } else if (var2 == 9 && var1.nextInt(10) == 0) {
            return new ItemStack(Item.BY_ID[Item.RECORD_13.id + var1.nextInt(2)]);
        } else if (var2 == 10) {
            return new ItemStack(Item.DYE, 1, 3);
        } else if (var2 == 11) {
            return Item.ENCHANTED_BOOK.withRandomEnchantment(var1);
        } else {
            return var2 == 12 ? new ItemStack(Item.NAME_TAG) : null;
        }
    }

    private String pickDungeonType(Random var1) {
        int var2 = var1.nextInt(4);
        if (var2 == 0) {
            return "Skeleton";
        } else if (var2 == 1) {
            return "Zombie";
        } else if (var2 == 2) {
            return "Zombie";
        } else {
            return var2 == 3 ? "Spider" : "";
        }
    }
}

