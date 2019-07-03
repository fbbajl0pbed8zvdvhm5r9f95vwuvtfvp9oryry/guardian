package net.minecraft.world;

import java.util.List;
import java.util.Objects;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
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
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.chunk.WorldChunk;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class NaturalSpawner {
    private static final Logger LOGGER = LogManager.getLogger();

    public static void tick(MobCategory mobCategory, World world, WorldChunk worldChunk, BlockPos blockPos) {
        AbstractChunkGenerator<?> abstractChunkGenerator = world.getChunkSource().getGenerator();
        int i = 0;
        BlockPos blockPos2 = getRandomPosInChunk(world, worldChunk);
        int j = blockPos2.getX();
        int k = blockPos2.getY();
        int l = blockPos2.getZ();
        if (k >= 1) {
            BlockState blockState = worldChunk.getBlockState(blockPos2);
            if (!blockState.isSolid(worldChunk, blockPos2)) {
                BlockPos.Mutable mutable = new BlockPos.Mutable();
                int m = 0;

                while (m < 3) {
                    int n = j;
                    int o = l;
                    int p = 6;
                    Biome.SpawnEntry spawnEntry = null;
                    EntityData entityData = null;
                    int q = MathHelper.ceil(Math.random() * 4.0);
                    int r = 0;
                    int s = 0;

                    while (true) {
                        label115: {
                            label114:
                            if (s < q) {
                                n += world.random.nextInt(6) - world.random.nextInt(6);
                                o += world.random.nextInt(6) - world.random.nextInt(6);
                                mutable.set(n, k, o);
                                float f = n + 0.5F;
                                float g = o + 0.5F;
                                PlayerEntity playerEntity = world.m_19765104(f, g, -1.0);
                                if (playerEntity == null) {
                                    break label115;
                                }

                                double d = playerEntity.squaredDistanceTo(f, k, g);
                                if (d <= 576.0 || blockPos.m_69706092(new Vec3d(f, k, g), 24.0)) {
                                    break label115;
                                }

                                ChunkPos chunkPos = new ChunkPos(mutable);
                                if (!Objects.equals(chunkPos, worldChunk.getPos()) && !world.getChunkSource().m_15297547(chunkPos)) {
                                    break label115;
                                }

                                if (spawnEntry == null) {
                                    spawnEntry = m_74958676(abstractChunkGenerator, mobCategory, world.random, mutable);
                                    if (spawnEntry == null) {
                                        break label114;
                                    }

                                    q = spawnEntry.minGroupSize + world.random.nextInt(1 + spawnEntry.maxGroupSize - spawnEntry.minGroupSize);
                                }

                                if (spawnEntry.type.getType() == MobCategory.MISC || !spawnEntry.type.m_07811011() && d > 16384.0) {
                                    break label115;
                                }

                                EntityType<?> entityType = spawnEntry.type;
                                if (!entityType.isSummonable() || !m_07221808(abstractChunkGenerator, mobCategory, spawnEntry, mutable)) {
                                    break label115;
                                }

                                SpawnPlacement.SpawnEnvironment spawnEnvironment = SpawnPlacement.getEnvironment(entityType);
                                if (!isValidSpawnPos(spawnEnvironment, world, mutable, entityType)
                                    || !SpawnPlacement.m_09795678(entityType, world, C_31453009.NATURAL, mutable, world.random)
                                    || !world.m_66858147(entityType.m_03147621(f, k, g))) {
                                    break label115;
                                }

                                MobEntity mobEntity;
                                try {
                                    Entity entity = entityType.create(world);
                                    if (!(entity instanceof MobEntity)) {
                                        throw new IllegalStateException("Trying to spawn a non-mob: " + Registry.ENTITY_TYPE.getKey(entityType));
                                    }

                                    mobEntity = (MobEntity)entity;
                                } catch (Exception exception) {
                                    LOGGER.warn("Failed to create mob", exception);
                                    return;
                                }

                                mobEntity.setPositionAndAngles(f, k, g, world.random.nextFloat() * 360.0F, 0.0F);
                                if (d > 16384.0 && mobEntity.canDespawn(d)
                                    || !mobEntity.canSpawn(world, C_31453009.NATURAL)
                                    || !mobEntity.isUnobstructed(world)) {
                                    break label115;
                                }

                                entityData = mobEntity.initialize(
                                    world, world.getLocalDifficulty(new BlockPos(mobEntity)), C_31453009.NATURAL, entityData, null
                                );
                                i++;
                                r++;
                                world.addEntity(mobEntity);
                                if (i >= mobEntity.getLimitPerChunk()) {
                                    return;
                                }

                                if (!mobEntity.m_47978575(r)) {
                                    break label115;
                                }
                            }

                            m++;
                            break;
                        }

                        s++;
                    }
                }
            }
        }
    }

    @Nullable
    private static Biome.SpawnEntry m_74958676(AbstractChunkGenerator<?> abstractChunkGenerator, MobCategory mobCategory, Random random, BlockPos blockPos) {
        List<Biome.SpawnEntry> list = abstractChunkGenerator.m_07648116(mobCategory, blockPos);
        return list.isEmpty() ? null : WeightedPicker.pick(random, list);
    }

    private static boolean m_07221808(AbstractChunkGenerator<?> abstractChunkGenerator, MobCategory mobCategory, Biome.SpawnEntry spawnEntry, BlockPos blockPos) {
        List<Biome.SpawnEntry> list = abstractChunkGenerator.m_07648116(mobCategory, blockPos);
        return list.isEmpty() ? false : list.contains(spawnEntry);
    }

    private static BlockPos getRandomPosInChunk(World world, WorldChunk worldChunk) {
        ChunkPos chunkPos = worldChunk.getPos();
        int i = chunkPos.getMinBlockPosX() + world.random.nextInt(16);
        int j = chunkPos.getMinBlockPosZ() + world.random.nextInt(16);
        int k = worldChunk.getHeight(HeightMap.Type.WORLD_SURFACE, i, j) + 1;
        int l = world.random.nextInt(k + 1);
        return new BlockPos(i, l, j);
    }

    public static boolean canSpawnInside(BlockView blockView, BlockPos blockPos, BlockState blockState, FluidState fluidState) {
        if (Block.isShapeFullBlock(blockState.getCollisionShape(blockView, blockPos))) {
            return false;
        } else if (blockState.isSignalSource()) {
            return false;
        } else {
            return !fluidState.isEmpty() ? false : !blockState.is(BlockTags.RAILS);
        }
    }

    public static boolean isValidSpawnPos(
        SpawnPlacement.SpawnEnvironment spawnEnvironment, WorldView worldView, BlockPos blockPos, @Nullable EntityType<?> entityType
    ) {
        if (spawnEnvironment == SpawnPlacement.SpawnEnvironment.NO_RESTRICTIONS) {
            return true;
        }

        if (entityType != null && worldView.getWorldBorder().contains(blockPos)) {
            BlockState blockState = worldView.getBlockState(blockPos);
            FluidState fluidState = worldView.getFluidState(blockPos);
            BlockPos blockPos2 = blockPos.up();
            BlockPos blockPos3 = blockPos.down();
            switch (spawnEnvironment) {
                case IN_WATER:
                    return fluidState.is(FluidTags.WATER)
                        && worldView.getFluidState(blockPos3).is(FluidTags.WATER)
                        && !worldView.getBlockState(blockPos2).isSolid(worldView, blockPos2);
                case ON_GROUND:
                default:
                    BlockState blockState2 = worldView.getBlockState(blockPos3);
                    return !blockState2.canSpawn(worldView, blockPos3, entityType)
                        ? false
                        : canSpawnInside(worldView, blockPos, blockState, fluidState)
                            && canSpawnInside(worldView, blockPos2, worldView.getBlockState(blockPos2), worldView.getFluidState(blockPos2));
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
                        if (spawnEntry.type.isSummonable()
                            && isValidSpawnPos(SpawnPlacement.SpawnEnvironment.ON_GROUND, worldAccess, blockPos, spawnEntry.type)) {
                            float f = spawnEntry.type.m_20079164();
                            double d = MathHelper.clamp(n, (double)k + f, k + 16.0 - f);
                            double e = MathHelper.clamp(o, (double)l + f, l + 16.0 - f);
                            if (!worldAccess.m_66858147(spawnEntry.type.m_03147621(d, blockPos.getY(), e))
                                || !SpawnPlacement.m_09795678(
                                    spawnEntry.type, worldAccess, C_31453009.CHUNK_GENERATION, new BlockPos(d, blockPos.getY(), e), worldAccess.getRandom()
                                )) {
                                continue;
                            }

                            Entity entity;
                            try {
                                entity = spawnEntry.type.create(worldAccess.getWorld());
                            } catch (Exception exception) {
                                LOGGER.warn("Failed to create mob", exception);
                                continue;
                            }

                            entity.setPositionAndAngles(d, blockPos.getY(), e, random.nextFloat() * 360.0F, 0.0F);
                            if (entity instanceof MobEntity) {
                                MobEntity mobEntity = (MobEntity)entity;
                                if (mobEntity.canSpawn(worldAccess, C_31453009.CHUNK_GENERATION) && mobEntity.isUnobstructed(worldAccess)) {
                                    entityData = mobEntity.initialize(
                                        worldAccess, worldAccess.getLocalDifficulty(new BlockPos(mobEntity)), C_31453009.CHUNK_GENERATION, entityData, null
                                    );
                                    worldAccess.addEntity(mobEntity);
                                    bl = true;
                                }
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

    private static BlockPos getSpawnPos(WorldView worldView, @Nullable EntityType<?> entityType, int i, int j) {
        BlockPos blockPos = new BlockPos(i, worldView.getHeight(SpawnPlacement.getHeightMap(entityType), i, j), j);
        BlockPos blockPos2 = blockPos.down();
        return worldView.getBlockState(blockPos2).canWalkThrough(worldView, blockPos2, EntityNavigationType.LAND) ? blockPos2 : blockPos;
    }
}

