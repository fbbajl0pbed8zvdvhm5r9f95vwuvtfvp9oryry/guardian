package net.minecraft.world;

import java.util.List;
import java.util.Objects;
import java.util.Random;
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
import net.minecraft.tag.BlockTags;
import net.minecraft.tag.FluidTags;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.util.WeightedPicker;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkGenerator;
import net.minecraft.world.chunk.WorldChunk;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class NaturalSpawner {
    private static final Logger LOGGER = LogManager.getLogger();

    public static void tick(MobCategory mobCategory, World world, WorldChunk worldChunk, BlockPos blockPos) {
        ChunkGenerator<?> chunkGenerator = world.getChunkSource().getGenerator();
        int i = 0;
        BlockPos blockPos2 = getRandomPosInChunk(world, worldChunk);
        int j = blockPos2.getX();
        int k = blockPos2.getY();
        int l = blockPos2.getZ();
        BlockState blockState = worldChunk.getBlockState(blockPos2);
        if (!blockState.isSolid()) {
            BlockPos.Mutable mutable = new BlockPos.Mutable();

            for (int m = 0; m < 3; m++) {
                int n = j;
                int o = k;
                int p = l;
                int q = 6;
                Biome.SpawnEntry spawnEntry = null;
                EntityData entityData = null;
                int r = MathHelper.ceil(Math.random() * 4.0);
                int s = 0;

                for (int t = 0; t < r; t++) {
                    n += world.random.nextInt(6) - world.random.nextInt(6);
                    o += world.random.nextInt(1) - world.random.nextInt(1);
                    p += world.random.nextInt(6) - world.random.nextInt(6);
                    mutable.set(n, o, p);
                    float f = n + 0.5F;
                    float g = p + 0.5F;
                    PlayerEntity playerEntity = world.getNearestPlayer(f, g, -1.0);
                    if (playerEntity != null) {
                        double d = playerEntity.squaredDistanceTo(f, o, g);
                        if (!(d <= 576.0) && !(blockPos.squaredDistanceTo(f, o, g) < 576.0)) {
                            ChunkPos chunkPos = new ChunkPos(mutable);
                            if (Objects.equals(chunkPos, worldChunk.getPos())) {
                                if (spawnEntry == null) {
                                    spawnEntry = m_74958676(chunkGenerator, mobCategory, world.random, mutable);
                                    if (spawnEntry == null) {
                                        break;
                                    }

                                    r = spawnEntry.minGroupSize + world.random.nextInt(1 + spawnEntry.maxGroupSize - spawnEntry.minGroupSize);
                                }

                                if (m_07221808(chunkGenerator, mobCategory, spawnEntry, mutable)) {
                                    SpawnPlacement.SpawnEnvironment spawnEnvironment = SpawnPlacement.getEnvironment(spawnEntry.type);
                                    if (spawnEnvironment != null && isValidSpawnPos(spawnEnvironment, world, mutable, spawnEntry.type)) {
                                        MobEntity mobEntity;
                                        try {
                                            mobEntity = spawnEntry.type.create(world);
                                        } catch (Exception exception) {
                                            LOGGER.warn("Failed to create mob", exception);
                                            return;
                                        }

                                        mobEntity.setPositionAndAngles(f, o, g, world.random.nextFloat() * 360.0F, 0.0F);
                                        if ((d <= 16384.0 || !mobEntity.canDespawn())
                                            && mobEntity.canSpawn(world, C_31453009.NATURAL)
                                            && mobEntity.isUnobstructed(world)) {
                                            entityData = mobEntity.initialize(
                                                world, world.getLocalDifficulty(new BlockPos(mobEntity)), C_31453009.NATURAL, entityData, null
                                            );
                                            if (mobEntity.isUnobstructed(world)) {
                                                i++;
                                                s++;
                                                world.addEntity(mobEntity);
                                            } else {
                                                mobEntity.remove();
                                            }

                                            if (i >= mobEntity.getLimitPerChunk()) {
                                                return;
                                            }

                                            if (mobEntity.m_47978575(s)) {
                                                break;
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

    @Nullable
    private static Biome.SpawnEntry m_74958676(ChunkGenerator<?> chunkGenerator, MobCategory mobCategory, Random random, BlockPos blockPos) {
        List<Biome.SpawnEntry> list = chunkGenerator.getSpawnEntries(mobCategory, blockPos);
        return list.isEmpty() ? null : WeightedPicker.pick(random, list);
    }

    private static boolean m_07221808(ChunkGenerator<?> chunkGenerator, MobCategory mobCategory, Biome.SpawnEntry spawnEntry, BlockPos blockPos) {
        List<Biome.SpawnEntry> list = chunkGenerator.getSpawnEntries(mobCategory, blockPos);
        return list != null && !list.isEmpty() ? list.contains(spawnEntry) : false;
    }

    private static BlockPos getRandomPosInChunk(World world, WorldChunk worldChunk) {
        int i = worldChunk.chunkX * 16 + world.random.nextInt(16);
        int j = worldChunk.chunkZ * 16 + world.random.nextInt(16);
        int k = world.random.nextInt(256);
        return new BlockPos(i, k, j);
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
                            if (mobEntity.canSpawn(worldAccess, C_31453009.CHUNK_GENERATION) && mobEntity.isUnobstructed(worldAccess)) {
                                entityData = mobEntity.initialize(
                                    worldAccess, worldAccess.getLocalDifficulty(new BlockPos(mobEntity)), C_31453009.CHUNK_GENERATION, entityData, null
                                );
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

