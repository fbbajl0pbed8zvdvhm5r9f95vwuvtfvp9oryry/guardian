package net.minecraft.world;

import java.util.List;
import java.util.Objects;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.class_4538;
import net.minecraft.block.BlockPlacementEnvironment;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityCategory;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnRestriction;
import net.minecraft.entity.SpawnType;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.fluid.FluidState;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.tag.BlockTags;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.WeightedPicker;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.gen.chunk.ChunkGenerator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class SpawnHelper {
    private static final Logger LOGGER = LogManager.getLogger();

    public static void spawnEntitiesInChunk(EntityCategory entityCategory, ServerWorld serverWorld, WorldChunk worldChunk, BlockPos blockPos) {
        ChunkGenerator<?> chunkGenerator = serverWorld.method_14178().getChunkGenerator();
        int i = 0;
        BlockPos blockPos2 = getSpawnPos(serverWorld, worldChunk);
        int j = blockPos2.getX();
        int k = blockPos2.getY();
        int l = blockPos2.getZ();
        if (k >= 1) {
            BlockState blockState = worldChunk.getBlockState(blockPos2);
            if (!blockState.isSimpleFullBlock(worldChunk, blockPos2)) {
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
                                n += serverWorld.random.nextInt(6) - serverWorld.random.nextInt(6);
                                o += serverWorld.random.nextInt(6) - serverWorld.random.nextInt(6);
                                mutable.set(n, k, o);
                                float f = n + 0.5F;
                                float g = o + 0.5F;
                                PlayerEntity playerEntity = serverWorld.getClosestPlayer(f, g, -1.0);
                                if (playerEntity == null) {
                                    break label115;
                                }

                                double d = playerEntity.squaredDistanceTo(f, k, g);
                                if (d <= 576.0 || blockPos.isWithinDistance(new Vec3d(f, k, g), 24.0)) {
                                    break label115;
                                }

                                ChunkPos chunkPos = new ChunkPos(mutable);
                                if (!Objects.equals(chunkPos, worldChunk.getPos()) && !serverWorld.method_14178().shouldTickChunk(chunkPos)) {
                                    break label115;
                                }

                                if (spawnEntry == null) {
                                    spawnEntry = pickRandomSpawnEntry(chunkGenerator, entityCategory, serverWorld.random, mutable);
                                    if (spawnEntry == null) {
                                        break label114;
                                    }

                                    q = spawnEntry.minGroupSize + serverWorld.random.nextInt(1 + spawnEntry.maxGroupSize - spawnEntry.minGroupSize);
                                }

                                if (spawnEntry.type.getCategory() == EntityCategory.MISC || !spawnEntry.type.method_20814() && d > 16384.0) {
                                    break label115;
                                }

                                EntityType<?> entityType = spawnEntry.type;
                                if (!entityType.isSummonable() || !containsSpawnEntry(chunkGenerator, entityCategory, spawnEntry, mutable)) {
                                    break label115;
                                }

                                SpawnRestriction.Location location = SpawnRestriction.getLocation(entityType);
                                if (!canSpawn(location, serverWorld, mutable, entityType)
                                    || !SpawnRestriction.method_20638(entityType, serverWorld, SpawnType.NATURAL, mutable, serverWorld.random)
                                    || !serverWorld.doesNotCollide(entityType.createSimpleBoundingBox(f, k, g))) {
                                    break label115;
                                }

                                MobEntity mobEntity;
                                try {
                                    Entity entity = entityType.create(serverWorld);
                                    if (!(entity instanceof MobEntity)) {
                                        throw new IllegalStateException("Trying to spawn a non-mob: " + Registry.ENTITY_TYPE.getId(entityType));
                                    }

                                    mobEntity = (MobEntity)entity;
                                } catch (Exception exception) {
                                    LOGGER.warn("Failed to create mob", exception);
                                    return;
                                }

                                mobEntity.setPositionAndAngles(f, k, g, serverWorld.random.nextFloat() * 360.0F, 0.0F);
                                if (d > 16384.0 && mobEntity.canImmediatelyDespawn(d)
                                    || !mobEntity.canSpawn(serverWorld, SpawnType.NATURAL)
                                    || !mobEntity.canSpawn(serverWorld)) {
                                    break label115;
                                }

                                entityData = mobEntity.initialize(
                                    serverWorld, serverWorld.getLocalDifficulty(new BlockPos(mobEntity)), SpawnType.NATURAL, entityData, null
                                );
                                i++;
                                r++;
                                serverWorld.spawnEntity(mobEntity);
                                if (i >= mobEntity.getLimitPerChunk()) {
                                    return;
                                }

                                if (!mobEntity.spawnsTooManyForEachTry(r)) {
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
    private static Biome.SpawnEntry pickRandomSpawnEntry(ChunkGenerator<?> chunkGenerator, EntityCategory entityCategory, Random random, BlockPos blockPos) {
        List<Biome.SpawnEntry> list = chunkGenerator.getEntitySpawnList(entityCategory, blockPos);
        return list.isEmpty() ? null : WeightedPicker.getRandom(random, list);
    }

    private static boolean containsSpawnEntry(ChunkGenerator<?> chunkGenerator, EntityCategory entityCategory, Biome.SpawnEntry spawnEntry, BlockPos blockPos) {
        List<Biome.SpawnEntry> list = chunkGenerator.getEntitySpawnList(entityCategory, blockPos);
        return list.isEmpty() ? false : list.contains(spawnEntry);
    }

    private static BlockPos getSpawnPos(World world, WorldChunk worldChunk) {
        ChunkPos chunkPos = worldChunk.getPos();
        int i = chunkPos.getStartX() + world.random.nextInt(16);
        int j = chunkPos.getStartZ() + world.random.nextInt(16);
        int k = worldChunk.sampleHeightmap(Heightmap.Type.WORLD_SURFACE, i, j) + 1;
        int l = world.random.nextInt(k + 1);
        return new BlockPos(i, l, j);
    }

    public static boolean isClearForSpawn(BlockView blockView, BlockPos blockPos, BlockState blockState, FluidState fluidState) {
        if (blockState.method_21743(blockView, blockPos)) {
            return false;
        } else if (blockState.emitsRedstonePower()) {
            return false;
        } else {
            return !fluidState.isEmpty() ? false : !blockState.matches(BlockTags.RAILS);
        }
    }

    public static boolean canSpawn(SpawnRestriction.Location location, class_4538 extendedBlockView, BlockPos blockPos, @Nullable EntityType<?> entityType) {
        if (location == SpawnRestriction.Location.NO_RESTRICTIONS) {
            return true;
        }

        if (entityType != null && extendedBlockView.getWorldBorder().contains(blockPos)) {
            BlockState blockState = extendedBlockView.getBlockState(blockPos);
            FluidState fluidState = extendedBlockView.getFluidState(blockPos);
            BlockPos blockPos2 = blockPos.up();
            BlockPos blockPos3 = blockPos.down();
            switch (location) {
                case IN_WATER:
                    return fluidState.matches(FluidTags.WATER)
                        && extendedBlockView.getFluidState(blockPos3).matches(FluidTags.WATER)
                        && !extendedBlockView.getBlockState(blockPos2).isSimpleFullBlock(extendedBlockView, blockPos2);
                case ON_GROUND:
                default:
                    BlockState blockState2 = extendedBlockView.getBlockState(blockPos3);
                    return !blockState2.allowsSpawning(extendedBlockView, blockPos3, entityType)
                        ? false
                        : isClearForSpawn(extendedBlockView, blockPos, blockState, fluidState)
                            && isClearForSpawn(
                                extendedBlockView, blockPos2, extendedBlockView.getBlockState(blockPos2), extendedBlockView.getFluidState(blockPos2)
                            );
            }
        } else {
            return false;
        }
    }

    public static void populateEntities(IWorld iWorld, Biome biome, int i, int j, Random random) {
        List<Biome.SpawnEntry> list = biome.getEntitySpawnList(EntityCategory.CREATURE);
        if (!list.isEmpty()) {
            int k = i << 4;
            int l = j << 4;

            while (random.nextFloat() < biome.getMaxSpawnLimit()) {
                Biome.SpawnEntry spawnEntry = WeightedPicker.getRandom(random, list);
                int m = spawnEntry.minGroupSize + random.nextInt(1 + spawnEntry.maxGroupSize - spawnEntry.minGroupSize);
                EntityData entityData = null;
                int n = k + random.nextInt(16);
                int o = l + random.nextInt(16);
                int p = n;
                int q = o;

                for (int r = 0; r < m; r++) {
                    boolean bl = false;

                    for (int s = 0; !bl && s < 4; s++) {
                        BlockPos blockPos = getEntitySpawnPos(iWorld, spawnEntry.type, n, o);
                        if (spawnEntry.type.isSummonable() && canSpawn(SpawnRestriction.Location.ON_GROUND, iWorld, blockPos, spawnEntry.type)) {
                            float f = spawnEntry.type.getWidth();
                            double d = MathHelper.clamp(n, (double)k + f, k + 16.0 - f);
                            double e = MathHelper.clamp(o, (double)l + f, l + 16.0 - f);
                            if (!iWorld.doesNotCollide(spawnEntry.type.createSimpleBoundingBox(d, blockPos.getY(), e))
                                || !SpawnRestriction.method_20638(
                                    spawnEntry.type, iWorld, SpawnType.CHUNK_GENERATION, new BlockPos(d, blockPos.getY(), e), iWorld.getRandom()
                                )) {
                                continue;
                            }

                            Entity entity;
                            try {
                                entity = spawnEntry.type.create(iWorld.getWorld());
                            } catch (Exception exception) {
                                LOGGER.warn("Failed to create mob", exception);
                                continue;
                            }

                            entity.setPositionAndAngles(d, blockPos.getY(), e, random.nextFloat() * 360.0F, 0.0F);
                            if (entity instanceof MobEntity) {
                                MobEntity mobEntity = (MobEntity)entity;
                                if (mobEntity.canSpawn(iWorld, SpawnType.CHUNK_GENERATION) && mobEntity.canSpawn(iWorld)) {
                                    entityData = mobEntity.initialize(
                                        iWorld, iWorld.getLocalDifficulty(new BlockPos(mobEntity)), SpawnType.CHUNK_GENERATION, entityData, null
                                    );
                                    iWorld.spawnEntity(mobEntity);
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

    private static BlockPos getEntitySpawnPos(class_4538 extendedBlockView, @Nullable EntityType<?> entityType, int i, int j) {
        BlockPos blockPos = new BlockPos(i, extendedBlockView.getLightLevel(SpawnRestriction.getHeightMapType(entityType), i, j), j);
        BlockPos blockPos2 = blockPos.down();
        return extendedBlockView.getBlockState(blockPos2).canPlaceAtSide(extendedBlockView, blockPos2, BlockPlacementEnvironment.LAND) ? blockPos2 : blockPos;
    }
}

