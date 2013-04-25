package net.minecraft.world;

import java.util.HashMap;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.monster.SkeletonEntity;
import net.minecraft.entity.living.mob.monster.SpiderEntity;
import net.minecraft.entity.living.mob.monster.ZombieEntity;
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
    protected static final Class[] MONSTER_TYPES = new Class[]{SpiderEntity.class, ZombieEntity.class, SkeletonEntity.class};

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

        int var32 = 0;
        Vec3i var33 = var0.getSpawnPoint();

        for (MobCategory var37 : MobCategory.values()) {
            if ((!var37.isPeaceful() || var2)
                && (var37.isPeaceful() || var1)
                && (!var37.isRare() || var3)
                && var0.getEntityCount(var37.getType()) <= var37.getCap() * mobSpawningChunks.size() / 256) {
                label128:
                for (ChunkPos var39 : mobSpawningChunks.keySet()) {
                    if (!(Boolean)mobSpawningChunks.get(var39)) {
                        BlockPos var40 = getRandomPosInChunk(var0, var39.x, var39.z);
                        int var13 = var40.x;
                        int var14 = var40.y;
                        int var15 = var40.z;
                        if (!var0.isSolidBlock(var13, var14, var15) && var0.getMaterial(var13, var14, var15) == var37.getSpawnableMaterial()) {
                            int var16 = 0;

                            for (int var17 = 0; var17 < 3; var17++) {
                                int var18 = var13;
                                int var19 = var14;
                                int var20 = var15;
                                byte var21 = 6;
                                Biome__SpawnEntry var22 = null;

                                for (int var23 = 0; var23 < 4; var23++) {
                                    var18 += var0.random.nextInt(var21) - var0.random.nextInt(var21);
                                    var19 += var0.random.nextInt(1) - var0.random.nextInt(1);
                                    var20 += var0.random.nextInt(var21) - var0.random.nextInt(var21);
                                    if (isValidSpawnPos(var37, var0, var18, var19, var20)) {
                                        float var24 = var18 + 0.5F;
                                        float var25 = var19;
                                        float var26 = var20 + 0.5F;
                                        if (var0.getNearestPlayer(var24, var25, var26, 24.0) == null) {
                                            float var27 = var24 - var33.x;
                                            float var28 = var25 - var33.y;
                                            float var29 = var26 - var33.z;
                                            float var30 = var27 * var27 + var28 * var28 + var29 * var29;
                                            if (!(var30 < 576.0F)) {
                                                if (var22 == null) {
                                                    var22 = var0.pickSpawnEntry(var37, var18, var19, var20);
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

                                                var41.setPositionAndAngles(var24, var25, var26, var0.random.nextFloat() * 360.0F, 0.0F);
                                                if (var41.canSpawn()) {
                                                    var16++;
                                                    var0.addEntity(var41);
                                                    postSpawnEntity(var41, var0, var24, var25, var26);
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

    private static void postSpawnEntity(MobEntity var0, World var1, float var2, float var3, float var4) {
        var0.initialize();
    }

    public static void populateChunk(World var0, Biome var1, int var2, int var3, int var4, int var5, Random var6) {
        List var7 = var1.getSpawnEntries(MobCategory.CREATURE);
        if (!var7.isEmpty()) {
            while (var6.nextFloat() < var1.getAnimalSpawnChance()) {
                Biome__SpawnEntry var8 = (Biome__SpawnEntry)WeightedPicker.pick(var0.random, var7);
                int var9 = var8.minGroupSize + var6.nextInt(1 + var8.maxGroupSize - var8.minGroupSize);
                int var10 = var2 + var6.nextInt(var4);
                int var11 = var3 + var6.nextInt(var5);
                int var12 = var10;
                int var13 = var11;

                for (int var14 = 0; var14 < var9; var14++) {
                    boolean var15 = false;

                    for (int var16 = 0; !var15 && var16 < 4; var16++) {
                        int var17 = var0.getSurfaceHeight(var10, var11);
                        if (isValidSpawnPos(MobCategory.CREATURE, var0, var10, var17, var11)) {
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

                            var21.setPositionAndAngles(var18, var19, var20, var6.nextFloat() * 360.0F, 0.0F);
                            var0.addEntity(var21);
                            postSpawnEntity(var21, var0, var18, var19, var20);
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

