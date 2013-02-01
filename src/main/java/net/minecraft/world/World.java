package net.minecraft.world;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.HopperBlock;
import net.minecraft.block.LiquidBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.SnowLayerBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.PathFinder;
import net.minecraft.entity.mob.player.PlayerEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.Tickable;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Directions;
import net.minecraft.util.math.Facings;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3dPool;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.chunk.ChunkSource;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.dimension.Dimension;
import net.minecraft.world.explosion.Explosion;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.saveddata.SavedData;
import net.minecraft.world.storage.SavedDataStorage;
import net.minecraft.world.storage.WorldStorage;
import net.minecraft.world.village.SavedVillageData;
import net.minecraft.world.village.VillageSiege;

public abstract class World implements WorldView {
    public boolean doTicksImmediately = false;
    public List entities = new ArrayList();
    protected List entitiesToRemove = new ArrayList();
    public List blockEntities = new ArrayList();
    private List pendingBlockEntities = new ArrayList();
    private List removedBlockEntities = new ArrayList();
    public List players = new ArrayList();
    public List globalEntities = new ArrayList();
    private long cloudColor = 16777215L;
    public int ambientDarkness = 0;
    protected int randomTickLCG = new Random().nextInt();
    protected final int randomTickLCGIncrement = 1013904223;
    protected float prevRain;
    protected float rain;
    protected float prevThunder;
    protected float thunder;
    public int lightningCooldown = 0;
    public int difficulty;
    public Random random = new Random();
    public final Dimension dimension;
    protected List eventListeners = new ArrayList();
    protected ChunkSource chunkSource;
    protected final WorldStorage storage;
    protected WorldData data;
    public boolean searchingSpawnPoint;
    public SavedDataStorage savedDataStorage;
    public final SavedVillageData villages;
    protected final VillageSiege villageSiege = new VillageSiege(this);
    public final Profiler profiler;
    private final Vec3dPool vec3dPool = new Vec3dPool(300, 2000);
    private final Calendar calendar = Calendar.getInstance();
    protected Scoreboard scoreboard = new Scoreboard();
    private ArrayList collisions = new ArrayList();
    private boolean isTickingBlockEntities;
    protected boolean spawnAnimals = true;
    protected boolean spawnMonsters = true;
    protected Set tickingChunks = new HashSet();
    private int ambientSoundCooldown = this.random.nextInt(12000);
    int[] lightPropagation = new int[32768];
    private List entitiesInArea = new ArrayList();
    public boolean isMultiplayer = false;

    @Override
    public Biome getBiome(int var1, int var2) {
        if (this.isChunkLoaded(var1, 0, var2)) {
            WorldChunk var3 = this.getChunk(var1, var2);
            if (var3 != null) {
                return var3.getBiomeAt(var1 & 15, var2 & 15, this.dimension.biomeSource);
            }
        }

        return this.dimension.biomeSource.getBiome(var1, var2);
    }

    public BiomeSource getBiomeSource() {
        return this.dimension.biomeSource;
    }

    @Environment(EnvType.CLIENT)
    public World(WorldStorage var1, String var2, Dimension var3, WorldSettings var4, Profiler var5) {
        this.storage = var1;
        this.profiler = var5;
        this.data = new WorldData(var4, var2);
        this.dimension = var3;
        this.savedDataStorage = new SavedDataStorage(var1);
        SavedVillageData var6 = (SavedVillageData)this.savedDataStorage.load(SavedVillageData.class, "villages");
        if (var6 == null) {
            this.villages = new SavedVillageData(this);
            this.savedDataStorage.set("villages", this.villages);
        } else {
            this.villages = var6;
            this.villages.setWorld(this);
        }

        var3.init(this);
        this.chunkSource = this.createChunkCache();
        this.initAmbientDarkness();
        this.initWeather();
    }

    public World(WorldStorage var1, String var2, WorldSettings var3, Dimension var4, Profiler var5) {
        this.storage = var1;
        this.profiler = var5;
        this.savedDataStorage = new SavedDataStorage(var1);
        this.data = var1.loadData();
        if (var4 != null) {
            this.dimension = var4;
        } else if (this.data != null && this.data.getDimensionId() != 0) {
            this.dimension = Dimension.fromId(this.data.getDimensionId());
        } else {
            this.dimension = Dimension.fromId(0);
        }

        if (this.data == null) {
            this.data = new WorldData(var3, var2);
        } else {
            this.data.setName(var2);
        }

        this.dimension.init(this);
        this.chunkSource = this.createChunkCache();
        if (!this.data.isInitialized()) {
            try {
                this.init(var3);
            } catch (Throwable var10) {
                CrashReport var7 = CrashReport.of(var10, "Exception initializing level");

                try {
                    this.populateCrashReport(var7);
                } catch (Throwable var9) {
                }

                throw new CrashException(var7);
            }

            this.data.setInitialized(true);
        }

        SavedVillageData var6 = (SavedVillageData)this.savedDataStorage.load(SavedVillageData.class, "villages");
        if (var6 == null) {
            this.villages = new SavedVillageData(this);
            this.savedDataStorage.set("villages", this.villages);
        } else {
            this.villages = var6;
            this.villages.setWorld(this);
        }

        this.initAmbientDarkness();
        this.initWeather();
    }

    protected abstract ChunkSource createChunkCache();

    protected void init(WorldSettings var1) {
        this.data.setInitialized(true);
    }

    public int getSurfaceBlock(int var1, int var2) {
        int var3 = 63;

        while (!this.isAir(var1, var3 + 1, var2)) {
            var3++;
        }

        return this.getBlock(var1, var3, var2);
    }

    @Environment(EnvType.CLIENT)
    public void resetSpawnPoint() {
        this.setSpawnPoint(8, 64, 8);
    }

    @Override
    public int getBlock(int var1, int var2, int var3) {
        if (var1 < -30000000 || var3 < -30000000 || var1 >= 30000000 || var3 >= 30000000) {
            return 0;
        }

        if (var2 < 0) {
            return 0;
        }

        if (var2 >= 256) {
            return 0;
        }

        WorldChunk var4 = null;

        try {
            var4 = this.getChunkAt(var1 >> 4, var3 >> 4);
            return var4.getBlockAt(var1 & 15, var2, var3 & 15);
        } catch (Throwable var8) {
            CrashReport var6 = CrashReport.of(var8, "Exception getting block type in world");
            CrashReportCategory var7 = var6.addCategory("Requested block coordinates");
            var7.add("Found chunk", var4 == null);
            var7.add("Location", CrashReportCategory.formatPosition(var1, var2, var3));
            throw new CrashException(var6);
        }
    }

    public int getOpacity(int var1, int var2, int var3) {
        if (var1 < -30000000 || var3 < -30000000 || var1 >= 30000000 || var3 >= 30000000) {
            return 0;
        } else if (var2 < 0) {
            return 0;
        } else {
            return var2 >= 256 ? 0 : this.getChunkAt(var1 >> 4, var3 >> 4).getOpacityAt(var1 & 15, var2, var3 & 15);
        }
    }

    @Override
    public boolean isAir(int var1, int var2, int var3) {
        return this.getBlock(var1, var2, var3) == 0;
    }

    public boolean hasBlockEntity(int var1, int var2, int var3) {
        int var4 = this.getBlock(var1, var2, var3);
        return Block.BY_ID[var4] != null && Block.BY_ID[var4].hasBlockEntity();
    }

    public int getRenderType(int var1, int var2, int var3) {
        int var4 = this.getBlock(var1, var2, var3);
        return Block.BY_ID[var4] != null ? Block.BY_ID[var4].getRenderType() : -1;
    }

    public boolean isChunkLoaded(int var1, int var2, int var3) {
        return var2 >= 0 && var2 < 256 ? this.isChunkLoadedAt(var1 >> 4, var3 >> 4) : false;
    }

    public boolean isAreaLoaded(int var1, int var2, int var3, int var4) {
        return this.isAreaLoaded(var1 - var4, var2 - var4, var3 - var4, var1 + var4, var2 + var4, var3 + var4);
    }

    public boolean isAreaLoaded(int var1, int var2, int var3, int var4, int var5, int var6) {
        if (var5 >= 0 && var2 < 256) {
            var1 >>= 4;
            var3 >>= 4;
            var4 >>= 4;
            var6 >>= 4;

            for (int var7 = var1; var7 <= var4; var7++) {
                for (int var8 = var3; var8 <= var6; var8++) {
                    if (!this.isChunkLoadedAt(var7, var8)) {
                        return false;
                    }
                }
            }

            return true;
        } else {
            return false;
        }
    }

    protected boolean isChunkLoadedAt(int var1, int var2) {
        return this.chunkSource.hasChunk(var1, var2);
    }

    public WorldChunk getChunk(int var1, int var2) {
        return this.getChunkAt(var1 >> 4, var2 >> 4);
    }

    public WorldChunk getChunkAt(int var1, int var2) {
        return this.chunkSource.getChunk(var1, var2);
    }

    public boolean setBlockWithMetadata(int var1, int var2, int var3, int var4, int var5, int var6) {
        if (var1 < -30000000 || var3 < -30000000 || var1 >= 30000000 || var3 >= 30000000) {
            return false;
        }

        if (var2 < 0) {
            return false;
        }

        if (var2 >= 256) {
            return false;
        }

        WorldChunk var7 = this.getChunkAt(var1 >> 4, var3 >> 4);
        int var8 = 0;
        if ((var6 & 1) != 0) {
            var8 = var7.getBlockAt(var1 & 15, var2, var3 & 15);
        }

        boolean var9 = var7.setBlockWithMetadataAt(var1 & 15, var2, var3 & 15, var4, var5);
        this.profiler.push("checkLight");
        this.checkLight(var1, var2, var3);
        this.profiler.pop();
        if (var9) {
            if ((var6 & 2) != 0 && (!this.isMultiplayer || (var6 & 4) == 0)) {
                this.notifyBlockChanged(var1, var2, var3);
            }

            if (!this.isMultiplayer && (var6 & 1) != 0) {
                this.onBlockChanged(var1, var2, var3, var8);
                Block var10 = Block.BY_ID[var4];
                if (var10 != null && var10.isAnalogSignalSource()) {
                    this.updateNeighborComparators(var1, var2, var3, var4);
                }
            }
        }

        return var9;
    }

    @Override
    public Material getMaterial(int var1, int var2, int var3) {
        int var4 = this.getBlock(var1, var2, var3);
        return var4 == 0 ? Material.AIR : Block.BY_ID[var4].material;
    }

    @Override
    public int getBlockMetadata(int var1, int var2, int var3) {
        if (var1 < -30000000 || var3 < -30000000 || var1 >= 30000000 || var3 >= 30000000) {
            return 0;
        }

        if (var2 < 0) {
            return 0;
        }

        if (var2 >= 256) {
            return 0;
        }

        WorldChunk var4 = this.getChunkAt(var1 >> 4, var3 >> 4);
        var1 &= 15;
        var3 &= 15;
        return var4.getBlockMetadataAt(var1, var2, var3);
    }

    public boolean setBlockMetadata(int var1, int var2, int var3, int var4, int var5) {
        if (var1 < -30000000 || var3 < -30000000 || var1 >= 30000000 || var3 >= 30000000) {
            return false;
        }

        if (var2 < 0) {
            return false;
        }

        if (var2 >= 256) {
            return false;
        }

        WorldChunk var6 = this.getChunkAt(var1 >> 4, var3 >> 4);
        int var7 = var1 & 15;
        int var8 = var3 & 15;
        boolean var9 = var6.setBlockMetadataAt(var7, var2, var8, var4);
        if (var9) {
            int var10 = var6.getBlockAt(var7, var2, var8);
            if ((var5 & 2) != 0 && (!this.isMultiplayer || (var5 & 4) == 0)) {
                this.notifyBlockChanged(var1, var2, var3);
            }

            if (!this.isMultiplayer && (var5 & 1) != 0) {
                this.onBlockChanged(var1, var2, var3, var10);
                Block var11 = Block.BY_ID[var10];
                if (var11 != null && var11.isAnalogSignalSource()) {
                    this.updateNeighborComparators(var1, var2, var3, var10);
                }
            }
        }

        return var9;
    }

    public boolean removeBlock(int var1, int var2, int var3) {
        return this.setBlockWithMetadata(var1, var2, var3, 0, 0, 3);
    }

    public boolean breakBlock(int var1, int var2, int var3, boolean var4) {
        int var5 = this.getBlock(var1, var2, var3);
        if (var5 > 0) {
            int var6 = this.getBlockMetadata(var1, var2, var3);
            this.doEvent(2001, var1, var2, var3, var5 + (var6 << 12));
            if (var4) {
                Block.BY_ID[var5].dropItems(this, var1, var2, var3, var6, 0);
            }

            return this.setBlockWithMetadata(var1, var2, var3, 0, 0, 3);
        } else {
            return false;
        }
    }

    public boolean setBlock(int var1, int var2, int var3, int var4) {
        return this.setBlockWithMetadata(var1, var2, var3, var4, 0, 3);
    }

    public void notifyBlockChanged(int var1, int var2, int var3) {
        for (int var4 = 0; var4 < this.eventListeners.size(); var4++) {
            ((WorldEventListener)this.eventListeners.get(var4)).notifyBlockChanged(var1, var2, var3);
        }
    }

    public void onBlockChanged(int var1, int var2, int var3, int var4) {
        this.updateNeighbors(var1, var2, var3, var4);
    }

    public void onHeightMapChanged(int var1, int var2, int var3, int var4) {
        if (var3 > var4) {
            int var5 = var4;
            var4 = var3;
            var3 = var5;
        }

        if (!this.dimension.noSky) {
            for (int var6 = var3; var6 <= var4; var6++) {
                this.updateLight(LightType.SKY, var1, var6, var2);
            }
        }

        this.notifyRegionChanged(var1, var3, var2, var1, var4, var2);
    }

    public void notifyRegionChanged(int var1, int var2, int var3, int var4, int var5, int var6) {
        for (int var7 = 0; var7 < this.eventListeners.size(); var7++) {
            ((WorldEventListener)this.eventListeners.get(var7)).notifyRegionChanged(var1, var2, var3, var4, var5, var6);
        }
    }

    public void updateNeighbors(int var1, int var2, int var3, int var4) {
        this.neighborChanged(var1 - 1, var2, var3, var4);
        this.neighborChanged(var1 + 1, var2, var3, var4);
        this.neighborChanged(var1, var2 - 1, var3, var4);
        this.neighborChanged(var1, var2 + 1, var3, var4);
        this.neighborChanged(var1, var2, var3 - 1, var4);
        this.neighborChanged(var1, var2, var3 + 1, var4);
    }

    public void updateNeighborsExcept(int var1, int var2, int var3, int var4, int var5) {
        if (var5 != 4) {
            this.neighborChanged(var1 - 1, var2, var3, var4);
        }

        if (var5 != 5) {
            this.neighborChanged(var1 + 1, var2, var3, var4);
        }

        if (var5 != 0) {
            this.neighborChanged(var1, var2 - 1, var3, var4);
        }

        if (var5 != 1) {
            this.neighborChanged(var1, var2 + 1, var3, var4);
        }

        if (var5 != 2) {
            this.neighborChanged(var1, var2, var3 - 1, var4);
        }

        if (var5 != 3) {
            this.neighborChanged(var1, var2, var3 + 1, var4);
        }
    }

    public void neighborChanged(int var1, int var2, int var3, int var4) {
        if (!this.isMultiplayer) {
            int var5 = this.getBlock(var1, var2, var3);
            Block var6 = Block.BY_ID[var5];
            if (var6 != null) {
                try {
                    var6.neighborChanged(this, var1, var2, var3, var4);
                } catch (Throwable var13) {
                    CrashReport var8 = CrashReport.of(var13, "Exception while updating neighbours");
                    CrashReportCategory var9 = var8.addCategory("Block being updated");

                    int var10;
                    try {
                        var10 = this.getBlockMetadata(var1, var2, var3);
                    } catch (Throwable var12) {
                        var10 = -1;
                    }

                    var9.add("Source block type", new World__34853221(this, var4));
                    CrashReportCategory.addBlockDetails(var9, var1, var2, var3, var5, var10);
                    throw new CrashException(var8);
                }
            }
        }
    }

    public boolean willTickThisTick(int var1, int var2, int var3, int var4) {
        return false;
    }

    public boolean hasSkyAccess(int var1, int var2, int var3) {
        return this.getChunkAt(var1 >> 4, var3 >> 4).hasSkyAccessAt(var1 & 15, var2, var3 & 15);
    }

    public int getActualLight(int var1, int var2, int var3) {
        if (var2 < 0) {
            return 0;
        }

        if (var2 >= 256) {
            var2 = 255;
        }

        return this.getChunkAt(var1 >> 4, var3 >> 4).getActualLightAt(var1 & 15, var2, var3 & 15, 0);
    }

    public int getRawBrightness(int var1, int var2, int var3) {
        return this.getRawBrightness(var1, var2, var3, true);
    }

    public int getRawBrightness(int var1, int var2, int var3, boolean var4) {
        if (var1 >= -30000000 && var3 >= -30000000 && var1 < 30000000 && var3 < 30000000) {
            if (var4) {
                int var5 = this.getBlock(var1, var2, var3);
                if (Block.USES_NEIGHBOR_LIGHT[var5]) {
                    int var6 = this.getRawBrightness(var1, var2 + 1, var3, false);
                    int var7 = this.getRawBrightness(var1 + 1, var2, var3, false);
                    int var8 = this.getRawBrightness(var1 - 1, var2, var3, false);
                    int var9 = this.getRawBrightness(var1, var2, var3 + 1, false);
                    int var10 = this.getRawBrightness(var1, var2, var3 - 1, false);
                    if (var7 > var6) {
                        var6 = var7;
                    }

                    if (var8 > var6) {
                        var6 = var8;
                    }

                    if (var9 > var6) {
                        var6 = var9;
                    }

                    if (var10 > var6) {
                        var6 = var10;
                    }

                    return var6;
                }
            }

            if (var2 < 0) {
                return 0;
            }

            if (var2 >= 256) {
                var2 = 255;
            }

            WorldChunk var13 = this.getChunkAt(var1 >> 4, var3 >> 4);
            var1 &= 15;
            var3 &= 15;
            return var13.getActualLightAt(var1, var2, var3, this.ambientDarkness);
        } else {
            return 15;
        }
    }

    public int getHeight(int var1, int var2) {
        if (var1 >= -30000000 && var2 >= -30000000 && var1 < 30000000 && var2 < 30000000) {
            if (!this.isChunkLoadedAt(var1 >> 4, var2 >> 4)) {
                return 0;
            }

            WorldChunk var3 = this.getChunkAt(var1 >> 4, var2 >> 4);
            return var3.getHeight(var1 & 15, var2 & 15);
        } else {
            return 0;
        }
    }

    public int getLowestHeight(int var1, int var2) {
        if (var1 >= -30000000 && var2 >= -30000000 && var1 < 30000000 && var2 < 30000000) {
            if (!this.isChunkLoadedAt(var1 >> 4, var2 >> 4)) {
                return 0;
            }

            WorldChunk var3 = this.getChunkAt(var1 >> 4, var2 >> 4);
            return var3.lowestHeight;
        } else {
            return 0;
        }
    }

    @Environment(EnvType.CLIENT)
    public int getBrightness(LightType var1, int var2, int var3, int var4) {
        if (this.dimension.noSky && var1 == LightType.SKY) {
            return 0;
        }

        if (var3 < 0) {
            var3 = 0;
        }

        if (var3 >= 256) {
            return var1.defaultValue;
        }

        if (var2 >= -30000000 && var4 >= -30000000 && var2 < 30000000 && var4 < 30000000) {
            int var5 = var2 >> 4;
            int var6 = var4 >> 4;
            if (!this.isChunkLoadedAt(var5, var6)) {
                return var1.defaultValue;
            }

            if (Block.USES_NEIGHBOR_LIGHT[this.getBlock(var2, var3, var4)]) {
                int var12 = this.getLight(var1, var2, var3 + 1, var4);
                int var8 = this.getLight(var1, var2 + 1, var3, var4);
                int var9 = this.getLight(var1, var2 - 1, var3, var4);
                int var10 = this.getLight(var1, var2, var3, var4 + 1);
                int var11 = this.getLight(var1, var2, var3, var4 - 1);
                if (var8 > var12) {
                    var12 = var8;
                }

                if (var9 > var12) {
                    var12 = var9;
                }

                if (var10 > var12) {
                    var12 = var10;
                }

                if (var11 > var12) {
                    var12 = var11;
                }

                return var12;
            } else {
                WorldChunk var7 = this.getChunkAt(var5, var6);
                return var7.getLightAt(var1, var2 & 15, var3, var4 & 15);
            }
        } else {
            return var1.defaultValue;
        }
    }

    public int getLight(LightType var1, int var2, int var3, int var4) {
        if (var3 < 0) {
            var3 = 0;
        }

        if (var3 >= 256) {
            var3 = 255;
        }

        if (var2 >= -30000000 && var4 >= -30000000 && var2 < 30000000 && var4 < 30000000) {
            int var5 = var2 >> 4;
            int var6 = var4 >> 4;
            if (!this.isChunkLoadedAt(var5, var6)) {
                return var1.defaultValue;
            }

            WorldChunk var7 = this.getChunkAt(var5, var6);
            return var7.getLightAt(var1, var2 & 15, var3, var4 & 15);
        } else {
            return var1.defaultValue;
        }
    }

    public void setLight(LightType var1, int var2, int var3, int var4, int var5) {
        if (var2 >= -30000000 && var4 >= -30000000 && var2 < 30000000 && var4 < 30000000) {
            if (var3 >= 0) {
                if (var3 < 256) {
                    if (this.isChunkLoadedAt(var2 >> 4, var4 >> 4)) {
                        WorldChunk var6 = this.getChunkAt(var2 >> 4, var4 >> 4);
                        var6.setLightAt(var1, var2 & 15, var3, var4 & 15, var5);

                        for (int var7 = 0; var7 < this.eventListeners.size(); var7++) {
                            ((WorldEventListener)this.eventListeners.get(var7)).notifyLightChanged(var2, var3, var4);
                        }
                    }
                }
            }
        }
    }

    public void notifyLightChanged(int var1, int var2, int var3) {
        for (int var4 = 0; var4 < this.eventListeners.size(); var4++) {
            ((WorldEventListener)this.eventListeners.get(var4)).notifyLightChanged(var1, var2, var3);
        }
    }

    @Override
    public float getBrightness(int var1, int var2, int var3) {
        return this.dimension.brightnessTable[this.getRawBrightness(var1, var2, var3)];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightColor(int var1, int var2, int var3, int var4) {
        int var5 = this.getBrightness(LightType.SKY, var1, var2, var3);
        int var6 = this.getBrightness(LightType.BLOCK, var1, var2, var3);
        if (var6 < var4) {
            var6 = var4;
        }

        return var5 << 20 | var6 << 4;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float getBrightness(int var1, int var2, int var3, int var4) {
        int var5 = this.getRawBrightness(var1, var2, var3);
        if (var5 < var4) {
            var5 = var4;
        }

        return this.dimension.brightnessTable[var5];
    }

    public boolean isSunny() {
        return this.ambientDarkness < 4;
    }

    public HitResult rayTrace(Vec3d var1, Vec3d var2) {
        return this.rayTrace(var1, var2, false, false);
    }

    public HitResult rayTrace(Vec3d var1, Vec3d var2, boolean var3) {
        return this.rayTrace(var1, var2, var3, false);
    }

    public HitResult rayTrace(Vec3d var1, Vec3d var2, boolean var3, boolean var4) {
        if (Double.isNaN(var1.x) || Double.isNaN(var1.y) || Double.isNaN(var1.z)) {
            return null;
        }

        if (!Double.isNaN(var2.x) && !Double.isNaN(var2.y) && !Double.isNaN(var2.z)) {
            int var5 = MathHelper.floor(var2.x);
            int var6 = MathHelper.floor(var2.y);
            int var7 = MathHelper.floor(var2.z);
            int var8 = MathHelper.floor(var1.x);
            int var9 = MathHelper.floor(var1.y);
            int var10 = MathHelper.floor(var1.z);
            int var11 = this.getBlock(var8, var9, var10);
            int var12 = this.getBlockMetadata(var8, var9, var10);
            Block var13 = Block.BY_ID[var11];
            if ((!var4 || var13 == null || var13.getCollisionShape(this, var8, var9, var10) != null) && var11 > 0 && var13.canRayTrace(var12, var3)) {
                HitResult var14 = var13.rayTrace(this, var8, var9, var10, var1, var2);
                if (var14 != null) {
                    return var14;
                }
            }

            var11 = 200;

            while (var11-- >= 0) {
                if (Double.isNaN(var1.x) || Double.isNaN(var1.y) || Double.isNaN(var1.z)) {
                    return null;
                }

                if (var8 == var5 && var9 == var6 && var10 == var7) {
                    return null;
                }

                boolean var40 = true;
                boolean var41 = true;
                boolean var42 = true;
                double var15 = 999.0;
                double var17 = 999.0;
                double var19 = 999.0;
                if (var5 > var8) {
                    var15 = var8 + 1.0;
                } else if (var5 < var8) {
                    var15 = var8 + 0.0;
                } else {
                    var40 = false;
                }

                if (var6 > var9) {
                    var17 = var9 + 1.0;
                } else if (var6 < var9) {
                    var17 = var9 + 0.0;
                } else {
                    var41 = false;
                }

                if (var7 > var10) {
                    var19 = var10 + 1.0;
                } else if (var7 < var10) {
                    var19 = var10 + 0.0;
                } else {
                    var42 = false;
                }

                double var21 = 999.0;
                double var23 = 999.0;
                double var25 = 999.0;
                double var27 = var2.x - var1.x;
                double var29 = var2.y - var1.y;
                double var31 = var2.z - var1.z;
                if (var40) {
                    var21 = (var15 - var1.x) / var27;
                }

                if (var41) {
                    var23 = (var17 - var1.y) / var29;
                }

                if (var42) {
                    var25 = (var19 - var1.z) / var31;
                }

                byte var33 = 0;
                if (var21 < var23 && var21 < var25) {
                    if (var5 > var8) {
                        var33 = 4;
                    } else {
                        var33 = 5;
                    }

                    var1.x = var15;
                    var1.y += var29 * var21;
                    var1.z += var31 * var21;
                } else if (var23 < var25) {
                    if (var6 > var9) {
                        var33 = 0;
                    } else {
                        var33 = 1;
                    }

                    var1.x += var27 * var23;
                    var1.y = var17;
                    var1.z += var31 * var23;
                } else {
                    if (var7 > var10) {
                        var33 = 2;
                    } else {
                        var33 = 3;
                    }

                    var1.x += var27 * var25;
                    var1.y += var29 * var25;
                    var1.z = var19;
                }

                Vec3d var34 = this.getVec3dPool().create(var1.x, var1.y, var1.z);
                var8 = (int)(var34.x = MathHelper.floor(var1.x));
                if (var33 == 5) {
                    var8--;
                    var34.x++;
                }

                var9 = (int)(var34.y = MathHelper.floor(var1.y));
                if (var33 == 1) {
                    var9--;
                    var34.y++;
                }

                var10 = (int)(var34.z = MathHelper.floor(var1.z));
                if (var33 == 3) {
                    var10--;
                    var34.z++;
                }

                int var35 = this.getBlock(var8, var9, var10);
                int var36 = this.getBlockMetadata(var8, var9, var10);
                Block var37 = Block.BY_ID[var35];
                if ((!var4 || var37 == null || var37.getCollisionShape(this, var8, var9, var10) != null) && var35 > 0 && var37.canRayTrace(var36, var3)) {
                    HitResult var38 = var37.rayTrace(this, var8, var9, var10, var1, var2);
                    if (var38 != null) {
                        return var38;
                    }
                }
            }

            return null;
        } else {
            return null;
        }
    }

    public void playSound(Entity var1, String var2, float var3, float var4) {
        if (var1 != null && var2 != null) {
            for (int var5 = 0; var5 < this.eventListeners.size(); var5++) {
                ((WorldEventListener)this.eventListeners.get(var5)).playSound(var2, var1.x, var1.y - var1.eyeHeight, var1.z, var3, var4);
            }
        }
    }

    public void playSound(PlayerEntity var1, String var2, float var3, float var4) {
        if (var1 != null && var2 != null) {
            for (int var5 = 0; var5 < this.eventListeners.size(); var5++) {
                ((WorldEventListener)this.eventListeners.get(var5)).playSound(var1, var2, var1.x, var1.y - var1.eyeHeight, var1.z, var3, var4);
            }
        }
    }

    public void playSound(double var1, double var3, double var5, String var7, float var8, float var9) {
        if (var7 != null) {
            for (int var10 = 0; var10 < this.eventListeners.size(); var10++) {
                ((WorldEventListener)this.eventListeners.get(var10)).playSound(var7, var1, var3, var5, var8, var9);
            }
        }
    }

    public void playSound(double var1, double var3, double var5, String var7, float var8, float var9, boolean var10) {
    }

    public void playRecordMusic(String var1, int var2, int var3, int var4) {
        for (int var5 = 0; var5 < this.eventListeners.size(); var5++) {
            ((WorldEventListener)this.eventListeners.get(var5)).playRecordMusic(var1, var2, var3, var4);
        }
    }

    public void addParticle(String var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        for (int var14 = 0; var14 < this.eventListeners.size(); var14++) {
            ((WorldEventListener)this.eventListeners.get(var14)).addParticle(var1, var2, var4, var6, var8, var10, var12);
        }
    }

    public boolean addGlobalEntity(Entity var1) {
        this.globalEntities.add(var1);
        return true;
    }

    public boolean addEntity(Entity var1) {
        int var2 = MathHelper.floor(var1.x / 16.0);
        int var3 = MathHelper.floor(var1.z / 16.0);
        boolean var4 = false;
        if (var1 instanceof PlayerEntity) {
            var4 = true;
        }

        if (!var4 && !this.isChunkLoadedAt(var2, var3)) {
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
        if (var1.inChunk && this.isChunkLoadedAt(var2, var3)) {
            this.getChunkAt(var2, var3).removeEntity(var1);
        }

        this.entities.remove(var1);
        this.notifyEntityRemoved(var1);
    }

    public void addEventListener(WorldEventListener var1) {
        this.eventListeners.add(var1);
    }

    public List getCollisions(Entity var1, Box var2) {
        this.collisions.clear();
        int var3 = MathHelper.floor(var2.minX);
        int var4 = MathHelper.floor(var2.maxX + 1.0);
        int var5 = MathHelper.floor(var2.minY);
        int var6 = MathHelper.floor(var2.maxY + 1.0);
        int var7 = MathHelper.floor(var2.minZ);
        int var8 = MathHelper.floor(var2.maxZ + 1.0);

        for (int var9 = var3; var9 < var4; var9++) {
            for (int var10 = var7; var10 < var8; var10++) {
                if (this.isChunkLoaded(var9, 64, var10)) {
                    for (int var11 = var5 - 1; var11 < var6; var11++) {
                        Block var12 = Block.BY_ID[this.getBlock(var9, var11, var10)];
                        if (var12 != null) {
                            var12.addCollisions(this, var9, var11, var10, var2, this.collisions, var1);
                        }
                    }
                }
            }
        }

        double var14 = 0.25;
        List var15 = this.getEntities(var1, var2.grown(var14, var14, var14));

        for (int var16 = 0; var16 < var15.size(); var16++) {
            Box var13 = ((Entity)var15.get(var16)).getCollisionShape();
            if (var13 != null && var13.intersects(var2)) {
                this.collisions.add(var13);
            }

            var13 = var1.getCollisionAgainstShape((Entity)var15.get(var16));
            if (var13 != null && var13.intersects(var2)) {
                this.collisions.add(var13);
            }
        }

        return this.collisions;
    }

    @Environment(EnvType.CLIENT)
    public void removeEventListener(WorldEventListener var1) {
        this.eventListeners.remove(var1);
    }

    public List getBlockCollisions(Box var1) {
        this.collisions.clear();
        int var2 = MathHelper.floor(var1.minX);
        int var3 = MathHelper.floor(var1.maxX + 1.0);
        int var4 = MathHelper.floor(var1.minY);
        int var5 = MathHelper.floor(var1.maxY + 1.0);
        int var6 = MathHelper.floor(var1.minZ);
        int var7 = MathHelper.floor(var1.maxZ + 1.0);

        for (int var8 = var2; var8 < var3; var8++) {
            for (int var9 = var6; var9 < var7; var9++) {
                if (this.isChunkLoaded(var8, 64, var9)) {
                    for (int var10 = var4 - 1; var10 < var5; var10++) {
                        Block var11 = Block.BY_ID[this.getBlock(var8, var10, var9)];
                        if (var11 != null) {
                            var11.addCollisions(this, var8, var10, var9, var1, this.collisions, null);
                        }
                    }
                }
            }
        }

        return this.collisions;
    }

    public int calculateAmbientDarkness(float var1) {
        float var2 = this.getTimeOfDay(var1);
        float var3 = 1.0F - (MathHelper.cos(var2 * (float) Math.PI * 2.0F) * 2.0F + 0.5F);
        if (var3 < 0.0F) {
            var3 = 0.0F;
        }

        if (var3 > 1.0F) {
            var3 = 1.0F;
        }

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
        if (var3 < 0.0F) {
            var3 = 0.0F;
        }

        if (var3 > 1.0F) {
            var3 = 1.0F;
        }

        var3 = 1.0F - var3;
        var3 = (float)(var3 * (1.0 - this.getRain(var1) * 5.0F / 16.0));
        var3 = (float)(var3 * (1.0 - this.getThunder(var1) * 5.0F / 16.0));
        return var3 * 0.8F + 0.2F;
    }

    @Environment(EnvType.CLIENT)
    public Vec3d getSkyColor(Entity var1, float var2) {
        float var3 = this.getTimeOfDay(var2);
        float var4 = MathHelper.cos(var3 * (float) Math.PI * 2.0F) * 2.0F + 0.5F;
        if (var4 < 0.0F) {
            var4 = 0.0F;
        }

        if (var4 > 1.0F) {
            var4 = 1.0F;
        }

        int var5 = MathHelper.floor(var1.x);
        int var6 = MathHelper.floor(var1.z);
        Biome var7 = this.getBiome(var5, var6);
        float var8 = var7.getTemperature();
        int var9 = var7.getSkyColor(var8);
        float var10 = (var9 >> 16 & 0xFF) / 255.0F;
        float var11 = (var9 >> 8 & 0xFF) / 255.0F;
        float var12 = (var9 & 0xFF) / 255.0F;
        var10 *= var4;
        var11 *= var4;
        var12 *= var4;
        float var13 = this.getRain(var2);
        if (var13 > 0.0F) {
            float var14 = (var10 * 0.3F + var11 * 0.59F + var12 * 0.11F) * 0.6F;
            float var15 = 1.0F - var13 * 0.75F;
            var10 = var10 * var15 + var14 * (1.0F - var15);
            var11 = var11 * var15 + var14 * (1.0F - var15);
            var12 = var12 * var15 + var14 * (1.0F - var15);
        }

        float var20 = this.getThunder(var2);
        if (var20 > 0.0F) {
            float var21 = (var10 * 0.3F + var11 * 0.59F + var12 * 0.11F) * 0.2F;
            float var16 = 1.0F - var20 * 0.75F;
            var10 = var10 * var16 + var21 * (1.0F - var16);
            var11 = var11 * var16 + var21 * (1.0F - var16);
            var12 = var12 * var16 + var21 * (1.0F - var16);
        }

        if (this.lightningCooldown > 0) {
            float var22 = this.lightningCooldown - var2;
            if (var22 > 1.0F) {
                var22 = 1.0F;
            }

            var22 *= 0.45F;
            var10 = var10 * (1.0F - var22) + 0.8F * var22;
            var11 = var11 * (1.0F - var22) + 0.8F * var22;
            var12 = var12 * (1.0F - var22) + 1.0F * var22;
        }

        return this.getVec3dPool().create(var10, var11, var12);
    }

    public float getTimeOfDay(float var1) {
        return this.dimension.getTimeOfDay(this.data.getTimeOfDay(), var1);
    }

    public float getSunAngle(float var1) {
        float var2 = this.getTimeOfDay(var1);
        return var2 * (float) Math.PI * 2.0F;
    }

    @Environment(EnvType.CLIENT)
    public int getMoonPhase(float var1) {
        return this.dimension.getMoonPhase(this.data.getTimeOfDay(), var1);
    }

    @Environment(EnvType.CLIENT)
    public Vec3d getCloudColor(float var1) {
        float var2 = this.getTimeOfDay(var1);
        float var3 = MathHelper.cos(var2 * (float) Math.PI * 2.0F) * 2.0F + 0.5F;
        if (var3 < 0.0F) {
            var3 = 0.0F;
        }

        if (var3 > 1.0F) {
            var3 = 1.0F;
        }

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
        float var14 = this.getThunder(var1);
        if (var14 > 0.0F) {
            float var15 = (var4 * 0.3F + var5 * 0.59F + var6 * 0.11F) * 0.2F;
            float var10 = 1.0F - var14 * 0.95F;
            var4 = var4 * var10 + var15 * (1.0F - var10);
            var5 = var5 * var10 + var15 * (1.0F - var10);
            var6 = var6 * var10 + var15 * (1.0F - var10);
        }

        return this.getVec3dPool().create(var4, var5, var6);
    }

    @Environment(EnvType.CLIENT)
    public Vec3d getFogColor(float var1) {
        float var2 = this.getTimeOfDay(var1);
        return this.dimension.getFogColor(var2, var1);
    }

    public int getPrecipitationHeight(int var1, int var2) {
        return this.getChunk(var1, var2).getPrecipitationHeightAt(var1 & 15, var2 & 15);
    }

    public int getSurfaceHeight(int var1, int var2) {
        WorldChunk var3 = this.getChunk(var1, var2);
        int var4 = var3.getHighestSectionOffset() + 15;
        var1 &= 15;
        var2 &= 15;

        while (var4 > 0) {
            int var5 = var3.getBlockAt(var1, var4, var2);
            if (var5 != 0 && Block.BY_ID[var5].material.blocksMovement() && Block.BY_ID[var5].material != Material.LEAVES) {
                return var4 + 1;
            }

            var4--;
        }

        return -1;
    }

    @Environment(EnvType.CLIENT)
    public float getStarBrightness(float var1) {
        float var2 = this.getTimeOfDay(var1);
        float var3 = 1.0F - (MathHelper.cos(var2 * (float) Math.PI * 2.0F) * 2.0F + 0.25F);
        if (var3 < 0.0F) {
            var3 = 0.0F;
        }

        if (var3 > 1.0F) {
            var3 = 1.0F;
        }

        return var3 * var3 * 0.5F;
    }

    public void scheduleTick(int var1, int var2, int var3, int var4, int var5) {
    }

    public void scheduleTick(int var1, int var2, int var3, int var4, int var5, int var6) {
    }

    public void loadScheduledTick(int var1, int var2, int var3, int var4, int var5) {
    }

    public void tickEntities() {
        this.profiler.push("entities");
        this.profiler.push("global");

        for (int var1 = 0; var1 < this.globalEntities.size(); var1++) {
            Entity var2 = (Entity)this.globalEntities.get(var1);

            try {
                var2.ticks++;
                var2.tick();
            } catch (Throwable var8) {
                CrashReport var4 = CrashReport.of(var8, "Ticking entity");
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

        for (int var9 = 0; var9 < this.entitiesToRemove.size(); var9++) {
            Entity var13 = (Entity)this.entitiesToRemove.get(var9);
            int var3 = var13.chunkX;
            int var20 = var13.chunkZ;
            if (var13.inChunk && this.isChunkLoadedAt(var3, var20)) {
                this.getChunkAt(var3, var20).removeEntity(var13);
            }
        }

        for (int var10 = 0; var10 < this.entitiesToRemove.size(); var10++) {
            this.notifyEntityRemoved((Entity)this.entitiesToRemove.get(var10));
        }

        this.entitiesToRemove.clear();
        this.profiler.swap("regular");

        for (int var11 = 0; var11 < this.entities.size(); var11++) {
            Entity var14 = (Entity)this.entities.get(var11);
            if (var14.vehicle != null) {
                if (!var14.vehicle.removed && var14.vehicle.rider == var14) {
                    continue;
                }

                var14.vehicle.rider = null;
                var14.vehicle = null;
            }

            this.profiler.push("tick");
            if (!var14.removed) {
                try {
                    this.tickEntity(var14);
                } catch (Throwable var7) {
                    CrashReport var21 = CrashReport.of(var7, "Ticking entity");
                    CrashReportCategory var25 = var21.addCategory("Entity being ticked");
                    var14.populateCrashReport(var25);
                    throw new CrashException(var21);
                }
            }

            this.profiler.pop();
            this.profiler.push("remove");
            if (var14.removed) {
                int var17 = var14.chunkX;
                int var22 = var14.chunkZ;
                if (var14.inChunk && this.isChunkLoadedAt(var17, var22)) {
                    this.getChunkAt(var17, var22).removeEntity(var14);
                }

                this.entities.remove(var11--);
                this.notifyEntityRemoved(var14);
            }

            this.profiler.pop();
        }

        this.profiler.swap("tileEntities");
        this.isTickingBlockEntities = true;
        Iterator var12 = this.blockEntities.iterator();

        while (var12.hasNext()) {
            BlockEntity var15 = (BlockEntity)var12.next();
            if (!var15.isRemoved() && var15.hasWorld() && this.isChunkLoaded(var15.x, var15.y, var15.z)) {
                try {
                    var15.tick();
                } catch (Throwable var6) {
                    CrashReport var23 = CrashReport.of(var6, "Ticking tile entity");
                    CrashReportCategory var26 = var23.addCategory("Tile entity being ticked");
                    var15.populateCrashReport(var26);
                    throw new CrashException(var23);
                }
            }

            if (var15.isRemoved()) {
                var12.remove();
                if (this.isChunkLoadedAt(var15.x >> 4, var15.z >> 4)) {
                    WorldChunk var18 = this.getChunkAt(var15.x >> 4, var15.z >> 4);
                    if (var18 != null) {
                        var18.removeBlockEntityAt(var15.x & 15, var15.y, var15.z & 15);
                    }
                }
            }
        }

        this.isTickingBlockEntities = false;
        if (!this.removedBlockEntities.isEmpty()) {
            this.blockEntities.removeAll(this.removedBlockEntities);
            this.removedBlockEntities.clear();
        }

        this.profiler.swap("pendingTileEntities");
        if (!this.pendingBlockEntities.isEmpty()) {
            for (int var16 = 0; var16 < this.pendingBlockEntities.size(); var16++) {
                BlockEntity var19 = (BlockEntity)this.pendingBlockEntities.get(var16);
                if (!var19.isRemoved()) {
                    if (!this.blockEntities.contains(var19)) {
                        this.blockEntities.add(var19);
                    }

                    if (this.isChunkLoadedAt(var19.x >> 4, var19.z >> 4)) {
                        WorldChunk var24 = this.getChunkAt(var19.x >> 4, var19.z >> 4);
                        if (var24 != null) {
                            var24.setBlockEntityAt(var19.x & 15, var19.y, var19.z & 15, var19);
                        }
                    }

                    this.notifyBlockChanged(var19.x, var19.y, var19.z);
                }
            }

            this.pendingBlockEntities.clear();
        }

        this.profiler.pop();
        this.profiler.pop();
    }

    public void loadBlockEntities(Collection var1) {
        if (this.isTickingBlockEntities) {
            this.pendingBlockEntities.addAll(var1);
        } else {
            this.blockEntities.addAll(var1);
        }
    }

    public void tickEntity(Entity var1) {
        this.tickEntity(var1, true);
    }

    public void tickEntity(Entity var1, boolean var2) {
        int var3 = MathHelper.floor(var1.x);
        int var4 = MathHelper.floor(var1.z);
        byte var5 = 32;
        if (!var2 || this.isAreaLoaded(var3 - var5, 0, var4 - var5, var3 + var5, 0, var4 + var5)) {
            var1.prevX = var1.x;
            var1.prevY = var1.y;
            var1.prevZ = var1.z;
            var1.lastYaw = var1.yaw;
            var1.lastPitch = var1.pitch;
            if (var2 && var1.inChunk) {
                if (var1.vehicle != null) {
                    var1.rideTick();
                } else {
                    var1.ticks++;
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
                if (var1.inChunk && this.isChunkLoadedAt(var1.chunkX, var1.chunkZ)) {
                    this.getChunkAt(var1.chunkX, var1.chunkZ).removeEntity(var1, var1.chunkY);
                }

                if (this.isChunkLoadedAt(var6, var8)) {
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
            if (!var5.removed && var5.blocksBuilding && var5 != var2) {
                return false;
            }
        }

        return true;
    }

    public boolean containsNonAir(Box var1) {
        int var2 = MathHelper.floor(var1.minX);
        int var3 = MathHelper.floor(var1.maxX + 1.0);
        int var4 = MathHelper.floor(var1.minY);
        int var5 = MathHelper.floor(var1.maxY + 1.0);
        int var6 = MathHelper.floor(var1.minZ);
        int var7 = MathHelper.floor(var1.maxZ + 1.0);
        if (var1.minX < 0.0) {
            var2--;
        }

        if (var1.minY < 0.0) {
            var4--;
        }

        if (var1.minZ < 0.0) {
            var6--;
        }

        for (int var8 = var2; var8 < var3; var8++) {
            for (int var9 = var4; var9 < var5; var9++) {
                for (int var10 = var6; var10 < var7; var10++) {
                    Block var11 = Block.BY_ID[this.getBlock(var8, var9, var10)];
                    if (var11 != null) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public boolean containsLiquid(Box var1) {
        int var2 = MathHelper.floor(var1.minX);
        int var3 = MathHelper.floor(var1.maxX + 1.0);
        int var4 = MathHelper.floor(var1.minY);
        int var5 = MathHelper.floor(var1.maxY + 1.0);
        int var6 = MathHelper.floor(var1.minZ);
        int var7 = MathHelper.floor(var1.maxZ + 1.0);
        if (var1.minX < 0.0) {
            var2--;
        }

        if (var1.minY < 0.0) {
            var4--;
        }

        if (var1.minZ < 0.0) {
            var6--;
        }

        for (int var8 = var2; var8 < var3; var8++) {
            for (int var9 = var4; var9 < var5; var9++) {
                for (int var10 = var6; var10 < var7; var10++) {
                    Block var11 = Block.BY_ID[this.getBlock(var8, var9, var10)];
                    if (var11 != null && var11.material.isLiquid()) {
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
        if (this.isAreaLoaded(var2, var4, var6, var3, var5, var7)) {
            for (int var8 = var2; var8 < var3; var8++) {
                for (int var9 = var4; var9 < var5; var9++) {
                    for (int var10 = var6; var10 < var7; var10++) {
                        int var11 = this.getBlock(var8, var9, var10);
                        if (var11 == Block.FIRE.id || var11 == Block.FLOWING_LAVA.id || var11 == Block.LAVA.id) {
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
        if (!this.isAreaLoaded(var4, var6, var8, var5, var7, var9)) {
            return false;
        }

        boolean var10 = false;
        Vec3d var11 = this.getVec3dPool().create(0.0, 0.0, 0.0);

        for (int var12 = var4; var12 < var5; var12++) {
            for (int var13 = var6; var13 < var7; var13++) {
                for (int var14 = var8; var14 < var9; var14++) {
                    Block var15 = Block.BY_ID[this.getBlock(var12, var13, var14)];
                    if (var15 != null && var15.material == var2) {
                        double var16 = var13 + 1 - LiquidBlock.getHeightLoss(this.getBlockMetadata(var12, var13, var14));
                        if (var7 >= var16) {
                            var10 = true;
                            var15.applyMaterialDrag(this, var12, var13, var14, var3, var11);
                        }
                    }
                }
            }
        }

        if (var11.length() > 0.0 && var3.hasLiquidCollision()) {
            var11 = var11.normalize();
            double var19 = 0.014;
            var3.velocityX = var3.velocityX + var11.x * var19;
            var3.velocityY = var3.velocityY + var11.y * var19;
            var3.velocityZ = var3.velocityZ + var11.z * var19;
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
                    Block var12 = Block.BY_ID[this.getBlock(var9, var10, var11)];
                    if (var12 != null && var12.material == var2) {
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
                    Block var12 = Block.BY_ID[this.getBlock(var9, var10, var11)];
                    if (var12 != null && var12.material == var2) {
                        int var13 = this.getBlockMetadata(var9, var10, var11);
                        double var14 = var10 + 1;
                        if (var13 < 8) {
                            var14 = var10 + 1 - var13 / 8.0;
                        }

                        if (var14 >= var1.minY) {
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
        Explosion var11 = new Explosion(this, var1, var2, var4, var6, var8);
        var11.createFire = var9;
        var11.destructive = var10;
        var11.damageEntities();
        var11.damageBlocks(true);
        return var11;
    }

    public float getBlockDensity(Vec3d var1, Box var2) {
        double var3 = 1.0 / ((var2.maxX - var2.minX) * 2.0 + 1.0);
        double var5 = 1.0 / ((var2.maxY - var2.minY) * 2.0 + 1.0);
        double var7 = 1.0 / ((var2.maxZ - var2.minZ) * 2.0 + 1.0);
        int var9 = 0;
        int var10 = 0;

        for (float var11 = 0.0F; var11 <= 1.0F; var11 = (float)(var11 + var3)) {
            for (float var12 = 0.0F; var12 <= 1.0F; var12 = (float)(var12 + var5)) {
                for (float var13 = 0.0F; var13 <= 1.0F; var13 = (float)(var13 + var7)) {
                    double var14 = var2.minX + (var2.maxX - var2.minX) * var11;
                    double var16 = var2.minY + (var2.maxY - var2.minY) * var12;
                    double var18 = var2.minZ + (var2.maxZ - var2.minZ) * var13;
                    if (this.rayTrace(this.getVec3dPool().create(var14, var16, var18), var1) == null) {
                        var9++;
                    }

                    var10++;
                }
            }
        }

        return (float)var9 / var10;
    }

    public boolean extinguishFire(PlayerEntity var1, int var2, int var3, int var4, int var5) {
        if (var5 == 0) {
            var3--;
        }

        if (var5 == 1) {
            var3++;
        }

        if (var5 == 2) {
            var4--;
        }

        if (var5 == 3) {
            var4++;
        }

        if (var5 == 4) {
            var2--;
        }

        if (var5 == 5) {
            var2++;
        }

        if (this.getBlock(var2, var3, var4) == Block.FIRE.id) {
            this.doEvent(var1, 1004, var2, var3, var4, 0);
            this.removeBlock(var2, var3, var4);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public BlockEntity getBlockEntity(int var1, int var2, int var3) {
        if (var2 >= 0 && var2 < 256) {
            WorldChunk var4 = this.getChunkAt(var1 >> 4, var3 >> 4);
            if (var4 == null) {
                return null;
            }

            BlockEntity var5 = var4.getBlockEntityAt(var1 & 15, var2, var3 & 15);
            if (var5 == null) {
                for (int var6 = 0; var6 < this.pendingBlockEntities.size(); var6++) {
                    BlockEntity var7 = (BlockEntity)this.pendingBlockEntities.get(var6);
                    if (!var7.isRemoved() && var7.x == var1 && var7.y == var2 && var7.z == var3) {
                        var5 = var7;
                        break;
                    }
                }
            }

            return var5;
        } else {
            return null;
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

    public void setBlockEntity(int var1, int var2, int var3, BlockEntity var4) {
        if (var4 != null && !var4.isRemoved()) {
            if (this.isTickingBlockEntities) {
                var4.x = var1;
                var4.y = var2;
                var4.z = var3;
                this.pendingBlockEntities.add(var4);
            } else {
                this.blockEntities.add(var4);
                WorldChunk var5 = this.getChunkAt(var1 >> 4, var3 >> 4);
                if (var5 != null) {
                    var5.setBlockEntityAt(var1 & 15, var2, var3 & 15, var4);
                }
            }
        }
    }

    public void removeBlockEntity(int var1, int var2, int var3) {
        BlockEntity var4 = this.getBlockEntity(var1, var2, var3);
        if (var4 != null && this.isTickingBlockEntities) {
            var4.markRemoved();
            this.pendingBlockEntities.remove(var4);
        } else {
            if (var4 != null) {
                this.pendingBlockEntities.remove(var4);
                this.blockEntities.remove(var4);
            }

            WorldChunk var5 = this.getChunkAt(var1 >> 4, var3 >> 4);
            if (var5 != null) {
                var5.removeBlockEntityAt(var1 & 15, var2, var3 & 15);
            }
        }
    }

    public void unloadBlockEntity(BlockEntity var1) {
        this.removedBlockEntities.add(var1);
    }

    @Override
    public boolean isSolidRender(int var1, int var2, int var3) {
        Block var4 = Block.BY_ID[this.getBlock(var1, var2, var3)];
        return var4 == null ? false : var4.isSolidRender();
    }

    @Override
    public boolean isSolidBlock(int var1, int var2, int var3) {
        return Block.isSolid(this.getBlock(var1, var2, var3));
    }

    public boolean isFullCube(int var1, int var2, int var3) {
        int var4 = this.getBlock(var1, var2, var3);
        if (var4 != 0 && Block.BY_ID[var4] != null) {
            Box var5 = Block.BY_ID[var4].getCollisionShape(this, var1, var2, var3);
            return var5 != null && var5.getAverageSideLength() >= 1.0;
        } else {
            return false;
        }
    }

    @Override
    public boolean hasSolidTop(int var1, int var2, int var3) {
        Block var4 = Block.BY_ID[this.getBlock(var1, var2, var3)];
        if (var4 == null) {
            return false;
        } else if (var4.material.isSolidBlocking() && var4.isCube()) {
            return true;
        } else if (var4 instanceof StairsBlock) {
            return (this.getBlockMetadata(var1, var2, var3) & 4) == 4;
        } else if (var4 instanceof SlabBlock) {
            return (this.getBlockMetadata(var1, var2, var3) & 8) == 8;
        } else if (var4 instanceof HopperBlock) {
            return true;
        } else {
            return var4 instanceof SnowLayerBlock ? (this.getBlockMetadata(var1, var2, var3) & 7) == 7 : false;
        }
    }

    public boolean isSolidBlockingCube(int var1, int var2, int var3, boolean var4) {
        if (var1 >= -30000000 && var3 >= -30000000 && var1 < 30000000 && var3 < 30000000) {
            WorldChunk var5 = this.chunkSource.getChunk(var1 >> 4, var3 >> 4);
            if (var5 != null && !var5.isEmpty()) {
                Block var6 = Block.BY_ID[this.getBlock(var1, var2, var3)];
                return var6 == null ? false : var6.material.isSolidBlocking() && var6.isCube();
            } else {
                return var4;
            }
        } else {
            return var4;
        }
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

    private void initWeather() {
        if (this.data.isRaining()) {
            this.rain = 1.0F;
            if (this.data.isThundering()) {
                this.thunder = 1.0F;
            }
        }
    }

    protected void tickWeather() {
        if (!this.dimension.noSky) {
            int var1 = this.data.getThunderTime();
            if (var1 <= 0) {
                if (this.data.isThundering()) {
                    this.data.setThunderTime(this.random.nextInt(12000) + 3600);
                } else {
                    this.data.setThunderTime(this.random.nextInt(168000) + 12000);
                }
            } else {
                this.data.setThunderTime(--var1);
                if (var1 <= 0) {
                    this.data.setThundering(!this.data.isThundering());
                }
            }

            int var2 = this.data.getRainTime();
            if (var2 <= 0) {
                if (this.data.isRaining()) {
                    this.data.setRainTime(this.random.nextInt(12000) + 12000);
                } else {
                    this.data.setRainTime(this.random.nextInt(168000) + 12000);
                }
            } else {
                this.data.setRainTime(--var2);
                if (var2 <= 0) {
                    this.data.setRaining(!this.data.isRaining());
                }
            }

            this.prevRain = this.rain;
            if (this.data.isRaining()) {
                this.rain = (float)(this.rain + 0.01);
            } else {
                this.rain = (float)(this.rain - 0.01);
            }

            if (this.rain < 0.0F) {
                this.rain = 0.0F;
            }

            if (this.rain > 1.0F) {
                this.rain = 1.0F;
            }

            this.prevThunder = this.thunder;
            if (this.data.isThundering()) {
                this.thunder = (float)(this.thunder + 0.01);
            } else {
                this.thunder = (float)(this.thunder - 0.01);
            }

            if (this.thunder < 0.0F) {
                this.thunder = 0.0F;
            }

            if (this.thunder > 1.0F) {
                this.thunder = 1.0F;
            }
        }
    }

    public void toggleDownfall() {
        this.data.setRainTime(1);
    }

    protected void purgeTickingChunks() {
        this.tickingChunks.clear();
        this.profiler.push("buildList");

        for (int var1 = 0; var1 < this.players.size(); var1++) {
            PlayerEntity var2 = (PlayerEntity)this.players.get(var1);
            int var3 = MathHelper.floor(var2.x / 16.0);
            int var4 = MathHelper.floor(var2.z / 16.0);
            byte var5 = 7;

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
            this.checkLight(var10, var11, var12);
        }

        this.profiler.pop();
    }

    protected void tickAmbienceAndLight(int var1, int var2, WorldChunk var3) {
        this.profiler.swap("moodSound");
        if (this.ambientSoundCooldown == 0 && !this.isMultiplayer) {
            this.randomTickLCG = this.randomTickLCG * 3 + 1013904223;
            int var4 = this.randomTickLCG >> 2;
            int var5 = var4 & 15;
            int var6 = var4 >> 8 & 15;
            int var7 = var4 >> 16 & 127;
            int var8 = var3.getBlockAt(var5, var7, var6);
            var5 += var1;
            var6 += var2;
            if (var8 == 0 && this.getActualLight(var5, var7, var6) <= this.random.nextInt(8) && this.getLight(LightType.SKY, var5, var7, var6) <= 0) {
                PlayerEntity var9 = this.getNearestPlayer(var5 + 0.5, var7 + 0.5, var6 + 0.5, 8.0);
                if (var9 != null && var9.squaredDistanceTo(var5 + 0.5, var7 + 0.5, var6 + 0.5) > 4.0) {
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

    public boolean canFreeze(int var1, int var2, int var3) {
        return this.canFreeze(var1, var2, var3, false);
    }

    public boolean canFreezeNaturally(int var1, int var2, int var3) {
        return this.canFreeze(var1, var2, var3, true);
    }

    public boolean canFreeze(int var1, int var2, int var3, boolean var4) {
        Biome var5 = this.getBiome(var1, var3);
        float var6 = var5.getTemperature();
        if (var6 > 0.15F) {
            return false;
        }

        if (var2 >= 0 && var2 < 256 && this.getLight(LightType.BLOCK, var1, var2, var3) < 10) {
            int var7 = this.getBlock(var1, var2, var3);
            if ((var7 == Block.WATER.id || var7 == Block.FLOWING_WATER.id) && this.getBlockMetadata(var1, var2, var3) == 0) {
                if (!var4) {
                    return true;
                }

                boolean var8 = true;
                if (var8 && this.getMaterial(var1 - 1, var2, var3) != Material.WATER) {
                    var8 = false;
                }

                if (var8 && this.getMaterial(var1 + 1, var2, var3) != Material.WATER) {
                    var8 = false;
                }

                if (var8 && this.getMaterial(var1, var2, var3 - 1) != Material.WATER) {
                    var8 = false;
                }

                if (var8 && this.getMaterial(var1, var2, var3 + 1) != Material.WATER) {
                    var8 = false;
                }

                if (!var8) {
                    return true;
                }
            }
        }

        return false;
    }

    public boolean canSnowFall(int var1, int var2, int var3) {
        Biome var4 = this.getBiome(var1, var3);
        float var5 = var4.getTemperature();
        if (var5 > 0.15F) {
            return false;
        }

        if (var2 >= 0 && var2 < 256 && this.getLight(LightType.BLOCK, var1, var2, var3) < 10) {
            int var6 = this.getBlock(var1, var2 - 1, var3);
            int var7 = this.getBlock(var1, var2, var3);
            if (var7 == 0
                && Block.SNOW_LAYER.canBePlaced(this, var1, var2, var3)
                && var6 != 0
                && var6 != Block.ICE.id
                && Block.BY_ID[var6].material.blocksMovement()) {
                return true;
            }
        }

        return false;
    }

    public void checkLight(int var1, int var2, int var3) {
        if (!this.dimension.noSky) {
            this.updateLight(LightType.SKY, var1, var2, var3);
        }

        this.updateLight(LightType.BLOCK, var1, var2, var3);
    }

    private int findSkyLight(int var1, int var2, int var3, int var4, int var5, int var6) {
        int var7 = 0;
        if (this.hasSkyAccess(var2, var3, var4)) {
            var7 = 15;
        } else {
            if (var6 == 0) {
                var6 = 1;
            }

            int var8 = this.getLight(LightType.SKY, var2 - 1, var3, var4) - var6;
            int var9 = this.getLight(LightType.SKY, var2 + 1, var3, var4) - var6;
            int var10 = this.getLight(LightType.SKY, var2, var3 - 1, var4) - var6;
            int var11 = this.getLight(LightType.SKY, var2, var3 + 1, var4) - var6;
            int var12 = this.getLight(LightType.SKY, var2, var3, var4 - 1) - var6;
            int var13 = this.getLight(LightType.SKY, var2, var3, var4 + 1) - var6;
            if (var8 > var7) {
                var7 = var8;
            }

            if (var9 > var7) {
                var7 = var9;
            }

            if (var10 > var7) {
                var7 = var10;
            }

            if (var11 > var7) {
                var7 = var11;
            }

            if (var12 > var7) {
                var7 = var12;
            }

            if (var13 > var7) {
                var7 = var13;
            }
        }

        return var7;
    }

    private int findBlockLight(int var1, int var2, int var3, int var4, int var5, int var6) {
        int var7 = Block.LIGHT[var5];
        int var8 = this.getLight(LightType.BLOCK, var2 - 1, var3, var4) - var6;
        int var9 = this.getLight(LightType.BLOCK, var2 + 1, var3, var4) - var6;
        int var10 = this.getLight(LightType.BLOCK, var2, var3 - 1, var4) - var6;
        int var11 = this.getLight(LightType.BLOCK, var2, var3 + 1, var4) - var6;
        int var12 = this.getLight(LightType.BLOCK, var2, var3, var4 - 1) - var6;
        int var13 = this.getLight(LightType.BLOCK, var2, var3, var4 + 1) - var6;
        if (var8 > var7) {
            var7 = var8;
        }

        if (var9 > var7) {
            var7 = var9;
        }

        if (var10 > var7) {
            var7 = var10;
        }

        if (var11 > var7) {
            var7 = var11;
        }

        if (var12 > var7) {
            var7 = var12;
        }

        if (var13 > var7) {
            var7 = var13;
        }

        return var7;
    }

    public void updateLight(LightType var1, int var2, int var3, int var4) {
        if (this.isAreaLoaded(var2, var3, var4, 17)) {
            int var5 = 0;
            int var6 = 0;
            this.profiler.push("getBrightness");
            int var7 = this.getLight(var1, var2, var3, var4);
            int var8 = 0;
            int var9 = this.getBlock(var2, var3, var4);
            int var10 = this.getOpacity(var2, var3, var4);
            if (var10 == 0) {
                var10 = 1;
            }

            int var11 = 0;
            if (var1 == LightType.SKY) {
                var11 = this.findSkyLight(var7, var2, var3, var4, var9, var10);
            } else {
                var11 = this.findBlockLight(var7, var2, var3, var4, var9, var10);
            }

            var8 = var11;
            if (var8 > var7) {
                this.lightPropagation[var6++] = 133152;
            } else if (var8 < var7) {
                if (var1 != LightType.BLOCK) {
                }

                this.lightPropagation[var6++] = 133152 + (var7 << 18);

                while (var5 < var6) {
                    var9 = this.lightPropagation[var5++];
                    var10 = (var9 & 63) - 32 + var2;
                    var11 = (var9 >> 6 & 63) - 32 + var3;
                    int var12 = (var9 >> 12 & 63) - 32 + var4;
                    int var13 = var9 >> 18 & 15;
                    int var14 = this.getLight(var1, var10, var11, var12);
                    if (var14 == var13) {
                        this.setLight(var1, var10, var11, var12, 0);
                        if (var13 > 0) {
                            int var15 = var10 - var2;
                            int var16 = var11 - var3;
                            int var17 = var12 - var4;
                            if (var15 < 0) {
                                var15 = -var15;
                            }

                            if (var16 < 0) {
                                var16 = -var16;
                            }

                            if (var17 < 0) {
                                var17 = -var17;
                            }

                            if (var15 + var16 + var17 < 17) {
                                for (int var18 = 0; var18 < 6; var18++) {
                                    int var19 = var18 % 2 * 2 - 1;
                                    int var20 = var10 + var18 / 2 % 3 / 2 * var19;
                                    int var21 = var11 + (var18 / 2 + 1) % 3 / 2 * var19;
                                    int var22 = var12 + (var18 / 2 + 2) % 3 / 2 * var19;
                                    var14 = this.getLight(var1, var20, var21, var22);
                                    int var23 = Block.OPACITIES[this.getBlock(var20, var21, var22)];
                                    if (var23 == 0) {
                                        var23 = 1;
                                    }

                                    if (var14 == var13 - var23 && var6 < this.lightPropagation.length) {
                                        this.lightPropagation[var6++] = var20
                                            - var2
                                            + 32
                                            + (var21 - var3 + 32 << 6)
                                            + (var22 - var4 + 32 << 12)
                                            + (var13 - var23 << 18);
                                    }
                                }
                            }
                        }
                    }
                }

                var5 = 0;
            }

            this.profiler.pop();
            this.profiler.push("checkedPosition < toCheckCount");

            while (var5 < var6) {
                var9 = this.lightPropagation[var5++];
                var10 = (var9 & 63) - 32 + var2;
                var11 = (var9 >> 6 & 63) - 32 + var3;
                int var32 = (var9 >> 12 & 63) - 32 + var4;
                int var33 = this.getLight(var1, var10, var11, var32);
                int var35 = this.getBlock(var10, var11, var32);
                int var36 = Block.OPACITIES[var35];
                if (var36 == 0) {
                    var36 = 1;
                }

                int var37 = 0;
                if (var1 == LightType.SKY) {
                    var37 = this.findSkyLight(var33, var10, var11, var32, var35, var36);
                } else {
                    var37 = this.findBlockLight(var33, var10, var11, var32, var35, var36);
                }

                if (var37 != var33) {
                    this.setLight(var1, var10, var11, var32, var37);
                    if (var37 > var33) {
                        int var39 = var10 - var2;
                        int var40 = var11 - var3;
                        int var41 = var32 - var4;
                        if (var39 < 0) {
                            var39 = -var39;
                        }

                        if (var40 < 0) {
                            var40 = -var40;
                        }

                        if (var41 < 0) {
                            var41 = -var41;
                        }

                        if (var39 + var40 + var41 < 17 && var6 < this.lightPropagation.length - 6) {
                            if (this.getLight(var1, var10 - 1, var11, var32) < var37) {
                                this.lightPropagation[var6++] = var10 - 1 - var2 + 32 + (var11 - var3 + 32 << 6) + (var32 - var4 + 32 << 12);
                            }

                            if (this.getLight(var1, var10 + 1, var11, var32) < var37) {
                                this.lightPropagation[var6++] = var10 + 1 - var2 + 32 + (var11 - var3 + 32 << 6) + (var32 - var4 + 32 << 12);
                            }

                            if (this.getLight(var1, var10, var11 - 1, var32) < var37) {
                                this.lightPropagation[var6++] = var10 - var2 + 32 + (var11 - 1 - var3 + 32 << 6) + (var32 - var4 + 32 << 12);
                            }

                            if (this.getLight(var1, var10, var11 + 1, var32) < var37) {
                                this.lightPropagation[var6++] = var10 - var2 + 32 + (var11 + 1 - var3 + 32 << 6) + (var32 - var4 + 32 << 12);
                            }

                            if (this.getLight(var1, var10, var11, var32 - 1) < var37) {
                                this.lightPropagation[var6++] = var10 - var2 + 32 + (var11 - var3 + 32 << 6) + (var32 - 1 - var4 + 32 << 12);
                            }

                            if (this.getLight(var1, var10, var11, var32 + 1) < var37) {
                                this.lightPropagation[var6++] = var10 - var2 + 32 + (var11 - var3 + 32 << 6) + (var32 + 1 - var4 + 32 << 12);
                            }
                        }
                    }
                }
            }

            this.profiler.pop();
        }
    }

    public boolean doScheduledTicks(boolean var1) {
        return false;
    }

    public List getScheduledTicks(WorldChunk var1, boolean var2) {
        return null;
    }

    public List getEntities(Entity var1, Box var2) {
        return this.getEntities(var1, var2, null);
    }

    public List getEntities(Entity var1, Box var2, EntityFilter var3) {
        this.entitiesInArea.clear();
        int var4 = MathHelper.floor((var2.minX - 2.0) / 16.0);
        int var5 = MathHelper.floor((var2.maxX + 2.0) / 16.0);
        int var6 = MathHelper.floor((var2.minZ - 2.0) / 16.0);
        int var7 = MathHelper.floor((var2.maxZ + 2.0) / 16.0);

        for (int var8 = var4; var8 <= var5; var8++) {
            for (int var9 = var6; var9 <= var7; var9++) {
                if (this.isChunkLoadedAt(var8, var9)) {
                    this.getChunkAt(var8, var9).getEntities(var1, var2, this.entitiesInArea, var3);
                }
            }
        }

        return this.entitiesInArea;
    }

    public List getEntitiesOfType(Class var1, Box var2) {
        return this.getEntitiesOfType(var1, var2, null);
    }

    public List getEntitiesOfType(Class var1, Box var2, EntityFilter var3) {
        int var4 = MathHelper.floor((var2.minX - 2.0) / 16.0);
        int var5 = MathHelper.floor((var2.maxX + 2.0) / 16.0);
        int var6 = MathHelper.floor((var2.minZ - 2.0) / 16.0);
        int var7 = MathHelper.floor((var2.maxZ + 2.0) / 16.0);
        ArrayList var8 = new ArrayList();

        for (int var9 = var4; var9 <= var5; var9++) {
            for (int var10 = var6; var10 <= var7; var10++) {
                if (this.isChunkLoadedAt(var9, var10)) {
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
            if (var9 != var3) {
                double var10 = var3.squaredDistanceTo(var9);
                if (!(var10 > var6)) {
                    var5 = var9;
                    var6 = var10;
                }
            }
        }

        return var5;
    }

    public abstract Entity getEntity(int i);

    public void notifyBlockEntityChanged(int var1, int var2, int var3, BlockEntity var4) {
        if (this.isChunkLoaded(var1, var2, var3)) {
            this.getChunk(var1, var3).markDirty();
        }
    }

    @Environment(EnvType.CLIENT)
    public List getEntities() {
        return this.entities;
    }

    public int getEntityCount(Class var1) {
        int var2 = 0;

        for (int var3 = 0; var3 < this.entities.size(); var3++) {
            Entity var4 = (Entity)this.entities.get(var3);
            if (var1.isAssignableFrom(var4.getClass())) {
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

    public boolean canPlace(int var1, int var2, int var3, int var4, boolean var5, int var6, Entity var7, ItemStack var8) {
        int var9 = this.getBlock(var2, var3, var4);
        Block var10 = Block.BY_ID[var9];
        Block var11 = Block.BY_ID[var1];
        Box var12 = var11.getCollisionShape(this, var2, var3, var4);
        if (var5) {
            var12 = null;
        }

        if (var12 != null && !this.isUnobstructed(var12, var7)) {
            return false;
        }

        if (var10 != null
            && (
                var10 == Block.FLOWING_WATER
                    || var10 == Block.WATER
                    || var10 == Block.FLOWING_LAVA
                    || var10 == Block.LAVA
                    || var10 == Block.FIRE
                    || var10.material.isReplaceable()
            )) {
            var10 = null;
        }

        return var10 != null && var10.material == Material.DECORATION && var11 == Block.ANVIL
            ? true
            : var1 > 0 && var10 == null && var11.canBePlaced(this, var2, var3, var4, var6, var8);
    }

    public Path findPath(Entity var1, Entity var2, float var3, boolean var4, boolean var5, boolean var6, boolean var7) {
        this.profiler.push("pathfind");
        int var8 = MathHelper.floor(var1.x);
        int var9 = MathHelper.floor(var1.y + 1.0);
        int var10 = MathHelper.floor(var1.z);
        int var11 = (int)(var3 + 16.0F);
        int var12 = var8 - var11;
        int var13 = var9 - var11;
        int var14 = var10 - var11;
        int var15 = var8 + var11;
        int var16 = var9 + var11;
        int var17 = var10 + var11;
        WorldRegion var18 = new WorldRegion(this, var12, var13, var14, var15, var16, var17);
        Path var19 = new PathFinder(var18, var4, var5, var6, var7).findPath(var1, var2, var3);
        this.profiler.pop();
        return var19;
    }

    public Path findPath(Entity var1, int var2, int var3, int var4, float var5, boolean var6, boolean var7, boolean var8, boolean var9) {
        this.profiler.push("pathfind");
        int var10 = MathHelper.floor(var1.x);
        int var11 = MathHelper.floor(var1.y);
        int var12 = MathHelper.floor(var1.z);
        int var13 = (int)(var5 + 8.0F);
        int var14 = var10 - var13;
        int var15 = var11 - var13;
        int var16 = var12 - var13;
        int var17 = var10 + var13;
        int var18 = var11 + var13;
        int var19 = var12 + var13;
        WorldRegion var20 = new WorldRegion(this, var14, var15, var16, var17, var18, var19);
        Path var21 = new PathFinder(var20, var6, var7, var8, var9).findPath(var1, var2, var3, var4, var5);
        this.profiler.pop();
        return var21;
    }

    @Override
    public int getDirectSignal(int var1, int var2, int var3, int var4) {
        int var5 = this.getBlock(var1, var2, var3);
        return var5 == 0 ? 0 : Block.BY_ID[var5].getDirectSignal(this, var1, var2, var3, var4);
    }

    public int getDirectNeighborSignal(int var1, int var2, int var3) {
        int var4 = 0;
        var4 = Math.max(var4, this.getDirectSignal(var1, var2 - 1, var3, 0));
        if (var4 >= 15) {
            return var4;
        }

        var4 = Math.max(var4, this.getDirectSignal(var1, var2 + 1, var3, 1));
        if (var4 >= 15) {
            return var4;
        }

        var4 = Math.max(var4, this.getDirectSignal(var1, var2, var3 - 1, 2));
        if (var4 >= 15) {
            return var4;
        }

        var4 = Math.max(var4, this.getDirectSignal(var1, var2, var3 + 1, 3));
        if (var4 >= 15) {
            return var4;
        }

        var4 = Math.max(var4, this.getDirectSignal(var1 - 1, var2, var3, 4));
        if (var4 >= 15) {
            return var4;
        }

        var4 = Math.max(var4, this.getDirectSignal(var1 + 1, var2, var3, 5));
        return var4 >= 15 ? var4 : var4;
    }

    public boolean hasSignal(int var1, int var2, int var3, int var4) {
        return this.getSignal(var1, var2, var3, var4) > 0;
    }

    public int getSignal(int var1, int var2, int var3, int var4) {
        if (this.isSolidBlock(var1, var2, var3)) {
            return this.getDirectNeighborSignal(var1, var2, var3);
        }

        int var5 = this.getBlock(var1, var2, var3);
        return var5 == 0 ? 0 : Block.BY_ID[var5].getSignal(this, var1, var2, var3, var4);
    }

    public boolean hasNeighborSignal(int var1, int var2, int var3) {
        if (this.getSignal(var1, var2 - 1, var3, 0) > 0) {
            return true;
        } else if (this.getSignal(var1, var2 + 1, var3, 1) > 0) {
            return true;
        } else if (this.getSignal(var1, var2, var3 - 1, 2) > 0) {
            return true;
        } else if (this.getSignal(var1, var2, var3 + 1, 3) > 0) {
            return true;
        } else {
            return this.getSignal(var1 - 1, var2, var3, 4) > 0 ? true : this.getSignal(var1 + 1, var2, var3, 5) > 0;
        }
    }

    public int getNeighborSignal(int var1, int var2, int var3) {
        int var4 = 0;

        for (int var5 = 0; var5 < 6; var5++) {
            int var6 = this.getSignal(var1 + Directions.X_OFFSET[var5], var2 + Directions.Y_OFFSET[var5], var3 + Directions.Z_OFFSET[var5], var5);
            if (var6 >= 15) {
                return 15;
            }

            if (var6 > var4) {
                var4 = var6;
            }
        }

        return var4;
    }

    public PlayerEntity getNearestPlayer(Entity var1, double var2) {
        return this.getNearestPlayer(var1.x, var1.y, var1.z, var2);
    }

    public PlayerEntity getNearestPlayer(double var1, double var3, double var5, double var7) {
        double var9 = -1.0;
        PlayerEntity var11 = null;

        for (int var12 = 0; var12 < this.players.size(); var12++) {
            PlayerEntity var13 = (PlayerEntity)this.players.get(var12);
            double var14 = var13.squaredDistanceTo(var1, var3, var5);
            if ((var7 < 0.0 || var14 < var7 * var7) && (var9 == -1.0 || var14 < var9)) {
                var9 = var14;
                var11 = var13;
            }
        }

        return var11;
    }

    public PlayerEntity getNearestPlayerToAttack(Entity var1, double var2) {
        return this.getNearestPlayerToAttack(var1.x, var1.y, var1.z, var2);
    }

    public PlayerEntity getNearestPlayerToAttack(double var1, double var3, double var5, double var7) {
        double var9 = -1.0;
        PlayerEntity var11 = null;

        for (int var12 = 0; var12 < this.players.size(); var12++) {
            PlayerEntity var13 = (PlayerEntity)this.players.get(var12);
            if (!var13.abilities.invulnerable && var13.isAlive()) {
                double var14 = var13.squaredDistanceTo(var1, var3, var5);
                double var16 = var7;
                if (var13.isSneaking()) {
                    var16 *= 0.8F;
                }

                if (var13.isInvisible()) {
                    float var18 = var13.getArmorEquippedRatio();
                    if (var18 < 0.1F) {
                        var18 = 0.1F;
                    }

                    var16 *= 0.7F * var18;
                }

                if ((var7 < 0.0 || var14 < var16 * var16) && (var9 == -1.0 || var14 < var9)) {
                    var9 = var14;
                    var11 = var13;
                }
            }
        }

        return var11;
    }

    public PlayerEntity getPlayer(String var1) {
        for (int var2 = 0; var2 < this.players.size(); var2++) {
            if (var1.equals(((PlayerEntity)this.players.get(var2)).name)) {
                return (PlayerEntity)this.players.get(var2);
            }
        }

        return null;
    }

    public void checkSessionLock() {
        this.storage.checkSessionLock();
    }

    @Environment(EnvType.CLIENT)
    public void disconnect() {
    }

    @Environment(EnvType.CLIENT)
    public void setTime(long var1) {
        this.data.setTime(var1);
    }

    public long getSeed() {
        return this.data.getSeed();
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

    public Vec3i getSpawnPoint() {
        return new Vec3i(this.data.getSpawnX(), this.data.getSpawnY(), this.data.getSpawnZ());
    }

    public boolean canModify(PlayerEntity var1, int var2, int var3, int var4) {
        return true;
    }

    @Environment(EnvType.CLIENT)
    public void setSpawnPoint(int var1, int var2, int var3) {
        this.data.setSpawnPoint(var1, var2, var3);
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

    public void addBlockEvent(int var1, int var2, int var3, int var4, int var5, int var6) {
        if (var4 > 0) {
            Block.BY_ID[var4].doEvent(this, var1, var2, var3, var5, var6);
        }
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

    public boolean isRaining(int var1, int var2, int var3) {
        if (!this.isRaining()) {
            return false;
        }

        if (!this.hasSkyAccess(var1, var2, var3)) {
            return false;
        }

        if (this.getPrecipitationHeight(var1, var3) > var2) {
            return false;
        }

        Biome var4 = this.getBiome(var1, var3);
        return var4.isSnowy() ? false : var4.isRainy();
    }

    public boolean isHumid(int var1, int var2, int var3) {
        Biome var4 = this.getBiome(var1, var3);
        return var4.isHumid();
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

    public void doGlobalEvent(int var1, int var2, int var3, int var4, int var5) {
        for (int var6 = 0; var6 < this.eventListeners.size(); var6++) {
            ((WorldEventListener)this.eventListeners.get(var6)).doGlobalEvent(var1, var2, var3, var4, var5);
        }
    }

    public void doEvent(int var1, int var2, int var3, int var4, int var5) {
        this.doEvent(null, var1, var2, var3, var4, var5);
    }

    public void doEvent(PlayerEntity var1, int var2, int var3, int var4, int var5, int var6) {
        try {
            for (int var7 = 0; var7 < this.eventListeners.size(); var7++) {
                ((WorldEventListener)this.eventListeners.get(var7)).doEvent(var1, var2, var3, var4, var5, var6);
            }
        } catch (Throwable var10) {
            CrashReport var8 = CrashReport.of(var10, "Playing level event");
            CrashReportCategory var9 = var8.addCategory("Level event being played");
            var9.add("Block coordinates", CrashReportCategory.formatPosition(var3, var4, var5));
            var9.add("Event source", var1);
            var9.add("Event type", var2);
            var9.add("Event data", var6);
            throw new CrashException(var8);
        }
    }

    @Override
    public int getHeight() {
        return 256;
    }

    public int getDimensionHeight() {
        return this.dimension.noSky ? 128 : 256;
    }

    public Tickable createSoundInstance(MinecartEntity var1) {
        return null;
    }

    public Random setRandomSeed(int var1, int var2, int var3) {
        long var4 = var1 * 341873128712L + var2 * 132897987541L + this.getData().getSeed() + var3;
        this.random.setSeed(var4);
        return this.random;
    }

    public BlockPos findNearestStructure(String var1, int var2, int var3, int var4) {
        return this.getChunkSource().findNearestStructure(this, var1, var2, var3, var4);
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

    public void updateBlockMiningProgress(int var1, int var2, int var3, int var4, int var5) {
        for (int var6 = 0; var6 < this.eventListeners.size(); var6++) {
            WorldEventListener var7 = (WorldEventListener)this.eventListeners.get(var6);
            var7.updateBlockMiningProgress(var1, var2, var3, var4, var5);
        }
    }

    @Override
    public Vec3dPool getVec3dPool() {
        return this.vec3dPool;
    }

    public Calendar getCalendar() {
        if (this.getTime() % 600L == 0L) {
            this.calendar.setTimeInMillis(System.currentTimeMillis());
        }

        return this.calendar;
    }

    @Environment(EnvType.CLIENT)
    public void addFireworksParticle(double var1, double var3, double var5, double var7, double var9, double var11, NbtCompound var13) {
    }

    public Scoreboard getScoreboard() {
        return this.scoreboard;
    }

    public void updateNeighborComparators(int var1, int var2, int var3, int var4) {
        for (int var5 = 0; var5 < 4; var5++) {
            int var6 = var1 + Facings.X_OFFSET[var5];
            int var7 = var3 + Facings.Z_OFFSET[var5];
            int var8 = this.getBlock(var6, var2, var7);
            if (var8 != 0) {
                Block var9 = Block.BY_ID[var8];
                if (Block.COMPARATOR.isSameDiode(var8)) {
                    var9.neighborChanged(this, var6, var2, var7, var4);
                } else if (Block.isSolid(var8)) {
                    var6 += Facings.X_OFFSET[var5];
                    var7 += Facings.Z_OFFSET[var5];
                    var8 = this.getBlock(var6, var2, var7);
                    var9 = Block.BY_ID[var8];
                    if (Block.COMPARATOR.isSameDiode(var8)) {
                        var9.neighborChanged(this, var6, var2, var7, var4);
                    }
                }
            }
        }
    }
}

