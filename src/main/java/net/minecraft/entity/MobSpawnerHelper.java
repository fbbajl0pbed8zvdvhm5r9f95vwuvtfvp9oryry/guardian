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
import net.minecraft.entity.passive.OcelotEntity;
import net.minecraft.entity.passive.SheepEntity;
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

    public static final int method_3796(ServerWorld var0, boolean var1, boolean var2) {
        if (!var1 && !var2) {
            return 0;
        }

        field_4593.clear();

        for (int var3 = 0; var3 < var0.playerEntities.size(); var3++) {
            PlayerEntity var4 = (PlayerEntity)var0.playerEntities.get(var3);
            int var5 = MathHelper.floor(var4.x / 16.0);
            int var6 = MathHelper.floor(var4.z / 16.0);
            byte var7 = 8;

            for (int var8 = -var7; var8 <= var7; var8++) {
                for (int var9 = -var7; var9 <= var7; var9++) {
                    boolean var10 = var8 == -var7 || var8 == var7 || var9 == -var7 || var9 == var7;
                    ChunkPos var11 = new ChunkPos(var8 + var5, var9 + var6);
                    if (!var10) {
                        field_4593.put(var11, false);
                    } else if (!field_4593.containsKey(var11)) {
                        field_4593.put(var11, true);
                    }
                }
            }
        }

        int var31 = 0;
        BlockPos var32 = var0.getWorldSpawnPos();

        for (EntityCategory var36 : EntityCategory.values()) {
            if ((!var36.isHostile() || var2)
                && (var36.isHostile() || var1)
                && var0.getPersistentEntityCount(var36.getCategoryClass()) <= var36.getSpawnCap() * field_4593.size() / 256) {
                label123:
                for (ChunkPos var38 : field_4593.keySet()) {
                    if (!(Boolean)field_4593.get(var38)) {
                        Vec3i var39 = getRandomPosInChunk(var0, var38.x, var38.z);
                        int var12 = var39.x;
                        int var13 = var39.y;
                        int var14 = var39.z;
                        if (!var0.isBlockSolid(var12, var13, var14) && var0.getMaterial(var12, var13, var14) == var36.getMaterial()) {
                            int var15 = 0;

                            for (int var16 = 0; var16 < 3; var16++) {
                                int var17 = var12;
                                int var18 = var13;
                                int var19 = var14;
                                byte var20 = 6;
                                SpawnEntry var21 = null;

                                for (int var22 = 0; var22 < 4; var22++) {
                                    var17 += var0.random.nextInt(var20) - var0.random.nextInt(var20);
                                    var18 += var0.random.nextInt(1) - var0.random.nextInt(1);
                                    var19 += var0.random.nextInt(var20) - var0.random.nextInt(var20);
                                    if (canSpawnAt(var36, var0, var17, var18, var19)) {
                                        float var23 = var17 + 0.5F;
                                        float var24 = var18;
                                        float var25 = var19 + 0.5F;
                                        if (var0.getClosestPlayer(var23, var24, var25, 24.0) == null) {
                                            float var26 = var23 - var32.x;
                                            float var27 = var24 - var32.y;
                                            float var28 = var25 - var32.z;
                                            float var29 = var26 * var26 + var27 * var27 + var28 * var28;
                                            if (!(var29 < 576.0F)) {
                                                if (var21 == null) {
                                                    var21 = var0.method_2136(var36, var17, var18, var19);
                                                    if (var21 == null) {
                                                        break;
                                                    }
                                                }

                                                try {
                                                    var40 = (MobEntity)var21.type.getConstructor(World.class).newInstance(var0);
                                                } catch (Exception var30) {
                                                    var30.printStackTrace();
                                                    return var31;
                                                }

                                                var40.refreshPositionAndAngles(var23, var24, var25, var0.random.nextFloat() * 360.0F, 0.0F);
                                                if (var40.canSpawn()) {
                                                    var15++;
                                                    var0.spawnEntity(var40);
                                                    method_3797(var40, var0, var23, var24, var25);
                                                    if (var15 >= var40.getLimitPerChunk()) {
                                                        continue label123;
                                                    }
                                                }

                                                var31 += var15;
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

        return var31;
    }

    public static boolean canSpawnAt(EntityCategory var0, World var1, int var2, int var3, int var4) {
        if (var0.getMaterial() == Material.WATER) {
            return var1.getMaterial(var2, var3, var4).isFluid() && !var1.isBlockSolid(var2, var3 + 1, var4);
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
        if (var0 instanceof SpiderEntity && var1.random.nextInt(100) == 0) {
            SkeletonEntity var7 = new SkeletonEntity(var1);
            var7.refreshPositionAndAngles(var2, var3, var4, var0.yaw, 0.0F);
            var1.spawnEntity(var7);
            var7.startRiding(var0);
        } else if (var0 instanceof SheepEntity) {
            ((SheepEntity)var0).method_2862(SheepEntity.method_2861(var1.random));
        } else if (var0 instanceof OcelotEntity && var1.random.nextInt(7) == 0) {
            for (int var5 = 0; var5 < 2; var5++) {
                OcelotEntity var6 = new OcelotEntity(var1);
                var6.refreshPositionAndAngles(var2, var3, var4, var0.yaw, 0.0F);
                var6.setAge(-24000);
                var1.spawnEntity(var6);
            }
        }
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

