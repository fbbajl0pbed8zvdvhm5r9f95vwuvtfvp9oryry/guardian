package net.minecraft.world;

import java.util.HashMap;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.WeightedPicker;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biome__SpawnEntry;
import net.minecraft.world.chunk.WorldChunk;

public final class NaturalSpawner {
    private static HashMap mobSpawningChunks = new HashMap();

    protected static BlockPos getRandomPosInChunk(World var0, int var1, int var2) {
        WorldChunk var3 = var0.getChunkAt(var1, var2);
        int var4 = var1 * 16 + var0.random.nextInt(16);
        int var5 = var2 * 16 + var0.random.nextInt(16);
        int var6 = var0.random.nextInt(var3 == null ? var0.getDimensionHeight() : var3.getHighestSectionOffset() + 16 - 1);
        return new BlockPos(var4, var6, var5);
    }

    public static final int tick(ServerWorld var0, boolean var1, boolean var2, boolean var3) {
        if (!var1 && !var2) {
            return 0;
        }

        mobSpawningChunks.clear();

        for (int var4 = 0; var4 < var0.players.size(); var4++) {
            PlayerEntity var5 = (PlayerEntity)var0.players.get(var4);
            int var6 = MathHelper.floor(var5.x / 16.0);
            int var7 = MathHelper.floor(var5.z / 16.0);
            byte var8 = 8;

            for (int var9 = -var8; var9 <= var8; var9++) {
                for (int var10 = -var8; var10 <= var8; var10++) {
                    boolean var11 = var9 == -var8 || var9 == var8 || var10 == -var8 || var10 == var8;
                    ChunkPos var12 = new ChunkPos(var9 + var6, var10 + var7);
                    if (!var11) {
                        mobSpawningChunks.put(var12, false);
                    } else if (!mobSpawningChunks.containsKey(var12)) {
                        mobSpawningChunks.put(var12, true);
                    }
                }
            }
        }

        int var33 = 0;
        Vec3i var34 = var0.getSpawnPoint();

        for (MobCategory var38 : MobCategory.values()) {
            if ((!var38.isPeaceful() || var2)
                && (var38.isPeaceful() || var1)
                && (!var38.isRare() || var3)
                && var0.getEntityCount(var38.getType()) <= var38.getCap() * mobSpawningChunks.size() / 256) {
                label128:
                for (ChunkPos var40 : mobSpawningChunks.keySet()) {
                    if (!(Boolean)mobSpawningChunks.get(var40)) {
                        BlockPos var41 = getRandomPosInChunk(var0, var40.x, var40.z);
                        int var13 = var41.x;
                        int var14 = var41.y;
                        int var15 = var41.z;
                        if (!var0.isSolidBlock(var13, var14, var15) && var0.getMaterial(var13, var14, var15) == var38.getSpawnableMaterial()) {
                            int var16 = 0;

                            for (int var17 = 0; var17 < 3; var17++) {
                                int var18 = var13;
                                int var19 = var14;
                                int var20 = var15;
                                byte var21 = 6;
                                Biome__SpawnEntry var22 = null;
                                EntityData var23 = null;

                                for (int var24 = 0; var24 < 4; var24++) {
                                    var18 += var0.random.nextInt(var21) - var0.random.nextInt(var21);
                                    var19 += var0.random.nextInt(1) - var0.random.nextInt(1);
                                    var20 += var0.random.nextInt(var21) - var0.random.nextInt(var21);
                                    if (isValidSpawnPos(var38, var0, var18, var19, var20)) {
                                        float var25 = var18 + 0.5F;
                                        float var26 = var19;
                                        float var27 = var20 + 0.5F;
                                        if (var0.getNearestPlayer(var25, var26, var27, 24.0) == null) {
                                            float var28 = var25 - var34.x;
                                            float var29 = var26 - var34.y;
                                            float var30 = var27 - var34.z;
                                            float var31 = var28 * var28 + var29 * var29 + var30 * var30;
                                            if (!(var31 < 576.0F)) {
                                                if (var22 == null) {
                                                    var22 = var0.pickSpawnEntry(var38, var18, var19, var20);
                                                    if (var22 == null) {
                                                        break;
                                                    }
                                                }

                                                try {
                                                    var42 = (MobEntity)var22.type.getConstructor(World.class).newInstance(var0);
                                                } catch (Exception var32) {
                                                    var32.printStackTrace();
                                                    return var33;
                                                }

                                                var42.setPositionAndAngles(var25, var26, var27, var0.random.nextFloat() * 360.0F, 0.0F);
                                                if (var42.canSpawn()) {
                                                    var16++;
                                                    var0.addEntity(var42);
                                                    var23 = var42.initialize(var23);
                                                    if (var16 >= var42.getLimitPerChunk()) {
                                                        continue label128;
                                                    }
                                                }

                                                var33 += var16;
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return var33;
    }

    public static boolean isValidSpawnPos(MobCategory var0, World var1, int var2, int var3, int var4) {
        if (var0.getSpawnableMaterial() == Material.WATER) {
            return var1.getMaterial(var2, var3, var4).isLiquid()
                && var1.getMaterial(var2, var3 - 1, var4).isLiquid()
                && !var1.isSolidBlock(var2, var3 + 1, var4);
        }

        if (!var1.hasSolidTop(var2, var3 - 1, var4)) {
            return false;
        }

        int var5 = var1.getBlock(var2, var3 - 1, var4);
        return var5 != Block.BEDROCK.id
            && !var1.isSolidBlock(var2, var3, var4)
            && !var1.getMaterial(var2, var3, var4).isLiquid()
            && !var1.isSolidBlock(var2, var3 + 1, var4);
    }

    public static void populateChunk(World var0, Biome var1, int var2, int var3, int var4, int var5, Random var6) {
        List var7 = var1.getSpawnEntries(MobCategory.CREATURE);
        if (!var7.isEmpty()) {
            while (var6.nextFloat() < var1.getAnimalSpawnChance()) {
                Biome__SpawnEntry var8 = (Biome__SpawnEntry)WeightedPicker.pick(var0.random, var7);
                EntityData var9 = null;
                int var10 = var8.minGroupSize + var6.nextInt(1 + var8.maxGroupSize - var8.minGroupSize);
                int var11 = var2 + var6.nextInt(var4);
                int var12 = var3 + var6.nextInt(var5);
                int var13 = var11;
                int var14 = var12;

                for (int var15 = 0; var15 < var10; var15++) {
                    boolean var16 = false;

                    for (int var17 = 0; !var16 && var17 < 4; var17++) {
                        int var18 = var0.getSurfaceHeight(var11, var12);
                        if (isValidSpawnPos(MobCategory.CREATURE, var0, var11, var18, var12)) {
                            float var19 = var11 + 0.5F;
                            float var20 = var18;
                            float var21 = var12 + 0.5F;

                            MobEntity var22;
                            try {
                                var22 = (MobEntity)var8.type.getConstructor(World.class).newInstance(var0);
                            } catch (Exception var24) {
                                var24.printStackTrace();
                                continue;
                            }

                            var22.setPositionAndAngles(var19, var20, var21, var6.nextFloat() * 360.0F, 0.0F);
                            var0.addEntity(var22);
                            var9 = var22.initialize(var9);
                            var16 = true;
                        }

                        var11 += var6.nextInt(5) - var6.nextInt(5);

                        for (var12 += var6.nextInt(5) - var6.nextInt(5);
                            var11 < var2 || var11 >= var2 + var4 || var12 < var3 || var12 >= var3 + var4;
                            var12 = var14 + var6.nextInt(5) - var6.nextInt(5)
                        ) {
                            var11 = var13 + var6.nextInt(5) - var6.nextInt(5);
                        }
                    }
                }
            }
        }
    }
}

