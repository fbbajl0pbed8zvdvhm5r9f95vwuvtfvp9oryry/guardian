package net.minecraft.world;

import com.google.common.base.Predicate;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.Calendar;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.HopperBlock;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.SnowLayerBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ScheduledTick;
import net.minecraft.util.Int2ObjectHashMap;
import net.minecraft.util.Tickable;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.chunk.ChunkSource;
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

public abstract class World implements WorldView {
    private int seaLevel = 63;
    protected boolean doTicksImmediately;
    public final List<Entity> entities = Lists.newArrayList();
    protected final List<Entity> entitiesToRemove = Lists.newArrayList();
    public final List<BlockEntity> blockEntities = Lists.newArrayList();
    public final List<BlockEntity> tickingBlockEntities = Lists.newArrayList();
    private final List<BlockEntity> pendingBlockEntities = Lists.newArrayList();
    private final List<BlockEntity> removedBlockEntities = Lists.newArrayList();
    public final List<PlayerEntity> players = Lists.newArrayList();
    public final List<Entity> globalEntities = Lists.newArrayList();
    protected final Int2ObjectHashMap<Entity> entitiesById = new Int2ObjectHashMap<>();
    private long cloudColor = 16777215L;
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
    protected List<WorldEventListener> eventListeners = Lists.newArrayList();
    protected ChunkSource chunkSource;
    protected final WorldStorage storage;
    protected WorldData data;
    protected boolean searchingSpawnPoint;
    protected SavedDataStorage savedDataStorage;
    protected SavedVillageData villages;
    public final Profiler profiler;
    private final Calendar calendar = Calendar.getInstance();
    protected Scoreboard scoreboard = new Scoreboard();
    public final boolean isClient;
    protected Set<ChunkPos> tickingChunks = Sets.newHashSet();
    private int ambientSoundCooldown = this.random.nextInt(12000);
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
                return worldChunk.getBiome(blockPos, this.dimension.getBiomeSource());
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.of(throwable, "Getting biome");
                CrashReportCategory crashReportCategory = crashReport.addCategory("Coordinates of biome request");
                crashReportCategory.add("Location", new Callable<String>() {
                    public String call() throws Exception {
                        return CrashReportCategory.formatPosition(blockPos);
                    }
                });
                throw new CrashException(crashReport);
            }
        } else {
            return this.dimension.getBiomeSource().getBiome(blockPos, Biome.PLAINS);
        }
    }

    public BiomeSource getBiomeSource() {
        return this.dimension.getBiomeSource();
    }

    protected abstract ChunkSource createChunkCache();

    public void init(WorldSettings worldSettings) {
        this.data.setInitialized(true);
    }

    @Environment(EnvType.CLIENT)
    public void resetSpawnPoint() {
        this.setSpawnPoint(new BlockPos(8, 64, 8));
    }

    public Block getSurfaceBlock(BlockPos blockPos) {
        BlockPos blockPos2 = new BlockPos(blockPos.getX(), this.getSeaLevel(), blockPos.getZ());

        while (!this.isAir(blockPos2.up())) {
            blockPos2 = blockPos2.up();
        }

        return this.getBlockState(blockPos2).getBlock();
    }

    private boolean contains(BlockPos blockPos) {
        return blockPos.getX() >= -30000000
            && blockPos.getZ() >= -30000000
            && blockPos.getX() < 30000000
            && blockPos.getZ() < 30000000
            && blockPos.getY() >= 0
            && blockPos.getY() < 256;
    }

    @Override
    public boolean isAir(BlockPos blockPos) {
        return this.getBlockState(blockPos).getBlock().getMaterial() == Material.AIR;
    }

    public boolean isChunkLoaded(BlockPos blockPos) {
        return this.isChunkLoaded(blockPos, true);
    }

    public boolean isChunkLoaded(BlockPos blockPos, boolean bl) {
        return !this.contains(blockPos) ? false : this.isChunkLoadedAt(blockPos.getX() >> 4, blockPos.getZ() >> 4, bl);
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

    protected boolean isChunkLoadedAt(int i, int j, boolean bl) {
        return this.chunkSource.hasChunk(i, j) && (bl || !this.chunkSource.getChunk(i, j).isEmpty());
    }

    public WorldChunk getChunk(BlockPos blockPos) {
        return this.getChunkAt(blockPos.getX() >> 4, blockPos.getZ() >> 4);
    }

    public WorldChunk getChunkAt(int i, int j) {
        return this.chunkSource.getChunk(i, j);
    }

    public boolean setBlockState(BlockPos blockPos, BlockState blockState, int i) {
        if (!this.contains(blockPos)) {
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

        Block block2 = blockState2.getBlock();
        if (block.getOpacity() != block2.getOpacity() || block.getLight() != block2.getLight()) {
            this.profiler.push("checkLight");
            this.checkLight(blockPos);
            this.profiler.pop();
        }

        if ((i & 2) != 0 && (!this.isClient || (i & 4) == 0) && worldChunk.isPopulated()) {
            this.notifyBlockChanged(blockPos);
        }

        if (!this.isClient && (i & 1) != 0) {
            this.onBlockChanged(blockPos, blockState2.getBlock());
            if (block.isAnalogSignalSource()) {
                this.updateNeighborComparators(blockPos, block);
            }
        }

        return true;
    }

    public boolean removeBlock(BlockPos blockPos) {
        return this.setBlockState(blockPos, Blocks.AIR.defaultState(), 3);
    }

    public boolean breakBlock(BlockPos blockPos, boolean bl) {
        BlockState blockState = this.getBlockState(blockPos);
        Block block = blockState.getBlock();
        if (block.getMaterial() == Material.AIR) {
            return false;
        }

        this.doEvent(2001, blockPos, Block.serialize(blockState));
        if (bl) {
            block.dropItems(this, blockPos, blockState, 0);
        }

        return this.setBlockState(blockPos, Blocks.AIR.defaultState(), 3);
    }

    public boolean setBlockState(BlockPos blockPos, BlockState blockState) {
        return this.setBlockState(blockPos, blockState, 3);
    }

    public void notifyBlockChanged(BlockPos blockPos) {
        for (int i = 0; i < this.eventListeners.size(); i++) {
            this.eventListeners.get(i).notifyBlockChanged(blockPos);
        }
    }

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

        if (!this.dimension.hasNoSky()) {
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
        this.neighborChanged(blockPos.west(), block);
        this.neighborChanged(blockPos.east(), block);
        this.neighborChanged(blockPos.down(), block);
        this.neighborChanged(blockPos.up(), block);
        this.neighborChanged(blockPos.north(), block);
        this.neighborChanged(blockPos.south(), block);
    }

    public void updateNeighborsExcept(BlockPos blockPos, Block block, Direction direction) {
        if (direction != Direction.WEST) {
            this.neighborChanged(blockPos.west(), block);
        }

        if (direction != Direction.EAST) {
            this.neighborChanged(blockPos.east(), block);
        }

        if (direction != Direction.DOWN) {
            this.neighborChanged(blockPos.down(), block);
        }

        if (direction != Direction.UP) {
            this.neighborChanged(blockPos.up(), block);
        }

        if (direction != Direction.NORTH) {
            this.neighborChanged(blockPos.north(), block);
        }

        if (direction != Direction.SOUTH) {
            this.neighborChanged(blockPos.south(), block);
        }
    }

    public void neighborChanged(BlockPos blockPos, final Block block) {
        if (!this.isClient) {
            BlockState blockState = this.getBlockState(blockPos);

            try {
                blockState.getBlock().neighborChanged(this, blockPos, blockState, block);
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.of(throwable, "Exception while updating neighbours");
                CrashReportCategory crashReportCategory = crashReport.addCategory("Block being updated");
                crashReportCategory.add("Source block type", new Callable<String>() {
                    public String call() throws Exception {
                        try {
                            return String.format("ID #%d (%s // %s)", Block.getId(block), block.getTranslationKey(), block.getClass().getCanonicalName());
                        } catch (Throwable throwablex) {
                            return "ID #" + Block.getId(block);
                        }
                    }
                });
                CrashReportCategory.addBlockDetails(crashReportCategory, blockPos, blockState);
                throw new CrashException(crashReport);
            }
        }
    }

    public boolean willTickThisTick(BlockPos blockPos, Block block) {
        return false;
    }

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
            Block block = this.getBlockState(var4).getBlock();
            if (block.getOpacity() > 0 && !block.getMaterial().isLiquid()) {
                return false;
            }
        }

        return true;
    }

    public int getActualLight(BlockPos blockPos) {
        if (blockPos.getY() < 0) {
            return 0;
        }

        if (blockPos.getY() >= 256) {
            blockPos = new BlockPos(blockPos.getX(), 255, blockPos.getZ());
        }

        return this.getChunk(blockPos).getLight(blockPos, 0);
    }

    public int getRawBrightness(BlockPos blockPos) {
        return this.getRawBrightness(blockPos, true);
    }

    public int getRawBrightness(BlockPos blockPos, boolean bl) {
        if (blockPos.getX() < -30000000 || blockPos.getZ() < -30000000 || blockPos.getX() >= 30000000 || blockPos.getZ() >= 30000000) {
            return 15;
        }

        if (bl && this.getBlockState(blockPos).getBlock().usesNeighborLight()) {
            int i = this.getRawBrightness(blockPos.up(), false);
            int j = this.getRawBrightness(blockPos.east(), false);
            int k = this.getRawBrightness(blockPos.west(), false);
            int l = this.getRawBrightness(blockPos.south(), false);
            int m = this.getRawBrightness(blockPos.north(), false);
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
            if (blockPos.getY() < 0) {
                return 0;
            }

            if (blockPos.getY() >= 256) {
                blockPos = new BlockPos(blockPos.getX(), 255, blockPos.getZ());
            }

            WorldChunk worldChunk = this.getChunk(blockPos);
            return worldChunk.getLight(blockPos, this.ambientDarkness);
        }
    }

    public BlockPos getHeight(BlockPos blockPos) {
        int j;
        if (blockPos.getX() >= -30000000 && blockPos.getZ() >= -30000000 && blockPos.getX() < 30000000 && blockPos.getZ() < 30000000) {
            if (this.isChunkLoadedAt(blockPos.getX() >> 4, blockPos.getZ() >> 4, true)) {
                j = this.getChunkAt(blockPos.getX() >> 4, blockPos.getZ() >> 4).getHeight(blockPos.getX() & 15, blockPos.getZ() & 15);
            } else {
                j = 0;
            }
        } else {
            j = this.getSeaLevel() + 1;
        }

        return new BlockPos(blockPos.getX(), j, blockPos.getZ());
    }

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

    public int getLight(LightType lightType, BlockPos blockPos) {
        if (blockPos.getY() < 0) {
            blockPos = new BlockPos(blockPos.getX(), 0, blockPos.getZ());
        }

        if (!this.contains(blockPos)) {
            return lightType.defaultValue;
        }

        if (!this.isChunkLoaded(blockPos)) {
            return lightType.defaultValue;
        }

        WorldChunk worldChunk = this.getChunk(blockPos);
        return worldChunk.getLight(lightType, blockPos);
    }

    @Environment(EnvType.CLIENT)
    public int getBrightness(LightType lightType, BlockPos blockPos) {
        if (this.dimension.hasNoSky() && lightType == LightType.SKY) {
            return 0;
        }

        if (blockPos.getY() < 0) {
            blockPos = new BlockPos(blockPos.getX(), 0, blockPos.getZ());
        }

        if (!this.contains(blockPos)) {
            return lightType.defaultValue;
        }

        if (!this.isChunkLoaded(blockPos)) {
            return lightType.defaultValue;
        }

        if (this.getBlockState(blockPos).getBlock().usesNeighborLight()) {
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
            WorldChunk worldChunk = this.getChunk(blockPos);
            return worldChunk.getLight(lightType, blockPos);
        }
    }

    public void setLight(LightType lightType, BlockPos blockPos, int i) {
        if (this.contains(blockPos)) {
            if (this.isChunkLoaded(blockPos)) {
                WorldChunk worldChunk = this.getChunk(blockPos);
                worldChunk.setLight(lightType, blockPos, i);
                this.notifyLightChanged(blockPos);
            }
        }
    }

    public void notifyLightChanged(BlockPos blockPos) {
        for (int i = 0; i < this.eventListeners.size(); i++) {
            this.eventListeners.get(i).notifyLightChanged(blockPos);
        }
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

    public float getBrightness(BlockPos blockPos) {
        return this.dimension.getBrightnessTable()[this.getRawBrightness(blockPos)];
    }

    @Override
    public BlockState getBlockState(BlockPos blockPos) {
        if (!this.contains(blockPos)) {
            return Blocks.AIR.defaultState();
        }

        WorldChunk worldChunk = this.getChunk(blockPos);
        return worldChunk.getBlockState(blockPos);
    }

    public boolean isSunny() {
        return this.ambientDarkness < 4;
    }

    public HitResult rayTrace(Vec3d vec3d, Vec3d vec3d2) {
        return this.rayTrace(vec3d, vec3d2, false, false, false);
    }

    public HitResult rayTrace(Vec3d vec3d, Vec3d vec3d2, boolean bl) {
        return this.rayTrace(vec3d, vec3d2, bl, false, false);
    }

    public HitResult rayTrace(Vec3d vec3d, Vec3d vec3d2, boolean bl, boolean bl2, boolean bl3) {
        if (Double.isNaN(vec3d.x) || Double.isNaN(vec3d.y) || Double.isNaN(vec3d.z)) {
            return null;
        }

        if (!Double.isNaN(vec3d2.x) && !Double.isNaN(vec3d2.y) && !Double.isNaN(vec3d2.z)) {
            int i = MathHelper.floor(vec3d2.x);
            int j = MathHelper.floor(vec3d2.y);
            int k = MathHelper.floor(vec3d2.z);
            int l = MathHelper.floor(vec3d.x);
            int m = MathHelper.floor(vec3d.y);
            int n = MathHelper.floor(vec3d.z);
            BlockPos blockPos = new BlockPos(l, m, n);
            BlockState blockState = this.getBlockState(blockPos);
            Block block = blockState.getBlock();
            if ((!bl2 || block.getCollisionShape(this, blockPos, blockState) != null) && block.canRayTrace(blockState, bl)) {
                HitResult hitResult = block.rayTrace(this, blockPos, vec3d, vec3d2);
                if (hitResult != null) {
                    return hitResult;
                }
            }

            HitResult hitResult2 = null;
            int o = 200;

            while (o-- >= 0) {
                if (Double.isNaN(vec3d.x) || Double.isNaN(vec3d.y) || Double.isNaN(vec3d.z)) {
                    return null;
                }

                if (l == i && m == j && n == k) {
                    return bl3 ? hitResult2 : null;
                }

                boolean bl4 = true;
                boolean bl5 = true;
                boolean bl6 = true;
                double d = 999.0;
                double e = 999.0;
                double f = 999.0;
                if (i > l) {
                    d = l + 1.0;
                } else if (i < l) {
                    d = l + 0.0;
                } else {
                    bl4 = false;
                }

                if (j > m) {
                    e = m + 1.0;
                } else if (j < m) {
                    e = m + 0.0;
                } else {
                    bl5 = false;
                }

                if (k > n) {
                    f = n + 1.0;
                } else if (k < n) {
                    f = n + 0.0;
                } else {
                    bl6 = false;
                }

                double g = 999.0;
                double h = 999.0;
                double p = 999.0;
                double q = vec3d2.x - vec3d.x;
                double r = vec3d2.y - vec3d.y;
                double s = vec3d2.z - vec3d.z;
                if (bl4) {
                    g = (d - vec3d.x) / q;
                }

                if (bl5) {
                    h = (e - vec3d.y) / r;
                }

                if (bl6) {
                    p = (f - vec3d.z) / s;
                }

                if (g == -0.0) {
                    g = -1.0E-4;
                }

                if (h == -0.0) {
                    h = -1.0E-4;
                }

                if (p == -0.0) {
                    p = -1.0E-4;
                }

                Direction direction;
                if (g < h && g < p) {
                    direction = i > l ? Direction.WEST : Direction.EAST;
                    vec3d = new Vec3d(d, vec3d.y + r * g, vec3d.z + s * g);
                } else if (h < p) {
                    direction = j > m ? Direction.DOWN : Direction.UP;
                    vec3d = new Vec3d(vec3d.x + q * h, e, vec3d.z + s * h);
                } else {
                    direction = k > n ? Direction.NORTH : Direction.SOUTH;
                    vec3d = new Vec3d(vec3d.x + q * p, vec3d.y + r * p, f);
                }

                l = MathHelper.floor(vec3d.x) - (direction == Direction.EAST ? 1 : 0);
                m = MathHelper.floor(vec3d.y) - (direction == Direction.UP ? 1 : 0);
                n = MathHelper.floor(vec3d.z) - (direction == Direction.SOUTH ? 1 : 0);
                blockPos = new BlockPos(l, m, n);
                BlockState blockState2 = this.getBlockState(blockPos);
                Block block2 = blockState2.getBlock();
                if (!bl2 || block2.getCollisionShape(this, blockPos, blockState2) != null) {
                    if (block2.canRayTrace(blockState2, bl)) {
                        HitResult hitResult3 = block2.rayTrace(this, blockPos, vec3d, vec3d2);
                        if (hitResult3 != null) {
                            return hitResult3;
                        }
                    } else {
                        hitResult2 = new HitResult(HitResult.Type.MISS, vec3d, direction, blockPos);
                    }
                }
            }

            return bl3 ? hitResult2 : null;
        } else {
            return null;
        }
    }

    public void playSound(Entity entity, String string, float f, float g) {
        for (int i = 0; i < this.eventListeners.size(); i++) {
            this.eventListeners.get(i).playSound(string, entity.x, entity.y, entity.z, f, g);
        }
    }

    public void playSound(PlayerEntity playerEntity, String string, float f, float g) {
        for (int i = 0; i < this.eventListeners.size(); i++) {
            this.eventListeners.get(i).playSound(playerEntity, string, playerEntity.x, playerEntity.y, playerEntity.z, f, g);
        }
    }

    public void playSound(double d, double e, double f, String string, float g, float h) {
        for (int i = 0; i < this.eventListeners.size(); i++) {
            this.eventListeners.get(i).playSound(string, d, e, f, g, h);
        }
    }

    public void playSound(double d, double e, double f, String string, float g, float h, boolean bl) {
    }

    public void playRecordMusic(BlockPos blockPos, String string) {
        for (int i = 0; i < this.eventListeners.size(); i++) {
            this.eventListeners.get(i).playRecordMusic(string, blockPos);
        }
    }

    public void addParticle(ParticleType particleType, double d, double e, double f, double g, double h, double i, int... is) {
        this.addParticle(particleType.getId(), particleType.ignoreDistance(), d, e, f, g, h, i, is);
    }

    @Environment(EnvType.CLIENT)
    public void addParticle(ParticleType particleType, boolean bl, double d, double e, double f, double g, double h, double i, int... is) {
        this.addParticle(particleType.getId(), particleType.ignoreDistance() | bl, d, e, f, g, h, i, is);
    }

    private void addParticle(int i, boolean bl, double d, double e, double f, double g, double h, double j, int... is) {
        for (int k = 0; k < this.eventListeners.size(); k++) {
            this.eventListeners.get(k).addParticle(i, bl, d, e, f, g, h, j, is);
        }
    }

    public boolean addGlobalEntity(Entity entity) {
        this.globalEntities.add(entity);
        return true;
    }

    public boolean addEntity(Entity entity) {
        int i = MathHelper.floor(entity.x / 16.0);
        int j = MathHelper.floor(entity.z / 16.0);
        boolean bl = entity.teleporting;
        if (entity instanceof PlayerEntity) {
            bl = true;
        }

        if (!bl && !this.isChunkLoadedAt(i, j, true)) {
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
        if (entity.rider != null) {
            entity.rider.startRiding(null);
        }

        if (entity.vehicle != null) {
            entity.startRiding(null);
        }

        entity.remove();
        if (entity instanceof PlayerEntity) {
            this.players.remove(entity);
            this.updatePlayersSleepingStatus();
            this.notifyEntityRemoved(entity);
        }
    }

    public void removeEntityNow(Entity entity) {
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

    @Environment(EnvType.CLIENT)
    public void removeEventListener(WorldEventListener worldEventListener) {
        this.eventListeners.remove(worldEventListener);
    }

    public List<Box> getCollisions(Entity entity, Box box) {
        List<Box> list = Lists.newArrayList();
        int i = MathHelper.floor(box.minX);
        int j = MathHelper.floor(box.maxX + 1.0);
        int k = MathHelper.floor(box.minY);
        int l = MathHelper.floor(box.maxY + 1.0);
        int m = MathHelper.floor(box.minZ);
        int n = MathHelper.floor(box.maxZ + 1.0);
        WorldBorder worldBorder = this.getWorldBorder();
        boolean bl = entity != null && entity.isOutsideWorldBorder();
        boolean bl2 = entity != null && this.isWithinBorder(worldBorder, entity);
        BlockState blockState = Blocks.STONE.defaultState();
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int o = i; o < j; o++) {
            for (int p = m; p < n; p++) {
                if (this.isChunkLoaded(mutable.set(o, 64, p))) {
                    for (int q = k - 1; q < l; q++) {
                        mutable.set(o, q, p);
                        if (entity != null) {
                            if (bl && bl2) {
                                entity.setOutsideWorldBorder(false);
                            } else if (!bl && !bl2) {
                                entity.setOutsideWorldBorder(true);
                            }
                        }

                        BlockState blockState2 = blockState;
                        if (worldBorder.contains(mutable) || !bl2) {
                            blockState2 = this.getBlockState(mutable);
                        }

                        blockState2.getBlock().addCollisions(this, mutable, blockState2, box, list, entity);
                    }
                }
            }
        }

        if (entity != null) {
            double d = 0.25;
            List<Entity> list2 = this.getEntities(entity, box.grown(d, d, d));

            for (int r = 0; r < list2.size(); r++) {
                Entity entity2 = list2.get(r);
                if (entity.rider != entity2 && entity.vehicle != entity2) {
                    Box box2 = entity2.getCollisionShape();
                    if (box2 != null && box2.intersects(box)) {
                        list.add(box2);
                    }

                    box2 = entity.getCollisionAgainstShape(entity2);
                    if (box2 != null && box2.intersects(box)) {
                        list.add(box2);
                    }
                }
            }
        }

        return list;
    }

    public boolean isWithinBorder(WorldBorder worldBorder, Entity entity) {
        double d = worldBorder.getMinX();
        double e = worldBorder.getMinZ();
        double f = worldBorder.getMaxX();
        double g = worldBorder.getMaxZ();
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

    public List<Box> getBlockCollisions(Box box) {
        List<Box> list = Lists.newArrayList();
        int i = MathHelper.floor(box.minX);
        int j = MathHelper.floor(box.maxX + 1.0);
        int k = MathHelper.floor(box.minY);
        int l = MathHelper.floor(box.maxY + 1.0);
        int m = MathHelper.floor(box.minZ);
        int n = MathHelper.floor(box.maxZ + 1.0);
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int o = i; o < j; o++) {
            for (int p = m; p < n; p++) {
                if (this.isChunkLoaded(mutable.set(o, 64, p))) {
                    for (int q = k - 1; q < l; q++) {
                        mutable.set(o, q, p);
                        BlockState blockState2;
                        if (o >= -30000000 && o < 30000000 && p >= -30000000 && p < 30000000) {
                            blockState2 = this.getBlockState(mutable);
                        } else {
                            blockState2 = Blocks.BEDROCK.defaultState();
                        }

                        blockState2.getBlock().addCollisions(this, mutable, blockState2, box, list, null);
                    }
                }
            }
        }

        return list;
    }

    public int calculateAmbientDarkness(float f) {
        float g = this.getTimeOfDay(f);
        float h = 1.0F - (MathHelper.cos(g * (float) Math.PI * 2.0F) * 2.0F + 0.5F);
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
        float h = 1.0F - (MathHelper.cos(g * (float) Math.PI * 2.0F) * 2.0F + 0.2F);
        h = MathHelper.clamp(h, 0.0F, 1.0F);
        h = 1.0F - h;
        h = (float)(h * (1.0 - this.getRain(f) * 5.0F / 16.0));
        h = (float)(h * (1.0 - this.getThunder(f) * 5.0F / 16.0));
        return h * 0.8F + 0.2F;
    }

    @Environment(EnvType.CLIENT)
    public Vec3d getSkyColor(Entity entity, float f) {
        float g = this.getTimeOfDay(f);
        float h = MathHelper.cos(g * (float) Math.PI * 2.0F) * 2.0F + 0.5F;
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
        return g * (float) Math.PI * 2.0F;
    }

    public BlockPos getPrecipitationHeight(BlockPos blockPos) {
        return this.getChunk(blockPos).getPrecipitationHeight(blockPos);
    }

    @Environment(EnvType.CLIENT)
    public Vec3d getCloudColor(float f) {
        float g = this.getTimeOfDay(f);
        float h = MathHelper.cos(g * (float) Math.PI * 2.0F) * 2.0F + 0.5F;
        h = MathHelper.clamp(h, 0.0F, 1.0F);
        float i = (float)(this.cloudColor >> 16 & 255L) / 255.0F;
        float j = (float)(this.cloudColor >> 8 & 255L) / 255.0F;
        float k = (float)(this.cloudColor & 255L) / 255.0F;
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

    public BlockPos getSurfaceHeight(BlockPos blockPos) {
        WorldChunk worldChunk = this.getChunk(blockPos);
        BlockPos blockPos2 = new BlockPos(blockPos.getX(), worldChunk.getHighestSectionOffset() + 16, blockPos.getZ());

        while (blockPos2.getY() >= 0) {
            BlockPos blockPos3 = blockPos2.down();
            Material material = worldChunk.getBlock(blockPos3).getMaterial();
            if (material.blocksMovement() && material != Material.LEAVES) {
                break;
            }

            blockPos2 = blockPos3;
        }

        return blockPos2;
    }

    public void scheduleTick(BlockPos blockPos, Block block, int i) {
    }

    @Environment(EnvType.CLIENT)
    public float getStarBrightness(float f) {
        float g = this.getTimeOfDay(f);
        float h = 1.0F - (MathHelper.cos(g * (float) Math.PI * 2.0F) * 2.0F + 0.25F);
        h = MathHelper.clamp(h, 0.0F, 1.0F);
        return h * h * 0.5F;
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
        this.m_07097049();
        this.profiler.swap("regular");

        for (int j = 0; j < this.entities.size(); j++) {
            Entity entity2 = this.entities.get(j);
            if (entity2.vehicle != null) {
                if (!entity2.vehicle.removed && entity2.vehicle.rider == entity2) {
                    continue;
                }

                entity2.vehicle.rider = null;
                entity2.vehicle = null;
            }

            this.profiler.push("tick");
            if (!entity2.removed) {
                try {
                    this.tickEntity(entity2);
                } catch (Throwable throwable2) {
                    CrashReport crashReport2 = CrashReport.of(throwable2, "Ticking entity");
                    CrashReportCategory crashReportCategory2 = crashReport2.addCategory("Entity being ticked");
                    entity2.populateCrashReport(crashReportCategory2);
                    throw new CrashException(crashReport2);
                }
            }

            this.profiler.pop();
            this.profiler.push("remove");
            if (entity2.removed) {
                int k = entity2.chunkX;
                int l = entity2.chunkZ;
                if (entity2.inChunk && this.isChunkLoadedAt(k, l, true)) {
                    this.getChunkAt(k, l).removeEntity(entity2);
                }

                this.entities.remove(j--);
                this.notifyEntityRemoved(entity2);
            }

            this.profiler.pop();
        }

        this.profiler.swap("blockEntities");
        this.isTickingBlockEntities = true;
        Iterator<BlockEntity> iterator = this.tickingBlockEntities.iterator();

        while (iterator.hasNext()) {
            BlockEntity blockEntity = iterator.next();
            if (!blockEntity.isRemoved() && blockEntity.hasWorld()) {
                BlockPos blockPos = blockEntity.getPos();
                if (this.isChunkLoaded(blockPos) && this.worldBorder.contains(blockPos)) {
                    try {
                        ((Tickable)blockEntity).tick();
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
        if (!this.removedBlockEntities.isEmpty()) {
            this.tickingBlockEntities.removeAll(this.removedBlockEntities);
            this.blockEntities.removeAll(this.removedBlockEntities);
            this.removedBlockEntities.clear();
        }

        this.profiler.swap("pendingBlockEntities");
        if (!this.pendingBlockEntities.isEmpty()) {
            for (int m = 0; m < this.pendingBlockEntities.size(); m++) {
                BlockEntity blockEntity2 = this.pendingBlockEntities.get(m);
                if (!blockEntity2.isRemoved()) {
                    if (!this.blockEntities.contains(blockEntity2)) {
                        this.addBlockEntity(blockEntity2);
                    }

                    if (this.isChunkLoaded(blockEntity2.getPos())) {
                        this.getChunk(blockEntity2.getPos()).setBlockEntity(blockEntity2.getPos(), blockEntity2);
                    }

                    this.notifyBlockChanged(blockEntity2.getPos());
                }
            }

            this.pendingBlockEntities.clear();
        }

        this.profiler.pop();
        this.profiler.pop();
    }

    public void m_07097049() {
        this.entities.removeAll(this.entitiesToRemove);

        for (int i = 0; i < this.entitiesToRemove.size(); i++) {
            Entity entity = this.entitiesToRemove.get(i);
            int j = entity.chunkX;
            int k = entity.chunkZ;
            if (entity.inChunk && this.isChunkLoadedAt(j, k, true)) {
                this.getChunkAt(j, k).removeEntity(entity);
            }
        }

        for (int l = 0; l < this.entitiesToRemove.size(); l++) {
            this.notifyEntityRemoved(this.entitiesToRemove.get(l));
        }

        this.entitiesToRemove.clear();
    }

    public boolean addBlockEntity(BlockEntity blockEntity) {
        boolean bl = this.blockEntities.add(blockEntity);
        if (bl && blockEntity instanceof Tickable) {
            this.tickingBlockEntities.add(blockEntity);
        }

        return bl;
    }

    public void loadBlockEntities(Collection<BlockEntity> collection) {
        if (this.isTickingBlockEntities) {
            this.pendingBlockEntities.addAll(collection);
        } else {
            for (BlockEntity blockEntity : collection) {
                this.blockEntities.add(blockEntity);
                if (blockEntity instanceof Tickable) {
                    this.tickingBlockEntities.add(blockEntity);
                }
            }
        }
    }

    public void tickEntity(Entity entity) {
        this.tickEntity(entity, true);
    }

    public void tickEntity(Entity entity, boolean bl) {
        int i = MathHelper.floor(entity.x);
        int j = MathHelper.floor(entity.z);
        int k = 32;
        if (!bl || this.isAreaLoaded(i - k, 0, j - k, i + k, 0, j + k, true)) {
            entity.prevX = entity.x;
            entity.prevY = entity.y;
            entity.prevZ = entity.z;
            entity.lastYaw = entity.yaw;
            entity.lastPitch = entity.pitch;
            if (bl && entity.inChunk) {
                entity.ticks++;
                if (entity.vehicle != null) {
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
                    entity.inChunk = false;
                    this.getChunkAt(entity.chunkX, entity.chunkZ).removeEntity(entity, entity.chunkY);
                }

                if (this.isChunkLoadedAt(l, n, true)) {
                    entity.inChunk = true;
                    this.getChunkAt(l, n).addEntity(entity);
                } else {
                    entity.inChunk = false;
                }
            }

            this.profiler.pop();
            if (bl && entity.inChunk && entity.rider != null) {
                if (!entity.rider.removed && entity.rider.vehicle == entity) {
                    this.tickEntity(entity.rider);
                } else {
                    entity.rider.vehicle = null;
                    entity.rider = null;
                }
            }
        }
    }

    public boolean isUnobstructed(Box box) {
        return this.isUnobstructed(box, null);
    }

    public boolean isUnobstructed(Box box, Entity entity) {
        List<Entity> list = this.getEntities(null, box);

        for (int i = 0; i < list.size(); i++) {
            Entity entity2 = list.get(i);
            if (!entity2.removed && entity2.blocksBuilding && entity2 != entity && (entity == null || entity.vehicle != entity2 && entity.rider != entity2)) {
                return false;
            }
        }

        return true;
    }

    public boolean containsNonAir(Box box) {
        int i = MathHelper.floor(box.minX);
        int j = MathHelper.floor(box.maxX);
        int k = MathHelper.floor(box.minY);
        int l = MathHelper.floor(box.maxY);
        int m = MathHelper.floor(box.minZ);
        int n = MathHelper.floor(box.maxZ);
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int o = i; o <= j; o++) {
            for (int p = k; p <= l; p++) {
                for (int q = m; q <= n; q++) {
                    Block block = this.getBlockState(mutable.set(o, p, q)).getBlock();
                    if (block.getMaterial() != Material.AIR) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public boolean containsLiquid(Box box) {
        int i = MathHelper.floor(box.minX);
        int j = MathHelper.floor(box.maxX);
        int k = MathHelper.floor(box.minY);
        int l = MathHelper.floor(box.maxY);
        int m = MathHelper.floor(box.minZ);
        int n = MathHelper.floor(box.maxZ);
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int o = i; o <= j; o++) {
            for (int p = k; p <= l; p++) {
                for (int q = m; q <= n; q++) {
                    Block block = this.getBlockState(mutable.set(o, p, q)).getBlock();
                    if (block.getMaterial().isLiquid()) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public boolean containsFireSource(Box box) {
        int i = MathHelper.floor(box.minX);
        int j = MathHelper.floor(box.maxX + 1.0);
        int k = MathHelper.floor(box.minY);
        int l = MathHelper.floor(box.maxY + 1.0);
        int m = MathHelper.floor(box.minZ);
        int n = MathHelper.floor(box.maxZ + 1.0);
        if (this.isAreaLoaded(i, k, m, j, l, n, true)) {
            BlockPos.Mutable mutable = new BlockPos.Mutable();

            for (int o = i; o < j; o++) {
                for (int p = k; p < l; p++) {
                    for (int q = m; q < n; q++) {
                        Block block = this.getBlockState(mutable.set(o, p, q)).getBlock();
                        if (block == Blocks.FIRE || block == Blocks.FLOWING_LAVA || block == Blocks.LAVA) {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    public boolean applyLiquidDrag(Box box, Material material, Entity entity) {
        int i = MathHelper.floor(box.minX);
        int j = MathHelper.floor(box.maxX + 1.0);
        int k = MathHelper.floor(box.minY);
        int l = MathHelper.floor(box.maxY + 1.0);
        int m = MathHelper.floor(box.minZ);
        int n = MathHelper.floor(box.maxZ + 1.0);
        if (!this.isAreaLoaded(i, k, m, j, l, n, true)) {
            return false;
        }

        boolean bl = false;
        Vec3d vec3d = new Vec3d(0.0, 0.0, 0.0);
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int o = i; o < j; o++) {
            for (int p = k; p < l; p++) {
                for (int q = m; q < n; q++) {
                    mutable.set(o, p, q);
                    BlockState blockState = this.getBlockState(mutable);
                    Block block = blockState.getBlock();
                    if (block.getMaterial() == material) {
                        double d = p + 1 - LiquidBlock.getHeightLoss(blockState.get(LiquidBlock.LEVEL));
                        if (l >= d) {
                            bl = true;
                            vec3d = block.applyMaterialDrag(this, mutable, entity, vec3d);
                        }
                    }
                }
            }
        }

        if (vec3d.length() > 0.0 && entity.hasLiquidCollision()) {
            vec3d = vec3d.normalize();
            double e = 0.014;
            entity.velocityX = entity.velocityX + vec3d.x * e;
            entity.velocityY = entity.velocityY + vec3d.y * e;
            entity.velocityZ = entity.velocityZ + vec3d.z * e;
        }

        return bl;
    }

    public boolean containsMaterial(Box box, Material material) {
        int i = MathHelper.floor(box.minX);
        int j = MathHelper.floor(box.maxX + 1.0);
        int k = MathHelper.floor(box.minY);
        int l = MathHelper.floor(box.maxY + 1.0);
        int m = MathHelper.floor(box.minZ);
        int n = MathHelper.floor(box.maxZ + 1.0);
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int o = i; o < j; o++) {
            for (int p = k; p < l; p++) {
                for (int q = m; q < n; q++) {
                    if (this.getBlockState(mutable.set(o, p, q)).getBlock().getMaterial() == material) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public boolean containsLiquid(Box box, Material material) {
        int i = MathHelper.floor(box.minX);
        int j = MathHelper.floor(box.maxX + 1.0);
        int k = MathHelper.floor(box.minY);
        int l = MathHelper.floor(box.maxY + 1.0);
        int m = MathHelper.floor(box.minZ);
        int n = MathHelper.floor(box.maxZ + 1.0);
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int o = i; o < j; o++) {
            for (int p = k; p < l; p++) {
                for (int q = m; q < n; q++) {
                    BlockState blockState = this.getBlockState(mutable.set(o, p, q));
                    Block block = blockState.getBlock();
                    if (block.getMaterial() == material) {
                        int r = blockState.get(LiquidBlock.LEVEL);
                        double d = p + 1;
                        if (r < 8) {
                            d = p + 1 - r / 8.0;
                        }

                        if (d >= box.minY) {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    public Explosion explode(Entity entity, double d, double e, double f, float g, boolean bl) {
        return this.explode(entity, d, e, f, g, false, bl);
    }

    public Explosion explode(Entity entity, double d, double e, double f, float g, boolean bl, boolean bl2) {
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

    public boolean extinguishFire(PlayerEntity playerEntity, BlockPos blockPos, Direction direction) {
        blockPos = blockPos.offset(direction);
        if (this.getBlockState(blockPos).getBlock() == Blocks.FIRE) {
            this.doEvent(playerEntity, 1004, blockPos, 0);
            this.removeBlock(blockPos);
            return true;
        } else {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    public String getDebugInfo() {
        return "All: " + this.entities.size();
    }

    @Environment(EnvType.CLIENT)
    public String getChunkSourceDebugInfo() {
        return this.chunkSource.getDebugInfo();
    }

    @Override
    public BlockEntity getBlockEntity(BlockPos blockPos) {
        if (!this.contains(blockPos)) {
            return null;
        }

        BlockEntity blockEntity = null;
        if (this.isTickingBlockEntities) {
            for (int i = 0; i < this.pendingBlockEntities.size(); i++) {
                BlockEntity blockEntity2 = this.pendingBlockEntities.get(i);
                if (!blockEntity2.isRemoved() && blockEntity2.getPos().equals(blockPos)) {
                    blockEntity = blockEntity2;
                    break;
                }
            }
        }

        if (blockEntity == null) {
            blockEntity = this.getChunk(blockPos).getBlockEntity(blockPos, WorldChunk.BlockEntityCreationType.IMMEDIATE);
        }

        if (blockEntity == null) {
            for (int j = 0; j < this.pendingBlockEntities.size(); j++) {
                BlockEntity blockEntity3 = this.pendingBlockEntities.get(j);
                if (!blockEntity3.isRemoved() && blockEntity3.getPos().equals(blockPos)) {
                    blockEntity = blockEntity3;
                    break;
                }
            }
        }

        return blockEntity;
    }

    public void setBlockEntity(BlockPos blockPos, BlockEntity blockEntity) {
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
                this.addBlockEntity(blockEntity);
                this.getChunk(blockPos).setBlockEntity(blockPos, blockEntity);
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
        BlockState blockState = this.getBlockState(blockPos);
        Box box = blockState.getBlock().getCollisionShape(this, blockPos, blockState);
        return box != null && box.getAverageSideLength() >= 1.0;
    }

    public static boolean hasSolidTop(WorldView worldView, BlockPos blockPos) {
        BlockState blockState = worldView.getBlockState(blockPos);
        Block block = blockState.getBlock();
        if (block.getMaterial().isSolidBlocking() && block.isCube()) {
            return true;
        } else if (block instanceof StairsBlock) {
            return blockState.get(StairsBlock.HALF) == StairsBlock.Half.TOP;
        } else if (block instanceof SlabBlock) {
            return blockState.get(SlabBlock.HALF) == SlabBlock.Half.TOP;
        } else if (block instanceof HopperBlock) {
            return true;
        } else {
            return block instanceof SnowLayerBlock ? blockState.get(SnowLayerBlock.LAYERS) == 7 : false;
        }
    }

    public boolean isSolidBlockingCube(BlockPos blockPos, boolean bl) {
        if (!this.contains(blockPos)) {
            return bl;
        }

        WorldChunk worldChunk = this.chunkSource.getChunk(blockPos);
        if (worldChunk.isEmpty()) {
            return bl;
        }

        Block block = this.getBlockState(blockPos).getBlock();
        return block.getMaterial().isSolidBlocking() && block.isCube();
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

    protected void tickWeather() {
        if (!this.dimension.hasNoSky()) {
            if (!this.isClient) {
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

                this.prevThunder = this.thunder;
                if (this.data.isThundering()) {
                    this.thunder = (float)(this.thunder + 0.01);
                } else {
                    this.thunder = (float)(this.thunder - 0.01);
                }

                this.thunder = MathHelper.clamp(this.thunder, 0.0F, 1.0F);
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

    protected void purgeTickingChunks() {
        this.tickingChunks.clear();
        this.profiler.push("buildList");

        for (int i = 0; i < this.players.size(); i++) {
            PlayerEntity playerEntity = this.players.get(i);
            int j = MathHelper.floor(playerEntity.x / 16.0);
            int k = MathHelper.floor(playerEntity.z / 16.0);
            int l = this.getChunkViewDistance();

            for (int m = -l; m <= l; m++) {
                for (int n = -l; n <= l; n++) {
                    this.tickingChunks.add(new ChunkPos(m + j, n + k));
                }
            }
        }

        this.profiler.pop();
        if (this.ambientSoundCooldown > 0) {
            this.ambientSoundCooldown--;
        }

        this.profiler.push("playerCheckLight");
        if (!this.players.isEmpty()) {
            int o = this.random.nextInt(this.players.size());
            PlayerEntity playerEntity2 = this.players.get(o);
            int p = MathHelper.floor(playerEntity2.x) + this.random.nextInt(11) - 5;
            int q = MathHelper.floor(playerEntity2.y) + this.random.nextInt(11) - 5;
            int r = MathHelper.floor(playerEntity2.z) + this.random.nextInt(11) - 5;
            this.checkLight(new BlockPos(p, q, r));
        }

        this.profiler.pop();
    }

    protected abstract int getChunkViewDistance();

    protected void tickAmbienceAndLight(int i, int j, WorldChunk worldChunk) {
        this.profiler.swap("moodSound");
        if (this.ambientSoundCooldown == 0 && !this.isClient) {
            this.randomTickLCG = this.randomTickLCG * 3 + 1013904223;
            int k = this.randomTickLCG >> 2;
            int l = k & 15;
            int m = k >> 8 & 15;
            int n = k >> 16 & 0xFF;
            BlockPos blockPos = new BlockPos(l, n, m);
            Block block = worldChunk.getBlock(blockPos);
            l += i;
            m += j;
            if (block.getMaterial() == Material.AIR && this.getActualLight(blockPos) <= this.random.nextInt(8) && this.getLight(LightType.SKY, blockPos) <= 0) {
                PlayerEntity playerEntity = this.getNearestPlayer(l + 0.5, n + 0.5, m + 0.5, 8.0);
                if (playerEntity != null && playerEntity.squaredDistanceTo(l + 0.5, n + 0.5, m + 0.5) > 4.0) {
                    this.playSound(l + 0.5, n + 0.5, m + 0.5, "ambient.cave.cave", 0.7F, 0.8F + this.random.nextFloat() * 0.2F);
                    this.ambientSoundCooldown = this.random.nextInt(12000) + 6000;
                }
            }
        }

        this.profiler.swap("checkLight");
        worldChunk.checkBorderLight();
    }

    protected void tickChunks() {
        this.purgeTickingChunks();
    }

    public void tickBlockNow(Block block, BlockPos blockPos, Random random) {
        this.doTicksImmediately = true;
        block.tick(this, blockPos, this.getBlockState(blockPos), random);
        this.doTicksImmediately = false;
    }

    public boolean canFreeze(BlockPos blockPos) {
        return this.canFreeze(blockPos, false);
    }

    public boolean canFreezeNaturally(BlockPos blockPos) {
        return this.canFreeze(blockPos, true);
    }

    public boolean canFreeze(BlockPos blockPos, boolean bl) {
        Biome biome = this.getBiome(blockPos);
        float f = biome.getTemperature(blockPos);
        if (f > 0.15F) {
            return false;
        }

        if (blockPos.getY() >= 0 && blockPos.getY() < 256 && this.getLight(LightType.BLOCK, blockPos) < 10) {
            BlockState blockState = this.getBlockState(blockPos);
            Block block = blockState.getBlock();
            if ((block == Blocks.WATER || block == Blocks.FLOWING_WATER) && blockState.get(LiquidBlock.LEVEL) == 0) {
                if (!bl) {
                    return true;
                }

                boolean bl2 = this.isWater(blockPos.west())
                    && this.isWater(blockPos.east())
                    && this.isWater(blockPos.north())
                    && this.isWater(blockPos.south());
                if (!bl2) {
                    return true;
                }
            }
        }

        return false;
    }

    private boolean isWater(BlockPos blockPos) {
        return this.getBlockState(blockPos).getBlock().getMaterial() == Material.WATER;
    }

    public boolean canSnowFall(BlockPos blockPos, boolean bl) {
        Biome biome = this.getBiome(blockPos);
        float f = biome.getTemperature(blockPos);
        if (f > 0.15F) {
            return false;
        }

        if (!bl) {
            return true;
        }

        if (blockPos.getY() >= 0 && blockPos.getY() < 256 && this.getLight(LightType.BLOCK, blockPos) < 10) {
            Block block = this.getBlockState(blockPos).getBlock();
            if (block.getMaterial() == Material.AIR && Blocks.SNOW_LAYER.canBePlaced(this, blockPos)) {
                return true;
            }
        }

        return false;
    }

    public boolean checkLight(BlockPos blockPos) {
        boolean bl = false;
        if (!this.dimension.hasNoSky()) {
            bl |= this.updateLight(LightType.SKY, blockPos);
        }

        return bl | this.updateLight(LightType.BLOCK, blockPos);
    }

    private int findLight(BlockPos blockPos, LightType lightType) {
        if (lightType == LightType.SKY && this.hasSkyAccess(blockPos)) {
            return 15;
        }

        Block block = this.getBlockState(blockPos).getBlock();
        int i = lightType == LightType.SKY ? 0 : block.getLight();
        int j = block.getOpacity();
        if (j >= 15 && block.getLight() > 0) {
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

        for (Direction direction : Direction.values()) {
            BlockPos blockPos2 = blockPos.offset(direction);
            int m = this.getLight(lightType, blockPos2) - j;
            if (m > i) {
                i = m;
            }

            if (i >= 14) {
                return i;
            }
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
                            BlockPos.Mutable mutable = new BlockPos.Mutable();

                            for (Direction direction : Direction.values()) {
                                int ab = q + direction.getOffsetX();
                                int bb = r + direction.getOffsetY();
                                int cb = s + direction.getOffsetZ();
                                mutable.set(ab, bb, cb);
                                int db = Math.max(1, this.getBlockState(mutable).getBlock().getOpacity());
                                u = this.getLight(lightType, mutable);
                                if (u == t - db && j < this.lightPropagation.length) {
                                    this.lightPropagation[j++] = ab - m + 32 | bb - n + 32 << 6 | cb - o + 32 << 12 | t - db << 18;
                                }
                            }
                        }
                    }
                }
            }

            i = 0;
        }

        this.profiler.pop();
        this.profiler.push("checkedPosition < toCheckCount");

        while (i < j) {
            int eb = this.lightPropagation[i++];
            int fb = (eb & 63) - 32 + m;
            int gb = (eb >> 6 & 63) - 32 + n;
            int hb = (eb >> 12 & 63) - 32 + o;
            BlockPos blockPos3 = new BlockPos(fb, gb, hb);
            int ib = this.getLight(lightType, blockPos3);
            int jb = this.findLight(blockPos3, lightType);
            if (jb != ib) {
                this.setLight(lightType, blockPos3, jb);
                if (jb > ib) {
                    int kb = Math.abs(fb - m);
                    int lb = Math.abs(gb - n);
                    int mb = Math.abs(hb - o);
                    boolean bl = j < this.lightPropagation.length - 6;
                    if (kb + lb + mb < 17 && bl) {
                        if (this.getLight(lightType, blockPos3.west()) < jb) {
                            this.lightPropagation[j++] = fb - 1 - m + 32 + (gb - n + 32 << 6) + (hb - o + 32 << 12);
                        }

                        if (this.getLight(lightType, blockPos3.east()) < jb) {
                            this.lightPropagation[j++] = fb + 1 - m + 32 + (gb - n + 32 << 6) + (hb - o + 32 << 12);
                        }

                        if (this.getLight(lightType, blockPos3.down()) < jb) {
                            this.lightPropagation[j++] = fb - m + 32 + (gb - 1 - n + 32 << 6) + (hb - o + 32 << 12);
                        }

                        if (this.getLight(lightType, blockPos3.up()) < jb) {
                            this.lightPropagation[j++] = fb - m + 32 + (gb + 1 - n + 32 << 6) + (hb - o + 32 << 12);
                        }

                        if (this.getLight(lightType, blockPos3.north()) < jb) {
                            this.lightPropagation[j++] = fb - m + 32 + (gb - n + 32 << 6) + (hb - 1 - o + 32 << 12);
                        }

                        if (this.getLight(lightType, blockPos3.south()) < jb) {
                            this.lightPropagation[j++] = fb - m + 32 + (gb - n + 32 << 6) + (hb + 1 - o + 32 << 12);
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

    public List<ScheduledTick> getScheduledTicks(WorldChunk worldChunk, boolean bl) {
        return null;
    }

    public List<ScheduledTick> getScheduledTicks(StructureBox structureBox, boolean bl) {
        return null;
    }

    public List<Entity> getEntities(Entity entity, Box box) {
        return this.getEntities(entity, box, EntityFilter.NOT_SPECTATOR);
    }

    public List<Entity> getEntities(Entity entity, Box box, Predicate<? super Entity> predicate) {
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

    public <T extends Entity> List<T> getEntities(Class<? extends T> class_, Predicate<? super T> predicate) {
        List<T> list = Lists.newArrayList();

        for (Entity entity : this.entities) {
            if (class_.isAssignableFrom(entity.getClass()) && predicate.apply((T)entity)) {
                list.add((T)entity);
            }
        }

        return list;
    }

    public <T extends Entity> List<T> getPlayers(Class<? extends T> class_, Predicate<? super T> predicate) {
        List<T> list = Lists.newArrayList();

        for (Entity entity : this.players) {
            if (class_.isAssignableFrom(entity.getClass()) && predicate.apply((T)entity)) {
                list.add((T)entity);
            }
        }

        return list;
    }

    public <T extends Entity> List<T> getEntitiesOfType(Class<? extends T> class_, Box box) {
        return this.getEntitiesOfType(class_, box, EntityFilter.NOT_SPECTATOR);
    }

    public <T extends Entity> List<T> getEntitiesOfType(Class<? extends T> class_, Box box, Predicate<? super T> predicate) {
        int i = MathHelper.floor((box.minX - 2.0) / 16.0);
        int j = MathHelper.floor((box.maxX + 2.0) / 16.0);
        int k = MathHelper.floor((box.minZ - 2.0) / 16.0);
        int l = MathHelper.floor((box.maxZ + 2.0) / 16.0);
        List<T> list = Lists.newArrayList();

        for (int m = i; m <= j; m++) {
            for (int n = k; n <= l; n++) {
                if (this.isChunkLoadedAt(m, n, true)) {
                    this.getChunkAt(m, n).getEntitiesOfType(class_, box, list, predicate);
                }
            }
        }

        return list;
    }

    public <T extends Entity> T getNearestEntity(Class<? extends T> class_, Box box, T entity) {
        List<T> list = this.getEntitiesOfType(class_, box);
        T entity2 = null;
        double d = Double.MAX_VALUE;

        for (int i = 0; i < list.size(); i++) {
            T entity3 = (T)list.get(i);
            if (entity3 != entity && EntityFilter.NOT_SPECTATOR.apply(entity3)) {
                double e = entity.squaredDistanceTo(entity3);
                if (!(e > d)) {
                    entity2 = entity3;
                    d = e;
                }
            }
        }

        return entity2;
    }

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

    public boolean canPlace(Block block, BlockPos blockPos, boolean bl, Direction direction, Entity entity, ItemStack itemStack) {
        Block block2 = this.getBlockState(blockPos).getBlock();
        Box box = bl ? null : block.getCollisionShape(this, blockPos, block.defaultState());
        if (box != null && !this.isUnobstructed(box, entity)) {
            return false;
        } else {
            return block2.getMaterial() == Material.DECORATION && block == Blocks.ANVIL
                ? true
                : block2.getMaterial().isReplaceable() && block.canBePlaced(this, blockPos, direction, itemStack);
        }
    }

    public int getSeaLevel() {
        return this.seaLevel;
    }

    public void setSeaLevel(int i) {
        this.seaLevel = i;
    }

    @Override
    public int getDirectSignal(BlockPos blockPos, Direction direction) {
        BlockState blockState = this.getBlockState(blockPos);
        return blockState.getBlock().getDirectSignal(this, blockPos, blockState, direction);
    }

    @Override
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
        Block block = blockState.getBlock();
        return block.isSolid() ? this.getDirectNeighborSignal(blockPos) : block.getSignal(this, blockPos, blockState, direction);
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
            int l = this.getSignal(blockPos.offset(direction), direction);
            if (l >= 15) {
                return 15;
            }

            if (l > i) {
                i = l;
            }
        }

        return i;
    }

    public PlayerEntity getNearestPlayer(Entity entity, double d) {
        return this.getNearestPlayer(entity.x, entity.y, entity.z, d);
    }

    public PlayerEntity getNearestPlayer(double d, double e, double f, double g) {
        double h = -1.0;
        PlayerEntity playerEntity = null;

        for (int i = 0; i < this.players.size(); i++) {
            PlayerEntity playerEntity2 = this.players.get(i);
            if (EntityFilter.NOT_SPECTATOR.apply(playerEntity2)) {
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
            if (EntityFilter.NOT_SPECTATOR.apply(playerEntity)) {
                double h = playerEntity.squaredDistanceTo(d, e, f);
                if (g < 0.0 || h < g * g) {
                    return true;
                }
            }
        }

        return false;
    }

    public PlayerEntity getNearestPlayer(Entity entity, double d, double e) {
        return this.getNearestPlayer(entity.x, entity.y, entity.z, d, e);
    }

    public PlayerEntity getNearestPlayer(BlockPos blockPos, double d, double e) {
        return this.getNearestPlayer(blockPos.getX() + 0.5F, blockPos.getY() + 0.5F, blockPos.getZ() + 0.5F, d, e);
    }

    public PlayerEntity getNearestPlayer(double d, double e, double f, double g, double h) {
        double i = -1.0;
        PlayerEntity playerEntity = null;

        for (int j = 0; j < this.players.size(); j++) {
            PlayerEntity playerEntity2 = this.players.get(j);
            if (!playerEntity2.abilities.invulnerable && playerEntity2.isAlive() && !playerEntity2.isSpectator()) {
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

                if ((h < 0.0 || Math.abs(playerEntity2.y - e) < h * h) && (g < 0.0 || k < l * l) && (i == -1.0 || k < i)) {
                    i = k;
                    playerEntity = playerEntity2;
                }
            }
        }

        return playerEntity;
    }

    public PlayerEntity getPlayer(String string) {
        for (int i = 0; i < this.players.size(); i++) {
            PlayerEntity playerEntity = this.players.get(i);
            if (string.equals(playerEntity.getName())) {
                return playerEntity;
            }
        }

        return null;
    }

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

        for (int l = i - k; l <= i + k; l++) {
            for (int m = j - k; m <= j + k; m++) {
                this.getChunkAt(l, m);
            }
        }

        if (!this.entities.contains(entity)) {
            this.entities.add(entity);
        }
    }

    public void doEntityEvent(Entity entity, byte b) {
    }

    public ChunkSource getChunkSource() {
        return this.chunkSource;
    }

    public void addBlockEvent(BlockPos blockPos, Block block, int i, int j) {
        block.doEvent(this, blockPos, this.getBlockState(blockPos), i, j);
    }

    public WorldStorage getStorage() {
        return this.storage;
    }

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
        } else if (this.getPrecipitationHeight(blockPos).getY() > blockPos.getY()) {
            return false;
        } else {
            Biome biome = this.getBiome(blockPos);
            if (biome.isSnowy()) {
                return false;
            } else {
                return this.canSnowFall(blockPos, false) ? false : biome.isRainy();
            }
        }
    }

    public boolean isHumid(BlockPos blockPos) {
        Biome biome = this.getBiome(blockPos);
        return biome.isHumid();
    }

    public SavedDataStorage getSavedDataStorage() {
        return this.savedDataStorage;
    }

    public void setSavedData(String string, SavedData savedData) {
        this.savedDataStorage.set(string, savedData);
    }

    public SavedData loadSavedData(Class<? extends SavedData> class_, String string) {
        return this.savedDataStorage.load(class_, string);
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

    public void doEvent(PlayerEntity playerEntity, int i, BlockPos blockPos, int j) {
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
        return this.dimension.hasNoSky() ? 128 : 256;
    }

    public Random setRandomSeed(int i, int j, int k) {
        long l = i * 341873128712L + j * 132897987541L + this.getData().getSeed() + k;
        this.random.setSeed(l);
        return this.random;
    }

    public BlockPos findNearestStructure(String string, BlockPos blockPos) {
        return this.getChunkSource().findNearestStructure(this, string, blockPos);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isEmpty() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    public double getHorizonHeight() {
        return this.data.getGeneratorType() == WorldGeneratorType.FLAT ? 0.0 : 63.0;
    }

    public CrashReportCategory populateCrashReport(CrashReport crashReport) {
        CrashReportCategory crashReportCategory = crashReport.addCategory("Affected level", 1);
        crashReportCategory.add("Level name", this.data == null ? "????" : this.data.getName());
        crashReportCategory.add("All players", new Callable<String>() {
            public String call() {
                return World.this.players.size() + " total; " + World.this.players.toString();
            }
        });
        crashReportCategory.add("Chunk stats", new Callable<String>() {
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

    public Scoreboard getScoreboard() {
        return this.scoreboard;
    }

    @Environment(EnvType.CLIENT)
    public void addFireworksParticle(double d, double e, double f, double g, double h, double i, NbtCompound nbtCompound) {
    }

    public void updateNeighborComparators(BlockPos blockPos, Block block) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos blockPos2 = blockPos.offset(direction);
            if (this.isChunkLoaded(blockPos2)) {
                BlockState blockState = this.getBlockState(blockPos2);
                if (Blocks.COMPARATOR.isSameDiode(blockState.getBlock())) {
                    blockState.getBlock().neighborChanged(this, blockPos2, blockState, block);
                } else if (blockState.getBlock().isSolid()) {
                    blockPos2 = blockPos2.offset(direction);
                    blockState = this.getBlockState(blockPos2);
                    if (Blocks.COMPARATOR.isSameDiode(blockState.getBlock())) {
                        blockState.getBlock().neighborChanged(this, blockPos2, blockState, block);
                    }
                }
            }
        }
    }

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

    public boolean isSearchingSpawnPoint() {
        return this.searchingSpawnPoint;
    }

    public SavedVillageData getVillages() {
        return this.villages;
    }

    public WorldBorder getWorldBorder() {
        return this.worldBorder;
    }

    public boolean isSpawnChunk(int i, int j) {
        BlockPos blockPos = this.getSpawnPoint();
        int k = i * 16 + 8 - blockPos.getX();
        int l = j * 16 + 8 - blockPos.getZ();
        int m = 128;
        return k >= -m && k <= m && l >= -m && l <= m;
    }

    public int m_30836128() {
        return this.entitiesToRemove.size();
    }
}

