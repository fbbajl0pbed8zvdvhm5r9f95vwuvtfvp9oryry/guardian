package net.minecraft.world.gen.feature;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.entity.ChestBlockEntity;
import net.minecraft.block.entity.MobSpawnerBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.item.Item;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.LootEntry;

public class DungeonFeature extends Feature {
    private static final LootEntry[] LOOT_ENTRIES = new LootEntry[]{
        new LootEntry(Item.SADDLE.id, 0, 1, 1, 10),
        new LootEntry(Item.IRON_INGOT.id, 0, 1, 4, 10),
        new LootEntry(Item.BREAD.id, 0, 1, 1, 10),
        new LootEntry(Item.WHEAT.id, 0, 1, 4, 10),
        new LootEntry(Item.GUNPOWDER.id, 0, 1, 4, 10),
        new LootEntry(Item.STRING.id, 0, 1, 4, 10),
        new LootEntry(Item.BUCKET.id, 0, 1, 1, 10),
        new LootEntry(Item.GOLDEN_APPLE.id, 0, 1, 1, 1),
        new LootEntry(Item.REDSTONE.id, 0, 1, 4, 10),
        new LootEntry(Item.RECORD_13.id, 0, 1, 1, 10),
        new LootEntry(Item.RECORD_CAT.id, 0, 1, 1, 10),
        new LootEntry(Item.NAME_TAG.id, 0, 1, 1, 10),
        new LootEntry(Item.GOLDEN_HORSE_ARMOR.id, 0, 1, 1, 2),
        new LootEntry(Item.IRON_HORSE_ARMOR.id, 0, 1, 1, 5),
        new LootEntry(Item.DIAMOND_HORSE_ARMOR.id, 0, 1, 1, 1)
    };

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
            for (int var18 = var3 - var7 - 1; var18 <= var3 + var7 + 1; var18++) {
                for (int var21 = var4 + var6; var21 >= var4 - 1; var21--) {
                    for (int var23 = var5 - var8 - 1; var23 <= var5 + var8 + 1; var23++) {
                        if (var18 != var3 - var7 - 1
                            && var21 != var4 - 1
                            && var23 != var5 - var8 - 1
                            && var18 != var3 + var7 + 1
                            && var21 != var4 + var6 + 1
                            && var23 != var5 + var8 + 1) {
                            var1.removeBlock(var18, var21, var23);
                        } else if (var21 >= 0 && !var1.getMaterial(var18, var21 - 1, var23).isSolid()) {
                            var1.removeBlock(var18, var21, var23);
                        } else if (var1.getMaterial(var18, var21, var23).isSolid()) {
                            if (var21 == var4 - 1 && var2.nextInt(4) != 0) {
                                var1.setBlockWithMetadata(var18, var21, var23, Block.MOSSY_COBBLESTONE.id, 0, 2);
                            } else {
                                var1.setBlockWithMetadata(var18, var21, var23, Block.COBBLESTONE.id, 0, 2);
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
                        if (var1.getMaterial(var24 - 1, var25, var14).isSolid()) {
                            var15++;
                        }

                        if (var1.getMaterial(var24 + 1, var25, var14).isSolid()) {
                            var15++;
                        }

                        if (var1.getMaterial(var24, var25, var14 - 1).isSolid()) {
                            var15++;
                        }

                        if (var1.getMaterial(var24, var25, var14 + 1).isSolid()) {
                            var15++;
                        }

                        if (var15 == 1) {
                            var1.setBlockWithMetadata(var24, var25, var14, Block.CHEST.id, 0, 2);
                            LootEntry[] var16 = LootEntry.addAll(LOOT_ENTRIES, Item.ENCHANTED_BOOK.createLoot(var2));
                            ChestBlockEntity var17 = (ChestBlockEntity)var1.getBlockEntity(var24, var25, var14);
                            if (var17 != null) {
                                LootEntry.addLoot(var2, var16, var17, 8);
                                System.out.println(var24 + ", " + var25 + ", " + var14);
                            }
                            break;
                        }
                    }
                }
            }

            var1.setBlockWithMetadata(var3, var4, var5, Block.MOB_SPAWNER.id, 0, 2);
            MobSpawnerBlockEntity var20 = (MobSpawnerBlockEntity)var1.getBlockEntity(var3, var4, var5);
            if (var20 != null) {
                var20.getSpawner().setType(this.pickDungeonType(var2));
            } else {
                System.err.println("Failed to fetch mob spawner entity at (" + var3 + ", " + var4 + ", " + var5 + ")");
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

