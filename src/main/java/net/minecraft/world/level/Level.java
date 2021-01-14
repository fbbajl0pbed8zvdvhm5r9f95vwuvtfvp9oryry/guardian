package net.minecraft.world.level;

import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import java.io.IOException;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagContainer;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.TickableBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkSource;
import net.minecraft.world.level.chunk.ChunkStatus;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.storage.WritableLevelData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.scores.Scoreboard;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class Level implements LevelAccessor, AutoCloseable {
    protected static final Logger LOGGER = LogManager.getLogger();
    public static final Codec<ResourceKey<Level>> RESOURCE_KEY_CODEC = ResourceLocation.CODEC
        .xmap(ResourceKey.elementKey(Registry.DIMENSION_REGISTRY), ResourceKey::location);
    public static final ResourceKey<Level> OVERWORLD = ResourceKey.create(Registry.DIMENSION_REGISTRY, new ResourceLocation("overworld"));
    public static final ResourceKey<Level> NETHER = ResourceKey.create(Registry.DIMENSION_REGISTRY, new ResourceLocation("the_nether"));
    public static final ResourceKey<Level> END = ResourceKey.create(Registry.DIMENSION_REGISTRY, new ResourceLocation("the_end"));
    private static final Direction[] DIRECTIONS = Direction.values();
    public final List<BlockEntity> blockEntityList = Lists.newArrayList();
    public final List<BlockEntity> tickableBlockEntities = Lists.newArrayList();
    protected final List<BlockEntity> pendingBlockEntities = Lists.newArrayList();
    protected final List<BlockEntity> blockEntitiesToUnload = Lists.newArrayList();
    private final Thread thread;
    private final boolean isDebug;
    private int skyDarken;
    /**
     * Contains the current Linear Congruential Generator seed for block updates. Used with an A value of 3 and a C value of 0x3c6ef35f, producing a highly planar series of values ill-suited for choosing random blocks in a 16x128x16 field.
     */
    protected int randValue = new Random().nextInt();
    protected final int addend = 1013904223;
    protected float oRainLevel;
    protected float rainLevel;
    protected float oThunderLevel;
    protected float thunderLevel;
    public final Random random = new Random();
    private final DimensionType dimensionType;
    protected final WritableLevelData levelData;
    private final Supplier<ProfilerFiller> profiler;
    public final boolean isClientSide;
    protected boolean updatingBlockEntities;
    private final WorldBorder worldBorder;
    private final BiomeManager biomeManager;
    private final ResourceKey<Level> dimension;

    protected Level(
        WritableLevelData levelData,
        ResourceKey<Level> dimension,
        final DimensionType dimensionType,
        Supplier<ProfilerFiller> profiler,
        boolean isClientSide,
        boolean isDebug,
        long biomeZoomSeed
    ) {
        this.profiler = profiler;
        this.levelData = levelData;
        this.dimensionType = dimensionType;
        this.dimension = dimension;
        this.isClientSide = isClientSide;
        if (dimensionType.coordinateScale() != 1.0) {
            this.worldBorder = new WorldBorder() {
                @Override
                public double getCenterX() {
                    return super.getCenterX() / dimensionType.coordinateScale();
                }

                @Override
                public double getCenterZ() {
                    return super.getCenterZ() / dimensionType.coordinateScale();
                }
            };
        } else {
            this.worldBorder = new WorldBorder();
        }

        this.thread = Thread.currentThread();
        this.biomeManager = new BiomeManager(this, biomeZoomSeed, dimensionType.getBiomeZoomer());
        this.isDebug = isDebug;
    }

    @Override
    public boolean isClientSide() {
        return this.isClientSide;
    }

    @Nullable
    public MinecraftServer getServer() {
        return null;
    }

    /**
     * Check if the given BlockPos has valid coordinates
     */
    public static boolean isInWorldBounds(BlockPos pos) {
        return !isOutsideBuildHeight(pos) && isInWorldBoundsHorizontal(pos);
    }

    public static boolean isInSpawnableBounds(BlockPos pos) {
        return !isOutsideSpawnableHeight(pos.getY()) && isInWorldBoundsHorizontal(pos);
    }

    private static boolean isInWorldBoundsHorizontal(BlockPos pos) {
        return pos.getX() >= -30000000 && pos.getZ() >= -30000000 && pos.getX() < 30000000 && pos.getZ() < 30000000;
    }

    private static boolean isOutsideSpawnableHeight(int y) {
        return y < -20000000 || y >= 20000000;
    }

    public static boolean isOutsideBuildHeight(BlockPos blockPos) {
        return isOutsideBuildHeight(blockPos.getY());
    }

    public static boolean isOutsideBuildHeight(int i) {
        return i < 0 || i >= 256;
    }

    public LevelChunk getChunkAt(BlockPos pos) {
        return this.getChunk(pos.getX() >> 4, pos.getZ() >> 4);
    }

    public LevelChunk getChunk(int chunkX, int chunkZ) {
        return (LevelChunk)this.getChunk(chunkX, chunkZ, ChunkStatus.FULL);
    }

    @Override
    public ChunkAccess getChunk(int x, int z, ChunkStatus requiredStatus, boolean nonnull) {
        ChunkAccess chunkAccess = this.getChunkSource().getChunk(x, z, requiredStatus, nonnull);
        if (chunkAccess == null && nonnull) {
            throw new IllegalStateException("Should always be able to create a chunk!");
        } else {
            return chunkAccess;
        }
    }

    /**
     * Sets a block state into this world.Flags are as follows:
     * 1 will cause a block update.
     * 2 will send the change to clients.
     * 4 will prevent the block from being re-rendered.
     * 8 will force any re-renders to run on the main thread instead
     * 16 will prevent neighbor reactions (e.g. fences connecting, observers pulsing).
     * 32 will prevent neighbor reactions from spawning drops.
     * 64 will signify the block is being moved.
     * Flags can be OR-ed
     */
    @Override
    public boolean setBlock(BlockPos pos, BlockState newState, int flags) {
        return this.setBlock(pos, newState, flags, 512);
    }

    @Override
    public boolean setBlock(BlockPos pos, BlockState state, int flags, int recursionLeft) {
        if (isOutsideBuildHeight(pos)) {
            return false;
        }

        if (!this.isClientSide && this.isDebug()) {
            return false;
        }

        LevelChunk levelChunk = this.getChunkAt(pos);
        Block block = state.getBlock();
        BlockState blockState = levelChunk.setBlockState(pos, state, (flags & 64) != 0);
        if (blockState == null) {
            return false;
        }

        BlockState blockState2 = this.getBlockState(pos);
        if ((flags & 128) == 0
            && blockState2 != blockState
            && (
                blockState2.getLightBlock(this, pos) != blockState.getLightBlock(this, pos)
                    || blockState2.getLightEmission() != blockState.getLightEmission()
                    || blockState2.useShapeForLightOcclusion()
                    || blockState.useShapeForLightOcclusion()
            )) {
            this.getProfiler().push("queueCheckLight");
            this.getChunkSource().getLightEngine().checkBlock(pos);
            this.getProfiler().pop();
        }

        if (blockState2 == state) {
            if (blockState != blockState2) {
                this.setBlocksDirty(pos, blockState, blockState2);
            }

            if ((flags & 2) != 0
                && (!this.isClientSide || (flags & 4) == 0)
                && (this.isClientSide || levelChunk.getFullStatus() != null && levelChunk.getFullStatus().isOrAfter(ChunkHolder.FullChunkStatus.TICKING))) {
                this.sendBlockUpdated(pos, blockState, state, flags);
            }

            if ((flags & 1) != 0) {
                this.blockUpdated(pos, blockState.getBlock());
                if (!this.isClientSide && state.hasAnalogOutputSignal()) {
                    this.updateNeighbourForOutputSignal(pos, block);
                }
            }

            if ((flags & 16) == 0 && recursionLeft > 0) {
                int i = flags & -34;
                blockState.updateIndirectNeighbourShapes(this, pos, i, recursionLeft - 1);
                state.updateNeighbourShapes(this, pos, i, recursionLeft - 1);
                state.updateIndirectNeighbourShapes(this, pos, i, recursionLeft - 1);
            }

            this.onBlockStateChange(pos, blockState, blockState2);
        }

        return true;
    }

    public void onBlockStateChange(BlockPos pos, BlockState blockState, BlockState newState) {
    }

    @Override
    public boolean removeBlock(BlockPos pos, boolean isMoving) {
        FluidState fluidState = this.getFluidState(pos);
        return this.setBlock(pos, fluidState.createLegacyBlock(), 3 | (isMoving ? 64 : 0));
    }

    @Override
    public boolean destroyBlock(BlockPos pos, boolean dropBlock, @Nullable Entity entity, int recursionLeft) {
        BlockState blockState = this.getBlockState(pos);
        if (blockState.isAir()) {
            return false;
        }

        FluidState fluidState = this.getFluidState(pos);
        if (!(blockState.getBlock() instanceof BaseFireBlock)) {
            this.levelEvent(2001, pos, Block.getId(blockState));
        }

        if (dropBlock) {
            BlockEntity blockEntity = blockState.getBlock().isEntityBlock() ? this.getBlockEntity(pos) : null;
            Block.dropResources(blockState, this, pos, blockEntity, entity, ItemStack.EMPTY);
        }

        return this.setBlock(pos, fluidState.createLegacyBlock(), 3, recursionLeft);
    }

    /**
     * Convenience method to update the block on both the client and server
     */
    public boolean setBlockAndUpdate(BlockPos pos, BlockState state) {
        return this.setBlock(pos, state, 3);
    }

    /**
     * Flags are as in setBlockState
     */
    public abstract void sendBlockUpdated(BlockPos pos, BlockState oldState, BlockState newState, int flags);

    public void setBlocksDirty(BlockPos blockPos, BlockState oldState, BlockState newState) {
    }

    public void updateNeighborsAt(BlockPos pos, Block block) {
        this.neighborChanged(pos.west(), block, pos);
        this.neighborChanged(pos.east(), block, pos);
        this.neighborChanged(pos.below(), block, pos);
        this.neighborChanged(pos.above(), block, pos);
        this.neighborChanged(pos.north(), block, pos);
        this.neighborChanged(pos.south(), block, pos);
    }

    public void updateNeighborsAtExceptFromFacing(BlockPos pos, Block blockType, Direction skipSide) {
        if (skipSide != Direction.WEST) {
            this.neighborChanged(pos.west(), blockType, pos);
        }

        if (skipSide != Direction.EAST) {
            this.neighborChanged(pos.east(), blockType, pos);
        }

        if (skipSide != Direction.DOWN) {
            this.neighborChanged(pos.below(), blockType, pos);
        }

        if (skipSide != Direction.UP) {
            this.neighborChanged(pos.above(), blockType, pos);
        }

        if (skipSide != Direction.NORTH) {
            this.neighborChanged(pos.north(), blockType, pos);
        }

        if (skipSide != Direction.SOUTH) {
            this.neighborChanged(pos.south(), blockType, pos);
        }
    }

    public void neighborChanged(BlockPos pos, Block block, BlockPos fromPos) {
        if (!this.isClientSide) {
            BlockState blockState = this.getBlockState(pos);

            try {
                blockState.neighborChanged(this, pos, block, fromPos, false);
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.forThrowable(throwable, "Exception while updating neighbours");
                CrashReportCategory crashReportCategory = crashReport.addCategory("Block being updated");
                crashReportCategory.setDetail("Source block type", () -> {
                    try {
                        return String.format("ID #%s (%s // %s)", Registry.BLOCK.getKey(block), block.getDescriptionId(), block.getClass().getCanonicalName());
                    } catch (Throwable throwablex) {
                        return "ID #" + Registry.BLOCK.getKey(block);
                    }
                });
                CrashReportCategory.populateBlockDetails(crashReportCategory, pos, blockState);
                throw new ReportedException(crashReport);
            }
        }
    }

    @Override
    public int getHeight(Heightmap.Types heightmapType, int x, int z) {
        int j;
        if (x >= -30000000 && z >= -30000000 && x < 30000000 && z < 30000000) {
            if (this.hasChunk(x >> 4, z >> 4)) {
                j = this.getChunk(x >> 4, z >> 4).getHeight(heightmapType, x & 15, z & 15) + 1;
            } else {
                j = 0;
            }
        } else {
            j = this.getSeaLevel() + 1;
        }

        return j;
    }

    @Override
    public LevelLightEngine getLightEngine() {
        return this.getChunkSource().getLightEngine();
    }

    @Override
    public BlockState getBlockState(BlockPos pos) {
        if (isOutsideBuildHeight(pos)) {
            return Blocks.VOID_AIR.defaultBlockState();
        }

        LevelChunk levelChunk = this.getChunk(pos.getX() >> 4, pos.getZ() >> 4);
        return levelChunk.getBlockState(pos);
    }

    @Override
    public FluidState getFluidState(BlockPos pos) {
        if (isOutsideBuildHeight(pos)) {
            return Fluids.EMPTY.defaultFluidState();
        }

        LevelChunk levelChunk = this.getChunkAt(pos);
        return levelChunk.getFluidState(pos);
    }

    /**
     * Checks whether its daytime by seeing if the light subtracted from the skylight is less than 4. Always returns true on the client because vanilla has no need for it on the client, therefore it is not synced to the client
     */
    public boolean isDay() {
        return !this.dimensionType().hasFixedTime() && this.skyDarken < 4;
    }

    public boolean isNight() {
        return !this.dimensionType().hasFixedTime() && !this.isDay();
    }

    /**
     * Plays a sound. On the server, the sound is broadcast to all nearby <em>except</em> the given player. On the client, the sound only plays if the given player is the client player. Thus, this method is intended to be called from code running on both sides. The client plays it locally and the server plays it for everyone else.
     */
    @Override
    public void playSound(@Nullable Player player, BlockPos pos, SoundEvent sound, SoundSource category, float volume, float pitch) {
        this.playSound(player, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, sound, category, volume, pitch);
    }

    public abstract void playSound(@Nullable Player player, double x, double y, double z, SoundEvent sound, SoundSource category, float volume, float pitch);

    public abstract void playSound(@Nullable Player player, Entity entity, SoundEvent event, SoundSource category, float volume, float pitch);

    public void playLocalSound(double x, double y, double z, SoundEvent sound, SoundSource category, float volume, float pitch, boolean distanceDelay) {
    }

    @Override
    public void addParticle(ParticleOptions particleData, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
    }

    @Environment(EnvType.CLIENT)
    public void addParticle(ParticleOptions particleData, boolean forceAlwaysRender, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
    }

    public void addAlwaysVisibleParticle(ParticleOptions particleData, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed) {
    }

    public void addAlwaysVisibleParticle(
        ParticleOptions particleData, boolean ignoreRange, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed
    ) {
    }

    /**
     * Return getCelestialAngle()*2*PI
     */
    public float getSunAngle(float partialTicks) {
        float f = this.getTimeOfDay(partialTicks);
        return f * (float) (Math.PI * 2);
    }

    public boolean addBlockEntity(BlockEntity blockEntity) {
        if (this.updatingBlockEntities) {
            LOGGER.error("Adding block entity while ticking: {} @ {}", () -> Registry.BLOCK_ENTITY_TYPE.getKey(blockEntity.getType()), blockEntity::getBlockPos);
        }

        boolean bl = this.blockEntityList.add(blockEntity);
        if (bl && blockEntity instanceof TickableBlockEntity) {
            this.tickableBlockEntities.add(blockEntity);
        }

        if (this.isClientSide) {
            BlockPos blockPos = blockEntity.getBlockPos();
            BlockState blockState = this.getBlockState(blockPos);
            this.sendBlockUpdated(blockPos, blockState, blockState, 2);
        }

        return bl;
    }

    public void addAllPendingBlockEntities(Collection<BlockEntity> collection) {
        if (this.updatingBlockEntities) {
            this.pendingBlockEntities.addAll(collection);
        } else {
            for (BlockEntity blockEntity : collection) {
                this.addBlockEntity(blockEntity);
            }
        }
    }

    public void tickBlockEntities() {
        ProfilerFiller profilerFiller = this.getProfiler();
        profilerFiller.push("blockEntities");
        if (!this.blockEntitiesToUnload.isEmpty()) {
            this.tickableBlockEntities.removeAll(this.blockEntitiesToUnload);
            this.blockEntityList.removeAll(this.blockEntitiesToUnload);
            this.blockEntitiesToUnload.clear();
        }

        this.updatingBlockEntities = true;
        Iterator<BlockEntity> iterator = this.tickableBlockEntities.iterator();

        while (iterator.hasNext()) {
            BlockEntity blockEntity = iterator.next();
            if (!blockEntity.isRemoved() && blockEntity.hasLevel()) {
                BlockPos blockPos = blockEntity.getBlockPos();
                if (this.getChunkSource().isTickingChunk(blockPos) && this.getWorldBorder().isWithinBounds(blockPos)) {
                    try {
                        profilerFiller.push(() -> String.valueOf(BlockEntityType.getKey(blockEntity.getType())));
                        if (blockEntity.getType().isValid(this.getBlockState(blockPos).getBlock())) {
                            ((TickableBlockEntity)blockEntity).tick();
                        } else {
                            blockEntity.logInvalidState();
                        }

                        profilerFiller.pop();
                    } catch (Throwable throwable) {
                        CrashReport crashReport = CrashReport.forThrowable(throwable, "Ticking block entity");
                        CrashReportCategory crashReportCategory = crashReport.addCategory("Block entity being ticked");
                        blockEntity.fillCrashReportCategory(crashReportCategory);
                        throw new ReportedException(crashReport);
                    }
                }
            }

            if (blockEntity.isRemoved()) {
                iterator.remove();
                this.blockEntityList.remove(blockEntity);
                if (this.hasChunkAt(blockEntity.getBlockPos())) {
                    this.getChunkAt(blockEntity.getBlockPos()).removeBlockEntity(blockEntity.getBlockPos());
                }
            }
        }

        this.updatingBlockEntities = false;
        profilerFiller.popPush("pendingBlockEntities");
        if (!this.pendingBlockEntities.isEmpty()) {
            for (int i = 0; i < this.pendingBlockEntities.size(); i++) {
                BlockEntity blockEntity2 = this.pendingBlockEntities.get(i);
                if (!blockEntity2.isRemoved()) {
                    if (!this.blockEntityList.contains(blockEntity2)) {
                        this.addBlockEntity(blockEntity2);
                    }

                    if (this.hasChunkAt(blockEntity2.getBlockPos())) {
                        LevelChunk levelChunk = this.getChunkAt(blockEntity2.getBlockPos());
                        BlockState blockState = levelChunk.getBlockState(blockEntity2.getBlockPos());
                        levelChunk.setBlockEntity(blockEntity2.getBlockPos(), blockEntity2);
                        this.sendBlockUpdated(blockEntity2.getBlockPos(), blockState, blockState, 3);
                    }
                }
            }

            this.pendingBlockEntities.clear();
        }

        profilerFiller.pop();
    }

    public void guardEntityTick(Consumer<Entity> consumerEntity, Entity entity) {
        try {
            consumerEntity.accept(entity);
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.forThrowable(throwable, "Ticking entity");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Entity being ticked");
            entity.fillCrashReportCategory(crashReportCategory);
            throw new ReportedException(crashReport);
        }
    }

    public Explosion explode(@Nullable Entity entity, double x, double y, double z, float explosionRadius, Explosion.BlockInteraction mode) {
        return this.explode(entity, null, null, x, y, z, explosionRadius, false, mode);
    }

    public Explosion explode(@Nullable Entity entity, double x, double y, double z, float explosionRadius, boolean causesFire, Explosion.BlockInteraction mode) {
        return this.explode(entity, null, null, x, y, z, explosionRadius, causesFire, mode);
    }

    public Explosion explode(
        @Nullable Entity exploder,
        @Nullable DamageSource damageSource,
        @Nullable ExplosionDamageCalculator context,
        double x,
        double y,
        double z,
        float size,
        boolean causesFire,
        Explosion.BlockInteraction mode
    ) {
        Explosion explosion = new Explosion(this, exploder, damageSource, context, x, y, z, size, causesFire, mode);
        explosion.explode();
        explosion.finalizeExplosion(true);
        return explosion;
    }

    /**
     * Returns the name of the current chunk provider, by calling chunkprovider.makeString()
     */
    public String gatherChunkSourceStats() {
        return this.getChunkSource().gatherStats();
    }

    @Nullable
    @Override
    public BlockEntity getBlockEntity(BlockPos pos) {
        if (isOutsideBuildHeight(pos)) {
            return null;
        }

        if (!this.isClientSide && Thread.currentThread() != this.thread) {
            return null;
        }

        BlockEntity blockEntity = null;
        if (this.updatingBlockEntities) {
            blockEntity = this.getPendingBlockEntityAt(pos);
        }

        if (blockEntity == null) {
            blockEntity = this.getChunkAt(pos).getBlockEntity(pos, LevelChunk.EntityCreationType.IMMEDIATE);
        }

        if (blockEntity == null) {
            blockEntity = this.getPendingBlockEntityAt(pos);
        }

        return blockEntity;
    }

    @Nullable
    private BlockEntity getPendingBlockEntityAt(BlockPos blockPos) {
        for (int i = 0; i < this.pendingBlockEntities.size(); i++) {
            BlockEntity blockEntity = this.pendingBlockEntities.get(i);
            if (!blockEntity.isRemoved() && blockEntity.getBlockPos().equals(blockPos)) {
                return blockEntity;
            }
        }

        return null;
    }

    public void setBlockEntity(BlockPos blockPos, @Nullable BlockEntity blockEntity) {
        if (!isOutsideBuildHeight(blockPos)) {
            if (blockEntity != null && !blockEntity.isRemoved()) {
                if (this.updatingBlockEntities) {
                    blockEntity.setLevelAndPosition(this, blockPos);
                    Iterator<BlockEntity> iterator = this.pendingBlockEntities.iterator();

                    while (iterator.hasNext()) {
                        BlockEntity blockEntity2 = iterator.next();
                        if (blockEntity2.getBlockPos().equals(blockPos)) {
                            blockEntity2.setRemoved();
                            iterator.remove();
                        }
                    }

                    this.pendingBlockEntities.add(blockEntity);
                } else {
                    this.getChunkAt(blockPos).setBlockEntity(blockPos, blockEntity);
                    this.addBlockEntity(blockEntity);
                }
            }
        }
    }

    public void removeBlockEntity(BlockPos pos) {
        BlockEntity blockEntity = this.getBlockEntity(pos);
        if (blockEntity != null && this.updatingBlockEntities) {
            blockEntity.setRemoved();
            this.pendingBlockEntities.remove(blockEntity);
        } else {
            if (blockEntity != null) {
                this.pendingBlockEntities.remove(blockEntity);
                this.blockEntityList.remove(blockEntity);
                this.tickableBlockEntities.remove(blockEntity);
            }

            this.getChunkAt(pos).removeBlockEntity(pos);
        }
    }

    public boolean isLoaded(BlockPos pos) {
        return isOutsideBuildHeight(pos) ? false : this.getChunkSource().hasChunk(pos.getX() >> 4, pos.getZ() >> 4);
    }

    public boolean loadedAndEntityCanStandOnFace(BlockPos pos, Entity entity, Direction direction) {
        if (isOutsideBuildHeight(pos)) {
            return false;
        }

        ChunkAccess chunkAccess = this.getChunk(pos.getX() >> 4, pos.getZ() >> 4, ChunkStatus.FULL, false);
        return chunkAccess == null ? false : chunkAccess.getBlockState(pos).entityCanStandOnFace(this, pos, entity, direction);
    }

    public boolean loadedAndEntityCanStandOn(BlockPos pos, Entity entity) {
        return this.loadedAndEntityCanStandOnFace(pos, entity, Direction.UP);
    }

    /**
     * Called on construction of the World class to setup the initial skylight values
     */
    public void updateSkyBrightness() {
        double d = 1.0 - this.getRainLevel(1.0F) * 5.0F / 16.0;
        double e = 1.0 - this.getThunderLevel(1.0F) * 5.0F / 16.0;
        double f = 0.5 + 2.0 * Mth.clamp(Mth.cos(this.getTimeOfDay(1.0F) * (float) (Math.PI * 2)), -0.25, 0.25);
        this.skyDarken = (int)((1.0 - f * d * e) * 11.0);
    }

    /**
     * first boolean for hostile mobs and second for peaceful mobs
     */
    public void setSpawnSettings(boolean hostile, boolean peaceful) {
        this.getChunkSource().setSpawnSettings(hostile, peaceful);
    }

    /**
     * Called from World constructor to set rainingStrength and thunderingStrength
     */
    protected void prepareWeather() {
        if (this.levelData.isRaining()) {
            this.rainLevel = 1.0F;
            if (this.levelData.isThundering()) {
                this.thunderLevel = 1.0F;
            }
        }
    }

    @Override
    public void close() throws IOException {
        this.getChunkSource().close();
    }

    @Nullable
    @Override
    public BlockGetter getChunkForCollisions(int chunkX, int chunkZ) {
        return this.getChunk(chunkX, chunkZ, ChunkStatus.FULL, false);
    }

    /**
     * Gets all entities within the specified AABB excluding the one passed into it.
     */
    @Override
    public List<Entity> getEntities(@Nullable Entity entity, AABB boundingBox, @Nullable Predicate<? super Entity> predicate) {
        this.getProfiler().incrementCounter("getEntities");
        List<Entity> list = Lists.newArrayList();
        int i = Mth.floor((boundingBox.minX - 2.0) / 16.0);
        int j = Mth.floor((boundingBox.maxX + 2.0) / 16.0);
        int k = Mth.floor((boundingBox.minZ - 2.0) / 16.0);
        int l = Mth.floor((boundingBox.maxZ + 2.0) / 16.0);
        ChunkSource chunkSource = this.getChunkSource();

        for (int m = i; m <= j; m++) {
            for (int n = k; n <= l; n++) {
                LevelChunk levelChunk = chunkSource.getChunk(m, n, false);
                if (levelChunk != null) {
                    levelChunk.getEntities(entity, boundingBox, list, predicate);
                }
            }
        }

        return list;
    }

    public <T extends Entity> List<T> getEntities(@Nullable EntityType<T> entityType, AABB aABB, Predicate<? super T> predicate) {
        this.getProfiler().incrementCounter("getEntities");
        int i = Mth.floor((aABB.minX - 2.0) / 16.0);
        int j = Mth.ceil((aABB.maxX + 2.0) / 16.0);
        int k = Mth.floor((aABB.minZ - 2.0) / 16.0);
        int l = Mth.ceil((aABB.maxZ + 2.0) / 16.0);
        List<T> list = Lists.newArrayList();

        for (int m = i; m < j; m++) {
            for (int n = k; n < l; n++) {
                LevelChunk levelChunk = this.getChunkSource().getChunk(m, n, false);
                if (levelChunk != null) {
                    levelChunk.getEntities(entityType, aABB, list, predicate);
                }
            }
        }

        return list;
    }

    @Override
    public <T extends Entity> List<T> getEntitiesOfClass(Class<? extends T> clazz, AABB area, @Nullable Predicate<? super T> filter) {
        this.getProfiler().incrementCounter("getEntities");
        int i = Mth.floor((area.minX - 2.0) / 16.0);
        int j = Mth.ceil((area.maxX + 2.0) / 16.0);
        int k = Mth.floor((area.minZ - 2.0) / 16.0);
        int l = Mth.ceil((area.maxZ + 2.0) / 16.0);
        List<T> list = Lists.newArrayList();
        ChunkSource chunkSource = this.getChunkSource();

        for (int m = i; m < j; m++) {
            for (int n = k; n < l; n++) {
                LevelChunk levelChunk = chunkSource.getChunk(m, n, false);
                if (levelChunk != null) {
                    levelChunk.getEntitiesOfClass(clazz, area, list, filter);
                }
            }
        }

        return list;
    }

    @Override
    public <T extends Entity> List<T> getLoadedEntitiesOfClass(Class<? extends T> class_, AABB aABB, @Nullable Predicate<? super T> predicate) {
        this.getProfiler().incrementCounter("getLoadedEntities");
        int i = Mth.floor((aABB.minX - 2.0) / 16.0);
        int j = Mth.ceil((aABB.maxX + 2.0) / 16.0);
        int k = Mth.floor((aABB.minZ - 2.0) / 16.0);
        int l = Mth.ceil((aABB.maxZ + 2.0) / 16.0);
        List<T> list = Lists.newArrayList();
        ChunkSource chunkSource = this.getChunkSource();

        for (int m = i; m < j; m++) {
            for (int n = k; n < l; n++) {
                LevelChunk levelChunk = chunkSource.getChunkNow(m, n);
                if (levelChunk != null) {
                    levelChunk.getEntitiesOfClass(class_, aABB, list, predicate);
                }
            }
        }

        return list;
    }

    /**
     * Returns the Entity with the given ID, or null if it doesn't exist in this World.
     */
    @Nullable
    public abstract Entity getEntity(int id);

    public void blockEntityChanged(BlockPos blockPos, BlockEntity blockEntity) {
        if (this.hasChunkAt(blockPos)) {
            this.getChunkAt(blockPos).markUnsaved();
        }
    }

    @Override
    public int getSeaLevel() {
        return 63;
    }

    /**
     * Returns the single highest strong power out of all directions using getStrongPower(BlockPos, EnumFacing)
     */
    public int getDirectSignalTo(BlockPos pos) {
        int i = 0;
        i = Math.max(i, this.getDirectSignal(pos.below(), Direction.DOWN));
        if (i >= 15) {
            return i;
        }

        i = Math.max(i, this.getDirectSignal(pos.above(), Direction.UP));
        if (i >= 15) {
            return i;
        }

        i = Math.max(i, this.getDirectSignal(pos.north(), Direction.NORTH));
        if (i >= 15) {
            return i;
        }

        i = Math.max(i, this.getDirectSignal(pos.south(), Direction.SOUTH));
        if (i >= 15) {
            return i;
        }

        i = Math.max(i, this.getDirectSignal(pos.west(), Direction.WEST));
        if (i >= 15) {
            return i;
        }

        i = Math.max(i, this.getDirectSignal(pos.east(), Direction.EAST));
        return i >= 15 ? i : i;
    }

    public boolean hasSignal(BlockPos pos, Direction side) {
        return this.getSignal(pos, side) > 0;
    }

    public int getSignal(BlockPos pos, Direction facing) {
        BlockState blockState = this.getBlockState(pos);
        int i = blockState.getSignal(this, pos, facing);
        return blockState.isRedstoneConductor(this, pos) ? Math.max(i, this.getDirectSignalTo(pos)) : i;
    }

    public boolean hasNeighborSignal(BlockPos pos) {
        if (this.getSignal(pos.below(), Direction.DOWN) > 0) {
            return true;
        } else if (this.getSignal(pos.above(), Direction.UP) > 0) {
            return true;
        } else if (this.getSignal(pos.north(), Direction.NORTH) > 0) {
            return true;
        } else if (this.getSignal(pos.south(), Direction.SOUTH) > 0) {
            return true;
        } else {
            return this.getSignal(pos.west(), Direction.WEST) > 0 ? true : this.getSignal(pos.east(), Direction.EAST) > 0;
        }
    }

    /**
     * Checks if the specified block or its neighbors are powered by a neighboring block. Used by blocks like TNT and Doors.
     */
    public int getBestNeighborSignal(BlockPos pos) {
        int i = 0;

        for (Direction direction : DIRECTIONS) {
            int j = this.getSignal(pos.relative(direction), direction);
            if (j >= 15) {
                return 15;
            }

            if (j > i) {
                i = j;
            }
        }

        return i;
    }

    public long getGameTime() {
        return this.levelData.getGameTime();
    }

    /**
     * If on MP, sends a quitting packet.
     */
    @Environment(EnvType.CLIENT)
    public void disconnect() {
    }

    public long getDayTime() {
        return this.levelData.getDayTime();
    }

    public boolean mayInteract(Player player, BlockPos pos) {
        return true;
    }

    /**
     * sends a Packet 38 (Entity Status) to all tracked players of that entity
     */
    public void broadcastEntityEvent(Entity entity, byte state) {
    }

    public void blockEvent(BlockPos pos, Block block, int eventID, int eventParam) {
        this.getBlockState(pos).triggerEvent(this, pos, eventID, eventParam);
    }

    /**
     * Returns the world's WorldInfo object
     */
    @Override
    public LevelData getLevelData() {
        return this.levelData;
    }

    /**
     * Gets the GameRules instance.
     */
    public GameRules getGameRules() {
        return this.levelData.getGameRules();
    }

    public float getThunderLevel(float delta) {
        return Mth.lerp(delta, this.oThunderLevel, this.thunderLevel) * this.getRainLevel(delta);
    }

    /**
     * Returns rain strength.
     */
    public float getRainLevel(float delta) {
        return Mth.lerp(delta, this.oRainLevel, this.rainLevel);
    }

    /**
     * Sets the strength of the thunder.
     */
    @Environment(EnvType.CLIENT)
    public void setThunderLevel(float strength) {
        this.oThunderLevel = strength;
        this.thunderLevel = strength;
    }

    /**
     * Sets the strength of the rain.
     */
    @Environment(EnvType.CLIENT)
    public void setRainLevel(float strength) {
        this.oRainLevel = strength;
        this.rainLevel = strength;
    }

    /**
     * Returns true if the current thunder strength (weighted with the rain strength) is greater than 0.9
     */
    public boolean isThundering() {
        return this.dimensionType().hasSkyLight() && !this.dimensionType().hasCeiling() ? this.getThunderLevel(1.0F) > 0.9 : false;
    }

    /**
     * Returns true if the current rain strength is greater than 0.2
     */
    public boolean isRaining() {
        return this.getRainLevel(1.0F) > 0.2;
    }

    /**
     * Check if precipitation is currently happening at a position
     */
    public boolean isRainingAt(BlockPos position) {
        if (!this.isRaining()) {
            return false;
        }

        if (!this.canSeeSky(position)) {
            return false;
        }

        if (this.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING, position).getY() > position.getY()) {
            return false;
        }

        Biome biome = this.getBiome(position);
        return biome.getPrecipitation() == Biome.Precipitation.RAIN && biome.getTemperature(position) >= 0.15F;
    }

    public boolean isHumidAt(BlockPos pos) {
        Biome biome = this.getBiome(pos);
        return biome.isHumid();
    }

    @Nullable
    public abstract MapItemSavedData getMapData(String mapName);

    public abstract void setMapData(MapItemSavedData mapItemSavedData);

    public abstract int getFreeMapId();

    public void globalLevelEvent(int id, BlockPos pos, int data) {
    }

    /**
     * Adds some basic stats of the world to the given crash report.
     */
    public CrashReportCategory fillReportDetails(CrashReport report) {
        CrashReportCategory crashReportCategory = report.addCategory("Affected level", 1);
        crashReportCategory.setDetail("All players", () -> this.players().size() + " total; " + this.players());
        crashReportCategory.setDetail("Chunk stats", this.getChunkSource()::gatherStats);
        crashReportCategory.setDetail("Level dimension", () -> this.dimension().location().toString());

        try {
            this.levelData.fillCrashReportCategory(crashReportCategory);
        } catch (Throwable throwable) {
            crashReportCategory.setDetailError("Level Data Unobtainable", throwable);
        }

        return crashReportCategory;
    }

    public abstract void destroyBlockProgress(int breakerId, BlockPos pos, int progress);

    @Environment(EnvType.CLIENT)
    public void createFireworks(double x, double y, double z, double motionX, double motionY, double motionZ, @Nullable CompoundTag compound) {
    }

    public abstract Scoreboard getScoreboard();

    public void updateNeighbourForOutputSignal(BlockPos pos, Block block) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos blockPos = pos.relative(direction);
            if (this.hasChunkAt(blockPos)) {
                BlockState blockState = this.getBlockState(blockPos);
                if (blockState.is(Blocks.COMPARATOR)) {
                    blockState.neighborChanged(this, blockPos, block, pos, false);
                } else if (blockState.isRedstoneConductor(this, blockPos)) {
                    blockPos = blockPos.relative(direction);
                    blockState = this.getBlockState(blockPos);
                    if (blockState.is(Blocks.COMPARATOR)) {
                        blockState.neighborChanged(this, blockPos, block, pos, false);
                    }
                }
            }
        }
    }

    @Override
    public DifficultyInstance getCurrentDifficultyAt(BlockPos pos) {
        long l = 0L;
        float f = 0.0F;
        if (this.hasChunkAt(pos)) {
            f = this.getMoonBrightness();
            l = this.getChunkAt(pos).getInhabitedTime();
        }

        return new DifficultyInstance(this.getDifficulty(), this.getDayTime(), l, f);
    }

    @Override
    public int getSkyDarken() {
        return this.skyDarken;
    }

    public void setSkyFlashTime(int timeFlash) {
    }

    @Override
    public WorldBorder getWorldBorder() {
        return this.worldBorder;
    }

    public void sendPacketToServer(Packet<?> packet) {
        throw new UnsupportedOperationException("Can't send packets to server unless you're on the client.");
    }

    @Override
    public DimensionType dimensionType() {
        return this.dimensionType;
    }

    public ResourceKey<Level> dimension() {
        return this.dimension;
    }

    @Override
    public Random getRandom() {
        return this.random;
    }

    @Override
    public boolean isStateAtPosition(BlockPos pos, Predicate<BlockState> state) {
        return state.test(this.getBlockState(pos));
    }

    public abstract RecipeManager getRecipeManager();

    public abstract TagContainer getTagManager();

    public BlockPos getBlockRandomPos(int x, int y, int z, int yMask) {
        this.randValue = this.randValue * 3 + 1013904223;
        int i = this.randValue >> 2;
        return new BlockPos(x + (i & 15), y + (i >> 16 & yMask), z + (i >> 8 & 15));
    }

    public boolean noSave() {
        return false;
    }

    public ProfilerFiller getProfiler() {
        return this.profiler.get();
    }

    public Supplier<ProfilerFiller> getProfilerSupplier() {
        return this.profiler;
    }

    @Override
    public BiomeManager getBiomeManager() {
        return this.biomeManager;
    }

    public final boolean isDebug() {
        return this.isDebug;
    }
}

