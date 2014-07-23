package net.minecraft.world;

import com.google.common.base.Predicate;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.HopperBlock;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.SlabBlock__Half;
import net.minecraft.block.SnowLayerBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.StairsBlock__Half;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.PathFinder;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Int2ObjectHashMap;
import net.minecraft.util.Tickable;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Plane;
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
import net.minecraft.world.village.SavedVillageData;

public abstract class World implements WorldView {
    protected boolean doTicksImmediately;
    public final List entities = Lists.newArrayList();
    protected final List entitiesToRemove = Lists.newArrayList();
    public final List blockEntities = Lists.newArrayList();
    public final List tickingBlockEntities = Lists.newArrayList();
    private final List pendingBlockEntities = Lists.newArrayList();
    private final List removedBlockEntities = Lists.newArrayList();
    public final List players = Lists.newArrayList();
    public final List globalEntities = Lists.newArrayList();
    protected final Int2ObjectHashMap entitiesById = new Int2ObjectHashMap();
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
    protected List eventListeners = Lists.newArrayList();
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
    protected Set tickingChunks = Sets.newHashSet();
    private int ambientSoundCooldown = this.random.nextInt(12000);
    protected boolean spawnAnimals = true;
    protected boolean spawnMonsters = true;
    private boolean isTickingBlockEntities;
    private final WorldBorder worldBorder;
    int[] lightPropagation = new int[32768];

    protected World(WorldStorage var1, WorldData var2, Dimension var3, Profiler var4, boolean var5) {
        this.storage = var1;
        this.profiler = var4;
        this.data = var2;
        this.dimension = var3;
        this.isClient = var5;
        this.worldBorder = var3.createWorldBorder();
    }

    public World load() {
        return this;
    }

    @Override
    public Biome getBiome(BlockPos var1) {
        if (this.isChunkLoaded(var1)) {
            WorldChunk var2 = this.getChunk(var1);

            try {
                return var2.getBiome(var1, this.dimension.getBiomeSource());
            } catch (Throwable var6) {
                CrashReport var4 = CrashReport.of(var6, "Getting biome");
                CrashReportCategory var5 = var4.addCategory("Coordinates of biome request");
                var5.add("Location", new World__74853010(this, var1));
                throw new CrashException(var4);
            }
        } else {
            return this.dimension.getBiomeSource().getBiome(var1, Biome.PLAINS);
        }
    }

    public BiomeSource getBiomeSource() {
        return this.dimension.getBiomeSource();
    }

    protected abstract ChunkSource createChunkCache();

    public void init(WorldSettings var1) {
        this.data.setInitialized(true);
    }

    @Environment(EnvType.CLIENT)
    public void resetSpawnPoint() {
        this.setSpawnPoint(new BlockPos(8, 64, 8));
    }

    public Block getSurfaceBlock(BlockPos var1) {
        BlockPos var2 = new BlockPos(var1.getX(), 63, var1.getZ());

        while (!this.isAir(var2.up())) {
            var2 = var2.up();
        }

        return this.getBlockState(var2).getBlock();
    }

    private boolean contains(BlockPos var1) {
        return var1.getX() >= -30000000
            && var1.getZ() >= -30000000
            && var1.getX() < 30000000
            && var1.getZ() < 30000000
            && var1.getY() >= 0
            && var1.getY() < 256;
    }

    @Override
    public boolean isAir(BlockPos var1) {
        return this.getBlockState(var1).getBlock().getMaterial() == Material.AIR;
    }

    public boolean isChunkLoaded(BlockPos var1) {
        return this.isChunkLoaded(var1, true);
    }

    public boolean isChunkLoaded(BlockPos var1, boolean var2) {
        return !this.contains(var1) ? false : this.isChunkLoadedAt(var1.getX() >> 4, var1.getZ() >> 4, var2);
    }

    public boolean isAreaLoaded(BlockPos var1, int var2) {
        return this.isAreaLoaded(var1, var2, true);
    }

    public boolean isAreaLoaded(BlockPos var1, int var2, boolean var3) {
        return this.isAreaLoaded(var1.getX() - var2, var1.getY() - var2, var1.getZ() - var2, var1.getX() + var2, var1.getY() + var2, var1.getZ() + var2, var3);
    }

    public boolean isAreaLoaded(BlockPos var1, BlockPos var2) {
        return this.isAreaLoaded(var1, var2, true);
    }

    public boolean isAreaLoaded(BlockPos var1, BlockPos var2, boolean var3) {
        return this.isAreaLoaded(var1.getX(), var1.getY(), var1.getZ(), var2.getX(), var2.getY(), var2.getZ(), var3);
    }

    public boolean isAreaLoaded(StructureBox var1) {
        return this.isAreaLoaded(var1, true);
    }

    public boolean isAreaLoaded(StructureBox var1, boolean var2) {
        return this.isAreaLoaded(var1.minX, var1.minY, var1.minZ, var1.maxX, var1.maxY, var1.maxZ, var2);
    }

    private boolean isAreaLoaded(int var1, int var2, int var3, int var4, int var5, int var6, boolean var7) {
        if (var5 >= 0 && var2 < 256) {
            var1 >>= 4;
            var3 >>= 4;
            var4 >>= 4;
            var6 >>= 4;

            for (int var8 = var1; var8 <= var4; var8++) {
                for (int var9 = var3; var9 <= var6; var9++) {
                    if (!this.isChunkLoadedAt(var8, var9, var7)) {
                        return false;
                    }
                }
            }

            return true;
        } else {
            return false;
        }
    }

    protected boolean isChunkLoadedAt(int var1, int var2, boolean var3) {
        return this.chunkSource.hasChunk(var1, var2) && (var3 || !this.chunkSource.getChunk(var1, var2).isEmpty());
    }

    public WorldChunk getChunk(BlockPos var1) {
        return this.getChunkAt(var1.getX() >> 4, var1.getZ() >> 4);
    }

    public WorldChunk getChunkAt(int var1, int var2) {
        return this.chunkSource.getChunk(var1, var2);
    }

    public boolean setBlockState(BlockPos var1, BlockState var2, int var3) {
        if (!this.contains(var1)) {
            return false;
        }

        if (!this.isClient && this.data.getGeneratorType() == WorldGeneratorType.DEBUG_ALL_BLOCK_STATES) {
            return false;
        }

        WorldChunk var4 = this.getChunk(var1);
        Block var5 = var2.getBlock();
        BlockState var6 = var4.setBlockState(var1, var2);
        if (var6 == null) {
            return false;
        }

        Block var7 = var6.getBlock();
        if (var5.getOpacity() != var7.getOpacity() || var5.getLight() != var7.getLight()) {
            this.profiler.push("checkLight");
            this.checkLight(var1);
            this.profiler.pop();
        }

        if ((var3 & 2) != 0 && (!this.isClient || (var3 & 4) == 0) && var4.isPopulated()) {
            this.notifyBlockChanged(var1);
        }

        if (!this.isClient && (var3 & 1) != 0) {
            this.onBlockChanged(var1, var6.getBlock());
            if (var5.isAnalogSignalSource()) {
                this.updateNeighborComparators(var1, var5);
            }
        }

        return true;
    }

    public boolean removeBlock(BlockPos var1) {
        return this.setBlockState(var1, Blocks.AIR.defaultState(), 3);
    }

    public boolean breakBlock(BlockPos var1, boolean var2) {
        BlockState var3 = this.getBlockState(var1);
        Block var4 = var3.getBlock();
        if (var4.getMaterial() == Material.AIR) {
            return false;
        }

        this.doEvent(2001, var1, Block.serialize(var3));
        if (var2) {
            var4.dropItems(this, var1, var3, 0);
        }

        return this.setBlockState(var1, Blocks.AIR.defaultState(), 3);
    }

    public boolean setBlockState(BlockPos var1, BlockState var2) {
        return this.setBlockState(var1, var2, 3);
    }

    public void notifyBlockChanged(BlockPos var1) {
        for (int var2 = 0; var2 < this.eventListeners.size(); var2++) {
            ((WorldEventListener)this.eventListeners.get(var2)).notifyBlockChanged(var1);
        }
    }

    public void onBlockChanged(BlockPos var1, Block var2) {
        if (this.data.getGeneratorType() != WorldGeneratorType.DEBUG_ALL_BLOCK_STATES) {
            this.updateNeighbors(var1, var2);
        }
    }

    public void onHeightMapChanged(int var1, int var2, int var3, int var4) {
        if (var3 > var4) {
            int var5 = var4;
            var4 = var3;
            var3 = var5;
        }

        if (!this.dimension.hasNoSky()) {
            for (int var6 = var3; var6 <= var4; var6++) {
                this.updateLight(LightType.SKY, new BlockPos(var1, var6, var2));
            }
        }

        this.notifyRegionChanged(var1, var3, var2, var1, var4, var2);
    }

    public void notifyRegionChanged(BlockPos var1, BlockPos var2) {
        this.notifyRegionChanged(var1.getX(), var1.getY(), var1.getZ(), var2.getX(), var2.getY(), var2.getZ());
    }

    public void notifyRegionChanged(int var1, int var2, int var3, int var4, int var5, int var6) {
        for (int var7 = 0; var7 < this.eventListeners.size(); var7++) {
            ((WorldEventListener)this.eventListeners.get(var7)).notifyRegionChanged(var1, var2, var3, var4, var5, var6);
        }
    }

    public void updateNeighbors(BlockPos var1, Block var2) {
        this.neighborChanged(var1.west(), var2);
        this.neighborChanged(var1.east(), var2);
        this.neighborChanged(var1.down(), var2);
        this.neighborChanged(var1.up(), var2);
        this.neighborChanged(var1.north(), var2);
        this.neighborChanged(var1.south(), var2);
    }

    public void updateNeighborsExcept(BlockPos var1, Block var2, Direction var3) {
        if (var3 != Direction.WEST) {
            this.neighborChanged(var1.west(), var2);
        }

        if (var3 != Direction.EAST) {
            this.neighborChanged(var1.east(), var2);
        }

        if (var3 != Direction.DOWN) {
            this.neighborChanged(var1.down(), var2);
        }

        if (var3 != Direction.UP) {
            this.neighborChanged(var1.up(), var2);
        }

        if (var3 != Direction.NORTH) {
            this.neighborChanged(var1.north(), var2);
        }

        if (var3 != Direction.SOUTH) {
            this.neighborChanged(var1.south(), var2);
        }
    }

    public void neighborChanged(BlockPos var1, Block var2) {
        if (!this.isClient) {
            BlockState var3 = this.getBlockState(var1);

            try {
                var3.getBlock().neighborChanged(this, var1, var3, var2);
            } catch (Throwable var7) {
                CrashReport var5 = CrashReport.of(var7, "Exception while updating neighbours");
                CrashReportCategory var6 = var5.addCategory("Block being updated");
                var6.add("Source block type", new World__34853221(this, var2));
                CrashReportCategory.addBlockDetails(var6, var1, var3);
                throw new CrashException(var5);
            }
        }
    }

    public boolean willTickThisTick(BlockPos var1, Block var2) {
        return false;
    }

    public boolean hasSkyAccess(BlockPos var1) {
        return this.getChunk(var1).hasSkyAccess(var1);
    }

    public boolean hasSkyAccessIgnoreLiquids(BlockPos var1) {
        if (var1.getY() >= 63) {
            return this.hasSkyAccess(var1);
        }

        BlockPos var2 = new BlockPos(var1.getX(), 63, var1.getZ());
        if (!this.hasSkyAccess(var2)) {
            return false;
        }

        for (BlockPos var4 = var2.down(); var4.getY() > var1.getY(); var4 = var4.down()) {
            Block var3 = this.getBlockState(var4).getBlock();
            if (var3.getOpacity() > 0 && !var3.getMaterial().isLiquid()) {
                return false;
            }
        }

        return true;
    }

    public int getActualLight(BlockPos var1) {
        if (var1.getY() < 0) {
            return 0;
        }

        if (var1.getY() >= 256) {
            var1 = new BlockPos(var1.getX(), 255, var1.getZ());
        }

        return this.getChunk(var1).getLight(var1, 0);
    }

    public int getRawBrightness(BlockPos var1) {
        return this.getRawBrightness(var1, true);
    }

    public int getRawBrightness(BlockPos var1, boolean var2) {
        if (var1.getX() < -30000000 || var1.getZ() < -30000000 || var1.getX() >= 30000000 || var1.getZ() >= 30000000) {
            return 15;
        }

        if (var2 && this.getBlockState(var1).getBlock().usesNeighborLight()) {
            int var8 = this.getRawBrightness(var1.up(), false);
            int var4 = this.getRawBrightness(var1.east(), false);
            int var5 = this.getRawBrightness(var1.west(), false);
            int var6 = this.getRawBrightness(var1.south(), false);
            int var7 = this.getRawBrightness(var1.north(), false);
            if (var4 > var8) {
                var8 = var4;
            }

            if (var5 > var8) {
                var8 = var5;
            }

            if (var6 > var8) {
                var8 = var6;
            }

            if (var7 > var8) {
                var8 = var7;
            }

            return var8;
        } else {
            if (var1.getY() < 0) {
                return 0;
            }

            if (var1.getY() >= 256) {
                var1 = new BlockPos(var1.getX(), 255, var1.getZ());
            }

            WorldChunk var3 = this.getChunk(var1);
            return var3.getLight(var1, this.ambientDarkness);
        }
    }

    public BlockPos getHeight(BlockPos var1) {
        int var2;
        if (var1.getX() >= -30000000 && var1.getZ() >= -30000000 && var1.getX() < 30000000 && var1.getZ() < 30000000) {
            if (this.isChunkLoadedAt(var1.getX() >> 4, var1.getZ() >> 4, true)) {
                var2 = this.getChunkAt(var1.getX() >> 4, var1.getZ() >> 4).getHeight(var1.getX() & 15, var1.getZ() & 15);
            } else {
                var2 = 0;
            }
        } else {
            var2 = 64;
        }

        return new BlockPos(var1.getX(), var2, var1.getZ());
    }

    public int getLowestHeight(int var1, int var2) {
        if (var1 >= -30000000 && var2 >= -30000000 && var1 < 30000000 && var2 < 30000000) {
            if (!this.isChunkLoadedAt(var1 >> 4, var2 >> 4, true)) {
                return 0;
            }

            WorldChunk var3 = this.getChunkAt(var1 >> 4, var2 >> 4);
            return var3.getLowestHeight();
        } else {
            return 64;
        }
    }

    public int getLight(LightType var1, BlockPos var2) {
        if (var2.getY() < 0) {
            var2 = new BlockPos(var2.getX(), 0, var2.getZ());
        }

        if (!this.contains(var2)) {
            return var1.defaultValue;
        }

        if (!this.isChunkLoaded(var2)) {
            return var1.defaultValue;
        }

        WorldChunk var3 = this.getChunk(var2);
        return var3.getLight(var1, var2);
    }

    @Environment(EnvType.CLIENT)
    public int getBrightness(LightType var1, BlockPos var2) {
        if (this.dimension.hasNoSky() && var1 == LightType.SKY) {
            return 0;
        }

        if (var2.getY() < 0) {
            var2 = new BlockPos(var2.getX(), 0, var2.getZ());
        }

        if (!this.contains(var2)) {
            return var1.defaultValue;
        }

        if (!this.isChunkLoaded(var2)) {
            return var1.defaultValue;
        }

        if (this.getBlockState(var2).getBlock().usesNeighborLight()) {
            int var8 = this.getLight(var1, var2.up());
            int var4 = this.getLight(var1, var2.east());
            int var5 = this.getLight(var1, var2.west());
            int var6 = this.getLight(var1, var2.south());
            int var7 = this.getLight(var1, var2.north());
            if (var4 > var8) {
                var8 = var4;
            }

            if (var5 > var8) {
                var8 = var5;
            }

            if (var6 > var8) {
                var8 = var6;
            }

            if (var7 > var8) {
                var8 = var7;
            }

            return var8;
        } else {
            WorldChunk var3 = this.getChunk(var2);
            return var3.getLight(var1, var2);
        }
    }

    public void setLight(LightType var1, BlockPos var2, int var3) {
        if (this.contains(var2)) {
            if (this.isChunkLoaded(var2)) {
                WorldChunk var4 = this.getChunk(var2);
                var4.setLight(var1, var2, var3);

                for (int var5 = 0; var5 < this.eventListeners.size(); var5++) {
                    ((WorldEventListener)this.eventListeners.get(var5)).notifyLightChanged(var2);
                }
            }
        }
    }

    public void notifyLightChanged(BlockPos var1) {
        for (int var2 = 0; var2 < this.eventListeners.size(); var2++) {
            ((WorldEventListener)this.eventListeners.get(var2)).notifyLightChanged(var1);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightColor(BlockPos var1, int var2) {
        int var3 = this.getBrightness(LightType.SKY, var1);
        int var4 = this.getBrightness(LightType.BLOCK, var1);
        if (var4 < var2) {
            var4 = var2;
        }

        return var3 << 20 | var4 << 4;
    }

    public float getBrightness(BlockPos var1) {
        return this.dimension.getBrightnessTable()[this.getRawBrightness(var1)];
    }

    @Override
    public BlockState getBlockState(BlockPos var1) {
        if (!this.contains(var1)) {
            return Blocks.AIR.defaultState();
        }

        WorldChunk var2 = this.getChunk(var1);
        return var2.getBlockState(var1);
    }

    public boolean isSunny() {
        return this.ambientDarkness < 4;
    }

    public HitResult rayTrace(Vec3d var1, Vec3d var2) {
        return this.rayTrace(var1, var2, false, false, false);
    }

    public HitResult rayTrace(Vec3d var1, Vec3d var2, boolean var3) {
        return this.rayTrace(var1, var2, var3, false, false);
    }

    public HitResult rayTrace(Vec3d var1, Vec3d var2, boolean var3, boolean var4, boolean var5) {
        if (Double.isNaN(var1.x) || Double.isNaN(var1.y) || Double.isNaN(var1.z)) {
            return null;
        }

        if (!Double.isNaN(var2.x) && !Double.isNaN(var2.y) && !Double.isNaN(var2.z)) {
            int var6 = MathHelper.floor(var2.x);
            int var7 = MathHelper.floor(var2.y);
            int var8 = MathHelper.floor(var2.z);
            int var9 = MathHelper.floor(var1.x);
            int var10 = MathHelper.floor(var1.y);
            int var11 = MathHelper.floor(var1.z);
            BlockPos var12 = new BlockPos(var9, var10, var11);
            new BlockPos(var6, var7, var8);
            BlockState var14 = this.getBlockState(var12);
            Block var15 = var14.getBlock();
            if ((!var4 || var15.getCollisionShape(this, var12, var14) != null) && var15.canRayTrace(var14, var3)) {
                HitResult var16 = var15.rayTrace(this, var12, var1, var2);
                if (var16 != null) {
                    return var16;
                }
            }

            HitResult var42 = null;
            int var43 = 200;

            while (var43-- >= 0) {
                if (Double.isNaN(var1.x) || Double.isNaN(var1.y) || Double.isNaN(var1.z)) {
                    return null;
                }

                if (var9 == var6 && var10 == var7 && var11 == var8) {
                    return var5 ? var42 : null;
                }

                boolean var44 = true;
                boolean var17 = true;
                boolean var18 = true;
                double var19 = 999.0;
                double var21 = 999.0;
                double var23 = 999.0;
                if (var6 > var9) {
                    var19 = var9 + 1.0;
                } else if (var6 < var9) {
                    var19 = var9 + 0.0;
                } else {
                    var44 = false;
                }

                if (var7 > var10) {
                    var21 = var10 + 1.0;
                } else if (var7 < var10) {
                    var21 = var10 + 0.0;
                } else {
                    var17 = false;
                }

                if (var8 > var11) {
                    var23 = var11 + 1.0;
                } else if (var8 < var11) {
                    var23 = var11 + 0.0;
                } else {
                    var18 = false;
                }

                double var25 = 999.0;
                double var27 = 999.0;
                double var29 = 999.0;
                double var31 = var2.x - var1.x;
                double var33 = var2.y - var1.y;
                double var35 = var2.z - var1.z;
                if (var44) {
                    var25 = (var19 - var1.x) / var31;
                }

                if (var17) {
                    var27 = (var21 - var1.y) / var33;
                }

                if (var18) {
                    var29 = (var23 - var1.z) / var35;
                }

                if (var25 == -0.0) {
                    var25 = -1.0E-4;
                }

                if (var27 == -0.0) {
                    var27 = -1.0E-4;
                }

                if (var29 == -0.0) {
                    var29 = -1.0E-4;
                }

                Direction var37;
                if (var25 < var27 && var25 < var29) {
                    var37 = var6 > var9 ? Direction.WEST : Direction.EAST;
                    var1 = new Vec3d(var19, var1.y + var33 * var25, var1.z + var35 * var25);
                } else if (var27 < var29) {
                    var37 = var7 > var10 ? Direction.DOWN : Direction.UP;
                    var1 = new Vec3d(var1.x + var31 * var27, var21, var1.z + var35 * var27);
                } else {
                    var37 = var8 > var11 ? Direction.NORTH : Direction.SOUTH;
                    var1 = new Vec3d(var1.x + var31 * var29, var1.y + var33 * var29, var23);
                }

                var9 = MathHelper.floor(var1.x) - (var37 == Direction.EAST ? 1 : 0);
                var10 = MathHelper.floor(var1.y) - (var37 == Direction.UP ? 1 : 0);
                var11 = MathHelper.floor(var1.z) - (var37 == Direction.SOUTH ? 1 : 0);
                var12 = new BlockPos(var9, var10, var11);
                BlockState var38 = this.getBlockState(var12);
                Block var39 = var38.getBlock();
                if (!var4 || var39.getCollisionShape(this, var12, var38) != null) {
                    if (var39.canRayTrace(var38, var3)) {
                        HitResult var40 = var39.rayTrace(this, var12, var1, var2);
                        if (var40 != null) {
                            return var40;
                        }
                    } else {
                        var42 = new HitResult(HitResult__Type.MISS, var1, var37, var12);
                    }
                }
            }

            return var5 ? var42 : null;
        } else {
            return null;
        }
    }

    public void playSound(Entity var1, String var2, float var3, float var4) {
        for (int var5 = 0; var5 < this.eventListeners.size(); var5++) {
            ((WorldEventListener)this.eventListeners.get(var5)).playSound(var2, var1.x, var1.y, var1.z, var3, var4);
        }
    }

    public void playSound(PlayerEntity var1, String var2, float var3, float var4) {
        for (int var5 = 0; var5 < this.eventListeners.size(); var5++) {
            ((WorldEventListener)this.eventListeners.get(var5)).playSound(var1, var2, var1.x, var1.y, var1.z, var3, var4);
        }
    }

    public void playSound(double var1, double var3, double var5, String var7, float var8, float var9) {
        for (int var10 = 0; var10 < this.eventListeners.size(); var10++) {
            ((WorldEventListener)this.eventListeners.get(var10)).playSound(var7, var1, var3, var5, var8, var9);
        }
    }

    public void playSound(double var1, double var3, double var5, String var7, float var8, float var9, boolean var10) {
    }

    public void playRecordMusic(BlockPos var1, String var2) {
        for (int var3 = 0; var3 < this.eventListeners.size(); var3++) {
            ((WorldEventListener)this.eventListeners.get(var3)).playRecordMusic(var2, var1);
        }
    }

    public void addParticle(ParticleType var1, double var2, double var4, double var6, double var8, double var10, double var12, int... var14) {
        this.addParticle(var1.getId(), var1.ignoreDistance(), var2, var4, var6, var8, var10, var12, var14);
    }

    @Environment(EnvType.CLIENT)
    public void addParticle(ParticleType var1, boolean var2, double var3, double var5, double var7, double var9, double var11, double var13, int... var15) {
        this.addParticle(var1.getId(), var1.ignoreDistance() | var2, var3, var5, var7, var9, var11, var13, var15);
    }

    private void addParticle(int var1, boolean var2, double var3, double var5, double var7, double var9, double var11, double var13, int... var15) {
        for (int var16 = 0; var16 < this.eventListeners.size(); var16++) {
            ((WorldEventListener)this.eventListeners.get(var16)).addParticle(var1, var2, var3, var5, var7, var9, var11, var13, var15);
        }
    }

    public boolean addGlobalEntity(Entity var1) {
        this.globalEntities.add(var1);
        return true;
    }

    public boolean addEntity(Entity var1) {
        int var2 = MathHelper.floor(var1.x / 16.0);
        int var3 = MathHelper.floor(var1.z / 16.0);
        boolean var4 = var1.teleporting;
        if (var1 instanceof PlayerEntity) {
            var4 = true;
        }

        if (!var4 && !this.isChunkLoadedAt(var2, var3, true)) {
            return false;
        }

        if (var1 instanceof PlayerEntity) {
            PlayerEntity var5 = (PlayerEntity)var1;
            this.players.add(var5);
            this.updatePlayersSleepingStatus();
        }

        this.getChunkAt(var2, var3).addEntity(var1);
        this.entities.add(var1);
        this.notifyEntityAdded(var1);
        return true;
    }

    protected void notifyEntityAdded(Entity var1) {
        for (int var2 = 0; var2 < this.eventListeners.size(); var2++) {
            ((WorldEventListener)this.eventListeners.get(var2)).notifyEntityAdded(var1);
        }
    }

    protected void notifyEntityRemoved(Entity var1) {
        for (int var2 = 0; var2 < this.eventListeners.size(); var2++) {
            ((WorldEventListener)this.eventListeners.get(var2)).notifyEntityRemoved(var1);
        }
    }

    public void removeEntity(Entity var1) {
        if (var1.rider != null) {
            var1.rider.startRiding(null);
        }

        if (var1.vehicle != null) {
            var1.startRiding(null);
        }

        var1.remove();
        if (var1 instanceof PlayerEntity) {
            this.players.remove(var1);
            this.updatePlayersSleepingStatus();
            this.notifyEntityRemoved(var1);
        }
    }

    public void removeEntityNow(Entity var1) {
        var1.remove();
        if (var1 instanceof PlayerEntity) {
            this.players.remove(var1);
            this.updatePlayersSleepingStatus();
        }

        int var2 = var1.chunkX;
        int var3 = var1.chunkZ;
        if (var1.inChunk && this.isChunkLoadedAt(var2, var3, true)) {
            this.getChunkAt(var2, var3).removeEntity(var1);
        }

        this.entities.remove(var1);
        this.notifyEntityRemoved(var1);
    }

    public void addEventListener(WorldEventListener var1) {
        this.eventListeners.add(var1);
    }

    @Environment(EnvType.CLIENT)
    public void removeEventListener(WorldEventListener var1) {
        this.eventListeners.remove(var1);
    }

    public List getCollisions(Entity var1, Box var2) {
        ArrayList var3 = Lists.newArrayList();
        int var4 = MathHelper.floor(var2.minX);
        int var5 = MathHelper.floor(var2.maxX + 1.0);
        int var6 = MathHelper.floor(var2.minY);
        int var7 = MathHelper.floor(var2.maxY + 1.0);
        int var8 = MathHelper.floor(var2.minZ);
        int var9 = MathHelper.floor(var2.maxZ + 1.0);

        for (int var10 = var4; var10 < var5; var10++) {
            for (int var11 = var8; var11 < var9; var11++) {
                if (this.isChunkLoaded(new BlockPos(var10, 64, var11))) {
                    for (int var12 = var6 - 1; var12 < var7; var12++) {
                        BlockPos var13 = new BlockPos(var10, var12, var11);
                        boolean var14 = var1.isOutsideWorldBorder();
                        boolean var15 = this.isWithinBorder(this.getWorldBorder(), var1);
                        if (var14 && var15) {
                            var1.setOutsideWorldBorder(false);
                        } else if (!var14 && !var15) {
                            var1.setOutsideWorldBorder(true);
                        }

                        BlockState var16;
                        if (!this.getWorldBorder().contains(var13) && var15) {
                            var16 = Blocks.STONE.defaultState();
                        } else {
                            var16 = this.getBlockState(var13);
                        }

                        var16.getBlock().addCollisions(this, var13, var16, var2, var3, var1);
                    }
                }
            }
        }

        double var17 = 0.25;
        List var18 = this.getEntities(var1, var2.grown(var17, var17, var17));

        for (int var19 = 0; var19 < var18.size(); var19++) {
            if (var1.rider != var18 && var1.vehicle != var18) {
                Box var20 = ((Entity)var18.get(var19)).getCollisionShape();
                if (var20 != null && var20.intersects(var2)) {
                    var3.add(var20);
                }

                var20 = var1.getCollisionAgainstShape((Entity)var18.get(var19));
                if (var20 != null && var20.intersects(var2)) {
                    var3.add(var20);
                }
            }
        }

        return var3;
    }

    public boolean isWithinBorder(WorldBorder var1, Entity var2) {
        double var3 = var1.getMinX();
        double var5 = var1.getMinZ();
        double var7 = var1.getMaxX();
        double var9 = var1.getMaxZ();
        if (var2.isOutsideWorldBorder()) {
            var3++;
            var5++;
            var7--;
            var9--;
        } else {
            var3--;
            var5--;
            var7++;
            var9++;
        }

        return var2.x > var3 && var2.x < var7 && var2.z > var5 && var2.z < var9;
    }

    public List getBlockCollisions(Box var1) {
        ArrayList var2 = Lists.newArrayList();
        int var3 = MathHelper.floor(var1.minX);
        int var4 = MathHelper.floor(var1.maxX + 1.0);
        int var5 = MathHelper.floor(var1.minY);
        int var6 = MathHelper.floor(var1.maxY + 1.0);
        int var7 = MathHelper.floor(var1.minZ);
        int var8 = MathHelper.floor(var1.maxZ + 1.0);

        for (int var9 = var3; var9 < var4; var9++) {
            for (int var10 = var7; var10 < var8; var10++) {
                if (this.isChunkLoaded(new BlockPos(var9, 64, var10))) {
                    for (int var11 = var5 - 1; var11 < var6; var11++) {
                        BlockPos var13 = new BlockPos(var9, var11, var10);
                        BlockState var12;
                        if (var9 >= -30000000 && var9 < 30000000 && var10 >= -30000000 && var10 < 30000000) {
                            var12 = this.getBlockState(var13);
                        } else {
                            var12 = Blocks.BEDROCK.defaultState();
                        }

                        var12.getBlock().addCollisions(this, var13, var12, var1, var2, null);
                    }
                }
            }
        }

        return var2;
    }

    public int calculateAmbientDarkness(float var1) {
        float var2 = this.getTimeOfDay(var1);
        float var3 = 1.0F - (MathHelper.cos(var2 * (float) Math.PI * 2.0F) * 2.0F + 0.5F);
        var3 = MathHelper.clamp(var3, 0.0F, 1.0F);
        var3 = 1.0F - var3;
        var3 = (float)(var3 * (1.0 - this.getRain(var1) * 5.0F / 16.0));
        var3 = (float)(var3 * (1.0 - this.getThunder(var1) * 5.0F / 16.0));
        var3 = 1.0F - var3;
        return (int)(var3 * 11.0F);
    }

    @Environment(EnvType.CLIENT)
    public float calculateAmbientLight(float var1) {
        float var2 = this.getTimeOfDay(var1);
        float var3 = 1.0F - (MathHelper.cos(var2 * (float) Math.PI * 2.0F) * 2.0F + 0.2F);
        var3 = MathHelper.clamp(var3, 0.0F, 1.0F);
        var3 = 1.0F - var3;
        var3 = (float)(var3 * (1.0 - this.getRain(var1) * 5.0F / 16.0));
        var3 = (float)(var3 * (1.0 - this.getThunder(var1) * 5.0F / 16.0));
        return var3 * 0.8F + 0.2F;
    }

    @Environment(EnvType.CLIENT)
    public Vec3d getSkyColor(Entity var1, float var2) {
        float var3 = this.getTimeOfDay(var2);
        float var4 = MathHelper.cos(var3 * (float) Math.PI * 2.0F) * 2.0F + 0.5F;
        var4 = MathHelper.clamp(var4, 0.0F, 1.0F);
        int var5 = MathHelper.floor(var1.x);
        int var6 = MathHelper.floor(var1.y);
        int var7 = MathHelper.floor(var1.z);
        BlockPos var8 = new BlockPos(var5, var6, var7);
        Biome var9 = this.getBiome(var8);
        float var10 = var9.getTemperature(var8);
        int var11 = var9.getSkyColor(var10);
        float var12 = (var11 >> 16 & 0xFF) / 255.0F;
        float var13 = (var11 >> 8 & 0xFF) / 255.0F;
        float var14 = (var11 & 0xFF) / 255.0F;
        var12 *= var4;
        var13 *= var4;
        var14 *= var4;
        float var15 = this.getRain(var2);
        if (var15 > 0.0F) {
            float var16 = (var12 * 0.3F + var13 * 0.59F + var14 * 0.11F) * 0.6F;
            float var17 = 1.0F - var15 * 0.75F;
            var12 = var12 * var17 + var16 * (1.0F - var17);
            var13 = var13 * var17 + var16 * (1.0F - var17);
            var14 = var14 * var17 + var16 * (1.0F - var17);
        }

        float var23 = this.getThunder(var2);
        if (var23 > 0.0F) {
            float var24 = (var12 * 0.3F + var13 * 0.59F + var14 * 0.11F) * 0.2F;
            float var18 = 1.0F - var23 * 0.75F;
            var12 = var12 * var18 + var24 * (1.0F - var18);
            var13 = var13 * var18 + var24 * (1.0F - var18);
            var14 = var14 * var18 + var24 * (1.0F - var18);
        }

        if (this.lightningCooldown > 0) {
            float var25 = this.lightningCooldown - var2;
            if (var25 > 1.0F) {
                var25 = 1.0F;
            }

            var25 *= 0.45F;
            var12 = var12 * (1.0F - var25) + 0.8F * var25;
            var13 = var13 * (1.0F - var25) + 0.8F * var25;
            var14 = var14 * (1.0F - var25) + 1.0F * var25;
        }

        return new Vec3d(var12, var13, var14);
    }

    public float getTimeOfDay(float var1) {
        return this.dimension.getTimeOfDay(this.data.getTimeOfDay(), var1);
    }

    public float getMoonSize() {
        return Dimension.MOON_PHASE_TO_SIZE[this.dimension.getMoonPhase(this.data.getTimeOfDay())];
    }

    @Environment(EnvType.CLIENT)
    public int getMoonPhase() {
        return this.dimension.getMoonPhase(this.data.getTimeOfDay());
    }

    public float getSunAngle(float var1) {
        float var2 = this.getTimeOfDay(var1);
        return var2 * (float) Math.PI * 2.0F;
    }

    public BlockPos getPrecipitationHeight(BlockPos var1) {
        return this.getChunk(var1).getPrecipitationHeight(var1);
    }

    @Environment(EnvType.CLIENT)
    public Vec3d getCloudColor(float var1) {
        float var2 = this.getTimeOfDay(var1);
        float var3 = MathHelper.cos(var2 * (float) Math.PI * 2.0F) * 2.0F + 0.5F;
        var3 = MathHelper.clamp(var3, 0.0F, 1.0F);
        float var4 = (float)(this.cloudColor >> 16 & 255L) / 255.0F;
        float var5 = (float)(this.cloudColor >> 8 & 255L) / 255.0F;
        float var6 = (float)(this.cloudColor & 255L) / 255.0F;
        float var7 = this.getRain(var1);
        if (var7 > 0.0F) {
            float var8 = (var4 * 0.3F + var5 * 0.59F + var6 * 0.11F) * 0.6F;
            float var9 = 1.0F - var7 * 0.95F;
            var4 = var4 * var9 + var8 * (1.0F - var9);
            var5 = var5 * var9 + var8 * (1.0F - var9);
            var6 = var6 * var9 + var8 * (1.0F - var9);
        }

        var4 *= var3 * 0.9F + 0.1F;
        var5 *= var3 * 0.9F + 0.1F;
        var6 *= var3 * 0.85F + 0.15F;
        float var15 = this.getThunder(var1);
        if (var15 > 0.0F) {
            float var16 = (var4 * 0.3F + var5 * 0.59F + var6 * 0.11F) * 0.2F;
            float var10 = 1.0F - var15 * 0.95F;
            var4 = var4 * var10 + var16 * (1.0F - var10);
            var5 = var5 * var10 + var16 * (1.0F - var10);
            var6 = var6 * var10 + var16 * (1.0F - var10);
        }

        return new Vec3d(var4, var5, var6);
    }

    @Environment(EnvType.CLIENT)
    public Vec3d getFogColor(float var1) {
        float var2 = this.getTimeOfDay(var1);
        return this.dimension.getFogColor(var2, var1);
    }

    public BlockPos getSurfaceHeight(BlockPos var1) {
        WorldChunk var2 = this.getChunk(var1);
        BlockPos var3 = new BlockPos(var1.getX(), var2.getHighestSectionOffset() + 16, var1.getZ());

        while (var3.getY() >= 0) {
            BlockPos var4 = var3.down();
            Material var5 = var2.getBlock(var4).getMaterial();
            if (var5.blocksMovement() && var5 != Material.LEAVES) {
                break;
            }

            var3 = var4;
        }

        return var3;
    }

    public void scheduleTick(BlockPos var1, Block var2, int var3) {
    }

    @Environment(EnvType.CLIENT)
    public float getStarBrightness(float var1) {
        float var2 = this.getTimeOfDay(var1);
        float var3 = 1.0F - (MathHelper.cos(var2 * (float) Math.PI * 2.0F) * 2.0F + 0.25F);
        var3 = MathHelper.clamp(var3, 0.0F, 1.0F);
        return var3 * var3 * 0.5F;
    }

    public void scheduleTick(BlockPos var1, Block var2, int var3, int var4) {
    }

    public void loadScheduledTick(BlockPos var1, Block var2, int var3, int var4) {
    }

    public void tickEntities() {
        this.profiler.push("entities");
        this.profiler.push("global");

        for (int var1 = 0; var1 < this.globalEntities.size(); var1++) {
            Entity var2 = (Entity)this.globalEntities.get(var1);

            try {
                var2.ticks++;
                var2.tick();
            } catch (Throwable var9) {
                CrashReport var4 = CrashReport.of(var9, "Ticking entity");
                CrashReportCategory var5 = var4.addCategory("Entity being ticked");
                if (var2 == null) {
                    var5.add("Entity", "~~NULL~~");
                } else {
                    var2.populateCrashReport(var5);
                }

                throw new CrashException(var4);
            }

            if (var2.removed) {
                this.globalEntities.remove(var1--);
            }
        }

        this.profiler.swap("remove");
        this.entities.removeAll(this.entitiesToRemove);

        for (int var10 = 0; var10 < this.entitiesToRemove.size(); var10++) {
            Entity var14 = (Entity)this.entitiesToRemove.get(var10);
            int var3 = var14.chunkX;
            int var21 = var14.chunkZ;
            if (var14.inChunk && this.isChunkLoadedAt(var3, var21, true)) {
                this.getChunkAt(var3, var21).removeEntity(var14);
            }
        }

        for (int var11 = 0; var11 < this.entitiesToRemove.size(); var11++) {
            this.notifyEntityRemoved((Entity)this.entitiesToRemove.get(var11));
        }

        this.entitiesToRemove.clear();
        this.profiler.swap("regular");

        for (int var12 = 0; var12 < this.entities.size(); var12++) {
            Entity var15 = (Entity)this.entities.get(var12);
            if (var15.vehicle != null) {
                if (!var15.vehicle.removed && var15.vehicle.rider == var15) {
                    continue;
                }

                var15.vehicle.rider = null;
                var15.vehicle = null;
            }

            this.profiler.push("tick");
            if (!var15.removed) {
                try {
                    this.tickEntity(var15);
                } catch (Throwable var8) {
                    CrashReport var22 = CrashReport.of(var8, "Ticking entity");
                    CrashReportCategory var24 = var22.addCategory("Entity being ticked");
                    var15.populateCrashReport(var24);
                    throw new CrashException(var22);
                }
            }

            this.profiler.pop();
            this.profiler.push("remove");
            if (var15.removed) {
                int var18 = var15.chunkX;
                int var23 = var15.chunkZ;
                if (var15.inChunk && this.isChunkLoadedAt(var18, var23, true)) {
                    this.getChunkAt(var18, var23).removeEntity(var15);
                }

                this.entities.remove(var12--);
                this.notifyEntityRemoved(var15);
            }

            this.profiler.pop();
        }

        this.profiler.swap("blockEntities");
        this.isTickingBlockEntities = true;
        Iterator var13 = this.tickingBlockEntities.iterator();

        while (var13.hasNext()) {
            BlockEntity var16 = (BlockEntity)var13.next();
            if (!var16.isRemoved() && var16.hasWorld()) {
                BlockPos var19 = var16.getPos();
                if (this.isChunkLoaded(var19) && this.worldBorder.contains(var19)) {
                    try {
                        ((Tickable)var16).tick();
                    } catch (Throwable var7) {
                        CrashReport var25 = CrashReport.of(var7, "Ticking block entity");
                        CrashReportCategory var6 = var25.addCategory("Block entity being ticked");
                        var16.populateCrashReport(var6);
                        throw new CrashException(var25);
                    }
                }
            }

            if (var16.isRemoved()) {
                var13.remove();
                this.blockEntities.remove(var16);
                if (this.isChunkLoaded(var16.getPos())) {
                    this.getChunk(var16.getPos()).removeBlockEntity(var16.getPos());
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
            for (int var17 = 0; var17 < this.pendingBlockEntities.size(); var17++) {
                BlockEntity var20 = (BlockEntity)this.pendingBlockEntities.get(var17);
                if (!var20.isRemoved()) {
                    if (!this.blockEntities.contains(var20)) {
                        this.addBlockEntity(var20);
                    }

                    if (this.isChunkLoaded(var20.getPos())) {
                        this.getChunk(var20.getPos()).setBlockEntity(var20.getPos(), var20);
                    }

                    this.notifyBlockChanged(var20.getPos());
                }
            }

            this.pendingBlockEntities.clear();
        }

        this.profiler.pop();
        this.profiler.pop();
    }

    public boolean addBlockEntity(BlockEntity var1) {
        boolean var2 = this.blockEntities.add(var1);
        if (var2 && var1 instanceof Tickable) {
            this.tickingBlockEntities.add(var1);
        }

        return var2;
    }

    public void loadBlockEntities(Collection var1) {
        if (this.isTickingBlockEntities) {
            this.pendingBlockEntities.addAll(var1);
        } else {
            for (BlockEntity var3 : var1) {
                this.blockEntities.add(var3);
                if (var3 instanceof Tickable) {
                    this.tickingBlockEntities.add(var3);
                }
            }
        }
    }

    public void tickEntity(Entity var1) {
        this.tickEntity(var1, true);
    }

    public void tickEntity(Entity var1, boolean var2) {
        int var3 = MathHelper.floor(var1.x);
        int var4 = MathHelper.floor(var1.z);
        byte var5 = 32;
        if (!var2 || this.isAreaLoaded(var3 - var5, 0, var4 - var5, var3 + var5, 0, var4 + var5, true)) {
            var1.prevX = var1.x;
            var1.prevY = var1.y;
            var1.prevZ = var1.z;
            var1.lastYaw = var1.yaw;
            var1.lastPitch = var1.pitch;
            if (var2 && var1.inChunk) {
                var1.ticks++;
                if (var1.vehicle != null) {
                    var1.rideTick();
                } else {
                    var1.tick();
                }
            }

            this.profiler.push("chunkCheck");
            if (Double.isNaN(var1.x) || Double.isInfinite(var1.x)) {
                var1.x = var1.prevX;
            }

            if (Double.isNaN(var1.y) || Double.isInfinite(var1.y)) {
                var1.y = var1.prevY;
            }

            if (Double.isNaN(var1.z) || Double.isInfinite(var1.z)) {
                var1.z = var1.prevZ;
            }

            if (Double.isNaN(var1.pitch) || Double.isInfinite(var1.pitch)) {
                var1.pitch = var1.lastPitch;
            }

            if (Double.isNaN(var1.yaw) || Double.isInfinite(var1.yaw)) {
                var1.yaw = var1.lastYaw;
            }

            int var6 = MathHelper.floor(var1.x / 16.0);
            int var7 = MathHelper.floor(var1.y / 16.0);
            int var8 = MathHelper.floor(var1.z / 16.0);
            if (!var1.inChunk || var1.chunkX != var6 || var1.chunkY != var7 || var1.chunkZ != var8) {
                if (var1.inChunk && this.isChunkLoadedAt(var1.chunkX, var1.chunkZ, true)) {
                    this.getChunkAt(var1.chunkX, var1.chunkZ).removeEntity(var1, var1.chunkY);
                }

                if (this.isChunkLoadedAt(var6, var8, true)) {
                    var1.inChunk = true;
                    this.getChunkAt(var6, var8).addEntity(var1);
                } else {
                    var1.inChunk = false;
                }
            }

            this.profiler.pop();
            if (var2 && var1.inChunk && var1.rider != null) {
                if (!var1.rider.removed && var1.rider.vehicle == var1) {
                    this.tickEntity(var1.rider);
                } else {
                    var1.rider.vehicle = null;
                    var1.rider = null;
                }
            }
        }
    }

    public boolean isUnobstructed(Box var1) {
        return this.isUnobstructed(var1, null);
    }

    public boolean isUnobstructed(Box var1, Entity var2) {
        List var3 = this.getEntities(null, var1);

        for (int var4 = 0; var4 < var3.size(); var4++) {
            Entity var5 = (Entity)var3.get(var4);
            if (!var5.removed && var5.blocksBuilding && var5 != var2 && (var2 == null || var2.vehicle != var5 && var2.rider != var5)) {
                return false;
            }
        }

        return true;
    }

    public boolean containsNonAir(Box var1) {
        int var2 = MathHelper.floor(var1.minX);
        int var3 = MathHelper.floor(var1.maxX);
        int var4 = MathHelper.floor(var1.minY);
        int var5 = MathHelper.floor(var1.maxY);
        int var6 = MathHelper.floor(var1.minZ);
        int var7 = MathHelper.floor(var1.maxZ);

        for (int var8 = var2; var8 <= var3; var8++) {
            for (int var9 = var4; var9 <= var5; var9++) {
                for (int var10 = var6; var10 <= var7; var10++) {
                    Block var11 = this.getBlockState(new BlockPos(var8, var9, var10)).getBlock();
                    if (var11.getMaterial() != Material.AIR) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public boolean containsLiquid(Box var1) {
        int var2 = MathHelper.floor(var1.minX);
        int var3 = MathHelper.floor(var1.maxX);
        int var4 = MathHelper.floor(var1.minY);
        int var5 = MathHelper.floor(var1.maxY);
        int var6 = MathHelper.floor(var1.minZ);
        int var7 = MathHelper.floor(var1.maxZ);

        for (int var8 = var2; var8 <= var3; var8++) {
            for (int var9 = var4; var9 <= var5; var9++) {
                for (int var10 = var6; var10 <= var7; var10++) {
                    Block var11 = this.getBlockState(new BlockPos(var8, var9, var10)).getBlock();
                    if (var11.getMaterial().isLiquid()) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public boolean containsFireSource(Box var1) {
        int var2 = MathHelper.floor(var1.minX);
        int var3 = MathHelper.floor(var1.maxX + 1.0);
        int var4 = MathHelper.floor(var1.minY);
        int var5 = MathHelper.floor(var1.maxY + 1.0);
        int var6 = MathHelper.floor(var1.minZ);
        int var7 = MathHelper.floor(var1.maxZ + 1.0);
        if (this.isAreaLoaded(var2, var4, var6, var3, var5, var7, true)) {
            for (int var8 = var2; var8 < var3; var8++) {
                for (int var9 = var4; var9 < var5; var9++) {
                    for (int var10 = var6; var10 < var7; var10++) {
                        Block var11 = this.getBlockState(new BlockPos(var8, var9, var10)).getBlock();
                        if (var11 == Blocks.FIRE || var11 == Blocks.FLOWING_LAVA || var11 == Blocks.LAVA) {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    public boolean applyLiquidDrag(Box var1, Material var2, Entity var3) {
        int var4 = MathHelper.floor(var1.minX);
        int var5 = MathHelper.floor(var1.maxX + 1.0);
        int var6 = MathHelper.floor(var1.minY);
        int var7 = MathHelper.floor(var1.maxY + 1.0);
        int var8 = MathHelper.floor(var1.minZ);
        int var9 = MathHelper.floor(var1.maxZ + 1.0);
        if (!this.isAreaLoaded(var4, var6, var8, var5, var7, var9, true)) {
            return false;
        }

        boolean var10 = false;
        Vec3d var11 = new Vec3d(0.0, 0.0, 0.0);

        for (int var12 = var4; var12 < var5; var12++) {
            for (int var13 = var6; var13 < var7; var13++) {
                for (int var14 = var8; var14 < var9; var14++) {
                    BlockPos var15 = new BlockPos(var12, var13, var14);
                    BlockState var16 = this.getBlockState(var15);
                    Block var17 = var16.getBlock();
                    if (var17.getMaterial() == var2) {
                        double var18 = var13 + 1 - LiquidBlock.getHeightLoss((Integer)var16.get(LiquidBlock.LEVEL));
                        if (var7 >= var18) {
                            var10 = true;
                            var11 = var17.applyMaterialDrag(this, var15, var3, var11);
                        }
                    }
                }
            }
        }

        if (var11.length() > 0.0 && var3.hasLiquidCollision()) {
            var11 = var11.normalize();
            double var21 = 0.014;
            var3.velocityX = var3.velocityX + var11.x * var21;
            var3.velocityY = var3.velocityY + var11.y * var21;
            var3.velocityZ = var3.velocityZ + var11.z * var21;
        }

        return var10;
    }

    public boolean containsMaterial(Box var1, Material var2) {
        int var3 = MathHelper.floor(var1.minX);
        int var4 = MathHelper.floor(var1.maxX + 1.0);
        int var5 = MathHelper.floor(var1.minY);
        int var6 = MathHelper.floor(var1.maxY + 1.0);
        int var7 = MathHelper.floor(var1.minZ);
        int var8 = MathHelper.floor(var1.maxZ + 1.0);

        for (int var9 = var3; var9 < var4; var9++) {
            for (int var10 = var5; var10 < var6; var10++) {
                for (int var11 = var7; var11 < var8; var11++) {
                    if (this.getBlockState(new BlockPos(var9, var10, var11)).getBlock().getMaterial() == var2) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public boolean containsLiquid(Box var1, Material var2) {
        int var3 = MathHelper.floor(var1.minX);
        int var4 = MathHelper.floor(var1.maxX + 1.0);
        int var5 = MathHelper.floor(var1.minY);
        int var6 = MathHelper.floor(var1.maxY + 1.0);
        int var7 = MathHelper.floor(var1.minZ);
        int var8 = MathHelper.floor(var1.maxZ + 1.0);

        for (int var9 = var3; var9 < var4; var9++) {
            for (int var10 = var5; var10 < var6; var10++) {
                for (int var11 = var7; var11 < var8; var11++) {
                    BlockPos var12 = new BlockPos(var9, var10, var11);
                    BlockState var13 = this.getBlockState(var12);
                    Block var14 = var13.getBlock();
                    if (var14.getMaterial() == var2) {
                        int var15 = (Integer)var13.get(LiquidBlock.LEVEL);
                        double var16 = var10 + 1;
                        if (var15 < 8) {
                            var16 = var10 + 1 - var15 / 8.0;
                        }

                        if (var16 >= var1.minY) {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    public Explosion explode(Entity var1, double var2, double var4, double var6, float var8, boolean var9) {
        return this.explode(var1, var2, var4, var6, var8, false, var9);
    }

    public Explosion explode(Entity var1, double var2, double var4, double var6, float var8, boolean var9, boolean var10) {
        Explosion var11 = new Explosion(this, var1, var2, var4, var6, var8, var9, var10);
        var11.damageEntities();
        var11.damageBlocks(true);
        return var11;
    }

    public float getBlockDensity(Vec3d var1, Box var2) {
        double var3 = 1.0 / ((var2.maxX - var2.minX) * 2.0 + 1.0);
        double var5 = 1.0 / ((var2.maxY - var2.minY) * 2.0 + 1.0);
        double var7 = 1.0 / ((var2.maxZ - var2.minZ) * 2.0 + 1.0);
        if (!(var3 < 0.0) && !(var5 < 0.0) && !(var7 < 0.0)) {
            int var9 = 0;
            int var10 = 0;

            for (float var11 = 0.0F; var11 <= 1.0F; var11 = (float)(var11 + var3)) {
                for (float var12 = 0.0F; var12 <= 1.0F; var12 = (float)(var12 + var5)) {
                    for (float var13 = 0.0F; var13 <= 1.0F; var13 = (float)(var13 + var7)) {
                        double var14 = var2.minX + (var2.maxX - var2.minX) * var11;
                        double var16 = var2.minY + (var2.maxY - var2.minY) * var12;
                        double var18 = var2.minZ + (var2.maxZ - var2.minZ) * var13;
                        if (this.rayTrace(new Vec3d(var14, var16, var18), var1) == null) {
                            var9++;
                        }

                        var10++;
                    }
                }
            }

            return (float)var9 / var10;
        } else {
            return 0.0F;
        }
    }

    public boolean extinguishFire(PlayerEntity var1, BlockPos var2, Direction var3) {
        var2 = var2.offset(var3);
        if (this.getBlockState(var2).getBlock() == Blocks.FIRE) {
            this.doEvent(var1, 1004, var2, 0);
            this.removeBlock(var2);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public BlockEntity getBlockEntity(BlockPos var1) {
        if (!this.contains(var1)) {
            return null;
        }

        BlockEntity var2 = null;
        if (this.isTickingBlockEntities) {
            for (int var3 = 0; var3 < this.pendingBlockEntities.size(); var3++) {
                BlockEntity var4 = (BlockEntity)this.pendingBlockEntities.get(var3);
                if (!var4.isRemoved() && var4.getPos().equals(var1)) {
                    var2 = var4;
                    break;
                }
            }
        }

        if (var2 == null) {
            var2 = this.getChunk(var1).getBlockEntity(var1);
        }

        if (var2 == null) {
            for (int var5 = 0; var5 < this.pendingBlockEntities.size(); var5++) {
                BlockEntity var6 = (BlockEntity)this.pendingBlockEntities.get(var5);
                if (!var6.isRemoved() && var6.getPos().equals(var1)) {
                    var2 = var6;
                    break;
                }
            }
        }

        return var2;
    }

    @Environment(EnvType.CLIENT)
    public String getDebugInfo() {
        return "All: " + this.entities.size();
    }

    @Environment(EnvType.CLIENT)
    public String getChunkSourceDebugInfo() {
        return this.chunkSource.getDebugInfo();
    }

    public void setBlockEntity(BlockPos var1, BlockEntity var2) {
        if (var2 != null && !var2.isRemoved()) {
            if (this.isTickingBlockEntities) {
                var2.setPos(var1);
                Iterator var3 = this.pendingBlockEntities.iterator();

                while (var3.hasNext()) {
                    BlockEntity var4 = (BlockEntity)var3.next();
                    if (var4.getPos().equals(var1)) {
                        var4.markRemoved();
                        var3.remove();
                    }
                }

                this.pendingBlockEntities.add(var2);
            } else {
                this.addBlockEntity(var2);
                this.getChunk(var1).setBlockEntity(var1, var2);
            }
        }
    }

    public void removeBlockEntity(BlockPos var1) {
        BlockEntity var2 = this.getBlockEntity(var1);
        if (var2 != null && this.isTickingBlockEntities) {
            var2.markRemoved();
            this.pendingBlockEntities.remove(var2);
        } else {
            if (var2 != null) {
                this.pendingBlockEntities.remove(var2);
                this.blockEntities.remove(var2);
                this.tickingBlockEntities.remove(var2);
            }

            this.getChunk(var1).removeBlockEntity(var1);
        }
    }

    public void unloadBlockEntity(BlockEntity var1) {
        this.removedBlockEntities.add(var1);
    }

    public boolean isFullCube(BlockPos var1) {
        BlockState var2 = this.getBlockState(var1);
        Box var3 = var2.getBlock().getCollisionShape(this, var1, var2);
        return var3 != null && var3.getAverageSideLength() >= 1.0;
    }

    public static boolean hasSolidTop(WorldView var0, BlockPos var1) {
        BlockState var2 = var0.getBlockState(var1);
        Block var3 = var2.getBlock();
        if (var3.getMaterial().isSolidBlocking() && var3.isCube()) {
            return true;
        } else if (var3 instanceof StairsBlock) {
            return var2.get(StairsBlock.HALF) == StairsBlock__Half.TOP;
        } else if (var3 instanceof SlabBlock) {
            return var2.get(SlabBlock.HALF) == SlabBlock__Half.TOP;
        } else if (var3 instanceof HopperBlock) {
            return true;
        } else {
            return var3 instanceof SnowLayerBlock ? (Integer)var2.get(SnowLayerBlock.LAYERS) == 7 : false;
        }
    }

    public boolean isSolidBlockingCube(BlockPos var1, boolean var2) {
        if (!this.contains(var1)) {
            return var2;
        }

        WorldChunk var3 = this.chunkSource.getChunk(var1);
        if (var3.isEmpty()) {
            return var2;
        }

        Block var4 = this.getBlockState(var1).getBlock();
        return var4.getMaterial().isSolidBlocking() && var4.isCube();
    }

    public void initAmbientDarkness() {
        int var1 = this.calculateAmbientDarkness(1.0F);
        if (var1 != this.ambientDarkness) {
            this.ambientDarkness = var1;
        }
    }

    public void setAllowedMobSpawns(boolean var1, boolean var2) {
        this.spawnAnimals = var1;
        this.spawnMonsters = var2;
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
                int var1 = this.data.getClearWeatherTime();
                if (var1 > 0) {
                    this.data.setClearWeatherTime(--var1);
                    this.data.setThunderTime(this.data.isThundering() ? 1 : 2);
                    this.data.setRainTime(this.data.isRaining() ? 1 : 2);
                }

                int var2 = this.data.getThunderTime();
                if (var2 <= 0) {
                    if (this.data.isThundering()) {
                        this.data.setThunderTime(this.random.nextInt(12000) + 3600);
                    } else {
                        this.data.setThunderTime(this.random.nextInt(168000) + 12000);
                    }
                } else {
                    this.data.setThunderTime(--var2);
                    if (var2 <= 0) {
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
                int var3 = this.data.getRainTime();
                if (var3 <= 0) {
                    if (this.data.isRaining()) {
                        this.data.setRainTime(this.random.nextInt(12000) + 12000);
                    } else {
                        this.data.setRainTime(this.random.nextInt(168000) + 12000);
                    }
                } else {
                    this.data.setRainTime(--var3);
                    if (var3 <= 0) {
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

        for (int var1 = 0; var1 < this.players.size(); var1++) {
            PlayerEntity var2 = (PlayerEntity)this.players.get(var1);
            int var3 = MathHelper.floor(var2.x / 16.0);
            int var4 = MathHelper.floor(var2.z / 16.0);
            int var5 = this.getChunkViewDistance();

            for (int var6 = -var5; var6 <= var5; var6++) {
                for (int var7 = -var5; var7 <= var5; var7++) {
                    this.tickingChunks.add(new ChunkPos(var6 + var3, var7 + var4));
                }
            }
        }

        this.profiler.pop();
        if (this.ambientSoundCooldown > 0) {
            this.ambientSoundCooldown--;
        }

        this.profiler.push("playerCheckLight");
        if (!this.players.isEmpty()) {
            int var8 = this.random.nextInt(this.players.size());
            PlayerEntity var9 = (PlayerEntity)this.players.get(var8);
            int var10 = MathHelper.floor(var9.x) + this.random.nextInt(11) - 5;
            int var11 = MathHelper.floor(var9.y) + this.random.nextInt(11) - 5;
            int var12 = MathHelper.floor(var9.z) + this.random.nextInt(11) - 5;
            this.checkLight(new BlockPos(var10, var11, var12));
        }

        this.profiler.pop();
    }

    protected abstract int getChunkViewDistance();

    protected void tickAmbienceAndLight(int var1, int var2, WorldChunk var3) {
        this.profiler.swap("moodSound");
        if (this.ambientSoundCooldown == 0 && !this.isClient) {
            this.randomTickLCG = this.randomTickLCG * 3 + 1013904223;
            int var4 = this.randomTickLCG >> 2;
            int var5 = var4 & 15;
            int var6 = var4 >> 8 & 15;
            int var7 = var4 >> 16 & 0xFF;
            BlockPos var8 = new BlockPos(var5, var7, var6);
            Block var9 = var3.getBlock(var8);
            var5 += var1;
            var6 += var2;
            if (var9.getMaterial() == Material.AIR && this.getActualLight(var8) <= this.random.nextInt(8) && this.getLight(LightType.SKY, var8) <= 0) {
                PlayerEntity var10 = this.getNearestPlayer(var5 + 0.5, var7 + 0.5, var6 + 0.5, 8.0);
                if (var10 != null && var10.squaredDistanceTo(var5 + 0.5, var7 + 0.5, var6 + 0.5) > 4.0) {
                    this.playSound(var5 + 0.5, var7 + 0.5, var6 + 0.5, "ambient.cave.cave", 0.7F, 0.8F + this.random.nextFloat() * 0.2F);
                    this.ambientSoundCooldown = this.random.nextInt(12000) + 6000;
                }
            }
        }

        this.profiler.swap("checkLight");
        var3.checkBorderLight();
    }

    protected void tickChunks() {
        this.purgeTickingChunks();
    }

    public void tickBlockNow(Block var1, BlockPos var2, Random var3) {
        this.doTicksImmediately = true;
        var1.tick(this, var2, this.getBlockState(var2), var3);
        this.doTicksImmediately = false;
    }

    public boolean canFreeze(BlockPos var1) {
        return this.canFreeze(var1, false);
    }

    public boolean canFreezeNaturally(BlockPos var1) {
        return this.canFreeze(var1, true);
    }

    public boolean canFreeze(BlockPos var1, boolean var2) {
        Biome var3 = this.getBiome(var1);
        float var4 = var3.getTemperature(var1);
        if (var4 > 0.15F) {
            return false;
        }

        if (var1.getY() >= 0 && var1.getY() < 256 && this.getLight(LightType.BLOCK, var1) < 10) {
            BlockState var5 = this.getBlockState(var1);
            Block var6 = var5.getBlock();
            if ((var6 == Blocks.WATER || var6 == Blocks.FLOWING_WATER) && (Integer)var5.get(LiquidBlock.LEVEL) == 0) {
                if (!var2) {
                    return true;
                }

                boolean var7 = this.isWater(var1.west()) && this.isWater(var1.east()) && this.isWater(var1.north()) && this.isWater(var1.south());
                if (!var7) {
                    return true;
                }
            }
        }

        return false;
    }

    private boolean isWater(BlockPos var1) {
        return this.getBlockState(var1).getBlock().getMaterial() == Material.WATER;
    }

    public boolean canSnowFall(BlockPos var1, boolean var2) {
        Biome var3 = this.getBiome(var1);
        float var4 = var3.getTemperature(var1);
        if (var4 > 0.15F) {
            return false;
        }

        if (!var2) {
            return true;
        }

        if (var1.getY() >= 0 && var1.getY() < 256 && this.getLight(LightType.BLOCK, var1) < 10) {
            Block var5 = this.getBlockState(var1).getBlock();
            if (var5.getMaterial() == Material.AIR && Blocks.SNOW_LAYER.canBePlaced(this, var1)) {
                return true;
            }
        }

        return false;
    }

    public boolean checkLight(BlockPos var1) {
        boolean var2 = false;
        if (!this.dimension.hasNoSky()) {
            var2 |= this.updateLight(LightType.SKY, var1);
        }

        return var2 | this.updateLight(LightType.BLOCK, var1);
    }

    private int findLight(BlockPos var1, LightType var2) {
        if (var2 == LightType.SKY && this.hasSkyAccess(var1)) {
            return 15;
        }

        Block var3 = this.getBlockState(var1).getBlock();
        int var4 = var2 == LightType.SKY ? 0 : var3.getLight();
        int var5 = var3.getOpacity();
        if (var5 >= 15 && var3.getLight() > 0) {
            var5 = 1;
        }

        if (var5 < 1) {
            var5 = 1;
        }

        if (var5 >= 15) {
            return 0;
        }

        if (var4 >= 14) {
            return var4;
        }

        for (Direction var9 : Direction.values()) {
            BlockPos var10 = var1.offset(var9);
            int var11 = this.getLight(var2, var10) - var5;
            if (var11 > var4) {
                var4 = var11;
            }

            if (var4 >= 14) {
                return var4;
            }
        }

        return var4;
    }

    public boolean updateLight(LightType var1, BlockPos var2) {
        if (!this.isAreaLoaded(var2, 17, false)) {
            return false;
        }

        int var3 = 0;
        int var4 = 0;
        this.profiler.push("getBrightness");
        int var5 = this.getLight(var1, var2);
        int var6 = this.findLight(var2, var1);
        int var7 = var2.getX();
        int var8 = var2.getY();
        int var9 = var2.getZ();
        if (var6 > var5) {
            this.lightPropagation[var4++] = 133152;
        } else if (var6 < var5) {
            this.lightPropagation[var4++] = 133152 | var5 << 18;

            while (var3 < var4) {
                int var10 = this.lightPropagation[var3++];
                int var11 = (var10 & 63) - 32 + var7;
                int var12 = (var10 >> 6 & 63) - 32 + var8;
                int var13 = (var10 >> 12 & 63) - 32 + var9;
                int var14 = var10 >> 18 & 15;
                BlockPos var15 = new BlockPos(var11, var12, var13);
                int var16 = this.getLight(var1, var15);
                if (var16 == var14) {
                    this.setLight(var1, var15, 0);
                    if (var14 > 0) {
                        int var17 = MathHelper.abs(var11 - var7);
                        int var18 = MathHelper.abs(var12 - var8);
                        int var19 = MathHelper.abs(var13 - var9);
                        if (var17 + var18 + var19 < 17) {
                            for (Direction var23 : Direction.values()) {
                                int var24 = var11 + var23.getOffsetX();
                                int var25 = var12 + var23.getOffsetY();
                                int var26 = var13 + var23.getOffsetZ();
                                BlockPos var27 = new BlockPos(var24, var25, var26);
                                int var28 = Math.max(1, this.getBlockState(var27).getBlock().getOpacity());
                                var16 = this.getLight(var1, var27);
                                if (var16 == var14 - var28 && var4 < this.lightPropagation.length) {
                                    this.lightPropagation[var4++] = var24 - var7 + 32 | var25 - var8 + 32 << 6 | var26 - var9 + 32 << 12 | var14 - var28 << 18;
                                }
                            }
                        }
                    }
                }
            }

            var3 = 0;
        }

        this.profiler.pop();
        this.profiler.push("checkedPosition < toCheckCount");

        while (var3 < var4) {
            int var29 = this.lightPropagation[var3++];
            int var30 = (var29 & 63) - 32 + var7;
            int var31 = (var29 >> 6 & 63) - 32 + var8;
            int var32 = (var29 >> 12 & 63) - 32 + var9;
            BlockPos var33 = new BlockPos(var30, var31, var32);
            int var34 = this.getLight(var1, var33);
            int var36 = this.findLight(var33, var1);
            if (var36 != var34) {
                this.setLight(var1, var33, var36);
                if (var36 > var34) {
                    int var37 = Math.abs(var30 - var7);
                    int var38 = Math.abs(var31 - var8);
                    int var39 = Math.abs(var32 - var9);
                    boolean var40 = var4 < this.lightPropagation.length - 6;
                    if (var37 + var38 + var39 < 17 && var40) {
                        if (this.getLight(var1, var33.west()) < var36) {
                            this.lightPropagation[var4++] = var30 - 1 - var7 + 32 + (var31 - var8 + 32 << 6) + (var32 - var9 + 32 << 12);
                        }

                        if (this.getLight(var1, var33.east()) < var36) {
                            this.lightPropagation[var4++] = var30 + 1 - var7 + 32 + (var31 - var8 + 32 << 6) + (var32 - var9 + 32 << 12);
                        }

                        if (this.getLight(var1, var33.down()) < var36) {
                            this.lightPropagation[var4++] = var30 - var7 + 32 + (var31 - 1 - var8 + 32 << 6) + (var32 - var9 + 32 << 12);
                        }

                        if (this.getLight(var1, var33.up()) < var36) {
                            this.lightPropagation[var4++] = var30 - var7 + 32 + (var31 + 1 - var8 + 32 << 6) + (var32 - var9 + 32 << 12);
                        }

                        if (this.getLight(var1, var33.north()) < var36) {
                            this.lightPropagation[var4++] = var30 - var7 + 32 + (var31 - var8 + 32 << 6) + (var32 - 1 - var9 + 32 << 12);
                        }

                        if (this.getLight(var1, var33.south()) < var36) {
                            this.lightPropagation[var4++] = var30 - var7 + 32 + (var31 - var8 + 32 << 6) + (var32 + 1 - var9 + 32 << 12);
                        }
                    }
                }
            }
        }

        this.profiler.pop();
        return true;
    }

    public boolean doScheduledTicks(boolean var1) {
        return false;
    }

    public List getScheduledTicks(WorldChunk var1, boolean var2) {
        return null;
    }

    public List getScheduledTicks(StructureBox var1, boolean var2) {
        return null;
    }

    public List getEntities(Entity var1, Box var2) {
        return this.getEntities(var1, var2, EntityFilter.NOT_SPECTATOR);
    }

    public List getEntities(Entity var1, Box var2, Predicate var3) {
        ArrayList var4 = Lists.newArrayList();
        int var5 = MathHelper.floor((var2.minX - 2.0) / 16.0);
        int var6 = MathHelper.floor((var2.maxX + 2.0) / 16.0);
        int var7 = MathHelper.floor((var2.minZ - 2.0) / 16.0);
        int var8 = MathHelper.floor((var2.maxZ + 2.0) / 16.0);

        for (int var9 = var5; var9 <= var6; var9++) {
            for (int var10 = var7; var10 <= var8; var10++) {
                if (this.isChunkLoadedAt(var9, var10, true)) {
                    this.getChunkAt(var9, var10).getEntities(var1, var2, var4, var3);
                }
            }
        }

        return var4;
    }

    public List getEntities(Class var1, Predicate var2) {
        ArrayList var3 = Lists.newArrayList();

        for (Entity var5 : this.entities) {
            if (var1.isAssignableFrom(var5.getClass()) && var2.apply(var5)) {
                var3.add(var5);
            }
        }

        return var3;
    }

    public List getPlayers(Class var1, Predicate var2) {
        ArrayList var3 = Lists.newArrayList();

        for (Entity var5 : this.players) {
            if (var1.isAssignableFrom(var5.getClass()) && var2.apply(var5)) {
                var3.add(var5);
            }
        }

        return var3;
    }

    public List getEntitiesOfType(Class var1, Box var2) {
        return this.getEntitiesOfType(var1, var2, EntityFilter.NOT_SPECTATOR);
    }

    public List getEntitiesOfType(Class var1, Box var2, Predicate var3) {
        int var4 = MathHelper.floor((var2.minX - 2.0) / 16.0);
        int var5 = MathHelper.floor((var2.maxX + 2.0) / 16.0);
        int var6 = MathHelper.floor((var2.minZ - 2.0) / 16.0);
        int var7 = MathHelper.floor((var2.maxZ + 2.0) / 16.0);
        ArrayList var8 = Lists.newArrayList();

        for (int var9 = var4; var9 <= var5; var9++) {
            for (int var10 = var6; var10 <= var7; var10++) {
                if (this.isChunkLoadedAt(var9, var10, true)) {
                    this.getChunkAt(var9, var10).getEntitiesOfType(var1, var2, var8, var3);
                }
            }
        }

        return var8;
    }

    public Entity getNearestEntity(Class var1, Box var2, Entity var3) {
        List var4 = this.getEntitiesOfType(var1, var2);
        Entity var5 = null;
        double var6 = Double.MAX_VALUE;

        for (int var8 = 0; var8 < var4.size(); var8++) {
            Entity var9 = (Entity)var4.get(var8);
            if (var9 != var3 && EntityFilter.NOT_SPECTATOR.apply(var9)) {
                double var10 = var3.squaredDistanceTo(var9);
                if (!(var10 > var6)) {
                    var5 = var9;
                    var6 = var10;
                }
            }
        }

        return var5;
    }

    public Entity getEntity(int var1) {
        return (Entity)this.entitiesById.get(var1);
    }

    public void notifyBlockEntityChanged(BlockPos var1, BlockEntity var2) {
        if (this.isChunkLoaded(var1)) {
            this.getChunk(var1).markDirty();
        }
    }

    @Environment(EnvType.CLIENT)
    public List getEntities() {
        return this.entities;
    }

    public int getEntityCount(Class var1) {
        int var2 = 0;

        for (Entity var4 : this.entities) {
            if ((!(var4 instanceof MobEntity) || !((MobEntity)var4).isPersistent()) && var1.isAssignableFrom(var4.getClass())) {
                var2++;
            }
        }

        return var2;
    }

    public void loadEntities(List var1) {
        this.entities.addAll(var1);

        for (int var2 = 0; var2 < var1.size(); var2++) {
            this.notifyEntityAdded((Entity)var1.get(var2));
        }
    }

    public void unloadEntities(List var1) {
        this.entitiesToRemove.addAll(var1);
    }

    public boolean canPlace(Block var1, BlockPos var2, boolean var3, Direction var4, Entity var5, ItemStack var6) {
        Block var7 = this.getBlockState(var2).getBlock();
        Box var8 = var3 ? null : var1.getCollisionShape(this, var2, var1.defaultState());
        if (var8 != null && !this.isUnobstructed(var8, var5)) {
            return false;
        } else {
            return var7.getMaterial() == Material.DECORATION && var1 == Blocks.ANVIL
                ? true
                : var7.getMaterial().isReplaceable() && var1.canBePlaced(this, var2, var4, var6);
        }
    }

    public Path findPath(Entity var1, Entity var2, float var3, PathFinder var4) {
        this.profiler.push("pathfind");
        BlockPos var5 = new BlockPos(var1).up();
        int var6 = (int)(var3 + 16.0F);
        WorldRegion var7 = new WorldRegion(this, var5.add(-var6, -var6, -var6), var5.add(var6, var6, var6), 0);
        Path var8 = var4.findPath(var7, var1, var2, var3);
        this.profiler.pop();
        return var8;
    }

    public Path findPath(Entity var1, BlockPos var2, float var3, PathFinder var4) {
        this.profiler.push("pathfind");
        BlockPos var5 = new BlockPos(var1);
        int var6 = (int)(var3 + 8.0F);
        WorldRegion var7 = new WorldRegion(this, var5.add(-var6, -var6, -var6), var5.add(var6, var6, var6), 0);
        Path var8 = var4.findPath(var7, var1, var2, var3);
        this.profiler.pop();
        return var8;
    }

    @Override
    public int getDirectSignal(BlockPos var1, Direction var2) {
        BlockState var3 = this.getBlockState(var1);
        return var3.getBlock().getDirectSignal(this, var1, var3, var2);
    }

    @Override
    public WorldGeneratorType getGeneratorType() {
        return this.data.getGeneratorType();
    }

    public int getDirectNeighborSignal(BlockPos var1) {
        int var2 = 0;
        var2 = Math.max(var2, this.getDirectSignal(var1.down(), Direction.DOWN));
        if (var2 >= 15) {
            return var2;
        }

        var2 = Math.max(var2, this.getDirectSignal(var1.up(), Direction.UP));
        if (var2 >= 15) {
            return var2;
        }

        var2 = Math.max(var2, this.getDirectSignal(var1.north(), Direction.NORTH));
        if (var2 >= 15) {
            return var2;
        }

        var2 = Math.max(var2, this.getDirectSignal(var1.south(), Direction.SOUTH));
        if (var2 >= 15) {
            return var2;
        }

        var2 = Math.max(var2, this.getDirectSignal(var1.west(), Direction.WEST));
        if (var2 >= 15) {
            return var2;
        }

        var2 = Math.max(var2, this.getDirectSignal(var1.east(), Direction.EAST));
        return var2 >= 15 ? var2 : var2;
    }

    public boolean hasSignal(BlockPos var1, Direction var2) {
        return this.getSignal(var1, var2) > 0;
    }

    public int getSignal(BlockPos var1, Direction var2) {
        BlockState var3 = this.getBlockState(var1);
        Block var4 = var3.getBlock();
        return var4.isSolid() ? this.getDirectNeighborSignal(var1) : var4.getSignal(this, var1, var3, var2);
    }

    public boolean hasNeighborSignal(BlockPos var1) {
        if (this.getSignal(var1.down(), Direction.DOWN) > 0) {
            return true;
        } else if (this.getSignal(var1.up(), Direction.UP) > 0) {
            return true;
        } else if (this.getSignal(var1.north(), Direction.NORTH) > 0) {
            return true;
        } else if (this.getSignal(var1.south(), Direction.SOUTH) > 0) {
            return true;
        } else {
            return this.getSignal(var1.west(), Direction.WEST) > 0 ? true : this.getSignal(var1.east(), Direction.EAST) > 0;
        }
    }

    public int getNeighborSignal(BlockPos var1) {
        int var2 = 0;

        for (Direction var6 : Direction.values()) {
            int var7 = this.getSignal(var1.offset(var6), var6);
            if (var7 >= 15) {
                return 15;
            }

            if (var7 > var2) {
                var2 = var7;
            }
        }

        return var2;
    }

    public PlayerEntity getNearestPlayer(Entity var1, double var2) {
        return this.getNearestPlayer(var1.x, var1.y, var1.z, var2);
    }

    public PlayerEntity getNearestPlayer(double var1, double var3, double var5, double var7) {
        double var9 = -1.0;
        PlayerEntity var11 = null;

        for (int var12 = 0; var12 < this.players.size(); var12++) {
            PlayerEntity var13 = (PlayerEntity)this.players.get(var12);
            if (EntityFilter.NOT_SPECTATOR.apply(var13)) {
                double var14 = var13.squaredDistanceTo(var1, var3, var5);
                if ((var7 < 0.0 || var14 < var7 * var7) && (var9 == -1.0 || var14 < var9)) {
                    var9 = var14;
                    var11 = var13;
                }
            }
        }

        return var11;
    }

    public boolean isPlayerWithinRange(double var1, double var3, double var5, double var7) {
        for (int var9 = 0; var9 < this.players.size(); var9++) {
            PlayerEntity var10 = (PlayerEntity)this.players.get(var9);
            if (EntityFilter.NOT_SPECTATOR.apply(var10)) {
                double var11 = var10.squaredDistanceTo(var1, var3, var5);
                if (var7 < 0.0 || var11 < var7 * var7) {
                    return true;
                }
            }
        }

        return false;
    }

    public PlayerEntity getPlayer(String var1) {
        for (int var2 = 0; var2 < this.players.size(); var2++) {
            PlayerEntity var3 = (PlayerEntity)this.players.get(var2);
            if (var1.equals(var3.getName())) {
                return var3;
            }
        }

        return null;
    }

    public PlayerEntity getPlayer(UUID var1) {
        for (int var2 = 0; var2 < this.players.size(); var2++) {
            PlayerEntity var3 = (PlayerEntity)this.players.get(var2);
            if (var1.equals(var3.getUuid())) {
                return var3;
            }
        }

        return null;
    }

    @Environment(EnvType.CLIENT)
    public void disconnect() {
    }

    public void checkSessionLock() {
        this.storage.checkSessionLock();
    }

    public long getSeed() {
        return this.data.getSeed();
    }

    @Environment(EnvType.CLIENT)
    public void setTime(long var1) {
        this.data.setTime(var1);
    }

    public long getTime() {
        return this.data.getTime();
    }

    public long getTimeOfDay() {
        return this.data.getTimeOfDay();
    }

    public void setTimeOfDay(long var1) {
        this.data.setTimeOfDay(var1);
    }

    public BlockPos getSpawnPoint() {
        BlockPos var1 = new BlockPos(this.data.getSpawnX(), this.data.getSpawnY(), this.data.getSpawnZ());
        if (!this.getWorldBorder().contains(var1)) {
            var1 = this.getHeight(new BlockPos(this.getWorldBorder().getCenterX(), 0.0, this.getWorldBorder().getCenterZ()));
        }

        return var1;
    }

    public void setSpawnPoint(BlockPos var1) {
        this.data.setSpawnPoint(var1);
    }

    public boolean canModify(PlayerEntity var1, BlockPos var2) {
        return true;
    }

    @Environment(EnvType.CLIENT)
    public void addEntityAlways(Entity var1) {
        int var2 = MathHelper.floor(var1.x / 16.0);
        int var3 = MathHelper.floor(var1.z / 16.0);
        byte var4 = 2;

        for (int var5 = var2 - var4; var5 <= var2 + var4; var5++) {
            for (int var6 = var3 - var4; var6 <= var3 + var4; var6++) {
                this.getChunkAt(var5, var6);
            }
        }

        if (!this.entities.contains(var1)) {
            this.entities.add(var1);
        }
    }

    public void doEntityEvent(Entity var1, byte var2) {
    }

    public ChunkSource getChunkSource() {
        return this.chunkSource;
    }

    public void addBlockEvent(BlockPos var1, Block var2, int var3, int var4) {
        var2.doEvent(this, var1, this.getBlockState(var1), var3, var4);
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

    public float getThunder(float var1) {
        return (this.prevThunder + (this.thunder - this.prevThunder) * var1) * this.getRain(var1);
    }

    @Environment(EnvType.CLIENT)
    public void setThunder(float var1) {
        this.prevThunder = var1;
        this.thunder = var1;
    }

    public float getRain(float var1) {
        return this.prevRain + (this.rain - this.prevRain) * var1;
    }

    public boolean isThundering() {
        return this.getThunder(1.0F) > 0.9;
    }

    @Environment(EnvType.CLIENT)
    public void setRain(float var1) {
        this.prevRain = var1;
        this.rain = var1;
    }

    public boolean isRaining() {
        return this.getRain(1.0F) > 0.2;
    }

    public boolean isRaining(BlockPos var1) {
        if (!this.isRaining()) {
            return false;
        } else if (!this.hasSkyAccess(var1)) {
            return false;
        } else if (this.getPrecipitationHeight(var1).getY() > var1.getY()) {
            return false;
        } else {
            Biome var2 = this.getBiome(var1);
            if (var2.isSnowy()) {
                return false;
            } else {
                return this.canSnowFall(var1, false) ? false : var2.isRainy();
            }
        }
    }

    public boolean isHumid(BlockPos var1) {
        Biome var2 = this.getBiome(var1);
        return var2.isHumid();
    }

    public SavedDataStorage getSavedDataStorage() {
        return this.savedDataStorage;
    }

    public void setSavedData(String var1, SavedData var2) {
        this.savedDataStorage.set(var1, var2);
    }

    public SavedData loadSavedData(Class var1, String var2) {
        return this.savedDataStorage.load(var1, var2);
    }

    public int getSavedDataCount(String var1) {
        return this.savedDataStorage.getNextCount(var1);
    }

    public void doGlobalEvent(int var1, BlockPos var2, int var3) {
        for (int var4 = 0; var4 < this.eventListeners.size(); var4++) {
            ((WorldEventListener)this.eventListeners.get(var4)).doGlobalEvent(var1, var2, var3);
        }
    }

    public void doEvent(int var1, BlockPos var2, int var3) {
        this.doEvent(null, var1, var2, var3);
    }

    public void doEvent(PlayerEntity var1, int var2, BlockPos var3, int var4) {
        try {
            for (int var5 = 0; var5 < this.eventListeners.size(); var5++) {
                ((WorldEventListener)this.eventListeners.get(var5)).doEvent(var1, var2, var3, var4);
            }
        } catch (Throwable var8) {
            CrashReport var6 = CrashReport.of(var8, "Playing level event");
            CrashReportCategory var7 = var6.addCategory("Level event being played");
            var7.add("Block coordinates", CrashReportCategory.formatPosition(var3));
            var7.add("Event source", var1);
            var7.add("Event type", var2);
            var7.add("Event data", var4);
            throw new CrashException(var6);
        }
    }

    public int getHeight() {
        return 256;
    }

    public int getDimensionHeight() {
        return this.dimension.hasNoSky() ? 128 : 256;
    }

    public Random setRandomSeed(int var1, int var2, int var3) {
        long var4 = var1 * 341873128712L + var2 * 132897987541L + this.getData().getSeed() + var3;
        this.random.setSeed(var4);
        return this.random;
    }

    public BlockPos findNearestStructure(String var1, BlockPos var2) {
        return this.getChunkSource().findNearestStructure(this, var1, var2);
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

    public CrashReportCategory populateCrashReport(CrashReport var1) {
        CrashReportCategory var2 = var1.addCategory("Affected level", 1);
        var2.add("Level name", this.data == null ? "????" : this.data.getName());
        var2.add("All players", new World__81161911(this));
        var2.add("Chunk stats", new World__76511190(this));

        try {
            this.data.populateCrashReport(var2);
        } catch (Throwable var4) {
            var2.add("Level Data Unobtainable", var4);
        }

        return var2;
    }

    public void updateBlockMiningProgress(int var1, BlockPos var2, int var3) {
        for (int var4 = 0; var4 < this.eventListeners.size(); var4++) {
            WorldEventListener var5 = (WorldEventListener)this.eventListeners.get(var4);
            var5.updateBlockMiningProgress(var1, var2, var3);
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
    public void addFireworksParticle(double var1, double var3, double var5, double var7, double var9, double var11, NbtCompound var13) {
    }

    public void updateNeighborComparators(BlockPos var1, Block var2) {
        for (Direction var4 : Direction__Plane.HORIZONTAL) {
            BlockPos var5 = var1.offset(var4);
            if (this.isChunkLoaded(var5)) {
                BlockState var6 = this.getBlockState(var5);
                if (Blocks.COMPARATOR.isSameDiode(var6.getBlock())) {
                    var6.getBlock().neighborChanged(this, var5, var6, var2);
                } else if (var6.getBlock().isSolid()) {
                    var5 = var5.offset(var4);
                    var6 = this.getBlockState(var5);
                    if (Blocks.COMPARATOR.isSameDiode(var6.getBlock())) {
                        var6.getBlock().neighborChanged(this, var5, var6, var2);
                    }
                }
            }
        }
    }

    public LocalDifficulty getLocalDifficulty(BlockPos var1) {
        long var2 = 0L;
        float var4 = 0.0F;
        if (this.isChunkLoaded(var1)) {
            var4 = this.getMoonSize();
            var2 = this.getChunk(var1).getInhabitedTime();
        }

        return new LocalDifficulty(this.getDifficulty(), this.getTimeOfDay(), var2, var4);
    }

    public Difficulty getDifficulty() {
        return this.getData().getDifficulty();
    }

    public int getAmbientDarkness() {
        return this.ambientDarkness;
    }

    public void setAmbientDarkness(int var1) {
        this.ambientDarkness = var1;
    }

    public void setLightningCooldown(int var1) {
        this.lightningCooldown = var1;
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
}

