package net.minecraft.world;

import java.util.HashMap;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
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
    private HashMap mobSpawningChunks = new HashMap();

    protected static BlockPos getRandomPosInChunk(World var0, int var1, int var2) {
        WorldChunk var3 = var0.getChunkAt(var1, var2);
        int var4 = var1 * 16 + var0.random.nextInt(16);
        int var5 = var2 * 16 + var0.random.nextInt(16);
        int var6 = var0.random.nextInt(var3 == null ? var0.getDimensionHeight() : var3.getHighestSectionOffset() + 16 - 1);
        return new BlockPos(var4, var6, var5);
    }

    public int tick(ServerWorld var1, boolean var2, boolean var3, boolean var4) {
        if (!var2 && !var3) {
            return 0;
        }

        this.mobSpawningChunks.clear();

        for (int var5 = 0; var5 < var1.players.size(); var5++) {
            PlayerEntity var6 = (PlayerEntity)var1.players.get(var5);
            int var7 = MathHelper.floor(var6.x / 16.0);
            int var8 = MathHelper.floor(var6.z / 16.0);
            byte var9 = 8;

            for (int var10 = -var9; var10 <= var9; var10++) {
                for (int var11 = -var9; var11 <= var9; var11++) {
                    boolean var12 = var10 == -var9 || var10 == var9 || var11 == -var9 || var11 == var9;
                    ChunkPos var13 = new ChunkPos(var10 + var7, var11 + var8);
                    if (!var12) {
                        this.mobSpawningChunks.put(var13, false);
                    } else if (!this.mobSpawningChunks.containsKey(var13)) {
                        this.mobSpawningChunks.put(var13, true);
                    }
                }
            }
        }

        int var34 = 0;
        Vec3i var35 = var1.getSpawnPoint();

        for (MobCategory var39 : MobCategory.values()) {
            if ((!var39.isPeaceful() || var3)
                && (var39.isPeaceful() || var2)
                && (!var39.isRare() || var4)
                && var1.getEntityCount(var39.getType()) <= var39.getCap() * this.mobSpawningChunks.size() / 256) {
                label128:
                for (ChunkPos var41 : this.mobSpawningChunks.keySet()) {
                    if (!(Boolean)this.mobSpawningChunks.get(var41)) {
                        BlockPos var42 = getRandomPosInChunk(var1, var41.x, var41.z);
                        int var14 = var42.x;
                        int var15 = var42.y;
                        int var16 = var42.z;
                        if (!var1.getBlock(var14, var15, var16).isSolid() && var1.getBlock(var14, var15, var16).getMaterial() == var39.getSpawnableMaterial()) {
                            int var17 = 0;

                            for (int var18 = 0; var18 < 3; var18++) {
                                int var19 = var14;
                                int var20 = var15;
                                int var21 = var16;
                                byte var22 = 6;
                                Biome__SpawnEntry var23 = null;
                                EntityData var24 = null;

                                for (int var25 = 0; var25 < 4; var25++) {
                                    var19 += var1.random.nextInt(var22) - var1.random.nextInt(var22);
                                    var20 += var1.random.nextInt(1) - var1.random.nextInt(1);
                                    var21 += var1.random.nextInt(var22) - var1.random.nextInt(var22);
                                    if (isValidSpawnPos(var39, var1, var19, var20, var21)) {
                                        float var26 = var19 + 0.5F;
                                        float var27 = var20;
                                        float var28 = var21 + 0.5F;
                                        if (var1.getNearestPlayer(var26, var27, var28, 24.0) == null) {
                                            float var29 = var26 - var35.x;
                                            float var30 = var27 - var35.y;
                                            float var31 = var28 - var35.z;
                                            float var32 = var29 * var29 + var30 * var30 + var31 * var31;
                                            if (!(var32 < 576.0F)) {
                                                if (var23 == null) {
                                                    var23 = var1.pickSpawnEntry(var39, var19, var20, var21);
                                                    if (var23 == null) {
                                                        break;
                                                    }
                                                }

                                                try {
                                                    var43 = (MobEntity)var23.type.getConstructor(World.class).newInstance(var1);
                                                } catch (Exception var33) {
                                                    var33.printStackTrace();
                                                    return var34;
                                                }

                                                var43.setPositionAndAngles(var26, var27, var28, var1.random.nextFloat() * 360.0F, 0.0F);
                                                if (var43.canSpawn()) {
                                                    var17++;
                                                    var1.addEntity(var43);
                                                    var24 = var43.initialize(var24);
                                                    if (var17 >= var43.getLimitPerChunk()) {
                                                        continue label128;
                                                    }
                                                }

                                                var34 += var17;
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

        return var34;
    }

    public static boolean isValidSpawnPos(MobCategory var0, World var1, int var2, int var3, int var4) {
        if (var0.getSpawnableMaterial() == Material.WATER) {
            return var1.getBlock(var2, var3, var4).getMaterial().isLiquid()
                && var1.getBlock(var2, var3 - 1, var4).getMaterial().isLiquid()
                && !var1.getBlock(var2, var3 + 1, var4).isSolid();
        }

        if (!World.hasSolidTop(var1, var2, var3 - 1, var4)) {
            return false;
        }

        Block var5 = var1.getBlock(var2, var3 - 1, var4);
        return var5 != Blocks.BEDROCK
            && !var1.getBlock(var2, var3, var4).isSolid()
            && !var1.getBlock(var2, var3, var4).getMaterial().isLiquid()
            && !var1.getBlock(var2, var3 + 1, var4).isSolid();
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

