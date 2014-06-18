package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.LootEntry;

public class DungeonFeature extends Feature {
    private static final String[] TYPES = new String[]{"Skeleton", "Zombie", "Zombie", "Spider"};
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
        int var6 = -var5 - 1;
        int var7 = var5 + 1;
        byte var8 = -1;
        byte var9 = 4;
        int var10 = var2.nextInt(2) + 2;
        int var11 = -var10 - 1;
        int var12 = var10 + 1;
        int var13 = 0;

        for (int var14 = var6; var14 <= var7; var14++) {
            for (int var15 = -1; var15 <= 4; var15++) {
                for (int var16 = var11; var16 <= var12; var16++) {
                    BlockPos var17 = var3.add(var14, var15, var16);
                    Material var18 = var1.getBlock(var17).getMaterial();
                    boolean var19 = var18.isSolid();
                    if (var15 == -1 && !var19) {
                        return false;
                    }

                    if (var15 == 4 && !var19) {
                        return false;
                    }

                    if ((var14 == var6 || var14 == var7 || var16 == var11 || var16 == var12) && var15 == 0 && var1.isAir(var17) && var1.isAir(var17.up())) {
                        var13++;
                    }
                }
            }
        }

        if (var13 >= 1 && var13 <= 5) {
            for (int var25 = var6; var25 <= var7; var25++) {
                for (int var28 = 3; var28 >= -1; var28--) {
                    for (int var30 = var11; var30 <= var12; var30++) {
                        BlockPos var32 = var3.add(var25, var28, var30);
                        if (var25 != var6 && var28 != -1 && var30 != var11 && var25 != var7 && var28 != 4 && var30 != var12) {
                            var1.removeBlock(var32);
                        } else if (var32.getY() >= 0 && !var1.getBlock(var32.down()).getMaterial().isSolid()) {
                            var1.removeBlock(var32);
                        } else if (var1.getBlock(var32).getMaterial().isSolid()) {
                            if (var28 == -1 && var2.nextInt(4) != 0) {
                                var1.setBlockState(var32, Blocks.MOSSY_COBBLESTONE.defaultState(), 2);
                            } else {
                                var1.setBlockState(var32, Blocks.COBBLESTONE.defaultState(), 2);
                            }
                        }
                    }
                }
            }

            for (int var26 = 0; var26 < 2; var26++) {
                for (int var29 = 0; var29 < 3; var29++) {
                    int var31 = var3.getX() + var2.nextInt(var5 * 2 + 1) - var5;
                    int var33 = var3.getY();
                    int var34 = var3.getZ() + var2.nextInt(var10 * 2 + 1) - var10;
                    BlockPos var35 = new BlockPos(var31, var33, var34);
                    if (var1.isAir(var35)) {
                        int var20 = 0;

                        for (Direction var24 : Direction__Plane.HORIZONTAL.get()) {
                            if (var1.getBlock(var35.offset(var24)).getMaterial().isSolid()) {
                                var20++;
                            }
                        }

                        if (var20 == 1) {
                            var1.setBlockState(var35, Blocks.CHEST.defaultState(), 2);
                            LootEntry[] var36 = LootEntry.addAll(LOOT_ENTRIES, Items.ENCHANTED_BOOK.createLoot(var2));
                            ChestBlockEntity var37 = (ChestBlockEntity)var1.getBlockEntity(var35);
                            if (var37 != null) {
                                LootEntry.addLoot(var2, var36, var37, 8);
                            }
                            break;
                        }
                    }
                }
            }

            var1.setBlockState(var3, Blocks.MOB_SPAWNER.defaultState(), 2);
            MobSpawnerBlockEntity var27 = (MobSpawnerBlockEntity)var1.getBlockEntity(var3);
            if (var27 != null) {
                var27.getSpawner().setType(this.pickDungeonType(var2));
            } else {
                System.err.println("Failed to fetch mob spawner entity at (" + var3.getX() + ", " + var3.getY() + ", " + var3.getZ() + ")");
            }

            return true;
        } else {
            return false;
        }
    }

    private String pickDungeonType(Random var1) {
        return TYPES[var1.nextInt(TYPES.length)];
    }
}

