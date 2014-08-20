package net.minecraft.world;

import com.google.common.collect.Sets;
import java.util.List;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.MobEntity__SpawnEnvironment;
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
    private static final int MOB_CAPACITY_CHUNK_AREA = (int)Math.pow(17.0, 2.0);
    private final Set mobSpawningChunks = Sets.newHashSet();

    public int tick(ServerWorld var1, boolean var2, boolean var3, boolean var4) {
        if (!var2 && !var3) {
            return 0;
        }

        this.mobSpawningChunks.clear();
        int var5 = 0;

        for (PlayerEntity var7 : var1.players) {
            if (!var7.isSpectator()) {
                int var8 = MathHelper.floor(var7.x / 16.0);
                int var9 = MathHelper.floor(var7.z / 16.0);
                byte var10 = 8;

                for (int var11 = -var10; var11 <= var10; var11++) {
                    for (int var12 = -var10; var12 <= var10; var12++) {
                        boolean var13 = var11 == -var10 || var11 == var10 || var12 == -var10 || var12 == var10;
                        ChunkPos var14 = new ChunkPos(var11 + var8, var12 + var9);
                        if (!this.mobSpawningChunks.contains(var14)) {
                            var5++;
                            if (!var13 && var1.getWorldBorder().contains(var14)) {
                                this.mobSpawningChunks.add(var14);
                            }
                        }
                    }
                }
            }
        }

        int var36 = 0;
        BlockPos var37 = var1.getSpawnPoint();

        for (MobCategory var41 : MobCategory.values()) {
            if ((!var41.isPeaceful() || var3) && (var41.isPeaceful() || var2) && (!var41.isRare() || var4)) {
                int var42 = var1.getEntityCount(var41.getType());
                int var43 = var41.getCap() * var5 / MOB_CAPACITY_CHUNK_AREA;
                if (var42 <= var43) {
                    label129:
                    for (ChunkPos var15 : this.mobSpawningChunks) {
                        BlockPos var16 = getRandomPosInChunk(var1, var15.x, var15.z);
                        int var17 = var16.getX();
                        int var18 = var16.getY();
                        int var19 = var16.getZ();
                        Block var20 = var1.getBlockState(var16).getBlock();
                        if (!var20.isSolid()) {
                            int var21 = 0;

                            for (int var22 = 0; var22 < 3; var22++) {
                                int var23 = var17;
                                int var24 = var18;
                                int var25 = var19;
                                byte var26 = 6;
                                Biome__SpawnEntry var27 = null;
                                EntityData var28 = null;

                                for (int var29 = 0; var29 < 4; var29++) {
                                    var23 += var1.random.nextInt(var26) - var1.random.nextInt(var26);
                                    var24 += var1.random.nextInt(1) - var1.random.nextInt(1);
                                    var25 += var1.random.nextInt(var26) - var1.random.nextInt(var26);
                                    BlockPos var30 = new BlockPos(var23, var24, var25);
                                    float var31 = var23 + 0.5F;
                                    float var32 = var25 + 0.5F;
                                    if (!var1.isPlayerWithinRange(var31, var24, var32, 24.0) && !(var37.squaredDistanceTo(var31, var24, var32) < 576.0)) {
                                        if (var27 == null) {
                                            var27 = var1.pickSpawnEntry(var41, var30);
                                            if (var27 == null) {
                                                break;
                                            }
                                        }

                                        if (var1.isValidSpawnEntry(var41, var27, var30)) {
                                            MobEntity var33;
                                            try {
                                                var33 = (MobEntity)var27.type.getConstructor(World.class).newInstance(var1);
                                            } catch (Exception var35) {
                                                var35.printStackTrace();
                                                return var36;
                                            }

                                            if (isValidSpawnPos(var33.getSpawnEnvironment(), var1, var30)) {
                                                var33.setPositionAndAngles(var31, var24, var32, var1.random.nextFloat() * 360.0F, 0.0F);
                                                if (var33.canSpawn() && var33.isUnobstructed()) {
                                                    var28 = var33.initialize(var1.getLocalDifficulty(new BlockPos(var33)), var28);
                                                    if (var33.isUnobstructed()) {
                                                        var21++;
                                                        var1.addEntity(var33);
                                                    }

                                                    if (var21 >= var33.getLimitPerChunk()) {
                                                        continue label129;
                                                    }
                                                }

                                                var36 += var21;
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

        return var36;
    }

    protected static BlockPos getRandomPosInChunk(World var0, int var1, int var2) {
        WorldChunk var3 = var0.getChunkAt(var1, var2);
        int var4 = var1 * 16 + var0.random.nextInt(16);
        int var5 = var2 * 16 + var0.random.nextInt(16);
        int var6 = MathHelper.roundUp(var3.getHeight(new BlockPos(var4, 0, var5)) + 1, 16);
        int var7 = var0.random.nextInt(var6 > 0 ? var6 : var3.getHighestSectionOffset() + 16 - 1);
        return new BlockPos(var4, var7, var5);
    }

    public static boolean isValidSpawnPos(MobEntity__SpawnEnvironment var0, World var1, BlockPos var2) {
        if (!var1.getWorldBorder().contains(var2)) {
            return false;
        }

        Block var3 = var1.getBlockState(var2).getBlock();
        if (var0 == MobEntity__SpawnEnvironment.IN_WATER) {
            return var3.getMaterial().isLiquid()
                && var1.getBlockState(var2.down()).getBlock().getMaterial().isLiquid()
                && !var1.getBlockState(var2.up()).getBlock().isSolid();
        }

        BlockPos var4 = var2.down();
        if (!World.hasSolidTop(var1, var4)) {
            return false;
        }

        Block var5 = var1.getBlockState(var4).getBlock();
        boolean var6 = var5 != Blocks.BEDROCK && var5 != Blocks.BARRIER;
        return var6 && !var3.isSolid() && !var3.getMaterial().isLiquid() && !var1.getBlockState(var2.up()).getBlock().isSolid();
    }

    public static void populateChunk(World var0, Biome var1, int var2, int var3, int var4, int var5, Random var6) {
        List var7 = var1.getSpawnEntries(MobCategory.CREATURE);
        if (!var7.isEmpty()) {
            while (var6.nextFloat() < var1.getAnimalSpawnChance()) {
                Biome__SpawnEntry var8 = (Biome__SpawnEntry)WeightedPicker.pick(var0.random, var7);
                int var9 = var8.minGroupSize + var6.nextInt(1 + var8.maxGroupSize - var8.minGroupSize);
                EntityData var10 = null;
                int var11 = var2 + var6.nextInt(var4);
                int var12 = var3 + var6.nextInt(var5);
                int var13 = var11;
                int var14 = var12;

                for (int var15 = 0; var15 < var9; var15++) {
                    boolean var16 = false;

                    for (int var17 = 0; !var16 && var17 < 4; var17++) {
                        BlockPos var18 = var0.getSurfaceHeight(new BlockPos(var11, 0, var12));
                        if (isValidSpawnPos(MobEntity__SpawnEnvironment.ON_GROUND, var0, var18)) {
                            MobEntity var19;
                            try {
                                var19 = (MobEntity)var8.type.getConstructor(World.class).newInstance(var0);
                            } catch (Exception var21) {
                                var21.printStackTrace();
                                continue;
                            }

                            var19.setPositionAndAngles(var11 + 0.5F, var18.getY(), var12 + 0.5F, var6.nextFloat() * 360.0F, 0.0F);
                            var0.addEntity(var19);
                            var10 = var19.initialize(var0.getLocalDifficulty(new BlockPos(var19)), var10);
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

