package net.minecraft.world;

import com.google.common.base.MoreObjects;
import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiFunction;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.predicate.MaterialPredicate;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.server.ChunkHolder;
import net.minecraft.server.MinecraftServer;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.tag.TagManager;
import net.minecraft.unmapped.C_21270082;
import net.minecraft.unmapped.C_74621486;
import net.minecraft.unmapped.C_96951893;
import net.minecraft.util.Tickable;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.chunk.AbstractChunkGenerator;
import net.minecraft.world.chunk.ChunkAccess;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.chunk.ChunkStatus;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.dimension.Dimension;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.explosion.Explosion;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.map.SavedMapData;
import net.minecraft.world.village.SavedVillageData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class World implements BlockBiomeView, EntityView, WorldAccess, AutoCloseable {
    protected static final Logger LOGGER = LogManager.getLogger();
    private static final Direction[] DIRECTIONS = Direction.values();
    public final List<BlockEntity> blockEntities = Lists.newArrayList();
    public final List<BlockEntity> tickingBlockEntities = Lists.newArrayList();
    protected final List<BlockEntity> pendingBlockEntities = Lists.newArrayList();
    public final List<PlayerEntity> players = Lists.newArrayList();
    private final long cloudColor = 16777215L;
    private final Thread f_97607622;
    private int ambientDarkness;
    protected int randomTickLCG = new Random().nextInt();
    protected final int randomTickLCGIncrement = 1013904223;
    protected float prevRain;
    protected float rain;
    protected float prevThunder;
    protected float thunder;
    private int lightningCooldown;
    public final Random random = new Random();
    public final Dimension dimension;
    protected final ChunkSource chunkSource;
    protected final WorldData data;
    protected SavedVillageData villages;
    protected C_21270082 f_85613996;
    private final C_74621486 profiler;
    public final boolean isClient;
    protected boolean isTickingBlockEntities;
    private final WorldBorder worldBorder;
    private final C_96951893 f_83170283;

    protected World(WorldData worldData, DimensionType dimensionType, BiFunction<World, Dimension, ChunkSource> biFunction, C_74621486 c_74621486, boolean bl) {
        this.profiler = c_74621486;
        this.data = worldData;
        this.dimension = dimensionType.create(this);
        this.chunkSource = biFunction.apply(this, this.dimension);
        this.isClient = bl;
        this.worldBorder = this.dimension.createWorldBorder();
        this.f_97607622 = Thread.currentThread();
        this.f_83170283 = dimensionType == DimensionType.OVERWORLD ? new C_96951893(this) : null;
    }

    @Override
    public Biome getBiome(BlockPos blockPos) {
        ChunkSource chunkSource = this.getChunkSource();
        WorldChunk worldChunk = chunkSource.m_67323892(blockPos.getX() >> 4, blockPos.getZ() >> 4, false);
        if (worldChunk != null) {
            return worldChunk.m_60829861(blockPos);
        }

        AbstractChunkGenerator<?> abstractChunkGenerator = this.getChunkSource().getGenerator();
        return abstractChunkGenerator == null ? Biomes.PLAINS : abstractChunkGenerator.getBiomeSource().getBiome(blockPos);
    }

    @Override
    public boolean isClient() {
        return this.isClient;
    }

    @Nullable
    public MinecraftServer getServer() {
        return null;
    }

    @Environment(EnvType.CLIENT)
    public void resetSpawnPoint() {
        this.setSpawnPoint(new BlockPos(8, 64, 8));
    }

    public BlockState getTopBlockState(BlockPos blockPos) {
        BlockPos blockPos2 = new BlockPos(blockPos.getX(), this.getSeaLevel(), blockPos.getZ());

        while (!this.isAir(blockPos2.up())) {
            blockPos2 = blockPos2.up();
        }

        return this.getBlockState(blockPos2);
    }

    public static boolean contains(BlockPos blockPos) {
        return !isOutsideWorldHeight(blockPos)
            && blockPos.getX() >= -30000000
            && blockPos.getZ() >= -30000000
            && blockPos.getX() < 30000000
            && blockPos.getZ() < 30000000;
    }

    public static boolean isOutsideWorldHeight(BlockPos blockPos) {
        return m_24420795(blockPos.getY());
    }

    public static boolean m_24420795(int i) {
        return i < 0 || i >= 256;
    }

    public WorldChunk getChunk(BlockPos blockPos) {
        return this.m_27928573(blockPos.getX() >> 4, blockPos.getZ() >> 4);
    }

    public WorldChunk m_27928573(int i, int j) {
        return (WorldChunk)this.m_55663379(i, j, ChunkStatus.FULL_CHUNK);
    }

    @Override
    public ChunkAccess m_62555072(int i, int j, ChunkStatus chunkStatus, boolean bl) {
        ChunkAccess chunkAccess = this.chunkSource.getChunk(i, j, chunkStatus, bl);
        if (chunkAccess == null && bl) {
            throw new IllegalStateException("Should always be able to create a chunk!");
        } else {
            return chunkAccess;
        }
    }

    @Override
    public boolean setBlockState(BlockPos blockPos, BlockState blockState, int i) {
        if (isOutsideWorldHeight(blockPos)) {
            return false;
        }

        if (!this.isClient && this.data.getGeneratorType() == WorldGeneratorType.DEBUG_ALL_BLOCK_STATES) {
            return false;
        }

        WorldChunk worldChunk = this.getChunk(blockPos);
        Block block = blockState.getBlock();
        BlockState blockState2 = worldChunk.setBlockState(blockPos, blockState, (i & 64) != 0);
        if (blockState2 == null) {
            return false;
        }

        BlockState blockState3 = this.getBlockState(blockPos);
        if (blockState3 != blockState2
            && (
                blockState3.getOpacity(this, blockPos) != blockState2.getOpacity(this, blockPos)
                    || blockState3.getLight() != blockState2.getLight()
                    || blockState3.m_10025167()
                    || blockState2.m_10025167()
            )) {
            this.profiler.push("queueCheckLight");
            this.getChunkSource().m_42492483().m_19826746(blockPos);
            this.profiler.pop();
        }

        if (blockState3 == blockState) {
            if (blockState2 != blockState3) {
                this.m_22276279(blockPos);
            }

            if ((i & 2) != 0
                && (!this.isClient || (i & 4) == 0)
                && (this.isClient || worldChunk.m_90749287() != null && worldChunk.m_90749287().m_68311977(ChunkHolder.C_75441385.TICKING))) {
                this.notifyBlockChanged(blockPos, blockState2, blockState, i);
            }

            if (!this.isClient && (i & 1) != 0) {
                this.onBlockChanged(blockPos, blockState2.getBlock());
                if (blockState.isAnalogSignalSource()) {
                    this.updateNeighborComparators(blockPos, block);
                }
            }

            if ((i & 16) == 0) {
                int j = i & -2;
                blockState2.updateIndirectNeighborShapes(this, blockPos, j);
                blockState.updateNeighborShapes(this, blockPos, j);
                blockState.updateIndirectNeighborShapes(this, blockPos, j);
            }
        }

        return true;
    }

    @Override
    public boolean removeBlock(BlockPos blockPos) {
        FluidState fluidState = this.getFluidState(blockPos);
        return this.setBlockState(blockPos, fluidState.getLegacyBlockState(), 3);
    }

    @Override
    public boolean breakBlock(BlockPos blockPos, boolean bl) {
        BlockState blockState = this.getBlockState(blockPos);
        if (blockState.isAir()) {
            return false;
        }

        FluidState fluidState = this.getFluidState(blockPos);
        this.doEvent(2001, blockPos, Block.serialize(blockState));
        if (bl) {
            BlockEntity blockEntity = blockState.getBlock().hasBlockEntity() ? this.getBlockEntity(blockPos) : null;
            Block.dropItems(blockState, this, blockPos, blockEntity);
        }

        return this.setBlockState(blockPos, fluidState.getLegacyBlockState(), 3);
    }

    public boolean setBlockState(BlockPos blockPos, BlockState blockState) {
        return this.setBlockState(blockPos, blockState, 3);
    }

    public abstract void notifyBlockChanged(BlockPos blockPos, BlockState blockState, BlockState blockState2, int i);

    @Override
    public void onBlockChanged(BlockPos blockPos, Block block) {
        if (this.data.getGeneratorType() != WorldGeneratorType.DEBUG_ALL_BLOCK_STATES) {
            this.updateNeighbors(blockPos, block);
        }
    }

    public void m_22276279(BlockPos blockPos) {
    }

    public void updateNeighbors(BlockPos blockPos, Block block) {
        this.neighborChanged(blockPos.west(), block, blockPos);
        this.neighborChanged(blockPos.east(), block, blockPos);
        this.neighborChanged(blockPos.down(), block, blockPos);
        this.neighborChanged(blockPos.up(), block, blockPos);
        this.neighborChanged(blockPos.north(), block, blockPos);
        this.neighborChanged(blockPos.south(), block, blockPos);
    }

    public void updateNeighborsExcept(BlockPos blockPos, Block block, Direction direction) {
        if (direction != Direction.WEST) {
            this.neighborChanged(blockPos.west(), block, blockPos);
        }

        if (direction != Direction.EAST) {
            this.neighborChanged(blockPos.east(), block, blockPos);
        }

        if (direction != Direction.DOWN) {
            this.neighborChanged(blockPos.down(), block, blockPos);
        }

        if (direction != Direction.UP) {
            this.neighborChanged(blockPos.up(), block, blockPos);
        }

        if (direction != Direction.NORTH) {
            this.neighborChanged(blockPos.north(), block, blockPos);
        }

        if (direction != Direction.SOUTH) {
            this.neighborChanged(blockPos.south(), block, blockPos);
        }
    }

    public void neighborChanged(BlockPos blockPos, Block block, BlockPos blockPos2) {
        if (!this.isClient) {
            BlockState blockState = this.getBlockState(blockPos);

            try {
                blockState.neighborChanged(this, blockPos, block, blockPos2);
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.of(throwable, "Exception while updating neighbours");
                CrashReportCategory crashReportCategory = crashReport.addCategory("Block being updated");
                crashReportCategory.add("Source block type", () -> {
                    try {
                        return String.format("ID #%s (%s // %s)", Registry.BLOCK.getKey(block), block.getTranslationKey(), block.getClass().getCanonicalName());
                    } catch (Throwable throwablex) {
                        return "ID #" + Registry.BLOCK.getKey(block);
                    }
                });
                CrashReportCategory.addBlockDetails(crashReportCategory, blockPos, blockState);
                throw new CrashException(crashReport);
            }
        }
    }

    @Override
    public int getLight(BlockPos blockPos, int i) {
        if (blockPos.getX() < -30000000 || blockPos.getZ() < -30000000 || blockPos.getX() >= 30000000 || blockPos.getZ() >= 30000000) {
            return 15;
        }

        if (blockPos.getY() < 0) {
            return 0;
        }

        if (blockPos.getY() >= 256) {
            blockPos = new BlockPos(blockPos.getX(), 255, blockPos.getZ());
        }

        return this.getChunk(blockPos).getLight(blockPos, i);
    }

    @Override
    public int getHeight(HeightMap.Type type, int i, int j) {
        int l;
        if (i >= -30000000 && j >= -30000000 && i < 30000000 && j < 30000000) {
            if (this.isChunkLoaded(i >> 4, j >> 4)) {
                l = this.m_27928573(i >> 4, j >> 4).getHeight(type, i & 15, j & 15) + 1;
            } else {
                l = 0;
            }
        } else {
            l = this.getSeaLevel() + 1;
        }

        return l;
    }

    @Override
    public int getLight(LightType lightType, BlockPos blockPos) {
        return this.getChunkSource().m_42492483().m_29793286(lightType).m_01234367(blockPos);
    }

    @Override
    public BlockState getBlockState(BlockPos blockPos) {
        if (isOutsideWorldHeight(blockPos)) {
            return Blocks.VOID_AIR.defaultState();
        }

        WorldChunk worldChunk = this.m_27928573(blockPos.getX() >> 4, blockPos.getZ() >> 4);
        return worldChunk.getBlockState(blockPos);
    }

    @Override
    public FluidState getFluidState(BlockPos blockPos) {
        if (isOutsideWorldHeight(blockPos)) {
            return Fluids.EMPTY.defaultState();
        }

        WorldChunk worldChunk = this.getChunk(blockPos);
        return worldChunk.getFluidState(blockPos);
    }

    public boolean isSunny() {
        return this.ambientDarkness < 4;
    }

    @Override
    public void playSound(@Nullable PlayerEntity playerEntity, BlockPos blockPos, SoundEvent soundEvent, SoundCategory soundCategory, float f, float g) {
        this.playSound(playerEntity, blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, soundEvent, soundCategory, f, g);
    }

    public abstract void playSound(
        @Nullable PlayerEntity playerEntity, double d, double e, double f, SoundEvent soundEvent, SoundCategory soundCategory, float g, float h
    );

    public abstract void playSound(@Nullable PlayerEntity playerEntity, Entity entity, SoundEvent soundEvent, SoundCategory soundCategory, float f, float g);

    public void playSound(double d, double e, double f, SoundEvent soundEvent, SoundCategory soundCategory, float g, float h, boolean bl) {
    }

    @Override
    public void addParticle(ParticleOptions particleOptions, double d, double e, double f, double g, double h, double i) {
    }

    @Environment(EnvType.CLIENT)
    public void addParticle(ParticleOptions particleOptions, boolean bl, double d, double e, double f, double g, double h, double i) {
    }

    public void addGlobalParticle(ParticleOptions particleOptions, double d, double e, double f, double g, double h, double i) {
    }

    public void m_13125295(ParticleOptions particleOptions, boolean bl, double d, double e, double f, double g, double h, double i) {
    }

    public int calculateAmbientDarkness(float f) {
        float g = this.getTimeOfDay(f);
        float h = 1.0F - (MathHelper.cos(g * (float) (Math.PI * 2)) * 2.0F + 0.5F);
        h = MathHelper.clamp(h, 0.0F, 1.0F);
        h = 1.0F - h;
        h = (float)(h * (1.0 - this.getRain(f) * 5.0F / 16.0));
        h = (float)(h * (1.0 - this.getThunder(f) * 5.0F / 16.0));
        h = 1.0F - h;
        return (int)(h * 11.0F);
    }

    public float getSunAngle(float f) {
        float g = this.getTimeOfDay(f);
        return g * (float) (Math.PI * 2);
    }

    @Environment(EnvType.CLIENT)
    public float calculateAmbientLight(float f) {
        float g = this.getTimeOfDay(f);
        float h = 1.0F - (MathHelper.cos(g * (float) (Math.PI * 2)) * 2.0F + 0.2F);
        h = MathHelper.clamp(h, 0.0F, 1.0F);
        h = 1.0F - h;
        h = (float)(h * (1.0 - this.getRain(f) * 5.0F / 16.0));
        h = (float)(h * (1.0 - this.getThunder(f) * 5.0F / 16.0));
        return h * 0.8F + 0.2F;
    }

    @Environment(EnvType.CLIENT)
    public Vec3d getSkyColor(Entity entity, float f) {
        float g = this.getTimeOfDay(f);
        float h = MathHelper.cos(g * (float) (Math.PI * 2)) * 2.0F + 0.5F;
        h = MathHelper.clamp(h, 0.0F, 1.0F);
        int i = MathHelper.floor(entity.x);
        int j = MathHelper.floor(entity.y);
        int k = MathHelper.floor(entity.z);
        BlockPos blockPos = new BlockPos(i, j, k);
        Biome biome = this.getBiome(blockPos);
        float l = biome.getTemperature(blockPos);
        int m = biome.getSkyColor(l);
        float n = (m >> 16 & 0xFF) / 255.0F;
        float o = (m >> 8 & 0xFF) / 255.0F;
        float p = (m & 0xFF) / 255.0F;
        n *= h;
        o *= h;
        p *= h;
        float q = this.getRain(f);
        if (q > 0.0F) {
            float r = (n * 0.3F + o * 0.59F + p * 0.11F) * 0.6F;
            float s = 1.0F - q * 0.75F;
            n = n * s + r * (1.0F - s);
            o = o * s + r * (1.0F - s);
            p = p * s + r * (1.0F - s);
        }

        float t = this.getThunder(f);
        if (t > 0.0F) {
            float u = (n * 0.3F + o * 0.59F + p * 0.11F) * 0.2F;
            float v = 1.0F - t * 0.75F;
            n = n * v + u * (1.0F - v);
            o = o * v + u * (1.0F - v);
            p = p * v + u * (1.0F - v);
        }

        if (this.lightningCooldown > 0) {
            float w = this.lightningCooldown - f;
            if (w > 1.0F) {
                w = 1.0F;
            }

            w *= 0.45F;
            n = n * (1.0F - w) + 0.8F * w;
            o = o * (1.0F - w) + 0.8F * w;
            p = p * (1.0F - w) + 1.0F * w;
        }

        return new Vec3d(n, o, p);
    }

    @Environment(EnvType.CLIENT)
    public Vec3d getCloudColor(float f) {
        float g = this.getTimeOfDay(f);
        float h = MathHelper.cos(g * (float) (Math.PI * 2)) * 2.0F + 0.5F;
        h = MathHelper.clamp(h, 0.0F, 1.0F);
        float i = 1.0F;
        float j = 1.0F;
        float k = 1.0F;
        float l = this.getRain(f);
        if (l > 0.0F) {
            float m = (i * 0.3F + j * 0.59F + k * 0.11F) * 0.6F;
            float n = 1.0F - l * 0.95F;
            i = i * n + m * (1.0F - n);
            j = j * n + m * (1.0F - n);
            k = k * n + m * (1.0F - n);
        }

        i *= h * 0.9F + 0.1F;
        j *= h * 0.9F + 0.1F;
        k *= h * 0.85F + 0.15F;
        float o = this.getThunder(f);
        if (o > 0.0F) {
            float p = (i * 0.3F + j * 0.59F + k * 0.11F) * 0.2F;
            float q = 1.0F - o * 0.95F;
            i = i * q + p * (1.0F - q);
            j = j * q + p * (1.0F - q);
            k = k * q + p * (1.0F - q);
        }

        return new Vec3d(i, j, k);
    }

    @Environment(EnvType.CLIENT)
    public Vec3d getFogColor(float f) {
        float g = this.getTimeOfDay(f);
        return this.dimension.getFogColor(g, f);
    }

    @Environment(EnvType.CLIENT)
    public float getStarBrightness(float f) {
        float g = this.getTimeOfDay(f);
        float h = 1.0F - (MathHelper.cos(g * (float) (Math.PI * 2)) * 2.0F + 0.25F);
        h = MathHelper.clamp(h, 0.0F, 1.0F);
        return h * h * 0.5F;
    }

    public boolean addBlockEntity(BlockEntity blockEntity) {
        boolean bl = this.blockEntities.add(blockEntity);
        if (bl && blockEntity instanceof Tickable) {
            this.tickingBlockEntities.add(blockEntity);
        }

        if (this.isClient) {
            BlockPos blockPos = blockEntity.getPos();
            BlockState blockState = this.getBlockState(blockPos);
            this.notifyBlockChanged(blockPos, blockState, blockState, 2);
        }

        return bl;
    }

    public void loadEntities(Collection<BlockEntity> collection) {
        if (this.isTickingBlockEntities) {
            this.pendingBlockEntities.addAll(collection);
        } else {
            for (BlockEntity blockEntity : collection) {
                this.addBlockEntity(blockEntity);
            }
        }
    }

    public void tickEntity(Entity entity) {
        if (entity instanceof PlayerEntity || this.getChunkSource().m_58065033(entity)) {
            entity.prevX = entity.x;
            entity.prevY = entity.y;
            entity.prevZ = entity.z;
            entity.lastYaw = entity.yaw;
            entity.lastPitch = entity.pitch;
            if (entity.inChunk) {
                entity.ticks++;
                if (entity.isRiding()) {
                    entity.rideTick();
                } else {
                    this.profiler.push(() -> Registry.ENTITY_TYPE.getKey(entity.getType()).toString());
                    entity.tick();
                    this.profiler.pop();
                }
            }

            this.m_45841536(entity);
            if (entity.inChunk) {
                for (Entity entity2 : entity.getPassengers()) {
                    if (!entity2.removed && entity2.getMount() == entity) {
                        this.tickEntity(entity2);
                    } else {
                        entity2.stopRiding();
                    }
                }
            }
        }
    }

    public void m_45841536(Entity entity) {
        this.profiler.push("chunkCheck");
        int i = MathHelper.floor(entity.x / 16.0);
        int j = MathHelper.floor(entity.y / 16.0);
        int k = MathHelper.floor(entity.z / 16.0);
        if (!entity.inChunk || entity.chunkX != i || entity.chunkY != j || entity.chunkZ != k) {
            if (entity.inChunk && this.isChunkLoaded(entity.chunkX, entity.chunkZ)) {
                this.m_27928573(entity.chunkX, entity.chunkZ).removeEntity(entity, entity.chunkY);
            }

            if (!entity.resetTeleported() && !this.isChunkLoaded(i, k)) {
                entity.inChunk = false;
            } else {
                this.m_27928573(i, k).addEntity(entity);
            }
        }

        this.profiler.pop();
    }

    @Override
    public boolean isUnobstructed(@Nullable Entity entity, VoxelShape voxelShape) {
        return EntityView.super.isUnobstructed(entity, voxelShape);
    }

    public boolean containsNonAir(Box box) {
        int i = MathHelper.floor(box.minX);
        int j = MathHelper.ceil(box.maxX);
        int k = MathHelper.floor(box.minY);
        int l = MathHelper.ceil(box.maxY);
        int m = MathHelper.floor(box.minZ);
        int n = MathHelper.ceil(box.maxZ);

        try (BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin()) {
            for (int o = i; o < j; o++) {
                for (int p = k; p < l; p++) {
                    for (int q = m; q < n; q++) {
                        BlockState blockState = this.getBlockState(pooledMutable.set(o, p, q));
                        if (!blockState.isAir()) {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    public boolean containsFireSource(Box box) {
        int i = MathHelper.floor(box.minX);
        int j = MathHelper.ceil(box.maxX);
        int k = MathHelper.floor(box.minY);
        int l = MathHelper.ceil(box.maxY);
        int m = MathHelper.floor(box.minZ);
        int n = MathHelper.ceil(box.maxZ);
        if (this.isAreaLoaded(i, k, m, j, l, n)) {
            try (BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin()) {
                for (int o = i; o < j; o++) {
                    for (int p = k; p < l; p++) {
                        for (int q = m; q < n; q++) {
                            Block block = this.getBlockState(pooledMutable.set(o, p, q)).getBlock();
                            if (block == Blocks.FIRE || block == Blocks.LAVA) {
                                return true;
                            }
                        }
                    }
                }
            }
        }

        return false;
    }

    @Nullable
    public BlockState containsBlock(Box box, Block block) {
        int i = MathHelper.floor(box.minX);
        int j = MathHelper.ceil(box.maxX);
        int k = MathHelper.floor(box.minY);
        int l = MathHelper.ceil(box.maxY);
        int m = MathHelper.floor(box.minZ);
        int n = MathHelper.ceil(box.maxZ);
        if (this.isAreaLoaded(i, k, m, j, l, n)) {
            try (BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin()) {
                for (int o = i; o < j; o++) {
                    for (int p = k; p < l; p++) {
                        for (int q = m; q < n; q++) {
                            BlockState blockState = this.getBlockState(pooledMutable.set(o, p, q));
                            if (blockState.getBlock() == block) {
                                return blockState;
                            }
                        }
                    }
                }
            }
        }

        return null;
    }

    public boolean containsMaterial(Box box, Material material) {
        int i = MathHelper.floor(box.minX);
        int j = MathHelper.ceil(box.maxX);
        int k = MathHelper.floor(box.minY);
        int l = MathHelper.ceil(box.maxY);
        int m = MathHelper.floor(box.minZ);
        int n = MathHelper.ceil(box.maxZ);
        MaterialPredicate materialPredicate = MaterialPredicate.of(material);
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int o = i; o < j; o++) {
            for (int p = k; p < l; p++) {
                for (int q = m; q < n; q++) {
                    if (materialPredicate.test(this.getBlockState(mutable.set(o, p, q)))) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public Explosion explode(@Nullable Entity entity, double d, double e, double f, float g, boolean bl) {
        return this.explode(entity, null, d, e, f, g, false, bl);
    }

    public Explosion explode(@Nullable Entity entity, double d, double e, double f, float g, boolean bl, boolean bl2) {
        return this.explode(entity, null, d, e, f, g, bl, bl2);
    }

    public Explosion explode(@Nullable Entity entity, @Nullable DamageSource damageSource, double d, double e, double f, float g, boolean bl, boolean bl2) {
        Explosion explosion = new Explosion(this, entity, d, e, f, g, bl, bl2);
        if (damageSource != null) {
            explosion.setDamageSource(damageSource);
        }

        explosion.damageEntities();
        explosion.damageBlocks(true);
        return explosion;
    }

    public boolean extinguishFire(@Nullable PlayerEntity playerEntity, BlockPos blockPos, Direction direction) {
        blockPos = blockPos.offset(direction);
        if (this.getBlockState(blockPos).getBlock() == Blocks.FIRE) {
            this.doEvent(playerEntity, 1009, blockPos, 0);
            this.removeBlock(blockPos);
            return true;
        } else {
            return false;
        }
    }

    @Nullable
    @Override
    public BlockEntity getBlockEntity(BlockPos blockPos) {
        if (isOutsideWorldHeight(blockPos)) {
            return null;
        }

        if (!this.isClient && Thread.currentThread() != this.f_97607622) {
            return null;
        }

        BlockEntity blockEntity = null;
        if (this.isTickingBlockEntities) {
            blockEntity = this.getPendingBlockEntity(blockPos);
        }

        if (blockEntity == null) {
            blockEntity = this.getChunk(blockPos).getBlockEntity(blockPos, WorldChunk.BlockEntityCreationType.IMMEDIATE);
        }

        if (blockEntity == null) {
            blockEntity = this.getPendingBlockEntity(blockPos);
        }

        return blockEntity;
    }

    @Environment(EnvType.CLIENT)
    public String getChunkSourceDebugInfo() {
        return this.chunkSource.getDebugInfo();
    }

    @Nullable
    private BlockEntity getPendingBlockEntity(BlockPos blockPos) {
        for (int i = 0; i < this.pendingBlockEntities.size(); i++) {
            BlockEntity blockEntity = this.pendingBlockEntities.get(i);
            if (!blockEntity.isRemoved() && blockEntity.getPos().equals(blockPos)) {
                return blockEntity;
            }
        }

        return null;
    }

    public void setBlockEntity(BlockPos blockPos, @Nullable BlockEntity blockEntity) {
        if (!isOutsideWorldHeight(blockPos)) {
            if (blockEntity != null && !blockEntity.isRemoved()) {
                if (this.isTickingBlockEntities) {
                    blockEntity.setPos(blockPos);
                    Iterator<BlockEntity> iterator = this.pendingBlockEntities.iterator();

                    while (iterator.hasNext()) {
                        BlockEntity blockEntity2 = iterator.next();
                        if (blockEntity2.getPos().equals(blockPos)) {
                            blockEntity2.markRemoved();
                            iterator.remove();
                        }
                    }

                    this.pendingBlockEntities.add(blockEntity);
                } else {
                    this.getChunk(blockPos).setBlockEntity(blockPos, blockEntity);
                    this.addBlockEntity(blockEntity);
                }
            }
        }
    }

    public void removeBlockEntity(BlockPos blockPos) {
        BlockEntity blockEntity = this.getBlockEntity(blockPos);
        if (blockEntity != null && this.isTickingBlockEntities) {
            blockEntity.markRemoved();
            this.pendingBlockEntities.remove(blockEntity);
        } else {
            if (blockEntity != null) {
                this.pendingBlockEntities.remove(blockEntity);
                this.blockEntities.remove(blockEntity);
                this.tickingBlockEntities.remove(blockEntity);
            }

            this.getChunk(blockPos).removeBlockEntity(blockPos);
        }
    }

    public boolean isLoaded(BlockPos blockPos) {
        return isOutsideWorldHeight(blockPos) ? false : this.chunkSource.m_78010890(blockPos.getX() >> 4, blockPos.getZ() >> 4);
    }

    public boolean isSolidBlockingCube(BlockPos blockPos) {
        return this.isLoaded(blockPos) && this.getBlockState(blockPos).isFullBlock(this, blockPos);
    }

    public void initAmbientDarkness() {
        int i = this.calculateAmbientDarkness(1.0F);
        if (i != this.ambientDarkness) {
            this.ambientDarkness = i;
        }
    }

    public void setAllowedMobSpawns(boolean bl, boolean bl2) {
        this.getChunkSource().m_31486492(bl, bl2);
    }

    public void tick(BooleanSupplier booleanSupplier) {
        this.worldBorder.tick();
        if (!this.isClient() && this.f_83170283 != null) {
            this.f_83170283.m_19547458();
        }

        this.tickWeather();
    }

    protected void initWeather() {
        if (this.data.isRaining()) {
            this.rain = 1.0F;
            if (this.data.isThundering()) {
                this.thunder = 1.0F;
            }
        }
    }

    @Override
    public void close() throws IOException {
        this.chunkSource.close();
    }

    protected void tickWeather() {
        if (this.dimension.hasSkyLight()) {
            if (!this.isClient) {
                boolean bl = this.getGameRules().getBoolean("doWeatherCycle");
                if (bl) {
                    int i = this.data.getClearWeatherTime();
                    if (i > 0) {
                        this.data.setClearWeatherTime(--i);
                        this.data.setThunderTime(this.data.isThundering() ? 1 : 2);
                        this.data.setRainTime(this.data.isRaining() ? 1 : 2);
                    }

                    int j = this.data.getThunderTime();
                    if (j <= 0) {
                        if (this.data.isThundering()) {
                            this.data.setThunderTime(this.random.nextInt(12000) + 3600);
                        } else {
                            this.data.setThunderTime(this.random.nextInt(168000) + 12000);
                        }
                    } else {
                        this.data.setThunderTime(--j);
                        if (j <= 0) {
                            this.data.setThundering(!this.data.isThundering());
                        }
                    }

                    int k = this.data.getRainTime();
                    if (k <= 0) {
                        if (this.data.isRaining()) {
                            this.data.setRainTime(this.random.nextInt(12000) + 12000);
                        } else {
                            this.data.setRainTime(this.random.nextInt(168000) + 12000);
                        }
                    } else {
                        this.data.setRainTime(--k);
                        if (k <= 0) {
                            this.data.setRaining(!this.data.isRaining());
                        }
                    }
                }

                this.prevThunder = this.thunder;
                if (this.data.isThundering()) {
                    this.thunder = (float)(this.thunder + 0.01);
                } else {
                    this.thunder = (float)(this.thunder - 0.01);
                }

                this.thunder = MathHelper.clamp(this.thunder, 0.0F, 1.0F);
                this.prevRain = this.rain;
                if (this.data.isRaining()) {
                    this.rain = (float)(this.rain + 0.01);
                } else {
                    this.rain = (float)(this.rain - 0.01);
                }

                this.rain = MathHelper.clamp(this.rain, 0.0F, 1.0F);
            }
        }
    }

    @Override
    public Stream<VoxelShape> getEntityCollisions(@Nullable Entity entity, VoxelShape voxelShape, Set<Entity> set) {
        return EntityView.super.getEntityCollisions(entity, voxelShape, set);
    }

    @Override
    public List<Entity> getEntities(@Nullable Entity entity, Box box, @Nullable Predicate<? super Entity> predicate) {
        List<Entity> list = Lists.newArrayList();
        int i = MathHelper.floor((box.minX - 2.0) / 16.0);
        int j = MathHelper.floor((box.maxX + 2.0) / 16.0);
        int k = MathHelper.floor((box.minZ - 2.0) / 16.0);
        int l = MathHelper.floor((box.maxZ + 2.0) / 16.0);

        for (int m = i; m <= j; m++) {
            for (int n = k; n <= l; n++) {
                if (this.isChunkLoaded(m, n)) {
                    this.m_27928573(m, n).getEntities(entity, box, list, predicate);
                }
            }
        }

        return list;
    }

    public List<Entity> m_01382251(@Nullable EntityType<?> entityType, Box box, Predicate<? super Entity> predicate) {
        int i = MathHelper.floor((box.minX - 2.0) / 16.0);
        int j = MathHelper.ceil((box.maxX + 2.0) / 16.0);
        int k = MathHelper.floor((box.minZ - 2.0) / 16.0);
        int l = MathHelper.ceil((box.maxZ + 2.0) / 16.0);
        List<Entity> list = Lists.newArrayList();

        for (int m = i; m < j; m++) {
            for (int n = k; n < l; n++) {
                WorldChunk worldChunk = this.getChunkSource().m_67323892(m, n, false);
                if (worldChunk != null) {
                    worldChunk.m_68196289(entityType, box, list, predicate);
                }
            }
        }

        return list;
    }

    public <T extends Entity> List<T> getPlayers(Class<? extends T> class_, Predicate<? super T> predicate) {
        List<T> list = Lists.newArrayList();

        for (Entity entity : this.players) {
            if (class_.isAssignableFrom(entity.getClass()) && predicate.test((T)entity)) {
                list.add((T)entity);
            }
        }

        return list;
    }

    @Override
    public <T extends Entity> List<T> getEntities(Class<? extends T> class_, Box box, @Nullable Predicate<? super T> predicate) {
        int i = MathHelper.floor((box.minX - 2.0) / 16.0);
        int j = MathHelper.ceil((box.maxX + 2.0) / 16.0);
        int k = MathHelper.floor((box.minZ - 2.0) / 16.0);
        int l = MathHelper.ceil((box.maxZ + 2.0) / 16.0);
        List<T> list = Lists.newArrayList();

        for (int m = i; m < j; m++) {
            for (int n = k; n < l; n++) {
                WorldChunk worldChunk = this.getChunkSource().m_67323892(m, n, false);
                if (worldChunk != null) {
                    worldChunk.getEntitiesOfType(class_, box, list, predicate);
                }
            }
        }

        return list;
    }

    @Nullable
    public <T extends Entity> T getNearestEntity(Class<? extends T> class_, Box box, T entity) {
        List<T> list = this.getEntities(class_, box);
        T entity2 = null;
        double d = Double.MAX_VALUE;

        for (int i = 0; i < list.size(); i++) {
            T entity3 = (T)list.get(i);
            if (entity3 != entity && EntityFilter.NOT_SPECTATOR.test(entity3)) {
                double e = entity.squaredDistanceTo(entity3);
                if (!(e > d)) {
                    entity2 = entity3;
                    d = e;
                }
            }
        }

        return entity2;
    }

    @Nullable
    public abstract Entity getEntity(int i);

    public void notifyBlockEntityChanged(BlockPos blockPos, BlockEntity blockEntity) {
        if (this.isChunkLoaded(blockPos)) {
            this.getChunk(blockPos).markDirty();
        }
    }

    @Override
    public int getSeaLevel() {
        return 63;
    }

    @Override
    public World getWorld() {
        return this;
    }

    @Override
    public int getDirectSignal(BlockPos blockPos, Direction direction) {
        return this.getBlockState(blockPos).getDirectSignal(this, blockPos, direction);
    }

    public WorldGeneratorType getGeneratorType() {
        return this.data.getGeneratorType();
    }

    public int getDirectNeighborSignal(BlockPos blockPos) {
        int i = 0;
        i = Math.max(i, this.getDirectSignal(blockPos.down(), Direction.DOWN));
        if (i >= 15) {
            return i;
        }

        i = Math.max(i, this.getDirectSignal(blockPos.up(), Direction.UP));
        if (i >= 15) {
            return i;
        }

        i = Math.max(i, this.getDirectSignal(blockPos.north(), Direction.NORTH));
        if (i >= 15) {
            return i;
        }

        i = Math.max(i, this.getDirectSignal(blockPos.south(), Direction.SOUTH));
        if (i >= 15) {
            return i;
        }

        i = Math.max(i, this.getDirectSignal(blockPos.west(), Direction.WEST));
        if (i >= 15) {
            return i;
        }

        i = Math.max(i, this.getDirectSignal(blockPos.east(), Direction.EAST));
        return i >= 15 ? i : i;
    }

    public boolean hasSignal(BlockPos blockPos, Direction direction) {
        return this.getSignal(blockPos, direction) > 0;
    }

    public int getSignal(BlockPos blockPos, Direction direction) {
        BlockState blockState = this.getBlockState(blockPos);
        return blockState.isSolid(this, blockPos) ? this.getDirectNeighborSignal(blockPos) : blockState.getSignal(this, blockPos, direction);
    }

    public boolean hasNeighborSignal(BlockPos blockPos) {
        if (this.getSignal(blockPos.down(), Direction.DOWN) > 0) {
            return true;
        } else if (this.getSignal(blockPos.up(), Direction.UP) > 0) {
            return true;
        } else if (this.getSignal(blockPos.north(), Direction.NORTH) > 0) {
            return true;
        } else if (this.getSignal(blockPos.south(), Direction.SOUTH) > 0) {
            return true;
        } else {
            return this.getSignal(blockPos.west(), Direction.WEST) > 0 ? true : this.getSignal(blockPos.east(), Direction.EAST) > 0;
        }
    }

    public int getNeighborSignal(BlockPos blockPos) {
        int i = 0;

        for (Direction direction : DIRECTIONS) {
            int j = this.getSignal(blockPos.offset(direction), direction);
            if (j >= 15) {
                return 15;
            }

            if (j > i) {
                i = j;
            }
        }

        return i;
    }

    @Nullable
    @Override
    public PlayerEntity getNearestPlayer(double d, double e, double f, double g, Predicate<Entity> predicate) {
        double h = -1.0;
        PlayerEntity playerEntity = null;

        for (int i = 0; i < this.players.size(); i++) {
            PlayerEntity playerEntity2 = this.players.get(i);
            if (predicate.test(playerEntity2)) {
                double j = playerEntity2.squaredDistanceTo(d, e, f);
                if ((g < 0.0 || j < g * g) && (h == -1.0 || j < h)) {
                    h = j;
                    playerEntity = playerEntity2;
                }
            }
        }

        return playerEntity;
    }

    public boolean isPlayerWithinRange(double d, double e, double f, double g) {
        for (int i = 0; i < this.players.size(); i++) {
            PlayerEntity playerEntity = this.players.get(i);
            if (EntityFilter.NOT_SPECTATOR.test(playerEntity)) {
                double h = playerEntity.squaredDistanceTo(d, e, f);
                if (g < 0.0 || h < g * g) {
                    return true;
                }
            }
        }

        return false;
    }

    public boolean isAlivePlayerWithinRange(double d, double e, double f, double g) {
        for (PlayerEntity playerEntity : this.players) {
            if (EntityFilter.NOT_SPECTATOR.test(playerEntity) && EntityFilter.f_36795039.test(playerEntity)) {
                double h = playerEntity.squaredDistanceTo(d, e, f);
                if (g < 0.0 || h < g * g) {
                    return true;
                }
            }
        }

        return false;
    }

    @Nullable
    public PlayerEntity getNearestPlayer(double d, double e, double f) {
        double g = -1.0;
        PlayerEntity playerEntity = null;

        for (int i = 0; i < this.players.size(); i++) {
            PlayerEntity playerEntity2 = this.players.get(i);
            if (EntityFilter.NOT_SPECTATOR.test(playerEntity2)) {
                double h = playerEntity2.squaredDistanceTo(d, playerEntity2.y, e);
                if ((f < 0.0 || h < f * f) && (g == -1.0 || h < g)) {
                    g = h;
                    playerEntity = playerEntity2;
                }
            }
        }

        return playerEntity;
    }

    @Nullable
    public PlayerEntity getNearestPlayer(Entity entity, double d, double e) {
        return this.getNearestPlayer(entity.x, entity.y, entity.z, d, e, null, null);
    }

    @Nullable
    public PlayerEntity getNearestPlayer(BlockPos blockPos, double d, double e) {
        return this.getNearestPlayer(blockPos.getX() + 0.5F, blockPos.getY() + 0.5F, blockPos.getZ() + 0.5F, d, e, null, null);
    }

    @Nullable
    public PlayerEntity getNearestPlayer(
        double d, double e, double f, double g, double h, @Nullable Function<PlayerEntity, Double> function, @Nullable Predicate<PlayerEntity> predicate
    ) {
        double i = -1.0;
        PlayerEntity playerEntity = null;

        for (int j = 0; j < this.players.size(); j++) {
            PlayerEntity playerEntity2 = this.players.get(j);
            if (!playerEntity2.abilities.invulnerable
                && playerEntity2.isAlive()
                && !playerEntity2.isSpectator()
                && (predicate == null || predicate.test(playerEntity2))) {
                double k = playerEntity2.squaredDistanceTo(d, playerEntity2.y, f);
                double l = g;
                if (playerEntity2.isSneaking()) {
                    l *= 0.8F;
                }

                if (playerEntity2.isInvisible()) {
                    float m = playerEntity2.getArmorEquippedRatio();
                    if (m < 0.1F) {
                        m = 0.1F;
                    }

                    l *= 0.7F * m;
                }

                if (function != null) {
                    l *= MoreObjects.firstNonNull(function.apply(playerEntity2), 1.0);
                }

                if ((h < 0.0 || Math.abs(playerEntity2.y - e) < h * h) && (g < 0.0 || k < l * l) && (i == -1.0 || k < i)) {
                    i = k;
                    playerEntity = playerEntity2;
                }
            }
        }

        return playerEntity;
    }

    @Nullable
    public PlayerEntity getPlayer(String string) {
        for (int i = 0; i < this.players.size(); i++) {
            PlayerEntity playerEntity = this.players.get(i);
            if (string.equals(playerEntity.getName().getString())) {
                return playerEntity;
            }
        }

        return null;
    }

    @Nullable
    public PlayerEntity getPlayer(UUID uUID) {
        for (int i = 0; i < this.players.size(); i++) {
            PlayerEntity playerEntity = this.players.get(i);
            if (uUID.equals(playerEntity.getUuid())) {
                return playerEntity;
            }
        }

        return null;
    }

    @Nullable
    public PlayerEntity m_30993959() {
        List<PlayerEntity> list = this.getPlayers(PlayerEntity.class, playerEntity -> playerEntity.isAlive());
        return list.isEmpty() ? null : list.get(this.random.nextInt(list.size()));
    }

    @Environment(EnvType.CLIENT)
    public void disconnect() {
    }

    public void setTime(long l) {
        this.data.setTime(l);
    }

    @Override
    public long getSeed() {
        return this.data.getSeed();
    }

    public long getTime() {
        return this.data.getTime();
    }

    public long getTimeOfDay() {
        return this.data.getTimeOfDay();
    }

    public void setTimeOfDay(long l) {
        this.data.setTimeOfDay(l);
    }

    protected void tickTime() {
        this.setTime(this.data.getTime() + 1L);
        if (this.data.getGameRules().getBoolean("doDaylightCycle")) {
            this.setTimeOfDay(this.data.getTimeOfDay() + 1L);
        }
    }

    @Override
    public BlockPos getSpawnPoint() {
        BlockPos blockPos = new BlockPos(this.data.getSpawnX(), this.data.getSpawnY(), this.data.getSpawnZ());
        if (!this.getWorldBorder().contains(blockPos)) {
            blockPos = this.getHeight(HeightMap.Type.MOTION_BLOCKING, new BlockPos(this.getWorldBorder().getCenterX(), 0.0, this.getWorldBorder().getCenterZ()));
        }

        return blockPos;
    }

    public void setSpawnPoint(BlockPos blockPos) {
        this.data.setSpawnPoint(blockPos);
    }

    public boolean canModify(PlayerEntity playerEntity, BlockPos blockPos) {
        return true;
    }

    public void doEntityEvent(Entity entity, byte b) {
    }

    @Override
    public ChunkSource getChunkSource() {
        return this.chunkSource;
    }

    public void addBlockEvent(BlockPos blockPos, Block block, int i, int j) {
        this.getBlockState(blockPos).doEvent(this, blockPos, i, j);
    }

    @Override
    public WorldData getData() {
        return this.data;
    }

    public GameRules getGameRules() {
        return this.data.getGameRules();
    }

    public float getThunder(float f) {
        return MathHelper.m_59757993(f, this.prevThunder, this.thunder) * this.getRain(f);
    }

    public float getRain(float f) {
        return MathHelper.m_59757993(f, this.prevRain, this.rain);
    }

    @Environment(EnvType.CLIENT)
    public void setThunder(float f) {
        this.prevThunder = f;
        this.thunder = f;
    }

    @Environment(EnvType.CLIENT)
    public void setRain(float f) {
        this.prevRain = f;
        this.rain = f;
    }

    public boolean isThundering() {
        return this.dimension.hasSkyLight() && !this.dimension.hasCeiling() ? this.getThunder(1.0F) > 0.9 : false;
    }

    public boolean isRaining() {
        return this.getRain(1.0F) > 0.2;
    }

    public boolean isRaining(BlockPos blockPos) {
        if (!this.isRaining()) {
            return false;
        } else if (!this.hasSkyAccess(blockPos)) {
            return false;
        } else {
            return this.getHeight(HeightMap.Type.MOTION_BLOCKING, blockPos).getY() > blockPos.getY()
                ? false
                : this.getBiome(blockPos).getPrecipitation() == Biome.Precipitation.RAIN;
        }
    }

    public boolean isHumid(BlockPos blockPos) {
        Biome biome = this.getBiome(blockPos);
        return biome.isHumid();
    }

    @Nullable
    public abstract SavedMapData m_60370760(String string);

    public abstract void m_83496163(SavedMapData savedMapData);

    public abstract int m_16217915();

    public void doGlobalEvent(int i, BlockPos blockPos, int j) {
    }

    public void doEvent(int i, BlockPos blockPos, int j) {
        this.doEvent(null, i, blockPos, j);
    }

    public abstract void doEvent(@Nullable PlayerEntity playerEntity, int i, BlockPos blockPos, int j);

    public int getDimensionHeight() {
        return this.dimension.hasCeiling() ? 128 : 256;
    }

    public CrashReportCategory populateCrashReport(CrashReport crashReport) {
        CrashReportCategory crashReportCategory = crashReport.addCategory("Affected level", 1);
        crashReportCategory.add("Level name", this.data == null ? "????" : this.data.getName());
        crashReportCategory.add("All players", () -> this.players.size() + " total; " + this.players);
        crashReportCategory.add("Chunk stats", () -> this.chunkSource.getDebugInfo());

        try {
            this.data.populateCrashReport(crashReportCategory);
        } catch (Throwable throwable) {
            crashReportCategory.add("Level Data Unobtainable", throwable);
        }

        return crashReportCategory;
    }

    @Environment(EnvType.CLIENT)
    public double getHorizonHeight() {
        return this.data.getGeneratorType() == WorldGeneratorType.FLAT ? 0.0 : 63.0;
    }

    public abstract void updateBlockMiningProgress(int i, BlockPos blockPos, int j);

    public abstract Scoreboard getScoreboard();

    @Environment(EnvType.CLIENT)
    public void addFireworksParticle(double d, double e, double f, double g, double h, double i, @Nullable NbtCompound nbtCompound) {
    }

    public void updateNeighborComparators(BlockPos blockPos, Block block) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos blockPos2 = blockPos.offset(direction);
            if (this.isChunkLoaded(blockPos2)) {
                BlockState blockState = this.getBlockState(blockPos2);
                if (blockState.getBlock() == Blocks.COMPARATOR) {
                    blockState.neighborChanged(this, blockPos2, block, blockPos);
                } else if (blockState.isSolid(this, blockPos2)) {
                    blockPos2 = blockPos2.offset(direction);
                    blockState = this.getBlockState(blockPos2);
                    if (blockState.getBlock() == Blocks.COMPARATOR) {
                        blockState.neighborChanged(this, blockPos2, block, blockPos);
                    }
                }
            }
        }
    }

    @Override
    public LocalDifficulty getLocalDifficulty(BlockPos blockPos) {
        long l = 0L;
        float f = 0.0F;
        if (this.isChunkLoaded(blockPos)) {
            f = this.getMoonSize();
            l = this.getChunk(blockPos).getInhabitedTime();
        }

        return new LocalDifficulty(this.getDifficulty(), this.getTimeOfDay(), l, f);
    }

    @Override
    public int getAmbientDarkness() {
        return this.ambientDarkness;
    }

    public void setAmbientDarkness(int i) {
        this.ambientDarkness = i;
    }

    @Environment(EnvType.CLIENT)
    public int getLightningCooldown() {
        return this.lightningCooldown;
    }

    public void setLightningCooldown(int i) {
        this.lightningCooldown = i;
    }

    public SavedVillageData getVillages() {
        return this.villages;
    }

    public C_21270082 m_53677758() {
        return this.f_85613996;
    }

    @Override
    public WorldBorder getWorldBorder() {
        return this.worldBorder;
    }

    public void sendPacketToServer(Packet<?> packet) {
        throw new UnsupportedOperationException("Can't send packets to server unless you're on the client.");
    }

    @Nullable
    public BlockPos findNearestStructure(String string, BlockPos blockPos, int i, boolean bl) {
        return null;
    }

    @Override
    public Dimension getDimension() {
        return this.dimension;
    }

    @Override
    public Random getRandom() {
        return this.random;
    }

    @Override
    public boolean m_75931367(BlockPos blockPos, Predicate<BlockState> predicate) {
        return predicate.test(this.getBlockState(blockPos));
    }

    public abstract CraftingManager getCraftingManager();

    public abstract TagManager getTagManager();

    public BlockPos m_55996492(int i, int j, int k, int l) {
        this.randomTickLCG = this.randomTickLCG * 3 + 1013904223;
        int m = this.randomTickLCG >> 2;
        return new BlockPos(i + (m & 15), j + (m >> 16 & l), k + (m >> 8 & 15));
    }

    public boolean m_20316284() {
        return false;
    }

    public C_74621486 m_29372137() {
        return this.profiler;
    }

    @Override
    public BlockPos getHeight(HeightMap.Type type, BlockPos blockPos) {
        return new BlockPos(blockPos.getX(), this.getHeight(type, blockPos.getX(), blockPos.getZ()), blockPos.getZ());
    }
}

