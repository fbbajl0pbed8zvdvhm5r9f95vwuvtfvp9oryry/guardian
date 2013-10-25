package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.item.Items;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;

public class DungeonFeature extends Feature {
    private static final WeightedRandomChestContent[] field_6231 = new WeightedRandomChestContent[]{
        new WeightedRandomChestContent(Items.SADDLE, 0, 1, 1, 10),
        new WeightedRandomChestContent(Items.IRON_INGOT, 0, 1, 4, 10),
        new WeightedRandomChestContent(Items.BREAD, 0, 1, 1, 10),
        new WeightedRandomChestContent(Items.WHEAT, 0, 1, 4, 10),
        new WeightedRandomChestContent(Items.GUNPOWDER, 0, 1, 4, 10),
        new WeightedRandomChestContent(Items.STRING, 0, 1, 4, 10),
        new WeightedRandomChestContent(Items.BUCKET, 0, 1, 1, 10),
        new WeightedRandomChestContent(Items.GOLDEN_APPLE, 0, 1, 1, 1),
        new WeightedRandomChestContent(Items.REDSTONE, 0, 1, 4, 10),
        new WeightedRandomChestContent(Items.RECORD_13, 0, 1, 1, 10),
        new WeightedRandomChestContent(Items.RECORD_CAT, 0, 1, 1, 10),
        new WeightedRandomChestContent(Items.NAME_TAG, 0, 1, 1, 10),
        new WeightedRandomChestContent(Items.GOLDEN_HORSE_ARMOR, 0, 1, 1, 2),
        new WeightedRandomChestContent(Items.IRON_HORSE_ARMOR, 0, 1, 1, 5),
        new WeightedRandomChestContent(Items.DIAMOND_HORSE_ARMOR, 0, 1, 1, 1)
    };

    @Override
    public boolean method_4028(World var1, Random var2, int var3, int var4, int var5) {
        byte var6 = 3;
        int var7 = var2.nextInt(2) + 2;
        int var8 = var2.nextInt(2) + 2;
        int var9 = 0;

        for (int var10 = var3 - var7 - 1; var10 <= var3 + var7 + 1; var10++) {
            for (int var11 = var4 - 1; var11 <= var4 + var6 + 1; var11++) {
                for (int var12 = var5 - var8 - 1; var12 <= var5 + var8 + 1; var12++) {
                    Material var13 = var1.getBlock(var10, var11, var12).getMaterial();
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
            for (int var18 = var3 - var7 - 1; var18 <= var3 + var7 + 1; var18++) {
                for (int var21 = var4 + var6; var21 >= var4 - 1; var21--) {
                    for (int var23 = var5 - var8 - 1; var23 <= var5 + var8 + 1; var23++) {
                        if (var18 != var3 - var7 - 1
                            && var21 != var4 - 1
                            && var23 != var5 - var8 - 1
                            && var18 != var3 + var7 + 1
                            && var21 != var4 + var6 + 1
                            && var23 != var5 + var8 + 1) {
                            var1.method_4722(var18, var21, var23);
                        } else if (var21 >= 0 && !var1.getBlock(var18, var21 - 1, var23).getMaterial().isSolid()) {
                            var1.method_4722(var18, var21, var23);
                        } else if (var1.getBlock(var18, var21, var23).getMaterial().isSolid()) {
                            if (var21 == var4 - 1 && var2.nextInt(4) != 0) {
                                var1.setBlock(var18, var21, var23, Blocks.MOSSY_COBBLESTONE, 0, 2);
                            } else {
                                var1.setBlock(var18, var21, var23, Blocks.COBBLESTONE, 0, 2);
                            }
                        }
                    }
                }
            }

            for (int var19 = 0; var19 < 2; var19++) {
                for (int var22 = 0; var22 < 3; var22++) {
                    int var24 = var3 + var2.nextInt(var7 * 2 + 1) - var7;
                    int var25 = var4;
                    int var14 = var5 + var2.nextInt(var8 * 2 + 1) - var8;
                    if (var1.isAir(var24, var25, var14)) {
                        int var15 = 0;
                        if (var1.getBlock(var24 - 1, var25, var14).getMaterial().isSolid()) {
                            var15++;
                        }

                        if (var1.getBlock(var24 + 1, var25, var14).getMaterial().isSolid()) {
                            var15++;
                        }

                        if (var1.getBlock(var24, var25, var14 - 1).getMaterial().isSolid()) {
                            var15++;
                        }

                        if (var1.getBlock(var24, var25, var14 + 1).getMaterial().isSolid()) {
                            var15++;
                        }

                        if (var15 == 1) {
                            var1.setBlock(var24, var25, var14, Blocks.CHEST, 0, 2);
                            WeightedRandomChestContent[] var16 = WeightedRandomChestContent.union(field_6231, Items.ENCHANTED_BOOK.getLootTable(var2));
                            ChestBlockEntity var17 = (ChestBlockEntity)var1.getBlockEntity(var24, var25, var14);
                            if (var17 != null) {
                                WeightedRandomChestContent.generateLoot(var2, var16, var17, 8);
                            }
                            break;
                        }
                    }
                }
            }

            var1.setBlock(var3, var4, var5, Blocks.SPAWNER, 0, 2);
            MobSpawnerBlockEntity var20 = (MobSpawnerBlockEntity)var1.getBlockEntity(var3, var4, var5);
            if (var20 != null) {
                var20.getLogic().setEntityId(this.getRandomSpawnerMob(var2));
            } else {
                System.err.println("Failed to fetch mob spawner entity at (" + var3 + ", " + var4 + ", " + var5 + ")");
            }

            return true;
        } else {
            return false;
        }
    }

    private String getRandomSpawnerMob(Random var1) {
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

