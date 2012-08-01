package net.minecraft.world;

import java.util.HashMap;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.mob.MobCategory;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.monster.SkeletonEntity;
import net.minecraft.entity.mob.monster.SpiderEntity;
import net.minecraft.entity.mob.monster.ZombieEntity;
import net.minecraft.entity.mob.passive.animal.SheepEntity;
import net.minecraft.entity.mob.passive.animal.tameable.OcelotEntity;
import net.minecraft.entity.mob.player.PlayerEntity;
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

    public static final int tick(ServerWorld var0, boolean var1, boolean var2) {
        if (!var1 && !var2) {
            return 0;
        }

        mobSpawningChunks.clear();

        for (int var3 = 0; var3 < var0.players.size(); var3++) {
            PlayerEntity var4 = (PlayerEntity)var0.players.get(var3);
            int var5 = MathHelper.floor(var4.x / 16.0);
            int var6 = MathHelper.floor(var4.z / 16.0);
            byte var7 = 8;

            for (int var8 = -var7; var8 <= var7; var8++) {
                for (int var9 = -var7; var9 <= var7; var9++) {
                    boolean var10 = var8 == -var7 || var8 == var7 || var9 == -var7 || var9 == var7;
                    ChunkPos var11 = new ChunkPos(var8 + var5, var9 + var6);
                    if (!var10) {
                        mobSpawningChunks.put(var11, false);
                    } else if (!mobSpawningChunks.containsKey(var11)) {
                        mobSpawningChunks.put(var11, true);
                    }
                }
            }
        }

        int var31 = 0;
        Vec3i var32 = var0.getSpawnPoint();

        for (MobCategory var36 : MobCategory.values()) {
            if ((!var36.isPeaceful() || var2)
                && (var36.isPeaceful() || var1)
                && var0.getEntityCount(var36.getType()) <= var36.getCap() * mobSpawningChunks.size() / 256) {
                label123:
                for (ChunkPos var38 : mobSpawningChunks.keySet()) {
                    if (!(Boolean)mobSpawningChunks.get(var38)) {
                        BlockPos var39 = getRandomPosInChunk(var0, var38.x, var38.z);
                        int var12 = var39.x;
                        int var13 = var39.y;
                        int var14 = var39.z;
                        if (!var0.isSolidBlock(var12, var13, var14) && var0.getMaterial(var12, var13, var14) == var36.getSpawnableMaterial()) {
                            int var15 = 0;

                            for (int var16 = 0; var16 < 3; var16++) {
                                int var17 = var12;
                                int var18 = var13;
                                int var19 = var14;
                                byte var20 = 6;
                                Biome__SpawnEntry var21 = null;

                                for (int var22 = 0; var22 < 4; var22++) {
                                    var17 += var0.random.nextInt(var20) - var0.random.nextInt(var20);
                                    var18 += var0.random.nextInt(1) - var0.random.nextInt(1);
                                    var19 += var0.random.nextInt(var20) - var0.random.nextInt(var20);
                                    if (isValidSpawnPos(var36, var0, var17, var18, var19)) {
                                        float var23 = var17 + 0.5F;
                                        float var24 = var18;
                                        float var25 = var19 + 0.5F;
                                        if (var0.getNearestPlayer(var23, var24, var25, 24.0) == null) {
                                            float var26 = var23 - var32.x;
                                            float var27 = var24 - var32.y;
                                            float var28 = var25 - var32.z;
                                            float var29 = var26 * var26 + var27 * var27 + var28 * var28;
                                            if (!(var29 < 576.0F)) {
                                                if (var21 == null) {
                                                    var21 = var0.pickSpawnEntry(var36, var17, var18, var19);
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

                                                var40.setPositionAndAngles(var23, var24, var25, var0.random.nextFloat() * 360.0F, 0.0F);
                                                if (var40.canSpawn()) {
                                                    var15++;
                                                    var0.addEntity(var40);
                                                    postSpawnEntity(var40, var0, var23, var24, var25);
                                                    if (var15 >= var40.maxSpawnedPerChunk()) {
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

    public static boolean isValidSpawnPos(MobCategory var0, World var1, int var2, int var3, int var4) {
        if (var0.getSpawnableMaterial() == Material.WATER) {
            return var1.getMaterial(var2, var3, var4).isLiquid() && !var1.isSolidBlock(var2, var3 + 1, var4);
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
        if (var0 instanceof SpiderEntity && var1.random.nextInt(100) == 0) {
            SkeletonEntity var7 = new SkeletonEntity(var1);
            var7.setPositionAndAngles(var2, var3, var4, var0.yaw, 0.0F);
            var1.addEntity(var7);
            var7.startRiding(var0);
        } else if (var0 instanceof SheepEntity) {
            ((SheepEntity)var0).setColor(SheepEntity.pickColor(var1.random));
        } else if (var0 instanceof OcelotEntity && var1.random.nextInt(7) == 0) {
            for (int var5 = 0; var5 < 2; var5++) {
                OcelotEntity var6 = new OcelotEntity(var1);
                var6.setPositionAndAngles(var2, var3, var4, var0.yaw, 0.0F);
                var6.setBreedingAge(-24000);
                var1.addEntity(var6);
            }
        }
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

