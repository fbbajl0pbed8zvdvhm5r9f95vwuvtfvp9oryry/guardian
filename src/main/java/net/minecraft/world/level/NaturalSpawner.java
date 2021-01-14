package net.minecraft.world.level;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntMaps;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.function.Consumer;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.WeighedRandom;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.biome.NearestNeighborBiomeZoomer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.feature.StructureFeature;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.Vec3;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class NaturalSpawner {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final int MAGIC_NUMBER = (int)Math.pow(17.0, 2.0);
    private static final MobCategory[] SPAWNING_CATEGORIES = Stream.of(MobCategory.values())
        .filter(mobCategory -> mobCategory != MobCategory.MISC)
        .toArray(MobCategory[]::new);

    public static NaturalSpawner.SpawnState createState(int spawnableChunkCount, Iterable<Entity> entities, NaturalSpawner.ChunkGetter chunkGetter) {
        PotentialCalculator potentialCalculator = new PotentialCalculator();
        Object2IntOpenHashMap<MobCategory> object2IntOpenHashMap = new Object2IntOpenHashMap<>();

        for (Entity entity : entities) {
            if (entity instanceof Mob) {
                Mob mob = (Mob)entity;
                if (mob.isPersistenceRequired() || mob.requiresCustomPersistence()) {
                    continue;
                }
            }

            MobCategory mobCategory = entity.getType().getCategory();
            if (mobCategory != MobCategory.MISC) {
                BlockPos blockPos = entity.blockPosition();
                long l = ChunkPos.asLong(blockPos.getX() >> 4, blockPos.getZ() >> 4);
                chunkGetter.query(l, levelChunk -> {
                    MobSpawnSettings.MobSpawnCost mobSpawnCost = getRoughBiome(blockPos, levelChunk).getMobSettings().getMobSpawnCost(entity.getType());
                    if (mobSpawnCost != null) {
                        potentialCalculator.addCharge(entity.blockPosition(), mobSpawnCost.getCharge());
                    }

                    object2IntOpenHashMap.addTo(mobCategory, 1);
                });
            }
        }

        return new NaturalSpawner.SpawnState(spawnableChunkCount, object2IntOpenHashMap, potentialCalculator);
    }

    private static Biome getRoughBiome(BlockPos pos, ChunkAccess chunk) {
        return NearestNeighborBiomeZoomer.INSTANCE.getBiome(0L, pos.getX(), pos.getY(), pos.getZ(), chunk.getBiomes());
    }

    public static void spawnForChunk(
        ServerLevel level, LevelChunk chunk, NaturalSpawner.SpawnState spawnState, boolean spawnFriendlies, boolean spawnMonsters, boolean bl
    ) {
        level.getProfiler().push("spawner");

        for (MobCategory mobCategory : SPAWNING_CATEGORIES) {
            if ((spawnFriendlies || !mobCategory.isFriendly())
                && (spawnMonsters || mobCategory.isFriendly())
                && (bl || !mobCategory.isPersistent())
                && spawnState.canSpawnForCategory(mobCategory)) {
                spawnCategoryForChunk(
                    mobCategory,
                    level,
                    chunk,
                    (entityType, blockPos, chunkAccess) -> spawnState.canSpawn(entityType, blockPos, chunkAccess),
                    (mob, chunkAccess) -> spawnState.afterSpawn(mob, chunkAccess)
                );
            }
        }

        level.getProfiler().pop();
    }

    public static void spawnCategoryForChunk(
        MobCategory category, ServerLevel level, LevelChunk chunk, NaturalSpawner.SpawnPredicate filter, NaturalSpawner.AfterSpawnCallback callback
    ) {
        BlockPos blockPos = getRandomPosWithin(level, chunk);
        if (blockPos.getY() >= 1) {
            spawnCategoryForPosition(category, level, chunk, blockPos, filter, callback);
        }
    }

    public static void spawnCategoryForPosition(
        MobCategory category,
        ServerLevel level,
        ChunkAccess chunk,
        BlockPos pos,
        NaturalSpawner.SpawnPredicate filter,
        NaturalSpawner.AfterSpawnCallback callback
    ) {
        StructureFeatureManager structureFeatureManager = level.structureFeatureManager();
        ChunkGenerator chunkGenerator = level.getChunkSource().getGenerator();
        int i = pos.getY();
        BlockState blockState = chunk.getBlockState(pos);
        if (!blockState.isRedstoneConductor(chunk, pos)) {
            BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos();
            int j = 0;

            for (int k = 0; k < 3; k++) {
                int l = pos.getX();
                int m = pos.getZ();
                int n = 6;
                MobSpawnSettings.SpawnerData spawnerData = null;
                SpawnGroupData spawnGroupData = null;
                int o = Mth.ceil(level.random.nextFloat() * 4.0F);
                int p = 0;

                for (int q = 0; q < o; q++) {
                    l += level.random.nextInt(6) - level.random.nextInt(6);
                    m += level.random.nextInt(6) - level.random.nextInt(6);
                    mutableBlockPos.set(l, i, m);
                    double d = l + 0.5;
                    double e = m + 0.5;
                    Player player = level.getNearestPlayer(d, i, e, -1.0, false);
                    if (player != null) {
                        double f = player.distanceToSqr(d, i, e);
                        if (isRightDistanceToPlayerAndSpawnPoint(level, chunk, mutableBlockPos, f)) {
                            if (spawnerData == null) {
                                spawnerData = getRandomSpawnMobAt(level, structureFeatureManager, chunkGenerator, category, level.random, mutableBlockPos);
                                if (spawnerData == null) {
                                    break;
                                }

                                o = spawnerData.minCount + level.random.nextInt(1 + spawnerData.maxCount - spawnerData.minCount);
                            }

                            if (isValidSpawnPostitionForType(level, category, structureFeatureManager, chunkGenerator, spawnerData, mutableBlockPos, f)
                                && filter.test(spawnerData.type, mutableBlockPos, chunk)) {
                                Mob mob = getMobForSpawn(level, spawnerData.type);
                                if (mob == null) {
                                    return;
                                }

                                mob.moveTo(d, i, e, level.random.nextFloat() * 360.0F, 0.0F);
                                if (isValidPositionForMob(level, mob, f)) {
                                    spawnGroupData = mob.finalizeSpawn(
                                        level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.NATURAL, spawnGroupData, null
                                    );
                                    j++;
                                    p++;
                                    level.addFreshEntityWithPassengers(mob);
                                    callback.run(mob, chunk);
                                    if (j >= mob.getMaxSpawnClusterSize()) {
                                        return;
                                    }

                                    if (mob.isMaxGroupSizeReached(p)) {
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

    private static boolean isRightDistanceToPlayerAndSpawnPoint(ServerLevel level, ChunkAccess chunk, BlockPos.MutableBlockPos pos, double distance) {
        if (distance <= 576.0) {
            return false;
        }

        if (level.getSharedSpawnPos().closerThan(new Vec3(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5), 24.0)) {
            return false;
        }

        ChunkPos chunkPos = new ChunkPos(pos);
        return Objects.equals(chunkPos, chunk.getPos()) || level.getChunkSource().isEntityTickingChunk(chunkPos);
    }

    private static boolean isValidSpawnPostitionForType(
        ServerLevel level,
        MobCategory category,
        StructureFeatureManager structureManager,
        ChunkGenerator generator,
        MobSpawnSettings.SpawnerData data,
        BlockPos.MutableBlockPos pos,
        double distance
    ) {
        EntityType<?> entityType = data.type;
        if (entityType.getCategory() == MobCategory.MISC) {
            return false;
        }

        if (!entityType.canSpawnFarFromPlayer() && distance > entityType.getCategory().getDespawnDistance() * entityType.getCategory().getDespawnDistance()) {
            return false;
        }

        if (entityType.canSummon() && canSpawnMobAt(level, structureManager, generator, category, data, pos)) {
            SpawnPlacements.Type type = SpawnPlacements.getPlacementType(entityType);
            if (!isSpawnPositionOk(type, level, pos, entityType)) {
                return false;
            } else {
                return !SpawnPlacements.checkSpawnRules(entityType, level, MobSpawnType.NATURAL, pos, level.random)
                    ? false
                    : level.noCollision(entityType.getAABB(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5));
            }
        } else {
            return false;
        }
    }

    @Nullable
    private static Mob getMobForSpawn(ServerLevel level, EntityType<?> entityType) {
        try {
            Entity entity = entityType.create(level);
            if (!(entity instanceof Mob)) {
                throw new IllegalStateException("Trying to spawn a non-mob: " + Registry.ENTITY_TYPE.getKey(entityType));
            } else {
                return (Mob)entity;
            }
        } catch (Exception exception) {
            LOGGER.warn("Failed to create mob", exception);
            return null;
        }
    }

    private static boolean isValidPositionForMob(ServerLevel level, Mob mob, double distance) {
        return distance > mob.getType().getCategory().getDespawnDistance() * mob.getType().getCategory().getDespawnDistance()
                && mob.removeWhenFarAway(distance)
            ? false
            : mob.checkSpawnRules(level, MobSpawnType.NATURAL) && mob.checkSpawnObstruction(level);
    }

    @Nullable
    private static MobSpawnSettings.SpawnerData getRandomSpawnMobAt(
        ServerLevel serverLevel,
        StructureFeatureManager structureFeatureManager,
        ChunkGenerator chunkGenerator,
        MobCategory mobCategory,
        Random random,
        BlockPos blockPos
    ) {
        Biome biome = serverLevel.getBiome(blockPos);
        if (mobCategory == MobCategory.WATER_AMBIENT && biome.getBiomeCategory() == Biome.BiomeCategory.RIVER && random.nextFloat() < 0.98F) {
            return null;
        }

        List<MobSpawnSettings.SpawnerData> list = mobsAt(serverLevel, structureFeatureManager, chunkGenerator, mobCategory, blockPos, biome);
        return list.isEmpty() ? null : WeighedRandom.getRandomItem(random, list);
    }

    private static boolean canSpawnMobAt(
        ServerLevel level,
        StructureFeatureManager structureManager,
        ChunkGenerator generator,
        MobCategory category,
        MobSpawnSettings.SpawnerData data,
        BlockPos pos
    ) {
        return mobsAt(level, structureManager, generator, category, pos, null).contains(data);
    }

    private static List<MobSpawnSettings.SpawnerData> mobsAt(
        ServerLevel serverLevel,
        StructureFeatureManager structureFeatureManager,
        ChunkGenerator chunkGenerator,
        MobCategory mobCategory,
        BlockPos blockPos,
        @Nullable Biome biome
    ) {
        return mobCategory == MobCategory.MONSTER
                && serverLevel.getBlockState(blockPos.below()).getBlock() == Blocks.NETHER_BRICKS
                && structureFeatureManager.getStructureAt(blockPos, false, StructureFeature.NETHER_BRIDGE).isValid()
            ? StructureFeature.NETHER_BRIDGE.getSpecialEnemies()
            : chunkGenerator.getMobsAt(biome != null ? biome : serverLevel.getBiome(blockPos), structureFeatureManager, mobCategory, blockPos);
    }

    private static BlockPos getRandomPosWithin(Level level, LevelChunk chunk) {
        ChunkPos chunkPos = chunk.getPos();
        int i = chunkPos.getMinBlockX() + level.random.nextInt(16);
        int j = chunkPos.getMinBlockZ() + level.random.nextInt(16);
        int k = chunk.getHeight(Heightmap.Types.WORLD_SURFACE, i, j) + 1;
        int l = level.random.nextInt(k + 1);
        return new BlockPos(i, l, j);
    }

    public static boolean isValidEmptySpawnBlock(BlockGetter block, BlockPos pos, BlockState blockState, FluidState fluidState, EntityType<?> entityType) {
        if (blockState.isCollisionShapeFullBlock(block, pos)) {
            return false;
        } else if (blockState.isSignalSource()) {
            return false;
        } else if (!fluidState.isEmpty()) {
            return false;
        } else {
            return blockState.is(BlockTags.PREVENT_MOB_SPAWNING_INSIDE) ? false : !entityType.isBlockDangerous(blockState);
        }
    }

    public static boolean isSpawnPositionOk(SpawnPlacements.Type placeType, LevelReader level, BlockPos pos, @Nullable EntityType<?> entityType) {
        if (placeType == SpawnPlacements.Type.NO_RESTRICTIONS) {
            return true;
        }

        if (entityType != null && level.getWorldBorder().isWithinBounds(pos)) {
            BlockState blockState = level.getBlockState(pos);
            FluidState fluidState = level.getFluidState(pos);
            BlockPos blockPos = pos.above();
            BlockPos blockPos2 = pos.below();
            switch (placeType) {
                case IN_WATER:
                    return fluidState.is(FluidTags.WATER)
                        && level.getFluidState(blockPos2).is(FluidTags.WATER)
                        && !level.getBlockState(blockPos).isRedstoneConductor(level, blockPos);
                case IN_LAVA:
                    return fluidState.is(FluidTags.LAVA);
                case ON_GROUND:
                default:
                    BlockState blockState2 = level.getBlockState(blockPos2);
                    return !blockState2.isValidSpawn(level, blockPos2, entityType)
                        ? false
                        : isValidEmptySpawnBlock(level, pos, blockState, fluidState, entityType)
                            && isValidEmptySpawnBlock(level, blockPos, level.getBlockState(blockPos), level.getFluidState(blockPos), entityType);
            }
        } else {
            return false;
        }
    }

    public static void spawnMobsForChunkGeneration(ServerLevelAccessor serverLevelAccessor, Biome biome, int i, int j, Random random) {
        MobSpawnSettings mobSpawnSettings = biome.getMobSettings();
        List<MobSpawnSettings.SpawnerData> list = mobSpawnSettings.getMobs(MobCategory.CREATURE);
        if (!list.isEmpty()) {
            int k = i << 4;
            int l = j << 4;

            while (random.nextFloat() < mobSpawnSettings.getCreatureProbability()) {
                MobSpawnSettings.SpawnerData spawnerData = WeighedRandom.getRandomItem(random, list);
                int m = spawnerData.minCount + random.nextInt(1 + spawnerData.maxCount - spawnerData.minCount);
                SpawnGroupData spawnGroupData = null;
                int n = k + random.nextInt(16);
                int o = l + random.nextInt(16);
                int p = n;
                int q = o;

                for (int r = 0; r < m; r++) {
                    boolean bl = false;

                    for (int s = 0; !bl && s < 4; s++) {
                        BlockPos blockPos = getTopNonCollidingPos(serverLevelAccessor, spawnerData.type, n, o);
                        if (spawnerData.type.canSummon()
                            && isSpawnPositionOk(SpawnPlacements.getPlacementType(spawnerData.type), serverLevelAccessor, blockPos, spawnerData.type)) {
                            float f = spawnerData.type.getWidth();
                            double d = Mth.clamp(n, (double)k + f, k + 16.0 - f);
                            double e = Mth.clamp(o, (double)l + f, l + 16.0 - f);
                            if (!serverLevelAccessor.noCollision(spawnerData.type.getAABB(d, blockPos.getY(), e))
                                || !SpawnPlacements.checkSpawnRules(
                                    spawnerData.type,
                                    serverLevelAccessor,
                                    MobSpawnType.CHUNK_GENERATION,
                                    new BlockPos(d, blockPos.getY(), e),
                                    serverLevelAccessor.getRandom()
                                )) {
                                continue;
                            }

                            Entity entity;
                            try {
                                entity = spawnerData.type.create(serverLevelAccessor.getLevel());
                            } catch (Exception exception) {
                                LOGGER.warn("Failed to create mob", exception);
                                continue;
                            }

                            entity.moveTo(d, blockPos.getY(), e, random.nextFloat() * 360.0F, 0.0F);
                            if (entity instanceof Mob) {
                                Mob mob = (Mob)entity;
                                if (mob.checkSpawnRules(serverLevelAccessor, MobSpawnType.CHUNK_GENERATION) && mob.checkSpawnObstruction(serverLevelAccessor)) {
                                    spawnGroupData = mob.finalizeSpawn(
                                        serverLevelAccessor,
                                        serverLevelAccessor.getCurrentDifficultyAt(mob.blockPosition()),
                                        MobSpawnType.CHUNK_GENERATION,
                                        spawnGroupData,
                                        null
                                    );
                                    serverLevelAccessor.addFreshEntityWithPassengers(mob);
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

    private static BlockPos getTopNonCollidingPos(LevelReader level, EntityType<?> entityType, int x, int z) {
        int i = level.getHeight(SpawnPlacements.getHeightmapType(entityType), x, z);
        BlockPos.MutableBlockPos mutableBlockPos = new BlockPos.MutableBlockPos(x, i, z);
        if (level.dimensionType().hasCeiling()) {
            do {
                mutableBlockPos.move(Direction.DOWN);
            } while (!level.getBlockState(mutableBlockPos).isAir());

            do {
                mutableBlockPos.move(Direction.DOWN);
            } while (level.getBlockState(mutableBlockPos).isAir() && mutableBlockPos.getY() > 0);
        }

        if (SpawnPlacements.getPlacementType(entityType) == SpawnPlacements.Type.ON_GROUND) {
            BlockPos blockPos = mutableBlockPos.below();
            if (level.getBlockState(blockPos).isPathfindable(level, blockPos, PathComputationType.LAND)) {
                return blockPos;
            }
        }

        return mutableBlockPos.immutable();
    }

    @FunctionalInterface
    public interface AfterSpawnCallback {
        void run(Mob mob, ChunkAccess chunk);
    }

    @FunctionalInterface
    public interface ChunkGetter {
        void query(long l, Consumer<LevelChunk> consumer);
    }

    @FunctionalInterface
    public interface SpawnPredicate {
        boolean test(EntityType<?> entityType, BlockPos pos, ChunkAccess chunk);
    }

    public static class SpawnState {
        private final int spawnableChunkCount;
        private final Object2IntOpenHashMap<MobCategory> mobCategoryCounts;
        private final PotentialCalculator spawnPotential;
        private final Object2IntMap<MobCategory> unmodifiableMobCategoryCounts;
        @Nullable
        private BlockPos lastCheckedPos;
        @Nullable
        private EntityType<?> lastCheckedType;
        private double lastCharge;

        private SpawnState(int spawnableChunkCount, Object2IntOpenHashMap<MobCategory> mobCategoryCounts, PotentialCalculator spawnPotential) {
            this.spawnableChunkCount = spawnableChunkCount;
            this.mobCategoryCounts = mobCategoryCounts;
            this.spawnPotential = spawnPotential;
            this.unmodifiableMobCategoryCounts = Object2IntMaps.unmodifiable(mobCategoryCounts);
        }

        private boolean canSpawn(EntityType<?> entityType, BlockPos pos, ChunkAccess chunk) {
            this.lastCheckedPos = pos;
            this.lastCheckedType = entityType;
            MobSpawnSettings.MobSpawnCost mobSpawnCost = NaturalSpawner.getRoughBiome(pos, chunk).getMobSettings().getMobSpawnCost(entityType);
            if (mobSpawnCost == null) {
                this.lastCharge = 0.0;
                return true;
            } else {
                double d = mobSpawnCost.getCharge();
                this.lastCharge = d;
                double e = this.spawnPotential.getPotentialEnergyChange(pos, d);
                return e <= mobSpawnCost.getEnergyBudget();
            }
        }

        private void afterSpawn(Mob mob, ChunkAccess chunk) {
            EntityType<?> entityType = mob.getType();
            BlockPos blockPos = mob.blockPosition();
            double d;
            if (blockPos.equals(this.lastCheckedPos) && entityType == this.lastCheckedType) {
                d = this.lastCharge;
            } else {
                MobSpawnSettings.MobSpawnCost mobSpawnCost = NaturalSpawner.getRoughBiome(blockPos, chunk).getMobSettings().getMobSpawnCost(entityType);
                if (mobSpawnCost != null) {
                    d = mobSpawnCost.getCharge();
                } else {
                    d = 0.0;
                }
            }

            this.spawnPotential.addCharge(blockPos, d);
            this.mobCategoryCounts.addTo(entityType.getCategory(), 1);
        }

        @Environment(EnvType.CLIENT)
        public int getSpawnableChunkCount() {
            return this.spawnableChunkCount;
        }

        public Object2IntMap<MobCategory> getMobCategoryCounts() {
            return this.unmodifiableMobCategoryCounts;
        }

        private boolean canSpawnForCategory(MobCategory category) {
            int i = category.getMaxInstancesPerChunk() * this.spawnableChunkCount / NaturalSpawner.MAGIC_NUMBER;
            return this.mobCategoryCounts.getInt(category) < i;
        }
    }
}

