package net.minecraft.world;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.predicate.MaterialPredicate;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.entity.Entity;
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
import net.minecraft.unmapped.C_74621486;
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
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class World implements BlockBiomeView, WorldAccess, AutoCloseable {
    protected static final Logger LOGGER = LogManager.getLogger();
    private static final Direction[] DIRECTIONS = Direction.values();
    public final List<BlockEntity> blockEntities = Lists.newArrayList();
    public final List<BlockEntity> tickingBlockEntities = Lists.newArrayList();
    protected final List<BlockEntity> pendingBlockEntities = Lists.newArrayList();
    protected final List<BlockEntity> f_62923584 = Lists.newArrayList();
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
    private final C_74621486 profiler;
    public final boolean isClient;
    protected boolean isTickingBlockEntities;
    private final WorldBorder worldBorder;

    protected World(WorldData worldData, DimensionType dimensionType, BiFunction<World, Dimension, ChunkSource> biFunction, C_74621486 c_74621486, boolean bl) {
        this.profiler = c_74621486;
        this.data = worldData;
        this.dimension = dimensionType.create(this);
        this.chunkSource = biFunction.apply(this, this.dimension);
        this.isClient = bl;
        this.worldBorder = this.dimension.createWorldBorder();
        this.f_97607622 = Thread.currentThread();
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
                this.m_22276279(blockPos, blockState2, blockState3);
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

            this.m_75736867(blockPos, blockState2, blockState3);
        }

        return true;
    }

    public void m_75736867(BlockPos blockPos, BlockState blockState, BlockState blockState2) {
    }

    @Override
    public boolean removeBlock(BlockPos blockPos, boolean bl) {
        FluidState fluidState = this.getFluidState(blockPos);
        return this.setBlockState(blockPos, fluidState.getLegacyBlockState(), 3 | (bl ? 64 : 0));
    }

    @Override
    public boolean breakBlock(BlockPos blockPos, boolean bl) {
        BlockState blockState = this.getBlockState(blockPos);
        if (blockState.isAir()) {
            return false;
        }

        FluidState fluidState = this.getFluidState(blockPos);
        this.m_19194712(2001, blockPos, Block.serialize(blockState));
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

    public void m_22276279(BlockPos blockPos, BlockState blockState, BlockState blockState2) {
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
                blockState.neighborChanged(this, blockPos, block, blockPos2, false);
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

    public void addGlobalParticle(ParticleOptions particleOptions, double d, double e, double f, double g, double h, double i) {
    }

    @Environment(EnvType.CLIENT)
    public void addParticle(ParticleOptions particleOptions, boolean bl, double d, double e, double f, double g, double h, double i) {
    }

    public void m_13125295(ParticleOptions particleOptions, boolean bl, double d, double e, double f, double g, double h, double i) {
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
    public Vec3d getSkyColor(BlockPos blockPos, float f) {
        float g = this.getTimeOfDay(f);
        float h = MathHelper.cos(g * (float) (Math.PI * 2)) * 2.0F + 0.5F;
        h = MathHelper.clamp(h, 0.0F, 1.0F);
        Biome biome = this.getBiome(blockPos);
        float i = biome.getTemperature(blockPos);
        int j = biome.getSkyColor(i);
        float k = (j >> 16 & 0xFF) / 255.0F;
        float l = (j >> 8 & 0xFF) / 255.0F;
        float m = (j & 0xFF) / 255.0F;
        k *= h;
        l *= h;
        m *= h;
        float n = this.getRain(f);
        if (n > 0.0F) {
            float o = (k * 0.3F + l * 0.59F + m * 0.11F) * 0.6F;
            float p = 1.0F - n * 0.75F;
            k = k * p + o * (1.0F - p);
            l = l * p + o * (1.0F - p);
            m = m * p + o * (1.0F - p);
        }

        float q = this.getThunder(f);
        if (q > 0.0F) {
            float r = (k * 0.3F + l * 0.59F + m * 0.11F) * 0.2F;
            float s = 1.0F - q * 0.75F;
            k = k * s + r * (1.0F - s);
            l = l * s + r * (1.0F - s);
            m = m * s + r * (1.0F - s);
        }

        if (this.lightningCooldown > 0) {
            float t = this.lightningCooldown - f;
            if (t > 1.0F) {
                t = 1.0F;
            }

            t *= 0.45F;
            k = k * (1.0F - t) + 0.8F * t;
            l = l * (1.0F - t) + 0.8F * t;
            m = m * (1.0F - t) + 1.0F * t;
        }

        return new Vec3d(k, l, m);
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
        if (this.isTickingBlockEntities) {
            LOGGER.error("Adding block entity while ticking: {} @ {}", () -> Registry.BLOCK_ENTITY_TYPE.getKey(blockEntity.getType()), blockEntity::getPos);
        }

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

    public void m_20838912() {
        C_74621486 c_74621486 = this.m_29372137();
        c_74621486.push("blockEntities");
        if (!this.f_62923584.isEmpty()) {
            this.tickingBlockEntities.removeAll(this.f_62923584);
            this.blockEntities.removeAll(this.f_62923584);
            this.f_62923584.clear();
        }

        this.isTickingBlockEntities = true;
        Iterator<BlockEntity> iterator = this.tickingBlockEntities.iterator();

        while (iterator.hasNext()) {
            BlockEntity blockEntity = iterator.next();
            if (!blockEntity.isRemoved() && blockEntity.hasWorld()) {
                BlockPos blockPos = blockEntity.getPos();
                if (this.chunkSource.m_08795432(blockPos) && this.getWorldBorder().contains(blockPos)) {
                    try {
                        c_74621486.push(() -> String.valueOf(BlockEntityType.getKey(blockEntity.getType())));
                        if (blockEntity.getType().m_03153006(this.getBlockState(blockPos).getBlock())) {
                            ((Tickable)blockEntity).tick();
                        } else {
                            blockEntity.m_32309779();
                        }

                        c_74621486.pop();
                    } catch (Throwable throwable) {
                        CrashReport crashReport = CrashReport.of(throwable, "Ticking block entity");
                        CrashReportCategory crashReportCategory = crashReport.addCategory("Block entity being ticked");
                        blockEntity.populateCrashReport(crashReportCategory);
                        throw new CrashException(crashReport);
                    }
                }
            }

            if (blockEntity.isRemoved()) {
                iterator.remove();
                this.blockEntities.remove(blockEntity);
                if (this.isChunkLoaded(blockEntity.getPos())) {
                    this.getChunk(blockEntity.getPos()).removeBlockEntity(blockEntity.getPos());
                }
            }
        }

        this.isTickingBlockEntities = false;
        c_74621486.swap("pendingBlockEntities");
        if (!this.pendingBlockEntities.isEmpty()) {
            for (int i = 0; i < this.pendingBlockEntities.size(); i++) {
                BlockEntity blockEntity2 = this.pendingBlockEntities.get(i);
                if (!blockEntity2.isRemoved()) {
                    if (!this.blockEntities.contains(blockEntity2)) {
                        this.addBlockEntity(blockEntity2);
                    }

                    if (this.isChunkLoaded(blockEntity2.getPos())) {
                        WorldChunk worldChunk = this.getChunk(blockEntity2.getPos());
                        BlockState blockState = worldChunk.getBlockState(blockEntity2.getPos());
                        worldChunk.setBlockEntity(blockEntity2.getPos(), blockEntity2);
                        this.notifyBlockChanged(blockEntity2.getPos(), blockState, blockState, 3);
                    }
                }
            }

            this.pendingBlockEntities.clear();
        }

        c_74621486.pop();
    }

    public void m_99554621(Consumer<Entity> consumer, Entity entity) {
        try {
            consumer.accept(entity);
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.of(throwable, "Ticking entity");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Entity being ticked");
            entity.populateCrashReport(crashReportCategory);
            throw new CrashException(crashReport);
        }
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
    @Environment(EnvType.CLIENT)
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
        return BlockPos.m_48143730(i, k, m, j - 1, l - 1, n - 1).anyMatch(blockPos -> materialPredicate.test(this.getBlockState(blockPos)));
    }

    public Explosion explode(@Nullable Entity entity, double d, double e, double f, float g, Explosion.C_95624445 c_95624445) {
        return this.explode(entity, null, d, e, f, g, false, c_95624445);
    }

    public Explosion explode(@Nullable Entity entity, double d, double e, double f, float g, boolean bl, Explosion.C_95624445 c_95624445) {
        return this.explode(entity, null, d, e, f, g, bl, c_95624445);
    }

    public Explosion explode(
        @Nullable Entity entity, @Nullable DamageSource damageSource, double d, double e, double f, float g, boolean bl, Explosion.C_95624445 c_95624445
    ) {
        Explosion explosion = new Explosion(this, entity, d, e, f, g, bl, c_95624445);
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
            this.m_92696259(playerEntity, 1009, blockPos, 0);
            this.removeBlock(blockPos, false);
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

    public boolean isSolidBlockingCube(BlockPos blockPos, Entity entity) {
        if (isOutsideWorldHeight(blockPos)) {
            return false;
        }

        ChunkAccess chunkAccess = this.m_62555072(blockPos.getX() >> 4, blockPos.getZ() >> 4, ChunkStatus.FULL_CHUNK, false);
        return chunkAccess == null ? false : chunkAccess.getBlockState(blockPos).isFullBlock(this, blockPos, entity);
    }

    public void calculateAmbientDarkness() {
        double d = 1.0 - this.getRain(1.0F) * 5.0F / 16.0;
        double e = 1.0 - this.getThunder(1.0F) * 5.0F / 16.0;
        double f = 0.5 + 2.0 * MathHelper.clamp(MathHelper.cos(this.getTimeOfDay(1.0F) * (float) (Math.PI * 2)), -0.25, 0.25);
        this.ambientDarkness = (int)((1.0 - f * d * e) * 11.0);
    }

    public void setAllowedMobSpawns(boolean bl, boolean bl2) {
        this.getChunkSource().m_31486492(bl, bl2);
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

    @Override
    public ChunkStatus m_10502762() {
        return ChunkStatus.FULL_CHUNK;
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
                WorldChunk worldChunk = this.getChunkSource().m_67323892(m, n, false);
                if (worldChunk != null) {
                    worldChunk.getEntities(entity, box, list, predicate);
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

    @Override
    public <T extends Entity> List<T> m_07436051(Class<? extends T> class_, Box box, @Nullable Predicate<? super T> predicate) {
        int i = MathHelper.floor((box.minX - 2.0) / 16.0);
        int j = MathHelper.ceil((box.maxX + 2.0) / 16.0);
        int k = MathHelper.floor((box.minZ - 2.0) / 16.0);
        int l = MathHelper.ceil((box.maxZ + 2.0) / 16.0);
        List<T> list = Lists.newArrayList();
        ChunkSource chunkSource = this.getChunkSource();

        for (int m = i; m < j; m++) {
            for (int n = k; n < l; n++) {
                WorldChunk worldChunk = chunkSource.m_67323892(m, n, false);
                if (worldChunk != null) {
                    worldChunk.getEntitiesOfType(class_, box, list, predicate);
                }
            }
        }

        return list;
    }

    @Override
    public <T extends Entity> List<T> m_36635675(Class<? extends T> class_, Box box, @Nullable Predicate<? super T> predicate) {
        int i = MathHelper.floor((box.minX - 2.0) / 16.0);
        int j = MathHelper.ceil((box.maxX + 2.0) / 16.0);
        int k = MathHelper.floor((box.minZ - 2.0) / 16.0);
        int l = MathHelper.ceil((box.maxZ + 2.0) / 16.0);
        List<T> list = Lists.newArrayList();
        ChunkSource chunkSource = this.getChunkSource();

        for (int m = i; m < j; m++) {
            for (int n = k; n < l; n++) {
                WorldChunk worldChunk = chunkSource.m_52120779(m, n);
                if (worldChunk != null) {
                    worldChunk.getEntitiesOfType(class_, box, list, predicate);
                }
            }
        }

        return list;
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
        if (this.data.getGameRules().getBoolean(GameRules.DO_DAYLIGHT_CYCLE)) {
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

    public int getDimensionHeight() {
        return this.dimension.hasCeiling() ? 128 : 256;
    }

    public CrashReportCategory populateCrashReport(CrashReport crashReport) {
        CrashReportCategory crashReportCategory = crashReport.addCategory("Affected level", 1);
        crashReportCategory.add("All players", () -> this.m_82008136().size() + " total; " + this.m_82008136());
        crashReportCategory.add("Chunk stats", this.chunkSource::getDebugInfo);
        crashReportCategory.add("Level dimension", () -> this.dimension.getType().toString());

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
                    blockState.neighborChanged(this, blockPos2, block, blockPos, false);
                } else if (blockState.isSolid(this, blockPos2)) {
                    blockPos2 = blockPos2.offset(direction);
                    blockState = this.getBlockState(blockPos2);
                    if (blockState.getBlock() == Blocks.COMPARATOR) {
                        blockState.neighborChanged(this, blockPos2, block, blockPos, false);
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

    public void setLightningCooldown(int i) {
        this.lightningCooldown = i;
    }

    @Environment(EnvType.CLIENT)
    public int getLightningCooldown() {
        return this.lightningCooldown;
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

