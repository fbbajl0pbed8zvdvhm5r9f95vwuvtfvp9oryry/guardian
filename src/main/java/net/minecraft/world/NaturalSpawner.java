package net.minecraft.world;

import com.google.common.collect.Sets;
import java.util.List;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.AbstractRailBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.SpawnPlacement;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.ChunkHolder;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.WeightedPicker;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.WorldChunk;

public final class NaturalSpawner {
    private static final int MOB_CAPACITY_CHUNK_AREA = (int)Math.pow(17.0, 2.0);
    private final Set<ChunkPos> mobSpawningChunks = Sets.newHashSet();

    public int tick(ServerWorld serverWorld, boolean bl, boolean bl2, boolean bl3) {
        if (!bl && !bl2) {
            return 0;
        }

        this.mobSpawningChunks.clear();
        int i = 0;

        for (PlayerEntity playerEntity : serverWorld.players) {
            if (!playerEntity.isSpectator()) {
                int j = MathHelper.floor(playerEntity.x / 16.0);
                int k = MathHelper.floor(playerEntity.z / 16.0);
                int l = 8;

                for (int m = -8; m <= 8; m++) {
                    for (int n = -8; n <= 8; n++) {
                        boolean bl4 = m == -8 || m == 8 || n == -8 || n == 8;
                        ChunkPos chunkPos = new ChunkPos(m + j, n + k);
                        if (!this.mobSpawningChunks.contains(chunkPos)) {
                            i++;
                            if (!bl4 && serverWorld.getWorldBorder().contains(chunkPos)) {
                                ChunkHolder chunkHolder = serverWorld.getChunkMap().getChunk(chunkPos.x, chunkPos.z);
                                if (chunkHolder != null && chunkHolder.isPopulated()) {
                                    this.mobSpawningChunks.add(chunkPos);
                                }
                            }
                        }
                    }
                }
            }
        }

        int o = 0;
        BlockPos blockPos = serverWorld.getSpawnPoint();

        for (MobCategory mobCategory : MobCategory.values()) {
            if ((!mobCategory.isPeaceful() || bl2) && (mobCategory.isPeaceful() || bl) && (!mobCategory.isRare() || bl3)) {
                int r = serverWorld.getEntityCount(mobCategory.getType());
                int s = mobCategory.getCap() * i / MOB_CAPACITY_CHUNK_AREA;
                if (r <= s) {
                    BlockPos.Mutable mutable = new BlockPos.Mutable();

                    label134:
                    for (ChunkPos chunkPos2 : this.mobSpawningChunks) {
                        BlockPos blockPos2 = getRandomPosInChunk(serverWorld, chunkPos2.x, chunkPos2.z);
                        int t = blockPos2.getX();
                        int u = blockPos2.getY();
                        int v = blockPos2.getZ();
                        BlockState blockState = serverWorld.getBlockState(blockPos2);
                        if (!blockState.isSolid()) {
                            int w = 0;

                            for (int x = 0; x < 3; x++) {
                                int y = t;
                                int z = u;
                                int ab = v;
                                int bb = 6;
                                Biome.SpawnEntry spawnEntry = null;
                                EntityData entityData = null;
                                int cb = MathHelper.ceil(Math.random() * 4.0);

                                for (int db = 0; db < cb; db++) {
                                    y += serverWorld.random.nextInt(6) - serverWorld.random.nextInt(6);
                                    z += serverWorld.random.nextInt(1) - serverWorld.random.nextInt(1);
                                    ab += serverWorld.random.nextInt(6) - serverWorld.random.nextInt(6);
                                    mutable.set(y, z, ab);
                                    float f = y + 0.5F;
                                    float g = ab + 0.5F;
                                    if (!serverWorld.isPlayerWithinRange(f, z, g, 24.0) && !(blockPos.squaredDistanceTo(f, z, g) < 576.0)) {
                                        if (spawnEntry == null) {
                                            spawnEntry = serverWorld.pickSpawnEntry(mobCategory, mutable);
                                            if (spawnEntry == null) {
                                                break;
                                            }
                                        }

                                        if (serverWorld.isValidSpawnEntry(mobCategory, spawnEntry, mutable)
                                            && isValidSpawnPos(SpawnPlacement.getEnvironment(spawnEntry.type), serverWorld, mutable)) {
                                            MobEntity mobEntity;
                                            try {
                                                mobEntity = spawnEntry.type.getConstructor(World.class).newInstance(serverWorld);
                                            } catch (Exception exception) {
                                                exception.printStackTrace();
                                                return o;
                                            }

                                            mobEntity.setPositionAndAngles(f, z, g, serverWorld.random.nextFloat() * 360.0F, 0.0F);
                                            if (mobEntity.canSpawn() && mobEntity.isUnobstructed()) {
                                                entityData = mobEntity.initialize(serverWorld.getLocalDifficulty(new BlockPos(mobEntity)), entityData);
                                                if (mobEntity.isUnobstructed()) {
                                                    w++;
                                                    serverWorld.addEntity(mobEntity);
                                                } else {
                                                    mobEntity.remove();
                                                }

                                                if (w >= mobEntity.getLimitPerChunk()) {
                                                    continue label134;
                                                }
                                            }

                                            o += w;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return o;
    }

    private static BlockPos getRandomPosInChunk(World world, int i, int j) {
        WorldChunk worldChunk = world.getChunkAt(i, j);
        int k = i * 16 + world.random.nextInt(16);
        int l = j * 16 + world.random.nextInt(16);
        int m = MathHelper.roundUp(worldChunk.getHeight(new BlockPos(k, 0, l)) + 1, 16);
        int n = world.random.nextInt(m > 0 ? m : worldChunk.getHighestSectionOffset() + 16 - 1);
        return new BlockPos(k, n, l);
    }

    public static boolean canSpawnInside(BlockState blockState) {
        if (blockState.blocksAmbientLight()) {
            return false;
        } else if (blockState.isSignalSource()) {
            return false;
        } else {
            return blockState.getMaterial().isLiquid() ? false : !AbstractRailBlock.isRail(blockState);
        }
    }

    public static boolean isValidSpawnPos(MobEntity.SpawnEnvironment spawnEnvironment, World world, BlockPos blockPos) {
        if (!world.getWorldBorder().contains(blockPos)) {
            return false;
        }

        BlockState blockState = world.getBlockState(blockPos);
        if (spawnEnvironment == MobEntity.SpawnEnvironment.IN_WATER) {
            return blockState.getMaterial() == Material.WATER
                && world.getBlockState(blockPos.down()).getMaterial() == Material.WATER
                && !world.getBlockState(blockPos.up()).isSolid();
        }

        BlockPos blockPos2 = blockPos.down();
        if (!world.getBlockState(blockPos2).isFullBlock()) {
            return false;
        }

        Block block = world.getBlockState(blockPos2).getBlock();
        boolean bl = block != Blocks.BEDROCK && block != Blocks.BARRIER;
        return bl && canSpawnInside(blockState) && canSpawnInside(world.getBlockState(blockPos.up()));
    }

    public static void populateChunk(World world, Biome biome, int i, int j, int k, int l, Random random) {
        List<Biome.SpawnEntry> list = biome.getSpawnEntries(MobCategory.CREATURE);
        if (!list.isEmpty()) {
            while (random.nextFloat() < biome.getAnimalSpawnChance()) {
                Biome.SpawnEntry spawnEntry = WeightedPicker.pick(world.random, list);
                int m = spawnEntry.minGroupSize + random.nextInt(1 + spawnEntry.maxGroupSize - spawnEntry.minGroupSize);
                EntityData entityData = null;
                int n = i + random.nextInt(k);
                int o = j + random.nextInt(l);
                int p = n;
                int q = o;

                for (int r = 0; r < m; r++) {
                    boolean bl = false;

                    for (int s = 0; !bl && s < 4; s++) {
                        BlockPos blockPos = world.getSurfaceHeight(new BlockPos(n, 0, o));
                        if (isValidSpawnPos(MobEntity.SpawnEnvironment.ON_GROUND, world, blockPos)) {
                            MobEntity mobEntity;
                            try {
                                mobEntity = spawnEntry.type.getConstructor(World.class).newInstance(world);
                            } catch (Exception exception) {
                                exception.printStackTrace();
                                continue;
                            }

                            mobEntity.setPositionAndAngles(n + 0.5F, blockPos.getY(), o + 0.5F, random.nextFloat() * 360.0F, 0.0F);
                            world.addEntity(mobEntity);
                            entityData = mobEntity.initialize(world.getLocalDifficulty(new BlockPos(mobEntity)), entityData);
                            bl = true;
                        }

                        n += random.nextInt(5) - random.nextInt(5);

                        for (o += random.nextInt(5) - random.nextInt(5);
                            n < i || n >= i + k || o < j || o >= j + k;
                            o = q + random.nextInt(5) - random.nextInt(5)
                        ) {
                            n = p + random.nextInt(5) - random.nextInt(5);
                        }
                    }
                }
            }
        }
    }
}

