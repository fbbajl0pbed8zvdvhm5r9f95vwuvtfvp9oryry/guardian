package net.minecraft.world.gen.feature;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.class_2560;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.item.Items;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DungeonFeature extends Feature {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final String[] spawnableMobs = new String[]{"Skeleton", "Zombie", "Zombie", "Spider"};
    private static final List lootTable = Lists.newArrayList(
        new WeightedRandomChestContent(Items.SADDLE, 0, 1, 1, 10),
        new WeightedRandomChestContent(Items.IRON_INGOT, 0, 1, 4, 10),
        new WeightedRandomChestContent(Items.BREAD, 0, 1, 1, 10),
        new WeightedRandomChestContent(Items.WHEAT, 0, 1, 4, 10),
        new WeightedRandomChestContent(Items.GUNPOWDER, 0, 1, 4, 10),
        new WeightedRandomChestContent(Items.STRING, 0, 1, 4, 10),
        new WeightedRandomChestContent(Items.BUCKET, 0, 1, 1, 10),
        new WeightedRandomChestContent(Items.GOLDEN_APPLE, 0, 1, 1, 1),
        new WeightedRandomChestContent(Items.REDSTONE, 0, 1, 4, 10),
        new WeightedRandomChestContent(Items.RECORD_13, 0, 1, 1, 4),
        new WeightedRandomChestContent(Items.RECORD_CAT, 0, 1, 1, 4),
        new WeightedRandomChestContent(Items.NAME_TAG, 0, 1, 1, 10),
        new WeightedRandomChestContent(Items.GOLDEN_HORSE_ARMOR, 0, 1, 1, 2),
        new WeightedRandomChestContent(Items.IRON_HORSE_ARMOR, 0, 1, 1, 5),
        new WeightedRandomChestContent(Items.DIAMOND_HORSE_ARMOR, 0, 1, 1, 1)
    );

    @Override
    public boolean generate(World var1, Random var2, BlockPos var3) {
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
                    Material var18 = var1.getBlockState(var17).getBlock().getMaterial();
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
            for (int var23 = var6; var23 <= var7; var23++) {
                for (int var26 = 3; var26 >= -1; var26--) {
                    for (int var28 = var11; var28 <= var12; var28++) {
                        BlockPos var30 = var3.add(var23, var26, var28);
                        if (var23 != var6 && var26 != -1 && var28 != var11 && var23 != var7 && var26 != 4 && var28 != var12) {
                            if (var1.getBlockState(var30).getBlock() != Blocks.CHEST) {
                                var1.setAir(var30);
                            }
                        } else if (var30.getY() >= 0 && !var1.getBlockState(var30.down()).getBlock().getMaterial().isSolid()) {
                            var1.setAir(var30);
                        } else if (var1.getBlockState(var30).getBlock().getMaterial().isSolid() && var1.getBlockState(var30).getBlock() != Blocks.CHEST) {
                            if (var26 == -1 && var2.nextInt(4) != 0) {
                                var1.setBlockState(var30, Blocks.MOSSY_COBBLESTONE.getDefaultState(), 2);
                            } else {
                                var1.setBlockState(var30, Blocks.COBBLESTONE.getDefaultState(), 2);
                            }
                        }
                    }
                }
            }

            for (int var24 = 0; var24 < 2; var24++) {
                for (int var27 = 0; var27 < 3; var27++) {
                    int var29 = var3.getX() + var2.nextInt(var5 * 2 + 1) - var5;
                    int var31 = var3.getY();
                    int var32 = var3.getZ() + var2.nextInt(var10 * 2 + 1) - var10;
                    BlockPos var33 = new BlockPos(var29, var31, var32);
                    if (var1.isAir(var33)) {
                        int var20 = 0;

                        for (Direction var22 : class_2560.HORIZONTAL) {
                            if (var1.getBlockState(var33.offset(var22)).getBlock().getMaterial().isSolid()) {
                                var20++;
                            }
                        }

                        if (var20 == 1) {
                            var1.setBlockState(var33, Blocks.CHEST.changeFacing(var1, var33, Blocks.CHEST.getDefaultState()), 2);
                            List var34 = WeightedRandomChestContent.combineLootTables(lootTable, Items.ENCHANTED_BOOK.getLootTable(var2));
                            BlockEntity var35 = var1.getBlockEntity(var33);
                            if (var35 instanceof ChestBlockEntity) {
                                WeightedRandomChestContent.fillInventory(var2, var34, (ChestBlockEntity)var35, 8);
                            }
                            break;
                        }
                    }
                }
            }

            var1.setBlockState(var3, Blocks.SPAWNER.getDefaultState(), 2);
            BlockEntity var25 = var1.getBlockEntity(var3);
            if (var25 instanceof MobSpawnerBlockEntity) {
                ((MobSpawnerBlockEntity)var25).getLogic().setEntityId(this.getRandomSpawnerMob(var2));
            } else {
                LOGGER.error("Failed to fetch mob spawner entity at (" + var3.getX() + ", " + var3.getY() + ", " + var3.getZ() + ")");
            }

            return true;
        } else {
            return false;
        }
    }

    private String getRandomSpawnerMob(Random var1) {
        return spawnableMobs[var1.nextInt(spawnableMobs.length)];
    }
}

