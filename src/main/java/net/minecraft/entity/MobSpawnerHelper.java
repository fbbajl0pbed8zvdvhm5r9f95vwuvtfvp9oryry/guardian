package net.minecraft.entity;

import java.util.HashMap;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.SkeletonEntity;
import net.minecraft.entity.mob.SpiderEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.collection.Weighting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;

public final class MobSpawnerHelper {
    private static HashMap field_4593 = new HashMap();
    protected static final Class[] field_4592 = new Class[]{SpiderEntity.class, ZombieEntity.class, SkeletonEntity.class};

    protected static Vec3i getRandomPosInChunk(World var0, int var1, int var2) {
        Chunk var3 = var0.getChunk(var1, var2);
        int var4 = var1 * 16 + var0.random.nextInt(16);
        int var5 = var2 * 16 + var0.random.nextInt(16);
        int var6 = var0.random.nextInt(var3 == null ? var0.getEffectiveHeight() : var3.getHighestNonEmptySectionYOffset() + 16 - 1);
        return new Vec3i(var4, var6, var5);
    }

    public static final int tickSpawners(ServerWorld var0, boolean var1, boolean var2, boolean var3) {
        if (!var1 && !var2) {
            return 0;
        }

        field_4593.clear();

        for (int var4 = 0; var4 < var0.playerEntities.size(); var4++) {
            PlayerEntity var5 = (PlayerEntity)var0.playerEntities.get(var4);
            int var6 = MathHelper.floor(var5.x / 16.0);
            int var7 = MathHelper.floor(var5.z / 16.0);
            byte var8 = 8;

            for (int var9 = -var8; var9 <= var8; var9++) {
                for (int var10 = -var8; var10 <= var8; var10++) {
                    boolean var11 = var9 == -var8 || var9 == var8 || var10 == -var8 || var10 == var8;
                    ChunkPos var12 = new ChunkPos(var9 + var6, var10 + var7);
                    if (!var11) {
                        field_4593.put(var12, false);
                    } else if (!field_4593.containsKey(var12)) {
                        field_4593.put(var12, true);
                    }
                }
            }
        }

        int var32 = 0;
        BlockPos var33 = var0.getWorldSpawnPos();

        for (EntityCategory var37 : EntityCategory.values()) {
            if ((!var37.isHostile() || var2)
                && (var37.isHostile() || var1)
                && (!var37.isBreedable() || var3)
                && var0.getPersistentEntityCount(var37.getCategoryClass()) <= var37.getSpawnCap() * field_4593.size() / 256) {
                label128:
                for (ChunkPos var39 : field_4593.keySet()) {
                    if (!(Boolean)field_4593.get(var39)) {
                        Vec3i var40 = getRandomPosInChunk(var0, var39.x, var39.z);
                        int var13 = var40.x;
                        int var14 = var40.y;
                        int var15 = var40.z;
                        if (!var0.isBlockSolid(var13, var14, var15) && var0.getMaterial(var13, var14, var15) == var37.getMaterial()) {
                            int var16 = 0;

                            for (int var17 = 0; var17 < 3; var17++) {
                                int var18 = var13;
                                int var19 = var14;
                                int var20 = var15;
                                byte var21 = 6;
                                SpawnEntry var22 = null;

                                for (int var23 = 0; var23 < 4; var23++) {
                                    var18 += var0.random.nextInt(var21) - var0.random.nextInt(var21);
                                    var19 += var0.random.nextInt(1) - var0.random.nextInt(1);
                                    var20 += var0.random.nextInt(var21) - var0.random.nextInt(var21);
                                    if (canSpawnAt(var37, var0, var18, var19, var20)) {
                                        float var24 = var18 + 0.5F;
                                        float var25 = var19;
                                        float var26 = var20 + 0.5F;
                                        if (var0.getClosestPlayer(var24, var25, var26, 24.0) == null) {
                                            float var27 = var24 - var33.x;
                                            float var28 = var25 - var33.y;
                                            float var29 = var26 - var33.z;
                                            float var30 = var27 * var27 + var28 * var28 + var29 * var29;
                                            if (!(var30 < 576.0F)) {
                                                if (var22 == null) {
                                                    var22 = var0.method_2136(var37, var18, var19, var20);
                                                    if (var22 == null) {
                                                        break;
                                                    }
                                                }

                                                try {
                                                    var41 = (MobEntity)var22.type.getConstructor(World.class).newInstance(var0);
                                                } catch (Exception var31) {
                                                    var31.printStackTrace();
                                                    return var32;
                                                }

                                                var41.refreshPositionAndAngles(var24, var25, var26, var0.random.nextFloat() * 360.0F, 0.0F);
                                                if (var41.canSpawn()) {
                                                    var16++;
                                                    var0.spawnEntity(var41);
                                                    method_3797(var41, var0, var24, var25, var26);
                                                    if (var16 >= var41.getLimitPerChunk()) {
                                                        continue label128;
                                                    }
                                                }

                                                var32 += var16;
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

        return var32;
    }

    public static boolean canSpawnAt(EntityCategory var0, World var1, int var2, int var3, int var4) {
        if (var0.getMaterial() == Material.WATER) {
            return var1.getMaterial(var2, var3, var4).isFluid() && var1.getMaterial(var2, var3 - 1, var4).isFluid() && !var1.isBlockSolid(var2, var3 + 1, var4);
        }

        if (!var1.isTopSolid(var2, var3 - 1, var4)) {
            return false;
        }

        int var5 = var1.getBlock(var2, var3 - 1, var4);
        return var5 != Block.BEDROCK.id
            && !var1.isBlockSolid(var2, var3, var4)
            && !var1.getMaterial(var2, var3, var4).isFluid()
            && !var1.isBlockSolid(var2, var3 + 1, var4);
    }

    private static void method_3797(MobEntity var0, World var1, float var2, float var3, float var4) {
        var0.method_4475();
    }

    public static void spawnMobs(World var0, Biome var1, int var2, int var3, int var4, int var5, Random var6) {
        List var7 = var1.getSpawnEntries(EntityCategory.CREATURE);
        if (!var7.isEmpty()) {
            while (var6.nextFloat() < var1.getMaxSpawnLimit()) {
                SpawnEntry var8 = (SpawnEntry)Weighting.getRandom(var0.random, var7);
                int var9 = var8.minGroupSize + var6.nextInt(1 + var8.maxGroupSize - var8.minGroupSize);
                int var10 = var2 + var6.nextInt(var4);
                int var11 = var3 + var6.nextInt(var5);
                int var12 = var10;
                int var13 = var11;

                for (int var14 = 0; var14 < var9; var14++) {
                    boolean var15 = false;

                    for (int var16 = 0; !var15 && var16 < 4; var16++) {
                        int var17 = var0.method_3708(var10, var11);
                        if (canSpawnAt(EntityCategory.CREATURE, var0, var10, var17, var11)) {
                            float var18 = var10 + 0.5F;
                            float var19 = var17;
                            float var20 = var11 + 0.5F;

                            MobEntity var21;
                            try {
                                var21 = (MobEntity)var8.type.getConstructor(World.class).newInstance(var0);
                            } catch (Exception var23) {
                                var23.printStackTrace();
                                continue;
                            }

                            var21.refreshPositionAndAngles(var18, var19, var20, var6.nextFloat() * 360.0F, 0.0F);
                            var0.spawnEntity(var21);
                            method_3797(var21, var0, var18, var19, var20);
                            var15 = true;
                        }

                        var10 += var6.nextInt(5) - var6.nextInt(5);

                        for (var11 += var6.nextInt(5) - var6.nextInt(5);
                            var10 < var2 || var10 >= var2 + var4 || var11 < var3 || var11 >= var3 + var4;
                            var11 = var13 + var6.nextInt(5) - var6.nextInt(5)
                        ) {
                            var10 = var12 + var6.nextInt(5) - var6.nextInt(5);
                        }
                    }
                }
            }
        }
    }
}

