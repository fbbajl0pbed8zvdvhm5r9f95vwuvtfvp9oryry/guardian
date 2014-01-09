package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.LootEntry;

public class DungeonFeature extends Feature {
    private static final LootEntry[] LOOT_ENTRIES = new LootEntry[]{
        new LootEntry(Items.SADDLE, 0, 1, 1, 10),
        new LootEntry(Items.IRON_INGOT, 0, 1, 4, 10),
        new LootEntry(Items.BREAD, 0, 1, 1, 10),
        new LootEntry(Items.WHEAT, 0, 1, 4, 10),
        new LootEntry(Items.GUNPOWDER, 0, 1, 4, 10),
        new LootEntry(Items.STRING, 0, 1, 4, 10),
        new LootEntry(Items.BUCKET, 0, 1, 1, 10),
        new LootEntry(Items.GOLDEN_APPLE, 0, 1, 1, 1),
        new LootEntry(Items.REDSTONE, 0, 1, 4, 10),
        new LootEntry(Items.RECORD_13, 0, 1, 1, 10),
        new LootEntry(Items.RECORD_CAT, 0, 1, 1, 10),
        new LootEntry(Items.NAME_TAG, 0, 1, 1, 10),
        new LootEntry(Items.GOLDEN_HORSE_ARMOR, 0, 1, 1, 2),
        new LootEntry(Items.IRON_HORSE_ARMOR, 0, 1, 1, 5),
        new LootEntry(Items.DIAMOND_HORSE_ARMOR, 0, 1, 1, 1)
    };

    @Override
    public boolean place(World var1, Random var2, BlockPos var3) {
        byte var4 = 3;
        int var5 = var2.nextInt(2) + 2;
        int var6 = var2.nextInt(2) + 2;
        int var7 = 0;

        for (int var8 = var3.getX() - var5 - 1; var8 <= var3.getX() + var5 + 1; var8++) {
            for (int var9 = var3.getY() - 1; var9 <= var3.getY() + var4 + 1; var9++) {
                for (int var10 = var3.getZ() - var6 - 1; var10 <= var3.getZ() + var6 + 1; var10++) {
                    Material var11 = var1.getBlock(new BlockPos(var8, var9, var10)).getMaterial();
                    if (var9 == var3.getY() - 1 && !var11.isSolid()) {
                        return false;
                    }

                    if (var9 == var3.getY() + var4 + 1 && !var11.isSolid()) {
                        return false;
                    }

                    if ((var8 == var3.getX() - var5 - 1 || var8 == var3.getX() + var5 + 1 || var10 == var3.getZ() - var6 - 1 || var10 == var3.getZ() + var6 + 1)
                        && var9 == var3.getY()
                        && var1.isAir(new BlockPos(var8, var9, var10))
                        && var1.isAir(new BlockPos(var8, var9 + 1, var10))) {
                        var7++;
                    }
                }
            }
        }

        if (var7 >= 1 && var7 <= 5) {
            for (int var16 = var3.getX() - var5 - 1; var16 <= var3.getX() + var5 + 1; var16++) {
                for (int var19 = var3.getY() + var4; var19 >= var3.getY() - 1; var19--) {
                    for (int var21 = var3.getZ() - var6 - 1; var21 <= var3.getZ() + var6 + 1; var21++) {
                        if (var16 != var3.getX() - var5 - 1
                            && var19 != var3.getY() - 1
                            && var21 != var3.getZ() - var6 - 1
                            && var16 != var3.getX() + var5 + 1
                            && var19 != var3.getY() + var4 + 1
                            && var21 != var3.getZ() + var6 + 1) {
                            var1.removeBlock(new BlockPos(var16, var19, var21));
                        } else if (var19 >= 0 && !var1.getBlock(new BlockPos(var16, var19 - 1, var21)).getMaterial().isSolid()) {
                            var1.removeBlock(new BlockPos(var16, var19, var21));
                        } else if (var1.getBlock(new BlockPos(var16, var19, var21)).getMaterial().isSolid()) {
                            if (var19 == var3.getY() - 1 && var2.nextInt(4) != 0) {
                                var1.setBlockWithMetadata(new BlockPos(var16, var19, var21), Blocks.MOSSY_COBBLESTONE, 0, 2);
                            } else {
                                var1.setBlockWithMetadata(new BlockPos(var16, var19, var21), Blocks.COBBLESTONE, 0, 2);
                            }
                        }
                    }
                }
            }

            for (int var17 = 0; var17 < 2; var17++) {
                for (int var20 = 0; var20 < 3; var20++) {
                    int var22 = var3.getX() + var2.nextInt(var5 * 2 + 1) - var5;
                    int var23 = var3.getY();
                    int var12 = var3.getZ() + var2.nextInt(var6 * 2 + 1) - var6;
                    if (var1.isAir(new BlockPos(var22, var23, var12))) {
                        int var13 = 0;
                        if (var1.getBlock(new BlockPos(var22 - 1, var23, var12)).getMaterial().isSolid()) {
                            var13++;
                        }

                        if (var1.getBlock(new BlockPos(var22 + 1, var23, var12)).getMaterial().isSolid()) {
                            var13++;
                        }

                        if (var1.getBlock(new BlockPos(var22, var23, var12 - 1)).getMaterial().isSolid()) {
                            var13++;
                        }

                        if (var1.getBlock(new BlockPos(var22, var23, var12 + 1)).getMaterial().isSolid()) {
                            var13++;
                        }

                        if (var13 == 1) {
                            var1.setBlockWithMetadata(new BlockPos(var22, var23, var12), Blocks.CHEST, 0, 2);
                            LootEntry[] var14 = LootEntry.addAll(LOOT_ENTRIES, Items.ENCHANTED_BOOK.createLoot(var2));
                            ChestBlockEntity var15 = (ChestBlockEntity)var1.getBlockEntity(new BlockPos(var22, var23, var12));
                            if (var15 != null) {
                                LootEntry.addLoot(var2, var14, var15, 8);
                            }
                            break;
                        }
                    }
                }
            }

            var1.setBlockWithMetadata(var3, Blocks.MOB_SPAWNER, 0, 2);
            MobSpawnerBlockEntity var18 = (MobSpawnerBlockEntity)var1.getBlockEntity(var3);
            if (var18 != null) {
                var18.getSpawner().setType(this.pickDungeonType(var2));
            } else {
                System.err.println("Failed to fetch mob spawner entity at (" + var3.getX() + ", " + var3.getY() + ", " + var3.getZ() + ")");
            }

            return true;
        } else {
            return false;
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

