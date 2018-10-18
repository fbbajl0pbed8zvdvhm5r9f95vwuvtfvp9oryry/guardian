package net.minecraft.world;

import com.google.common.collect.Sets;
import java.util.List;
import java.util.Random;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.SpawnPlacement;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.server.ChunkHolder;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.tag.BlockTags;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.WeightedPicker;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.chunk.WorldChunk;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class NaturalSpawner {
    private static final Logger LOGGER = LogManager.getLogger();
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
                int p = mobCategory.getCap() * i / MOB_CAPACITY_CHUNK_AREA;
                int q = serverWorld.getEntityCount(mobCategory.getType(), p);
                if (q <= p) {
                    BlockPos.Mutable mutable = new BlockPos.Mutable();

                    label152:
                    for (ChunkPos chunkPos2 : this.mobSpawningChunks) {
                        BlockPos blockPos2 = getRandomPosInChunk(serverWorld, chunkPos2.x, chunkPos2.z);
                        int r = blockPos2.getX();
                        int s = blockPos2.getY();
                        int t = blockPos2.getZ();
                        BlockState blockState = serverWorld.getBlockState(blockPos2);
                        if (!blockState.isSolid()) {
                            int u = 0;

                            for (int v = 0; v < 3; v++) {
                                int w = r;
                                int x = s;
                                int y = t;
                                int z = 6;
                                Biome.SpawnEntry spawnEntry = null;
                                EntityData entityData = null;
                                int ab = MathHelper.ceil(Math.random() * 4.0);
                                int bb = 0;

                                for (int cb = 0; cb < ab; cb++) {
                                    w += serverWorld.random.nextInt(6) - serverWorld.random.nextInt(6);
                                    x += serverWorld.random.nextInt(1) - serverWorld.random.nextInt(1);
                                    y += serverWorld.random.nextInt(6) - serverWorld.random.nextInt(6);
                                    mutable.set(w, x, y);
                                    float f = w + 0.5F;
                                    float g = y + 0.5F;
                                    PlayerEntity playerEntity2 = serverWorld.getNearestPlayer(f, g, -1.0);
                                    if (playerEntity2 != null) {
                                        double d = playerEntity2.squaredDistanceTo(f, x, g);
                                        if (!(d <= 576.0) && !(blockPos.squaredDistanceTo(f, x, g) < 576.0)) {
                                            if (spawnEntry == null) {
                                                spawnEntry = serverWorld.pickSpawnEntry(mobCategory, mutable);
                                                if (spawnEntry == null) {
                                                    break;
                                                }

                                                ab = spawnEntry.minGroupSize
                                                    + serverWorld.random.nextInt(1 + spawnEntry.maxGroupSize - spawnEntry.minGroupSize);
                                            }

                                            if (serverWorld.isValidSpawnEntry(mobCategory, spawnEntry, mutable)) {
                                                SpawnPlacement.SpawnEnvironment spawnEnvironment = SpawnPlacement.getEnvironment(spawnEntry.type);
                                                if (spawnEnvironment != null && isValidSpawnPos(spawnEnvironment, serverWorld, mutable, spawnEntry.type)) {
                                                    MobEntity mobEntity;
                                                    try {
                                                        mobEntity = spawnEntry.type.create(serverWorld);
                                                    } catch (Exception exception) {
                                                        LOGGER.warn("Failed to create mob", exception);
                                                        return o;
                                                    }

                                                    mobEntity.setPositionAndAngles(f, x, g, serverWorld.random.nextFloat() * 360.0F, 0.0F);
                                                    if ((d <= 16384.0 || !mobEntity.canDespawn())
                                                        && mobEntity.canSpawn(serverWorld, false)
                                                        && mobEntity.isUnobstructed(serverWorld)) {
                                                        entityData = mobEntity.initialize(
                                                            serverWorld.getLocalDifficulty(new BlockPos(mobEntity)), entityData, null
                                                        );
                                                        if (mobEntity.isUnobstructed(serverWorld)) {
                                                            u++;
                                                            bb++;
                                                            serverWorld.addEntity(mobEntity);
                                                        } else {
                                                            mobEntity.remove();
                                                        }

                                                        if (u >= mobEntity.getLimitPerChunk()) {
                                                            continue label152;
                                                        }

                                                        if (mobEntity.m_47978575(bb)) {
                                                            break;
                                                        }
                                                    }

                                                    o += u;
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
        }

        return o;
    }

    private static BlockPos getRandomPosInChunk(World world, int i, int j) {
        WorldChunk worldChunk = world.getChunkAt(i, j);
        int k = i * 16 + world.random.nextInt(16);
        int l = j * 16 + world.random.nextInt(16);
        int m = worldChunk.getHeight(HeightMap.Type.LIGHT_BLOCKING, k, l) + 1;
        int n = world.random.nextInt(m + 1);
        return new BlockPos(k, n, l);
    }

    public static boolean canSpawnInside(BlockState blockState, FluidState fluidState) {
        if (blockState.blocksAmbientLight()) {
            return false;
        } else if (blockState.isSignalSource()) {
            return false;
        } else {
            return !fluidState.isEmpty() ? false : !blockState.is(BlockTags.RAILS);
        }
    }

    public static boolean isValidSpawnPos(
        SpawnPlacement.SpawnEnvironment spawnEnvironment, WorldView worldView, BlockPos blockPos, @Nullable EntityType<? extends MobEntity> entityType
    ) {
        if (entityType != null && worldView.getWorldBorder().contains(blockPos)) {
            BlockState blockState = worldView.getBlockState(blockPos);
            FluidState fluidState = worldView.getFluidState(blockPos);
            switch (spawnEnvironment) {
                case IN_WATER:
                    return fluidState.is(FluidTags.WATER)
                        && worldView.getFluidState(blockPos.down()).is(FluidTags.WATER)
                        && !worldView.getBlockState(blockPos.up()).isSolid();
                case ON_GROUND:
                default:
                    BlockState blockState2 = worldView.getBlockState(blockPos.down());
                    if (blockState2.isFullBlock() || entityType != null && SpawnPlacement.isValidBlock(entityType, blockState2)) {
                        Block block = blockState2.getBlock();
                        boolean bl = block != Blocks.BEDROCK && block != Blocks.BARRIER;
                        return bl
                            && canSpawnInside(blockState, fluidState)
                            && canSpawnInside(worldView.getBlockState(blockPos.up()), worldView.getFluidState(blockPos.up()));
                    } else {
                        return false;
                    }
            }
        } else {
            return false;
        }
    }

    public static void populateChunk(WorldAccess worldAccess, Biome biome, int i, int j, Random random) {
        List<Biome.SpawnEntry> list = biome.getSpawnEntries(MobCategory.CREATURE);
        if (!list.isEmpty()) {
            int k = i << 4;
            int l = j << 4;

            while (random.nextFloat() < biome.getAnimalSpawnChance()) {
                Biome.SpawnEntry spawnEntry = WeightedPicker.pick(random, list);
                int m = spawnEntry.minGroupSize + random.nextInt(1 + spawnEntry.maxGroupSize - spawnEntry.minGroupSize);
                EntityData entityData = null;
                int n = k + random.nextInt(16);
                int o = l + random.nextInt(16);
                int p = n;
                int q = o;

                for (int r = 0; r < m; r++) {
                    boolean bl = false;

                    for (int s = 0; !bl && s < 4; s++) {
                        BlockPos blockPos = getSpawnPos(worldAccess, spawnEntry.type, n, o);
                        if (isValidSpawnPos(SpawnPlacement.SpawnEnvironment.ON_GROUND, worldAccess, blockPos, spawnEntry.type)) {
                            MobEntity mobEntity;
                            try {
                                mobEntity = spawnEntry.type.create(worldAccess.getWorld());
                            } catch (Exception exception) {
                                LOGGER.warn("Failed to create mob", exception);
                                continue;
                            }

                            double d = MathHelper.clamp(n, (double)k + mobEntity.width, k + 16.0 - mobEntity.width);
                            double e = MathHelper.clamp(o, (double)l + mobEntity.width, l + 16.0 - mobEntity.width);
                            mobEntity.setPositionAndAngles(d, blockPos.getY(), e, random.nextFloat() * 360.0F, 0.0F);
                            if (mobEntity.canSpawn(worldAccess, false) && mobEntity.isUnobstructed(worldAccess)) {
                                entityData = mobEntity.initialize(worldAccess.getLocalDifficulty(new BlockPos(mobEntity)), entityData, null);
                                worldAccess.addEntity(mobEntity);
                                bl = true;
                            }
                        }

                        n += random.nextInt(5) - random.nextInt(5);

                        for (o += random.nextInt(5) - random.nextInt(5);
                            n < k || n >= k + 16 || o < l || o >= l + 16;
                            o = q + random.nextInt(5) - random.nextInt(5)
                        ) {
                            n = p + random.nextInt(5) - random.nextInt(5);
                        }
                    }
                }
            }
        }
    }

    private static BlockPos getSpawnPos(WorldAccess worldAccess, @Nullable EntityType<? extends MobEntity> entityType, int i, int j) {
        BlockPos blockPos = new BlockPos(i, worldAccess.getHeight(SpawnPlacement.getHeightMap(entityType), i, j), j);
        BlockPos blockPos2 = blockPos.down();
        return worldAccess.getBlockState(blockPos2).canWalkThrough(worldAccess, blockPos2, EntityNavigationType.LAND) ? blockPos2 : blockPos;
    }
}

