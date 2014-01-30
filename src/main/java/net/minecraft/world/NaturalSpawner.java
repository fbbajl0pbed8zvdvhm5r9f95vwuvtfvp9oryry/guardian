package net.minecraft.world;

import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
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
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biome__SpawnEntry;
import net.minecraft.world.chunk.WorldChunk;

public final class NaturalSpawner {
    private Map mobSpawningChunks = Maps.newHashMap();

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
            if (!var6.isSpectator()) {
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
        }

        int var32 = 0;
        BlockPos var33 = var1.getSpawnPoint();

        for (MobCategory var37 : MobCategory.values()) {
            if ((!var37.isPeaceful() || var3)
                && (var37.isPeaceful() || var2)
                && (!var37.isRare() || var4)
                && var1.getEntityCount(var37.getType()) <= var37.getCap() * this.mobSpawningChunks.size() / 256) {
                label129:
                for (ChunkPos var39 : this.mobSpawningChunks.keySet()) {
                    if (!(Boolean)this.mobSpawningChunks.get(var39)) {
                        BlockPos var40 = getRandomPosInChunk(var1, var39.x, var39.z);
                        int var14 = var40.getX();
                        int var15 = var40.getY();
                        int var16 = var40.getZ();
                        if (!var1.getBlock(new BlockPos(var14, var15, var16)).isSolid()
                            && var1.getBlock(new BlockPos(var14, var15, var16)).getMaterial() == var37.getSpawnableMaterial()) {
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
                                    if (isValidSpawnPos(var37, var1, new BlockPos(var19, var20, var21))) {
                                        float var26 = var19 + 0.5F;
                                        float var27 = var20;
                                        float var28 = var21 + 0.5F;
                                        if (var1.getNearestPlayer(var26, var27, var28, 24.0) == null) {
                                            double var29 = var33.squaredDistanceTo(var26, var27, var28);
                                            if (!(var29 < 576.0)) {
                                                if (var23 == null) {
                                                    var23 = var1.pickSpawnEntry(var37, new BlockPos(var19, var20, var21));
                                                    if (var23 == null) {
                                                        break;
                                                    }
                                                }

                                                try {
                                                    var41 = (MobEntity)var23.type.getConstructor(World.class).newInstance(var1);
                                                } catch (Exception var31) {
                                                    var31.printStackTrace();
                                                    return var32;
                                                }

                                                var41.setPositionAndAngles(var26, var27, var28, var1.random.nextFloat() * 360.0F, 0.0F);
                                                if (var41.canSpawn()) {
                                                    var17++;
                                                    var1.addEntity(var41);
                                                    var24 = var41.initialize(var24);
                                                    if (var17 >= var41.getLimitPerChunk()) {
                                                        continue label129;
                                                    }
                                                }

                                                var32 += var17;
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

    public static boolean isValidSpawnPos(MobCategory var0, World var1, BlockPos var2) {
        Block var3 = var1.getBlock(var2);
        if (var0.getSpawnableMaterial() == Material.WATER) {
            return var3.getMaterial().isLiquid() && var1.getBlock(var2.down()).getMaterial().isLiquid() && !var1.getBlock(var2.up()).isSolid();
        }

        BlockPos var4 = var2.down();
        return !World.hasSolidTop(var1, var4)
            ? false
            : var1.getBlock(var4) != Blocks.BEDROCK && !var3.isSolid() && !var3.getMaterial().isLiquid() && !var1.getBlock(var2.up()).isSolid();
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
                        int var18 = var0.getSurfaceHeight(new BlockPos(var11, 0, var12)).getY();
                        if (isValidSpawnPos(MobCategory.CREATURE, var0, new BlockPos(var11, var18, var12))) {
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

