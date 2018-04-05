package net.minecraft.world;

import com.google.common.base.MoreObjects;
import com.google.common.collect.Lists;
import java.util.Calendar;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.UUID;
import java.util.function.Function;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityType;
import net.minecraft.block.material.Material;
import net.minecraft.block.shape.BitSetVoxelSet;
import net.minecraft.block.shape.BooleanOp;
import net.minecraft.block.shape.IntVoxelShape;
import net.minecraft.block.shape.VoxelSet;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.predicate.MaterialPredicate;
import net.minecraft.crafting.CraftingManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.fluid.Fluid;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.Packet;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ScheduledTick;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Int2ObjectHashMap;
import net.minecraft.util.Tickable;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.crash.CrashReportDetail;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.chunk.HeightMap;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.dimension.Dimension;
import net.minecraft.world.explosion.Explosion;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.gen.structure.StructureBox;
import net.minecraft.world.saveddata.SavedData;
import net.minecraft.world.storage.SavedDataStorage;
import net.minecraft.world.storage.WorldStorage;
import net.minecraft.world.storage.exception.SessionLockException;
import net.minecraft.world.village.SavedVillageData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class World implements WorldAccess, BlockLightView, AutoCloseable {
    protected static final Logger LOGGER = LogManager.getLogger();
    private static final Direction[] DIRECTIONS = Direction.values();
    private int seaLevel = 63;
    public final List<Entity> entities = Lists.newArrayList();
    protected final List<Entity> entitiesToRemove = Lists.newArrayList();
    public final List<BlockEntity> blockEntities = Lists.newArrayList();
    public final List<BlockEntity> tickingBlockEntities = Lists.newArrayList();
    private final List<BlockEntity> pendingBlockEntities = Lists.newArrayList();
    private final List<BlockEntity> removedBlockEntities = Lists.newArrayList();
    public final List<PlayerEntity> players = Lists.newArrayList();
    public final List<Entity> globalEntities = Lists.newArrayList();
    protected final Int2ObjectHashMap<Entity> entitiesById = new Int2ObjectHashMap<>();
    private final long cloudColor = 16777215L;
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
    protected PathNavigationListener navigationListener = new PathNavigationListener();
    protected List<WorldEventListener> eventListeners = Lists.newArrayList(this.navigationListener);
    protected ChunkSource chunkSource;
    protected final WorldStorage storage;
    protected WorldData data;
    protected boolean searchingSpawnPoint;
    protected SavedDataStorage savedDataStorage;
    protected SavedVillageData villages;
    public final Profiler profiler;
    private final Calendar calendar = Calendar.getInstance();
    public final boolean isClient;
    protected boolean spawnAnimals = true;
    protected boolean spawnMonsters = true;
    private boolean isTickingBlockEntities;
    private final WorldBorder worldBorder;
    int[] lightPropagation = new int[32768];

    protected World(WorldStorage worldStorage, WorldData worldData, Dimension dimension, Profiler profiler, boolean bl) {
        this.storage = worldStorage;
        this.profiler = profiler;
        this.data = worldData;
        this.dimension = dimension;
        this.isClient = bl;
        this.worldBorder = dimension.createWorldBorder();
    }

    public World load() {
        return this;
    }

    @Override
    public Biome getBiome(final BlockPos blockPos) {
        if (this.isChunkLoaded(blockPos)) {
            WorldChunk worldChunk = this.getChunk(blockPos);

            try {
                return worldChunk.getBiome(blockPos);
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.of(throwable, "Getting biome");
                CrashReportCategory crashReportCategory = crashReport.addCategory("Coordinates of biome request");
                crashReportCategory.add("Location", new CrashReportDetail<String>() {
                    public String call() throws Exception {
                        return CrashReportCategory.formatPosition(blockPos);
                    }
                });
                throw new CrashException(crashReport);
            }
        } else {
            return this.chunkSource.getGenerator().getBiomeSource().getBiome(blockPos, Biomes.PLAINS);
        }
    }

    protected abstract ChunkSource createChunkCache();

    public void init(WorldSettings worldSettings) {
        this.data.setInitialized(true);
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
        return blockPos.getY() < 0 || blockPos.getY() >= 256;
    }

    @Override
    public boolean isAir(BlockPos blockPos) {
        return this.getBlockState(blockPos).isAir();
    }

    public boolean isChunkLoaded(BlockPos blockPos) {
        return this.isChunkLoaded(blockPos, true);
    }

    public boolean isChunkLoaded(BlockPos blockPos, boolean bl) {
        return this.isChunkLoadedAt(blockPos.getX() >> 4, blockPos.getZ() >> 4, bl);
    }

    public boolean isAreaLoaded(BlockPos blockPos, int i) {
        return this.isAreaLoaded(blockPos, i, true);
    }

    public boolean isAreaLoaded(BlockPos blockPos, int i, boolean bl) {
        return this.isAreaLoaded(
            blockPos.getX() - i, blockPos.getY() - i, blockPos.getZ() - i, blockPos.getX() + i, blockPos.getY() + i, blockPos.getZ() + i, bl
        );
    }

    public boolean isAreaLoaded(BlockPos blockPos, BlockPos blockPos2) {
        return this.isAreaLoaded(blockPos, blockPos2, true);
    }

    public boolean isAreaLoaded(BlockPos blockPos, BlockPos blockPos2, boolean bl) {
        return this.isAreaLoaded(blockPos.getX(), blockPos.getY(), blockPos.getZ(), blockPos2.getX(), blockPos2.getY(), blockPos2.getZ(), bl);
    }

    public boolean isAreaLoaded(StructureBox structureBox) {
        return this.isAreaLoaded(structureBox, true);
    }

    public boolean isAreaLoaded(StructureBox structureBox, boolean bl) {
        return this.isAreaLoaded(structureBox.minX, structureBox.minY, structureBox.minZ, structureBox.maxX, structureBox.maxY, structureBox.maxZ, bl);
    }

    private boolean isAreaLoaded(int i, int j, int k, int l, int m, int n, boolean bl) {
        if (m >= 0 && j < 256) {
            i >>= 4;
            k >>= 4;
            l >>= 4;
            n >>= 4;

            for (int o = i; o <= l; o++) {
                for (int p = k; p <= n; p++) {
                    if (!this.isChunkLoadedAt(o, p, bl)) {
                        return false;
                    }
                }
            }

            return true;
        } else {
            return false;
        }
    }

    protected abstract boolean isChunkLoadedAt(int i, int j, boolean bl);

    public WorldChunk getChunk(BlockPos blockPos) {
        return this.getChunkAt(blockPos.getX() >> 4, blockPos.getZ() >> 4);
    }

    public WorldChunk getChunkAt(int i, int j) {
        return this.chunkSource.getChunk(i, j);
    }

    public boolean doesChunkExist(int i, int j) {
        return this.isChunkLoadedAt(i, j, false) ? true : this.chunkSource.doesChunkExist(i, j);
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
        BlockState blockState2 = worldChunk.setBlockState(blockPos, blockState);
        if (blockState2 == null) {
            return false;
        }

        BlockState blockState3 = this.getBlockState(blockPos);
        if (blockState3.getOpacity(this, blockPos) != blockState2.getOpacity(this, blockPos) || blockState3.getLight() != blockState2.getLight()) {
            this.profiler.push("checkLight");
            this.checkLight(blockPos);
            this.profiler.pop();
        }

        if (blockState3 == blockState) {
            if (blockState2 != blockState3) {
                this.notifyRegionChanged(blockPos, blockPos);
            }

            if ((i & 2) != 0 && (!this.isClient || (i & 4) == 0) && worldChunk.isPopulated()) {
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
        return this.setBlockState(blockPos, fluidState.getFluid().getLegacyBlockState(fluidState), 3);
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
            blockState.dropItems(this, blockPos, 0);
        }

        return this.setBlockState(blockPos, fluidState.getFluid().getLegacyBlockState(fluidState), 3);
    }

    public boolean setBlockState(BlockPos blockPos, BlockState blockState) {
        return this.setBlockState(blockPos, blockState, 3);
    }

    public void notifyBlockChanged(BlockPos blockPos, BlockState blockState, BlockState blockState2, int i) {
        for (int j = 0; j < this.eventListeners.size(); j++) {
            this.eventListeners.get(j).notifyBlockChanged(this, blockPos, blockState, blockState2, i);
        }
    }

    @Override
    public void onBlockChanged(BlockPos blockPos, Block block) {
        if (this.data.getGeneratorType() != WorldGeneratorType.DEBUG_ALL_BLOCK_STATES) {
            this.updateNeighbors(blockPos, block);
        }
    }

    public void onHeightMapChanged(int i, int j, int k, int l) {
        if (k > l) {
            int m = l;
            l = k;
            k = m;
        }

        if (this.dimension.hasSkyLight()) {
            for (int n = k; n <= l; n++) {
                this.updateLight(LightType.SKY, new BlockPos(i, n, j));
            }
        }

        this.notifyRegionChanged(i, k, j, i, l, j);
    }

    public void notifyRegionChanged(BlockPos blockPos, BlockPos blockPos2) {
        this.notifyRegionChanged(blockPos.getX(), blockPos.getY(), blockPos.getZ(), blockPos2.getX(), blockPos2.getY(), blockPos2.getZ());
    }

    public void notifyRegionChanged(int i, int j, int k, int l, int m, int n) {
        for (int o = 0; o < this.eventListeners.size(); o++) {
            this.eventListeners.get(o).notifyRegionChanged(i, j, k, l, m, n);
        }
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

    public void neighborChanged(BlockPos blockPos, final Block block, BlockPos blockPos2) {
        if (!this.isClient) {
            BlockState blockState = this.getBlockState(blockPos);

            try {
                blockState.neighborChanged(this, blockPos, block, blockPos2);
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.of(throwable, "Exception while updating neighbours");
                CrashReportCategory crashReportCategory = crashReport.addCategory("Block being updated");
                crashReportCategory.add(
                    "Source block type",
                    new CrashReportDetail<String>() {
                        public String call() throws Exception {
                            try {
                                return String.format(
                                    "ID #%s (%s // %s)", Block.REGISTRY.getKey(block), block.getTranslationKey(), block.getClass().getCanonicalName()
                                );
                            } catch (Throwable throwablex) {
                                return "ID #" + Block.REGISTRY.getKey(block);
                            }
                        }
                    }
                );
                CrashReportCategory.addBlockDetails(crashReportCategory, blockPos, blockState);
                throw new CrashException(crashReport);
            }
        }
    }

    public boolean willTickThisTick(BlockPos blockPos, Block block) {
        return false;
    }

    @Override
    public boolean hasSkyAccess(BlockPos blockPos) {
        return this.getChunk(blockPos).hasSkyAccess(blockPos);
    }

    public boolean hasSkyAccessIgnoreLiquids(BlockPos blockPos) {
        if (blockPos.getY() >= this.getSeaLevel()) {
            return this.hasSkyAccess(blockPos);
        }

        BlockPos blockPos2 = new BlockPos(blockPos.getX(), this.getSeaLevel(), blockPos.getZ());
        if (!this.hasSkyAccess(blockPos2)) {
            return false;
        }

        for (BlockPos var4 = blockPos2.down(); var4.getY() > blockPos.getY(); var4 = var4.down()) {
            BlockState blockState = this.getBlockState(var4);
            if (blockState.getOpacity(this, var4) > 0 && !blockState.getMaterial().isLiquid()) {
                return false;
            }
        }

        return true;
    }

    public int getRawBrightness(BlockPos blockPos) {
        if (blockPos.getX() < -30000000 || blockPos.getZ() < -30000000 || blockPos.getX() >= 30000000 || blockPos.getZ() >= 30000000) {
            return 15;
        }

        if (this.getBlockState(blockPos).usesNeighborLight(this, blockPos)) {
            int i = this.getLight(blockPos.up(), this.ambientDarkness);
            int j = this.getLight(blockPos.east(), this.ambientDarkness);
            int k = this.getLight(blockPos.west(), this.ambientDarkness);
            int l = this.getLight(blockPos.south(), this.ambientDarkness);
            int m = this.getLight(blockPos.north(), this.ambientDarkness);
            if (j > i) {
                i = j;
            }

            if (k > i) {
                i = k;
            }

            if (l > i) {
                i = l;
            }

            if (m > i) {
                i = m;
            }

            return i;
        } else {
            return this.getLight(blockPos, this.ambientDarkness);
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
    public BlockPos getHeight(BlockPos blockPos) {
        return new BlockPos(blockPos.getX(), this.getHeight(blockPos.getX(), blockPos.getZ()), blockPos.getZ());
    }

    @Override
    public int getHeight(HeightMap.Type type, int i, int j) {
        return this.getHeight(i, j);
    }

    @Override
    public int getHeight(int i, int j) {
        int l;
        if (i >= -30000000 && j >= -30000000 && i < 30000000 && j < 30000000) {
            if (this.isChunkLoadedAt(i >> 4, j >> 4, true)) {
                l = this.getChunkAt(i >> 4, j >> 4).getHeight(i & 15, j & 15);
            } else {
                l = 0;
            }
        } else {
            l = this.getSeaLevel() + 1;
        }

        return l;
    }

    @Deprecated
    public int getLowestHeight(int i, int j) {
        if (i >= -30000000 && j >= -30000000 && i < 30000000 && j < 30000000) {
            if (!this.isChunkLoadedAt(i >> 4, j >> 4, true)) {
                return 0;
            }

            WorldChunk worldChunk = this.getChunkAt(i >> 4, j >> 4);
            return worldChunk.getLowestHeight();
        } else {
            return this.getSeaLevel() + 1;
        }
    }

    @Environment(EnvType.CLIENT)
    public int getBrightness(LightType lightType, BlockPos blockPos) {
        if (!this.dimension.hasSkyLight() && lightType == LightType.SKY) {
            return 0;
        }

        if (blockPos.getY() < 0) {
            blockPos = new BlockPos(blockPos.getX(), 0, blockPos.getZ());
        }

        if (!contains(blockPos)) {
            return lightType.defaultValue;
        }

        if (!this.isChunkLoaded(blockPos)) {
            return lightType.defaultValue;
        }

        if (this.getBlockState(blockPos).usesNeighborLight(this, blockPos)) {
            int i = this.getLight(lightType, blockPos.up());
            int j = this.getLight(lightType, blockPos.east());
            int k = this.getLight(lightType, blockPos.west());
            int l = this.getLight(lightType, blockPos.south());
            int m = this.getLight(lightType, blockPos.north());
            if (j > i) {
                i = j;
            }

            if (k > i) {
                i = k;
            }

            if (l > i) {
                i = l;
            }

            if (m > i) {
                i = m;
            }

            return i;
        } else {
            return this.getChunk(blockPos).getLight(lightType, blockPos);
        }
    }

    @Override
    public int getLight(LightType lightType, BlockPos blockPos) {
        if (blockPos.getY() < 0) {
            blockPos = new BlockPos(blockPos.getX(), 0, blockPos.getZ());
        }

        if (!contains(blockPos)) {
            return lightType.defaultValue;
        } else {
            return !this.isChunkLoaded(blockPos) ? lightType.defaultValue : this.getChunk(blockPos).getLight(lightType, blockPos);
        }
    }

    @Override
    public void setLight(LightType lightType, BlockPos blockPos, int i) {
        if (contains(blockPos)) {
            if (this.isChunkLoaded(blockPos)) {
                this.getChunk(blockPos).setLight(lightType, blockPos, i);
                this.notifyLightChanged(blockPos);
            }
        }
    }

    public void notifyLightChanged(BlockPos blockPos) {
        for (int i = 0; i < this.eventListeners.size(); i++) {
            this.eventListeners.get(i).notifyLightChanged(blockPos);
        }
    }

    public float getBrightness(BlockPos blockPos) {
        return this.dimension.getBrightnessTable()[this.getRawBrightness(blockPos)];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightColor(BlockPos blockPos, int i) {
        int j = this.getBrightness(LightType.SKY, blockPos);
        int k = this.getBrightness(LightType.BLOCK, blockPos);
        if (k < i) {
            k = i;
        }

        return j << 20 | k << 4;
    }

    @Override
    public BlockState getBlockState(BlockPos blockPos) {
        if (isOutsideWorldHeight(blockPos)) {
            return Blocks.VOID_AIR.defaultState();
        }

        WorldChunk worldChunk = this.getChunk(blockPos);
        return worldChunk.getBlockState(blockPos);
    }

    @Override
    public FluidState getFluidState(BlockPos blockPos) {
        return this.getBlockState(blockPos).getFluidState();
    }

    public boolean isSunny() {
        return this.ambientDarkness < 4;
    }

    @Nullable
    public HitResult rayTrace(Vec3d vec3d, Vec3d vec3d2) {
        return this.rayTrace(vec3d, vec3d2, RayTraceFluidContext.NEVER, false, false);
    }

    @Nullable
    public HitResult rayTrace(Vec3d vec3d, Vec3d vec3d2, RayTraceFluidContext rayTraceFluidContext) {
        return this.rayTrace(vec3d, vec3d2, rayTraceFluidContext, false, false);
    }

    @Nullable
    public HitResult rayTrace(Vec3d vec3d, Vec3d vec3d2, RayTraceFluidContext rayTraceFluidContext, boolean bl, boolean bl2) {
        double d = vec3d.x;
        double e = vec3d.y;
        double f = vec3d.z;
        if (Double.isNaN(d) || Double.isNaN(e) || Double.isNaN(f)) {
            return null;
        }

        if (!Double.isNaN(vec3d2.x) && !Double.isNaN(vec3d2.y) && !Double.isNaN(vec3d2.z)) {
            int i = MathHelper.floor(vec3d2.x);
            int j = MathHelper.floor(vec3d2.y);
            int k = MathHelper.floor(vec3d2.z);
            int l = MathHelper.floor(d);
            int m = MathHelper.floor(e);
            int n = MathHelper.floor(f);
            BlockPos blockPos = new BlockPos(l, m, n);
            BlockState blockState = this.getBlockState(blockPos);
            Block block = blockState.getBlock();
            if (!bl || !blockState.getCollisionShape(this, blockPos).isEmpty()) {
                boolean bl3 = block.canRayTrace(blockState);
                switch (rayTraceFluidContext) {
                    case SOURCE_ONLY:
                        bl3 = bl3 || blockState.getFluidState().isFalling();
                        break;
                    case ALWAYS:
                        bl3 = bl3 || !blockState.getFluidState().isEmpty();
                }

                if (bl3) {
                    HitResult hitResult = Block.rayTrace(blockState, this, blockPos, vec3d, vec3d2);
                    if (hitResult != null) {
                        return hitResult;
                    }
                }
            }

            HitResult hitResult2 = null;
            int o = 200;

            while (o-- >= 0) {
                if (Double.isNaN(d) || Double.isNaN(e) || Double.isNaN(f)) {
                    return null;
                }

                if (l == i && m == j && n == k) {
                    return bl2 ? hitResult2 : null;
                }

                boolean bl4 = true;
                boolean bl5 = true;
                boolean bl6 = true;
                double g = 999.0;
                double h = 999.0;
                double p = 999.0;
                if (i > l) {
                    g = l + 1.0;
                } else if (i < l) {
                    g = l + 0.0;
                } else {
                    bl4 = false;
                }

                if (j > m) {
                    h = m + 1.0;
                } else if (j < m) {
                    h = m + 0.0;
                } else {
                    bl5 = false;
                }

                if (k > n) {
                    p = n + 1.0;
                } else if (k < n) {
                    p = n + 0.0;
                } else {
                    bl6 = false;
                }

                double q = 999.0;
                double r = 999.0;
                double s = 999.0;
                double t = vec3d2.x - d;
                double u = vec3d2.y - e;
                double v = vec3d2.z - f;
                if (bl4) {
                    q = (g - d) / t;
                }

                if (bl5) {
                    r = (h - e) / u;
                }

                if (bl6) {
                    s = (p - f) / v;
                }

                if (q == -0.0) {
                    q = -1.0E-4;
                }

                if (r == -0.0) {
                    r = -1.0E-4;
                }

                if (s == -0.0) {
                    s = -1.0E-4;
                }

                Direction direction;
                if (q < r && q < s) {
                    direction = i > l ? Direction.WEST : Direction.EAST;
                    d = g;
                    e += u * q;
                    f += v * q;
                } else if (r < s) {
                    direction = j > m ? Direction.DOWN : Direction.UP;
                    d += t * r;
                    e = h;
                    f += v * r;
                } else {
                    direction = k > n ? Direction.NORTH : Direction.SOUTH;
                    d += t * s;
                    e += u * s;
                    f = p;
                }

                l = MathHelper.floor(d) - (direction == Direction.EAST ? 1 : 0);
                m = MathHelper.floor(e) - (direction == Direction.UP ? 1 : 0);
                n = MathHelper.floor(f) - (direction == Direction.SOUTH ? 1 : 0);
                blockPos = new BlockPos(l, m, n);
                BlockState blockState2 = this.getBlockState(blockPos);
                Block block2 = blockState2.getBlock();
                if (!bl || blockState2.getMaterial() == Material.PORTAL || !blockState2.getCollisionShape(this, blockPos).isEmpty()) {
                    boolean bl7 = block2.canRayTrace(blockState2);
                    switch (rayTraceFluidContext) {
                        case SOURCE_ONLY:
                            bl7 = bl7 || blockState2.getFluidState().isFalling();
                            break;
                        case ALWAYS:
                            bl7 = bl7 || !blockState2.getFluidState().isEmpty();
                    }

                    if (bl7) {
                        HitResult hitResult3 = Block.rayTrace(blockState2, this, blockPos, vec3d, vec3d2);
                        if (hitResult3 != null) {
                            return hitResult3;
                        }
                    } else {
                        hitResult2 = new HitResult(HitResult.Type.MISS, new Vec3d(d, e, f), direction, blockPos);
                    }
                }
            }

            return bl2 ? hitResult2 : null;
        } else {
            return null;
        }
    }

    @Override
    public void playSound(@Nullable PlayerEntity playerEntity, BlockPos blockPos, SoundEvent soundEvent, SoundCategory soundCategory, float f, float g) {
        this.playSound(playerEntity, blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, soundEvent, soundCategory, f, g);
    }

    public void playSound(
        @Nullable PlayerEntity playerEntity, double d, double e, double f, SoundEvent soundEvent, SoundCategory soundCategory, float g, float h
    ) {
        for (int i = 0; i < this.eventListeners.size(); i++) {
            this.eventListeners.get(i).playSound(playerEntity, soundEvent, soundCategory, d, e, f, g, h);
        }
    }

    public void playSound(double d, double e, double f, SoundEvent soundEvent, SoundCategory soundCategory, float g, float h, boolean bl) {
    }

    public void playGlobalSound(BlockPos blockPos, @Nullable SoundEvent soundEvent) {
        for (int i = 0; i < this.eventListeners.size(); i++) {
            this.eventListeners.get(i).playGlobalSound(soundEvent, blockPos);
        }
    }

    @Override
    public void addParticle(ParticleOptions particleOptions, double d, double e, double f, double g, double h, double i) {
        for (int j = 0; j < this.eventListeners.size(); j++) {
            this.eventListeners.get(j).addParticle(particleOptions, particleOptions.getType().ignoreDistance(), d, e, f, g, h, i);
        }
    }

    public void addGlobalParticle(ParticleOptions particleOptions, double d, double e, double f, double g, double h, double i) {
        for (int j = 0; j < this.eventListeners.size(); j++) {
            this.eventListeners.get(j).addParticle(particleOptions, false, true, d, e, f, g, h, i);
        }
    }

    @Environment(EnvType.CLIENT)
    public void addParticle(ParticleOptions particleOptions, boolean bl, double d, double e, double f, double g, double h, double i) {
        for (int j = 0; j < this.eventListeners.size(); j++) {
            this.eventListeners.get(j).addParticle(particleOptions, particleOptions.getType().ignoreDistance() || bl, d, e, f, g, h, i);
        }
    }

    public boolean addGlobalEntity(Entity entity) {
        this.globalEntities.add(entity);
        return true;
    }

    @Override
    public boolean addEntity(Entity entity) {
        int i = MathHelper.floor(entity.x / 16.0);
        int j = MathHelper.floor(entity.z / 16.0);
        boolean bl = entity.teleporting;
        if (entity instanceof PlayerEntity) {
            bl = true;
        }

        if (!bl && !this.isChunkLoadedAt(i, j, false)) {
            return false;
        }

        if (entity instanceof PlayerEntity) {
            PlayerEntity playerEntity = (PlayerEntity)entity;
            this.players.add(playerEntity);
            this.updatePlayersSleepingStatus();
        }

        this.getChunkAt(i, j).addEntity(entity);
        this.entities.add(entity);
        this.notifyEntityAdded(entity);
        return true;
    }

    protected void notifyEntityAdded(Entity entity) {
        for (int i = 0; i < this.eventListeners.size(); i++) {
            this.eventListeners.get(i).notifyEntityAdded(entity);
        }
    }

    protected void notifyEntityRemoved(Entity entity) {
        for (int i = 0; i < this.eventListeners.size(); i++) {
            this.eventListeners.get(i).notifyEntityRemoved(entity);
        }
    }

    public void removeEntity(Entity entity) {
        if (entity.hasPassengers()) {
            entity.yeetPassengers();
        }

        if (entity.isRiding()) {
            entity.stopRiding();
        }

        entity.remove();
        if (entity instanceof PlayerEntity) {
            this.players.remove(entity);
            this.updatePlayersSleepingStatus();
            this.notifyEntityRemoved(entity);
        }
    }

    public void removeEntityNow(Entity entity) {
        entity.setDropContents(false);
        entity.remove();
        if (entity instanceof PlayerEntity) {
            this.players.remove(entity);
            this.updatePlayersSleepingStatus();
        }

        int i = entity.chunkX;
        int j = entity.chunkZ;
        if (entity.inChunk && this.isChunkLoadedAt(i, j, true)) {
            this.getChunkAt(i, j).removeEntity(entity);
        }

        this.entities.remove(entity);
        this.notifyEntityRemoved(entity);
    }

    public void addEventListener(WorldEventListener worldEventListener) {
        this.eventListeners.add(worldEventListener);
    }

    private VoxelShape getCollisions(VoxelShape voxelShape, VoxelShape voxelShape2, boolean bl, boolean bl2) {
        int i = MathHelper.floor(voxelShape.min(Direction.Axis.X)) - 1;
        int j = MathHelper.ceil(voxelShape.max(Direction.Axis.X)) + 1;
        int k = MathHelper.floor(voxelShape.min(Direction.Axis.Y)) - 1;
        int l = MathHelper.ceil(voxelShape.max(Direction.Axis.Y)) + 1;
        int m = MathHelper.floor(voxelShape.min(Direction.Axis.Z)) - 1;
        int n = MathHelper.ceil(voxelShape.max(Direction.Axis.Z)) + 1;
        WorldBorder worldBorder = this.getWorldBorder();
        VoxelShape voxelShape3 = VoxelShapes.empty();
        VoxelSet voxelSet = new BitSetVoxelSet(j - i, l - k, n - m);
        BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin();

        try {
            for (int o = i; o < j; o++) {
                VoxelShape voxelShape4 = VoxelShapes.empty();

                for (int p = m; p < n; p++) {
                    boolean bl3 = o == i || o == j - 1;
                    boolean bl4 = p == m || p == n - 1;
                    if ((!bl3 || !bl4) && this.isChunkLoaded(pooledMutable.set(o, 64, p))) {
                        VoxelShape voxelShape5 = VoxelShapes.empty();

                        for (int q = k; q < l; q++) {
                            if (!bl3 && !bl4 || q != l - 1) {
                                pooledMutable.set(o, q, p);
                                VoxelShape voxelShape7;
                                if (!worldBorder.contains(pooledMutable) && bl2) {
                                    voxelShape7 = VoxelShapes.block();
                                } else {
                                    voxelShape7 = this.getBlockState(pooledMutable).getCollisionShape(this, pooledMutable);
                                }

                                if (!voxelShape7.isEmpty()) {
                                    if (voxelShape7 == VoxelShapes.block()) {
                                        if (bl) {
                                            VoxelShape voxelShape8 = voxelShape7.move(o, q, p);
                                            if (!VoxelShapes.overlap(voxelShape2, voxelShape8, BooleanOp.AND)
                                                && VoxelShapes.overlap(voxelShape, voxelShape8, BooleanOp.AND)) {
                                                return VoxelShapes.block();
                                            }
                                        } else {
                                            voxelSet.set(o - i, q - k, p - m, true, true);
                                        }
                                    } else {
                                        VoxelShape voxelShape9 = voxelShape7.move(o, q, p);
                                        if (!VoxelShapes.overlap(voxelShape2, voxelShape9, BooleanOp.AND)
                                            && VoxelShapes.overlap(voxelShape, voxelShape9, BooleanOp.AND)) {
                                            if (bl) {
                                                return VoxelShapes.block();
                                            }

                                            voxelShape5 = VoxelShapes.joinUnoptimized(voxelShape5, voxelShape9, BooleanOp.OR);
                                        }
                                    }
                                }
                            }
                        }

                        voxelShape4 = VoxelShapes.joinUnoptimized(voxelShape4, voxelShape5, BooleanOp.OR);
                    }
                }

                voxelShape3 = VoxelShapes.joinUnoptimized(voxelShape3, voxelShape4, BooleanOp.OR);
            }
        } finally {
            pooledMutable.release();
        }

        if (bl) {
            return VoxelShapes.empty();
        }

        voxelShape3 = voxelShape3.optimize();
        VoxelShape voxelShape10 = new IntVoxelShape(voxelSet, i, k, m);
        return VoxelShapes.joinUnoptimized(voxelShape3, voxelShape10, BooleanOp.OR);
    }

    @Environment(EnvType.CLIENT)
    public void removeEventListener(WorldEventListener worldEventListener) {
        this.eventListeners.remove(worldEventListener);
    }

    public VoxelShape m_27291545(@Nullable Entity entity, Box box, double d, double e, double f) {
        double g = 1.0E-7;
        VoxelShape voxelShape = VoxelShapes.block(box);
        VoxelShape voxelShape2 = VoxelShapes.block(box.moved(d > 0.0 ? -1.0E-7 : 1.0E-7, e > 0.0 ? -1.0E-7 : 1.0E-7, f > 0.0 ? -1.0E-7 : 1.0E-7));
        VoxelShape voxelShape3 = VoxelShapes.joinUnoptimized(VoxelShapes.block(box.expanded(d, e, f).expand(1.0E-7)), voxelShape2, BooleanOp.ONLY_FIRST);
        return this.m_93330727(entity, voxelShape3, voxelShape, false);
    }

    public VoxelShape m_96987242(@Nullable Entity entity, Box box) {
        return this.m_93330727(entity, VoxelShapes.block(box), VoxelShapes.empty(), false);
    }

    private VoxelShape m_93330727(@Nullable Entity entity, VoxelShape voxelShape, VoxelShape voxelShape2, boolean bl) {
        boolean bl2 = entity != null && entity.isOutsideWorldBorder();
        boolean bl3 = entity != null && this.isWithinBorder(entity);
        if (entity != null && bl2 == bl3) {
            entity.setOutsideWorldBorder(!bl3);
        }

        VoxelShape voxelShape3 = this.getCollisions(voxelShape, voxelShape2, bl, bl3);
        if ((!bl || voxelShape3.isEmpty()) && entity != null) {
            if (voxelShape.isEmpty()) {
                return VoxelShapes.empty();
            }

            Box box = voxelShape.bounds();
            List<Entity> list = this.getEntities(entity, box.expand(0.25));

            for (int i = 0; i < list.size(); i++) {
                Entity entity2 = list.get(i);
                if (!entity.hasSameVehicle(entity2)) {
                    Box box2 = entity2.getCollisionShape();
                    if (box2 != null && box2.intersects(box)) {
                        voxelShape3 = VoxelShapes.joinUnoptimized(voxelShape3, VoxelShapes.block(box2), BooleanOp.OR);
                        if (bl) {
                            break;
                        }
                    }

                    box2 = entity.getCollisionAgainstShape(entity2);
                    if (box2 != null && box2.intersects(box)) {
                        voxelShape3 = VoxelShapes.joinUnoptimized(voxelShape3, VoxelShapes.block(box2), BooleanOp.OR);
                        if (bl) {
                            break;
                        }
                    }
                }
            }

            return voxelShape3;
        } else {
            return voxelShape3;
        }
    }

    public boolean isWithinBorder(Entity entity) {
        double d = this.worldBorder.getMinX();
        double e = this.worldBorder.getMinZ();
        double f = this.worldBorder.getMaxX();
        double g = this.worldBorder.getMaxZ();
        if (entity.isOutsideWorldBorder()) {
            d++;
            e++;
            f--;
            g--;
        } else {
            d--;
            e--;
            f++;
            g++;
        }

        return entity.x > d && entity.x < f && entity.z > e && entity.z < g;
    }

    public boolean getCollisions(@Nullable Entity entity, Box box) {
        return this.m_93330727(entity, VoxelShapes.block(box), VoxelShapes.empty(), true).isEmpty();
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

    public float getTimeOfDay(float f) {
        return this.dimension.getTimeOfDay(this.data.getTimeOfDay(), f);
    }

    public float getMoonSize() {
        return Dimension.MOON_PHASE_TO_SIZE[this.dimension.getMoonPhase(this.data.getTimeOfDay())];
    }

    @Environment(EnvType.CLIENT)
    public int getMoonPhase() {
        return this.dimension.getMoonPhase(this.data.getTimeOfDay());
    }

    public float getSunAngle(float f) {
        float g = this.getTimeOfDay(f);
        return g * (float) (Math.PI * 2);
    }

    @Override
    public BlockPos getPrecipitationHeight(BlockPos blockPos) {
        return this.getChunk(blockPos).getPrecipitationHeight(blockPos);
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

    @Override
    public BlockPos getSurfaceHeight(BlockPos blockPos) {
        WorldChunk worldChunk = this.getChunk(blockPos);
        BlockPos blockPos2 = new BlockPos(blockPos.getX(), worldChunk.getHighestSectionOffset() + 16, blockPos.getZ());

        while (blockPos2.getY() >= 0) {
            BlockPos blockPos3 = blockPos2.down();
            Material material = worldChunk.getBlockState(blockPos3).getMaterial();
            if (material.blocksMovement() && material != Material.LEAVES) {
                break;
            }

            blockPos2 = blockPos3;
        }

        return blockPos2;
    }

    @Override
    public boolean hasScheduledTick(BlockPos blockPos, Block block) {
        return true;
    }

    @Environment(EnvType.CLIENT)
    public float getStarBrightness(float f) {
        float g = this.getTimeOfDay(f);
        float h = 1.0F - (MathHelper.cos(g * (float) (Math.PI * 2)) * 2.0F + 0.25F);
        h = MathHelper.clamp(h, 0.0F, 1.0F);
        return h * h * 0.5F;
    }

    @Override
    public void tickBlock(BlockPos blockPos, BlockState blockState) {
    }

    @Override
    public void scheduleTick(BlockPos blockPos, Block block, int i) {
    }

    public void scheduleTick(BlockPos blockPos, Block block, int i, int j) {
    }

    public void loadScheduledTick(BlockPos blockPos, Block block, int i, int j) {
    }

    public void tickEntities() {
        this.profiler.push("entities");
        this.profiler.push("global");

        for (int i = 0; i < this.globalEntities.size(); i++) {
            Entity entity = this.globalEntities.get(i);

            try {
                entity.ticks++;
                entity.tick();
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.of(throwable, "Ticking entity");
                CrashReportCategory crashReportCategory = crashReport.addCategory("Entity being ticked");
                if (entity == null) {
                    crashReportCategory.add("Entity", "~~NULL~~");
                } else {
                    entity.populateCrashReport(crashReportCategory);
                }

                throw new CrashException(crashReport);
            }

            if (entity.removed) {
                this.globalEntities.remove(i--);
            }
        }

        this.profiler.swap("remove");
        this.entities.removeAll(this.entitiesToRemove);

        for (int j = 0; j < this.entitiesToRemove.size(); j++) {
            Entity entity2 = this.entitiesToRemove.get(j);
            int k = entity2.chunkX;
            int l = entity2.chunkZ;
            if (entity2.inChunk && this.isChunkLoadedAt(k, l, true)) {
                this.getChunkAt(k, l).removeEntity(entity2);
            }
        }

        for (int m = 0; m < this.entitiesToRemove.size(); m++) {
            this.notifyEntityRemoved(this.entitiesToRemove.get(m));
        }

        this.entitiesToRemove.clear();
        this.tickPlayers();
        this.profiler.swap("regular");

        for (int n = 0; n < this.entities.size(); n++) {
            Entity entity3 = this.entities.get(n);
            Entity entity4 = entity3.getMount();
            if (entity4 != null) {
                if (!entity4.removed && entity4.hasPassenger(entity3)) {
                    continue;
                }

                entity3.stopRiding();
            }

            this.profiler.push("tick");
            if (!entity3.removed && !(entity3 instanceof ServerPlayerEntity)) {
                try {
                    this.tickEntity(entity3);
                } catch (Throwable throwable2) {
                    CrashReport crashReport2 = CrashReport.of(throwable2, "Ticking entity");
                    CrashReportCategory crashReportCategory2 = crashReport2.addCategory("Entity being ticked");
                    entity3.populateCrashReport(crashReportCategory2);
                    throw new CrashException(crashReport2);
                }
            }

            this.profiler.pop();
            this.profiler.push("remove");
            if (entity3.removed) {
                int o = entity3.chunkX;
                int p = entity3.chunkZ;
                if (entity3.inChunk && this.isChunkLoadedAt(o, p, true)) {
                    this.getChunkAt(o, p).removeEntity(entity3);
                }

                this.entities.remove(n--);
                this.notifyEntityRemoved(entity3);
            }

            this.profiler.pop();
        }

        this.profiler.swap("blockEntities");
        if (!this.removedBlockEntities.isEmpty()) {
            this.tickingBlockEntities.removeAll(this.removedBlockEntities);
            this.blockEntities.removeAll(this.removedBlockEntities);
            this.removedBlockEntities.clear();
        }

        this.isTickingBlockEntities = true;
        Iterator<BlockEntity> iterator = this.tickingBlockEntities.iterator();

        while (iterator.hasNext()) {
            BlockEntity blockEntity = iterator.next();
            if (!blockEntity.isRemoved() && blockEntity.hasWorld()) {
                BlockPos blockPos = blockEntity.getPos();
                if (this.isChunkLoaded(blockPos) && this.worldBorder.contains(blockPos)) {
                    try {
                        this.profiler.push(() -> String.valueOf(BlockEntityType.getKey(blockEntity.getType())));
                        ((Tickable)blockEntity).tick();
                        this.profiler.pop();
                    } catch (Throwable throwable3) {
                        CrashReport crashReport3 = CrashReport.of(throwable3, "Ticking block entity");
                        CrashReportCategory crashReportCategory3 = crashReport3.addCategory("Block entity being ticked");
                        blockEntity.populateCrashReport(crashReportCategory3);
                        throw new CrashException(crashReport3);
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
        this.profiler.swap("pendingBlockEntities");
        if (!this.pendingBlockEntities.isEmpty()) {
            for (int q = 0; q < this.pendingBlockEntities.size(); q++) {
                BlockEntity blockEntity2 = this.pendingBlockEntities.get(q);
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

        this.profiler.pop();
        this.profiler.pop();
    }

    protected void tickPlayers() {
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

    public void loadBlockEntities(Collection<BlockEntity> collection) {
        if (this.isTickingBlockEntities) {
            this.pendingBlockEntities.addAll(collection);
        } else {
            for (BlockEntity blockEntity : collection) {
                this.addBlockEntity(blockEntity);
            }
        }
    }

    public void tickEntity(Entity entity) {
        this.tickEntity(entity, true);
    }

    public void tickEntity(Entity entity, boolean bl) {
        if (!(entity instanceof PlayerEntity)) {
            int i = MathHelper.floor(entity.x);
            int j = MathHelper.floor(entity.z);
            int k = 32;
            if (bl && !this.isAreaLoaded(i - 32, 0, j - 32, i + 32, 0, j + 32, true)) {
                return;
            }
        }

        entity.prevX = entity.x;
        entity.prevY = entity.y;
        entity.prevZ = entity.z;
        entity.lastYaw = entity.yaw;
        entity.lastPitch = entity.pitch;
        if (bl && entity.inChunk) {
            entity.ticks++;
            if (entity.isRiding()) {
                entity.rideTick();
            } else {
                entity.tick();
            }
        }

        this.profiler.push("chunkCheck");
        if (Double.isNaN(entity.x) || Double.isInfinite(entity.x)) {
            entity.x = entity.prevX;
        }

        if (Double.isNaN(entity.y) || Double.isInfinite(entity.y)) {
            entity.y = entity.prevY;
        }

        if (Double.isNaN(entity.z) || Double.isInfinite(entity.z)) {
            entity.z = entity.prevZ;
        }

        if (Double.isNaN(entity.pitch) || Double.isInfinite(entity.pitch)) {
            entity.pitch = entity.lastPitch;
        }

        if (Double.isNaN(entity.yaw) || Double.isInfinite(entity.yaw)) {
            entity.yaw = entity.lastYaw;
        }

        int l = MathHelper.floor(entity.x / 16.0);
        int m = MathHelper.floor(entity.y / 16.0);
        int n = MathHelper.floor(entity.z / 16.0);
        if (!entity.inChunk || entity.chunkX != l || entity.chunkY != m || entity.chunkZ != n) {
            if (entity.inChunk && this.isChunkLoadedAt(entity.chunkX, entity.chunkZ, true)) {
                this.getChunkAt(entity.chunkX, entity.chunkZ).removeEntity(entity, entity.chunkY);
            }

            if (!entity.resetTeleported() && !this.isChunkLoadedAt(l, n, true)) {
                entity.inChunk = false;
            } else {
                this.getChunkAt(l, n).addEntity(entity);
            }
        }

        this.profiler.pop();
        if (bl && entity.inChunk) {
            for (Entity entity2 : entity.getPassengers()) {
                if (!entity2.removed && entity2.getMount() == entity) {
                    this.tickEntity(entity2);
                } else {
                    entity2.stopRiding();
                }
            }
        }
    }

    public boolean canBuildIn(BlockState blockState, BlockPos blockPos) {
        VoxelShape voxelShape = blockState.getCollisionShape(this, blockPos);
        return voxelShape.isEmpty() || this.isUnobstructed(null, voxelShape.move(blockPos.getX(), blockPos.getY(), blockPos.getZ()));
    }

    public boolean isUnobstructed(@Nullable Entity entity, Box box) {
        return this.isUnobstructed(entity, VoxelShapes.block(box));
    }

    public boolean isUnobstructed(@Nullable Entity entity, VoxelShape voxelShape) {
        if (voxelShape.isEmpty()) {
            return true;
        }

        List<Entity> list = this.getEntities(null, voxelShape.bounds());

        for (int i = 0; i < list.size(); i++) {
            Entity entity2 = list.get(i);
            if (!entity2.removed
                && entity2.blocksBuilding
                && entity2 != entity
                && (entity == null || entity2.hasSameVehicle(entity))
                && VoxelShapes.overlap(voxelShape, VoxelShapes.block(entity2.getShape()), BooleanOp.AND)) {
                return false;
            }
        }

        return true;
    }

    public boolean containsNonAir(Box box) {
        int i = MathHelper.floor(box.minX);
        int j = MathHelper.ceil(box.maxX);
        int k = MathHelper.floor(box.minY);
        int l = MathHelper.ceil(box.maxY);
        int m = MathHelper.floor(box.minZ);
        int n = MathHelper.ceil(box.maxZ);
        BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin();

        for (int o = i; o < j; o++) {
            for (int p = k; p < l; p++) {
                for (int q = m; q < n; q++) {
                    BlockState blockState = this.getBlockState(pooledMutable.set(o, p, q));
                    if (!blockState.isAir()) {
                        pooledMutable.release();
                        return true;
                    }
                }
            }
        }

        pooledMutable.release();
        return false;
    }

    public boolean containsLiquid(Box box) {
        int i = MathHelper.floor(box.minX);
        int j = MathHelper.ceil(box.maxX);
        int k = MathHelper.floor(box.minY);
        int l = MathHelper.ceil(box.maxY);
        int m = MathHelper.floor(box.minZ);
        int n = MathHelper.ceil(box.maxZ);
        BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin();

        for (int o = i; o < j; o++) {
            for (int p = k; p < l; p++) {
                for (int q = m; q < n; q++) {
                    BlockState blockState = this.getBlockState(pooledMutable.set(o, p, q));
                    if (blockState.getMaterial().isLiquid()) {
                        pooledMutable.release();
                        return true;
                    }
                }
            }
        }

        pooledMutable.release();
        return false;
    }

    public boolean containsFireSource(Box box) {
        int i = MathHelper.floor(box.minX);
        int j = MathHelper.ceil(box.maxX);
        int k = MathHelper.floor(box.minY);
        int l = MathHelper.ceil(box.maxY);
        int m = MathHelper.floor(box.minZ);
        int n = MathHelper.ceil(box.maxZ);
        if (this.isAreaLoaded(i, k, m, j, l, n, true)) {
            BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin();

            for (int o = i; o < j; o++) {
                for (int p = k; p < l; p++) {
                    for (int q = m; q < n; q++) {
                        Block block = this.getBlockState(pooledMutable.set(o, p, q)).getBlock();
                        if (block == Blocks.FIRE || block == Blocks.LAVA) {
                            pooledMutable.release();
                            return true;
                        }
                    }
                }
            }

            pooledMutable.release();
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
        if (this.isAreaLoaded(i, k, m, j, l, n, true)) {
            BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin();

            for (int o = i; o < j; o++) {
                for (int p = k; p < l; p++) {
                    for (int q = m; q < n; q++) {
                        BlockState blockState = this.getBlockState(pooledMutable.set(o, p, q));
                        Block block2 = blockState.getBlock();
                        if (block2 == block) {
                            pooledMutable.release();
                            return blockState;
                        }
                    }
                }
            }

            pooledMutable.release();
        }

        return null;
    }

    public boolean applyLiquidDrag(Box box, Fluid fluid, Entity entity) {
        int i = MathHelper.floor(box.minX);
        int j = MathHelper.ceil(box.maxX);
        int k = MathHelper.floor(box.minY);
        int l = MathHelper.ceil(box.maxY);
        int m = MathHelper.floor(box.minZ);
        int n = MathHelper.ceil(box.maxZ);
        if (!this.isAreaLoaded(i, k, m, j, l, n, true)) {
            return false;
        }

        boolean bl = false;
        Vec3d vec3d = Vec3d.ZERO;
        BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin();

        for (int o = i; o < j; o++) {
            for (int p = k; p < l; p++) {
                for (int q = m; q < n; q++) {
                    pooledMutable.set(o, p, q);
                    BlockState blockState = this.getBlockState(pooledMutable);
                    FluidState fluidState = blockState.getFluidState();
                    Block block = blockState.getBlock();
                    if (fluidState.getFluid() == fluid) {
                        double d = p + fluidState.getHeight();
                        if (l >= d) {
                            bl = true;
                            vec3d = block.applyMaterialDrag(this, pooledMutable, entity, vec3d);
                        }
                    }
                }
            }
        }

        pooledMutable.release();
        if (vec3d.length() > 0.0 && entity.hasLiquidCollision()) {
            vec3d = vec3d.normalize();
            double e = 0.014;
            entity.velocityX = entity.velocityX + vec3d.x * 0.014;
            entity.velocityY = entity.velocityY + vec3d.y * 0.014;
            entity.velocityZ = entity.velocityZ + vec3d.z * 0.014;
        }

        return bl;
    }

    public boolean containsMaterial(Box box, Material material) {
        int i = MathHelper.floor(box.minX);
        int j = MathHelper.ceil(box.maxX);
        int k = MathHelper.floor(box.minY);
        int l = MathHelper.ceil(box.maxY);
        int m = MathHelper.floor(box.minZ);
        int n = MathHelper.ceil(box.maxZ);
        MaterialPredicate materialPredicate = MaterialPredicate.of(material);
        BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin();

        for (int o = i; o < j; o++) {
            for (int p = k; p < l; p++) {
                for (int q = m; q < n; q++) {
                    if (materialPredicate.test(this.getBlockState(pooledMutable.set(o, p, q)))) {
                        pooledMutable.release();
                        return true;
                    }
                }
            }
        }

        pooledMutable.release();
        return false;
    }

    public Explosion explode(@Nullable Entity entity, double d, double e, double f, float g, boolean bl) {
        return this.explode(entity, d, e, f, g, false, bl);
    }

    public Explosion explode(@Nullable Entity entity, double d, double e, double f, float g, boolean bl, boolean bl2) {
        Explosion explosion = new Explosion(this, entity, d, e, f, g, bl, bl2);
        explosion.damageEntities();
        explosion.damageBlocks(true);
        return explosion;
    }

    public float getBlockDensity(Vec3d vec3d, Box box) {
        double d = 1.0 / ((box.maxX - box.minX) * 2.0 + 1.0);
        double e = 1.0 / ((box.maxY - box.minY) * 2.0 + 1.0);
        double f = 1.0 / ((box.maxZ - box.minZ) * 2.0 + 1.0);
        double g = (1.0 - Math.floor(1.0 / d) * d) / 2.0;
        double h = (1.0 - Math.floor(1.0 / f) * f) / 2.0;
        if (!(d < 0.0) && !(e < 0.0) && !(f < 0.0)) {
            int i = 0;
            int j = 0;

            for (float k = 0.0F; k <= 1.0F; k = (float)(k + d)) {
                for (float l = 0.0F; l <= 1.0F; l = (float)(l + e)) {
                    for (float m = 0.0F; m <= 1.0F; m = (float)(m + f)) {
                        double n = box.minX + (box.maxX - box.minX) * k;
                        double o = box.minY + (box.maxY - box.minY) * l;
                        double p = box.minZ + (box.maxZ - box.minZ) * m;
                        if (this.rayTrace(new Vec3d(n + g, o, p + h), vec3d) == null) {
                            i++;
                        }

                        j++;
                    }
                }
            }

            return (float)i / j;
        } else {
            return 0.0F;
        }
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
    public String getDebugInfo() {
        return "All: " + this.entities.size();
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

    public void unloadBlockEntity(BlockEntity blockEntity) {
        this.removedBlockEntities.add(blockEntity);
    }

    public boolean isFullCube(BlockPos blockPos) {
        VoxelShape voxelShape = this.getBlockState(blockPos).getCollisionShape(this, blockPos);
        return !VoxelShapes.overlap(VoxelShapes.block(), voxelShape, BooleanOp.ONLY_FIRST);
    }

    public boolean isLoaded(BlockPos blockPos) {
        if (isOutsideWorldHeight(blockPos)) {
            return false;
        }

        WorldChunk worldChunk = this.chunkSource.getLoadedChunk(blockPos.getX() >> 4, blockPos.getZ() >> 4);
        return worldChunk != null && !worldChunk.isEmpty();
    }

    public boolean isSolidBlockingCube(BlockPos blockPos) {
        return this.isLoaded(blockPos) && this.getBlockState(blockPos).isFullBlock();
    }

    public void initAmbientDarkness() {
        int i = this.calculateAmbientDarkness(1.0F);
        if (i != this.ambientDarkness) {
            this.ambientDarkness = i;
        }
    }

    public void setAllowedMobSpawns(boolean bl, boolean bl2) {
        this.spawnAnimals = bl;
        this.spawnMonsters = bl2;
    }

    public void tick() {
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
    public void close() {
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

    protected void tickChunks() {
    }

    @Environment(EnvType.CLIENT)
    protected void tickAmbienceAndLight(int i, int j, WorldChunk worldChunk) {
        worldChunk.checkBorderLight();
    }

    public boolean checkLight(BlockPos blockPos) {
        boolean bl = false;
        if (this.dimension.hasSkyLight()) {
            bl |= this.updateLight(LightType.SKY, blockPos);
        }

        return bl | this.updateLight(LightType.BLOCK, blockPos);
    }

    private int findLight(BlockPos blockPos, LightType lightType) {
        if (lightType == LightType.SKY && this.hasSkyAccess(blockPos)) {
            return 15;
        }

        BlockState blockState = this.getBlockState(blockPos);
        int i = lightType == LightType.SKY ? 0 : blockState.getLight();
        int j = blockState.getOpacity(this, blockPos);
        if (j >= 15 && blockState.getLight() > 0) {
            j = 1;
        }

        if (j < 1) {
            j = 1;
        }

        if (j >= 15) {
            return 0;
        }

        if (i >= 14) {
            return i;
        }

        BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin();

        try {
            for (Direction direction : DIRECTIONS) {
                pooledMutable.set(blockPos).move(direction);
                int k = this.getLight(lightType, pooledMutable) - j;
                if (k > i) {
                    i = k;
                }

                if (i >= 14) {
                    return i;
                }
            }
        } finally {
            pooledMutable.release();
        }

        return i;
    }

    public boolean updateLight(LightType lightType, BlockPos blockPos) {
        if (!this.isAreaLoaded(blockPos, 17, false)) {
            return false;
        }

        int i = 0;
        int j = 0;
        this.profiler.push("getBrightness");
        int k = this.getLight(lightType, blockPos);
        int l = this.findLight(blockPos, lightType);
        int m = blockPos.getX();
        int n = blockPos.getY();
        int o = blockPos.getZ();
        if (l > k) {
            this.lightPropagation[j++] = 133152;
        } else if (l < k) {
            this.lightPropagation[j++] = 133152 | k << 18;

            while (i < j) {
                int p = this.lightPropagation[i++];
                int q = (p & 63) - 32 + m;
                int r = (p >> 6 & 63) - 32 + n;
                int s = (p >> 12 & 63) - 32 + o;
                int t = p >> 18 & 15;
                BlockPos blockPos2 = new BlockPos(q, r, s);
                int u = this.getLight(lightType, blockPos2);
                if (u == t) {
                    this.setLight(lightType, blockPos2, 0);
                    if (t > 0) {
                        int v = MathHelper.abs(q - m);
                        int w = MathHelper.abs(r - n);
                        int x = MathHelper.abs(s - o);
                        if (v + w + x < 17) {
                            BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin();

                            for (Direction direction : Direction.values()) {
                                int y = q + direction.getOffsetX();
                                int z = r + direction.getOffsetY();
                                int ab = s + direction.getOffsetZ();
                                pooledMutable.set(y, z, ab);
                                int bb = Math.max(1, this.getBlockState(pooledMutable).getOpacity(this, pooledMutable));
                                u = this.getLight(lightType, pooledMutable);
                                if (u == t - bb && j < this.lightPropagation.length) {
                                    this.lightPropagation[j++] = y - m + 32 | z - n + 32 << 6 | ab - o + 32 << 12 | t - bb << 18;
                                }
                            }

                            pooledMutable.release();
                        }
                    }
                }
            }

            i = 0;
        }

        this.profiler.pop();
        this.profiler.push("checkedPosition < toCheckCount");

        while (i < j) {
            int cb = this.lightPropagation[i++];
            int db = (cb & 63) - 32 + m;
            int eb = (cb >> 6 & 63) - 32 + n;
            int fb = (cb >> 12 & 63) - 32 + o;
            BlockPos blockPos3 = new BlockPos(db, eb, fb);
            int gb = this.getLight(lightType, blockPos3);
            int hb = this.findLight(blockPos3, lightType);
            if (hb != gb) {
                this.setLight(lightType, blockPos3, hb);
                if (hb > gb) {
                    int ib = Math.abs(db - m);
                    int jb = Math.abs(eb - n);
                    int kb = Math.abs(fb - o);
                    boolean bl = j < this.lightPropagation.length - 6;
                    if (ib + jb + kb < 17 && bl) {
                        if (this.getLight(lightType, blockPos3.west()) < hb) {
                            this.lightPropagation[j++] = db - 1 - m + 32 + (eb - n + 32 << 6) + (fb - o + 32 << 12);
                        }

                        if (this.getLight(lightType, blockPos3.east()) < hb) {
                            this.lightPropagation[j++] = db + 1 - m + 32 + (eb - n + 32 << 6) + (fb - o + 32 << 12);
                        }

                        if (this.getLight(lightType, blockPos3.down()) < hb) {
                            this.lightPropagation[j++] = db - m + 32 + (eb - 1 - n + 32 << 6) + (fb - o + 32 << 12);
                        }

                        if (this.getLight(lightType, blockPos3.up()) < hb) {
                            this.lightPropagation[j++] = db - m + 32 + (eb + 1 - n + 32 << 6) + (fb - o + 32 << 12);
                        }

                        if (this.getLight(lightType, blockPos3.north()) < hb) {
                            this.lightPropagation[j++] = db - m + 32 + (eb - n + 32 << 6) + (fb - 1 - o + 32 << 12);
                        }

                        if (this.getLight(lightType, blockPos3.south()) < hb) {
                            this.lightPropagation[j++] = db - m + 32 + (eb - n + 32 << 6) + (fb + 1 - o + 32 << 12);
                        }
                    }
                }
            }
        }

        this.profiler.pop();
        return true;
    }

    public boolean doScheduledTicks(boolean bl) {
        return false;
    }

    @Nullable
    public List<ScheduledTick> getScheduledTicks(WorldChunk worldChunk, boolean bl) {
        return null;
    }

    @Nullable
    public List<ScheduledTick> getScheduledTicks(StructureBox structureBox, boolean bl) {
        return null;
    }

    @Override
    public List<Entity> getEntities(@Nullable Entity entity, Box box) {
        return this.getEntities(entity, box, EntityFilter.NOT_SPECTATOR);
    }

    public List<Entity> getEntities(@Nullable Entity entity, Box box, @Nullable java.util.function.Predicate<? super Entity> predicate) {
        List<Entity> list = Lists.newArrayList();
        int i = MathHelper.floor((box.minX - 2.0) / 16.0);
        int j = MathHelper.floor((box.maxX + 2.0) / 16.0);
        int k = MathHelper.floor((box.minZ - 2.0) / 16.0);
        int l = MathHelper.floor((box.maxZ + 2.0) / 16.0);

        for (int m = i; m <= j; m++) {
            for (int n = k; n <= l; n++) {
                if (this.isChunkLoadedAt(m, n, true)) {
                    this.getChunkAt(m, n).getEntities(entity, box, list, predicate);
                }
            }
        }

        return list;
    }

    public <T extends Entity> List<T> getEntities(Class<? extends T> class_, java.util.function.Predicate<? super T> predicate) {
        List<T> list = Lists.newArrayList();

        for (Entity entity : this.entities) {
            if (class_.isAssignableFrom(entity.getClass()) && predicate.test((T)entity)) {
                list.add((T)entity);
            }
        }

        return list;
    }

    public <T extends Entity> List<T> getPlayers(Class<? extends T> class_, java.util.function.Predicate<? super T> predicate) {
        List<T> list = Lists.newArrayList();

        for (Entity entity : this.players) {
            if (class_.isAssignableFrom(entity.getClass()) && predicate.test((T)entity)) {
                list.add((T)entity);
            }
        }

        return list;
    }

    public <T extends Entity> List<T> getEntitiesOfType(Class<? extends T> class_, Box box) {
        return this.getEntitiesOfType(class_, box, EntityFilter.NOT_SPECTATOR);
    }

    public <T extends Entity> List<T> getEntitiesOfType(Class<? extends T> class_, Box box, @Nullable java.util.function.Predicate<? super T> predicate) {
        int i = MathHelper.floor((box.minX - 2.0) / 16.0);
        int j = MathHelper.ceil((box.maxX + 2.0) / 16.0);
        int k = MathHelper.floor((box.minZ - 2.0) / 16.0);
        int l = MathHelper.ceil((box.maxZ + 2.0) / 16.0);
        List<T> list = Lists.newArrayList();

        for (int m = i; m < j; m++) {
            for (int n = k; n < l; n++) {
                if (this.isChunkLoadedAt(m, n, true)) {
                    this.getChunkAt(m, n).getEntitiesOfType(class_, box, list, predicate);
                }
            }
        }

        return list;
    }

    @Nullable
    public <T extends Entity> T getNearestEntity(Class<? extends T> class_, Box box, T entity) {
        List<T> list = this.getEntitiesOfType(class_, box);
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
    public Entity getEntity(int i) {
        return this.entitiesById.get(i);
    }

    @Environment(EnvType.CLIENT)
    public List<Entity> getEntities() {
        return this.entities;
    }

    public void notifyBlockEntityChanged(BlockPos blockPos, BlockEntity blockEntity) {
        if (this.isChunkLoaded(blockPos)) {
            this.getChunk(blockPos).markDirty();
        }
    }

    public int getEntityCount(Class<?> class_) {
        int i = 0;

        for (Entity entity : this.entities) {
            if ((!(entity instanceof MobEntity) || !((MobEntity)entity).isPersistent()) && class_.isAssignableFrom(entity.getClass())) {
                i++;
            }
        }

        return i;
    }

    public void loadEntities(Collection<Entity> collection) {
        this.entities.addAll(collection);

        for (Entity entity : collection) {
            this.notifyEntityAdded(entity);
        }
    }

    public void unloadEntities(Collection<Entity> collection) {
        this.entitiesToRemove.addAll(collection);
    }

    @Override
    public int getSeaLevel() {
        return this.seaLevel;
    }

    @Override
    public World getWorld() {
        return this;
    }

    public void setSeaLevel(int i) {
        this.seaLevel = i;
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
        return blockState.isSolid() ? this.getDirectNeighborSignal(blockPos) : blockState.getSignal(this, blockPos, direction);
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

        for (Direction direction : Direction.values()) {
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
    public PlayerEntity getNearestPlayer(Entity entity, double d) {
        return this.getNearestPlayer(entity.x, entity.y, entity.z, d, false);
    }

    @Nullable
    public PlayerEntity getNearestNonCreativePlayer(Entity entity, double d) {
        return this.getNearestPlayer(entity.x, entity.y, entity.z, d, true);
    }

    @Nullable
    public PlayerEntity getNearestPlayer(double d, double e, double f, double g, boolean bl) {
        java.util.function.Predicate<Entity> predicate = bl ? EntityFilter.NOT_SPECTATOR_NOT_CREATIVE : EntityFilter.NOT_SPECTATOR;
        return this.getNearestPlayer(d, e, f, g, predicate);
    }

    @Nullable
    public PlayerEntity getNearestPlayer(double d, double e, double f, double g, java.util.function.Predicate<Entity> predicate) {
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
        double d,
        double e,
        double f,
        double g,
        double h,
        @Nullable Function<PlayerEntity, Double> function,
        @Nullable java.util.function.Predicate<PlayerEntity> predicate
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
            if (string.equals(playerEntity.getName())) {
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

    @Environment(EnvType.CLIENT)
    public void disconnect() {
    }

    public void checkSessionLock() throws SessionLockException {
        this.storage.checkSessionLock();
    }

    @Override
    public long getSeed() {
        return this.data.getSeed();
    }

    @Environment(EnvType.CLIENT)
    public void setTime(long l) {
        this.data.setTime(l);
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

    @Override
    public BlockPos getSpawnPoint() {
        BlockPos blockPos = new BlockPos(this.data.getSpawnX(), this.data.getSpawnY(), this.data.getSpawnZ());
        if (!this.getWorldBorder().contains(blockPos)) {
            blockPos = this.getHeight(new BlockPos(this.getWorldBorder().getCenterX(), 0.0, this.getWorldBorder().getCenterZ()));
        }

        return blockPos;
    }

    public void setSpawnPoint(BlockPos blockPos) {
        this.data.setSpawnPoint(blockPos);
    }

    public boolean canModify(PlayerEntity playerEntity, BlockPos blockPos) {
        return true;
    }

    @Environment(EnvType.CLIENT)
    public void addEntityAlways(Entity entity) {
        int i = MathHelper.floor(entity.x / 16.0);
        int j = MathHelper.floor(entity.z / 16.0);
        int k = 2;

        for (int l = -2; l <= 2; l++) {
            for (int m = -2; m <= 2; m++) {
                this.getChunkAt(i + l, j + m);
            }
        }

        if (!this.entities.contains(entity)) {
            this.entities.add(entity);
        }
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
    public WorldStorage getStorage() {
        return this.storage;
    }

    @Override
    public WorldData getData() {
        return this.data;
    }

    public GameRules getGameRules() {
        return this.data.getGameRules();
    }

    public void updatePlayersSleepingStatus() {
    }

    public float getThunder(float f) {
        return (this.prevThunder + (this.thunder - this.prevThunder) * f) * this.getRain(f);
    }

    @Environment(EnvType.CLIENT)
    public void setThunder(float f) {
        this.prevThunder = f;
        this.thunder = f;
    }

    public float getRain(float f) {
        return this.prevRain + (this.rain - this.prevRain) * f;
    }

    public boolean isThundering() {
        return this.getThunder(1.0F) > 0.9;
    }

    @Environment(EnvType.CLIENT)
    public void setRain(float f) {
        this.prevRain = f;
        this.rain = f;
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
            return this.getPrecipitationHeight(blockPos).getY() > blockPos.getY()
                ? false
                : this.getBiome(blockPos).getPrecipitation() == Biome.Precipitation.RAIN;
        }
    }

    public boolean isHumid(BlockPos blockPos) {
        Biome biome = this.getBiome(blockPos);
        return biome.isHumid();
    }

    @Nullable
    public SavedDataStorage getSavedDataStorage() {
        return this.savedDataStorage;
    }

    @Override
    public void setSavedData(String string, SavedData savedData) {
        this.savedDataStorage.set(string, savedData);
    }

    @Nullable
    @Override
    public <T extends SavedData> T loadSavedData(Function<String, T> function, String string) {
        return this.savedDataStorage.load(function, string);
    }

    public int getSavedDataCount(String string) {
        return this.savedDataStorage.getNextCount(string);
    }

    public void doGlobalEvent(int i, BlockPos blockPos, int j) {
        for (int k = 0; k < this.eventListeners.size(); k++) {
            this.eventListeners.get(k).doGlobalEvent(i, blockPos, j);
        }
    }

    public void doEvent(int i, BlockPos blockPos, int j) {
        this.doEvent(null, i, blockPos, j);
    }

    public void doEvent(@Nullable PlayerEntity playerEntity, int i, BlockPos blockPos, int j) {
        try {
            for (int k = 0; k < this.eventListeners.size(); k++) {
                this.eventListeners.get(k).doEvent(playerEntity, i, blockPos, j);
            }
        } catch (Throwable throwable) {
            CrashReport crashReport = CrashReport.of(throwable, "Playing level event");
            CrashReportCategory crashReportCategory = crashReport.addCategory("Level event being played");
            crashReportCategory.add("Block coordinates", CrashReportCategory.formatPosition(blockPos));
            crashReportCategory.add("Event source", playerEntity);
            crashReportCategory.add("Event type", i);
            crashReportCategory.add("Event data", j);
            throw new CrashException(crashReport);
        }
    }

    public int getHeight() {
        return 256;
    }

    public int getDimensionHeight() {
        return this.dimension.hasCeiling() ? 128 : 256;
    }

    @Environment(EnvType.CLIENT)
    public double getHorizonHeight() {
        return this.data.getGeneratorType() == WorldGeneratorType.FLAT ? 0.0 : 63.0;
    }

    public CrashReportCategory populateCrashReport(CrashReport crashReport) {
        CrashReportCategory crashReportCategory = crashReport.addCategory("Affected level", 1);
        crashReportCategory.add("Level name", this.data == null ? "????" : this.data.getName());
        crashReportCategory.add("All players", new CrashReportDetail<String>() {
            public String call() {
                return World.this.players.size() + " total; " + World.this.players;
            }
        });
        crashReportCategory.add("Chunk stats", new CrashReportDetail<String>() {
            public String call() {
                return World.this.chunkSource.getDebugInfo();
            }
        });

        try {
            this.data.populateCrashReport(crashReportCategory);
        } catch (Throwable throwable) {
            crashReportCategory.add("Level Data Unobtainable", throwable);
        }

        return crashReportCategory;
    }

    public void updateBlockMiningProgress(int i, BlockPos blockPos, int j) {
        for (int k = 0; k < this.eventListeners.size(); k++) {
            WorldEventListener worldEventListener = this.eventListeners.get(k);
            worldEventListener.updateBlockMiningProgress(i, blockPos, j);
        }
    }

    public Calendar getCalendar() {
        if (this.getTime() % 600L == 0L) {
            this.calendar.setTimeInMillis(MinecraftServer.getTimeMillis());
        }

        return this.calendar;
    }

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
                } else if (blockState.isSolid()) {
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

    public Difficulty getDifficulty() {
        return this.getData().getDifficulty();
    }

    public int getAmbientDarkness() {
        return this.ambientDarkness;
    }

    public void setAmbientDarkness(int i) {
        this.ambientDarkness = i;
    }

    public void setLightningCooldown(int i) {
        this.lightningCooldown = i;
    }

    @Environment(EnvType.CLIENT)
    public int getLightningCooldown() {
        return this.lightningCooldown;
    }

    public SavedVillageData getVillages() {
        return this.villages;
    }

    @Override
    public WorldBorder getWorldBorder() {
        return this.worldBorder;
    }

    public boolean isSpawnChunk(int i, int j) {
        BlockPos blockPos = this.getSpawnPoint();
        int k = i * 16 + 8 - blockPos.getX();
        int l = j * 16 + 8 - blockPos.getZ();
        int m = 128;
        return k >= -128 && k <= 128 && l >= -128 && l <= 128;
    }

    public void sendPacketToServer(Packet<?> packet) {
        throw new UnsupportedOperationException("Can't send packets to server unless you're on the client.");
    }

    @Nullable
    public BlockPos findNearestStructure(String string, BlockPos blockPos, boolean bl, int i) {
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

    public abstract CraftingManager getCraftingManager();
}

