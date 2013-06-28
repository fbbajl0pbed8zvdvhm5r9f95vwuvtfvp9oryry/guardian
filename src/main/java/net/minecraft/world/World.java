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
import net.minecraft.block.AbstractFluidBlock;
import net.minecraft.block.Block;
import net.minecraft.block.HopperBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.SnowLayerBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.ai.pathing.PathNodeNavigator;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.predicate.EntityPredicate;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Tickable;
import net.minecraft.util.class_830;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.crash.provider.ChunkStatProvider;
import net.minecraft.util.crash.provider.PlayerProvider;
import net.minecraft.util.crash.provider.world.SourceBlockTypeProvider;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.logging.LogManager;
import net.minecraft.util.math.Axis;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3dPool;
import net.minecraft.util.math.Vec3i;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.village.VillageState;
import net.minecraft.village.ZombieSiegeManager;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkCache;
import net.minecraft.world.chunk.ChunkProvider;
import net.minecraft.world.dimension.Dimension;
import net.minecraft.world.explosion.Explosion;
import net.minecraft.world.level.LevelGeneratorType;
import net.minecraft.world.level.LevelInfo;
import net.minecraft.world.level.LevelProperties;

public abstract class World implements BlockView {
    public boolean immediateUpdates;
    public List loadedEntities = new ArrayList();
    protected List unloadedEntities = new ArrayList();
    public List blockEntities = new ArrayList();
    private List pendingBlockEntities = new ArrayList();
    private List unloadedBlockEntities = new ArrayList();
    public List playerEntities = new ArrayList();
    public List entities = new ArrayList();
    private long cloudColor = 16777215L;
    public int ambientDarkness;
    protected int lcgBlockSeed = new Random().nextInt();
    protected final int unusedIncrement = 1013904223;
    protected float rainGradientPrev;
    protected float rainGradient;
    protected float thunderGradientPrev;
    protected float thunderGradient;
    public int field_4553;
    public int difficulty;
    public Random random = new Random();
    public final Dimension dimension;
    protected List eventListeners = new ArrayList();
    protected ChunkProvider chunkProvider;
    protected final SaveHandler saveHandler;
    protected LevelProperties levelProperties;
    public boolean field_4523;
    public PersistentStateManager persistentStateManager;
    public final VillageState villageState;
    protected final ZombieSiegeManager zombieSiegeManager = new ZombieSiegeManager(this);
    public final Profiler profiler;
    private final Vec3dPool vectorPool = new Vec3dPool(300, 2000);
    private final Calendar calender = Calendar.getInstance();
    protected Scoreboard scoreboard = new Scoreboard();
    private final LogManager logger;
    private ArrayList field_4539 = new ArrayList();
    private boolean iteratingTickingBlockEntities;
    protected boolean spawnAnimals = true;
    protected boolean spawnMonsters = true;
    protected Set field_4530 = new HashSet();
    private int field_4534 = this.random.nextInt(12000);
    int[] updateLightBlocks = new int[32768];
    public boolean isClient;

    @Override
    public Biome getBiome(int var1, int var2) {
        if (this.isPosLoaded(var1, 0, var2)) {
            Chunk var3 = this.getChunkFromPos(var1, var2);
            if (var3 != null) {
                return var3.getBiome(var1 & 15, var2 & 15, this.dimension.biomeSource);
            }
        }

        return this.dimension.biomeSource.method_3853(var1, var2);
    }

    public LayeredBiomeSource getBiomeSource() {
        return this.dimension.biomeSource;
    }

    @Environment(EnvType.CLIENT)
    public World(SaveHandler var1, String var2, Dimension var3, LevelInfo var4, Profiler var5, LogManager var6) {
        this.saveHandler = var1;
        this.profiler = var5;
        this.levelProperties = new LevelProperties(var4, var2);
        this.dimension = var3;
        this.persistentStateManager = new PersistentStateManager(var1);
        this.logger = var6;
        VillageState var7 = (VillageState)this.persistentStateManager.getOrCreate(VillageState.class, "villages");
        if (var7 == null) {
            this.villageState = new VillageState(this);
            this.persistentStateManager.replace("villages", this.villageState);
        } else {
            this.villageState = var7;
            this.villageState.setWorld(this);
        }

        var3.copyFromWorld(this);
        this.chunkProvider = this.getChunkCache();
        this.calculateAmbientDarkness();
        this.initWeatherGradients();
    }

    public World(SaveHandler var1, String var2, LevelInfo var3, Dimension var4, Profiler var5, LogManager var6) {
        this.saveHandler = var1;
        this.profiler = var5;
        this.persistentStateManager = new PersistentStateManager(var1);
        this.logger = var6;
        this.levelProperties = var1.getLevelProperties();
        if (var4 != null) {
            this.dimension = var4;
        } else if (this.levelProperties != null && this.levelProperties.method_225() != 0) {
            this.dimension = Dimension.getById(this.levelProperties.method_225());
        } else {
            this.dimension = Dimension.getById(0);
        }

        if (this.levelProperties == null) {
            this.levelProperties = new LevelProperties(var3, var2);
        } else {
            this.levelProperties.setLevelName(var2);
        }

        this.dimension.copyFromWorld(this);
        this.chunkProvider = this.getChunkCache();
        if (!this.levelProperties.isInitialized()) {
            try {
                this.setPropertiesInitialized(var3);
            } catch (Throwable var11) {
                CrashReport var8 = CrashReport.create(var11, "Exception initializing level");

                try {
                    this.addToCrashReport(var8);
                } catch (Throwable var10) {
                }

                throw new CrashException(var8);
            }

            this.levelProperties.setInitialized(true);
        }

        VillageState var7 = (VillageState)this.persistentStateManager.getOrCreate(VillageState.class, "villages");
        if (var7 == null) {
            this.villageState = new VillageState(this);
            this.persistentStateManager.replace("villages", this.villageState);
        } else {
            this.villageState = var7;
            this.villageState.setWorld(this);
        }

        this.calculateAmbientDarkness();
        this.initWeatherGradients();
    }

    protected abstract ChunkProvider getChunkCache();

    protected void setPropertiesInitialized(LevelInfo var1) {
        this.levelProperties.setInitialized(true);
    }

    public int getSpawnBlock(int var1, int var2) {
        int var3 = 63;

        while (!this.isAir(var1, var3 + 1, var2)) {
            var3++;
        }

        return this.getBlock(var1, var3, var2);
    }

    @Environment(EnvType.CLIENT)
    public void setDefaultSpawnClient() {
        this.setSpawnPos(8, 64, 8);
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

        Chunk var4 = null;

        try {
            var4 = this.getChunk(var1 >> 4, var3 >> 4);
            return var4.getBlock(var1 & 15, var2, var3 & 15);
        } catch (Throwable var8) {
            CrashReport var6 = CrashReport.create(var8, "Exception getting block type in world");
            CrashReportSection var7 = var6.addElement("Requested block coordinates");
            var7.add("Found chunk", var4 == null);
            var7.add("Location", CrashReportSection.createPositionStringInt(var1, var2, var3));
            throw new CrashException(var6);
        }
    }

    @Override
    public boolean isAir(int var1, int var2, int var3) {
        return this.getBlock(var1, var2, var3) == 0;
    }

    public boolean hasBlockEntity(int var1, int var2, int var3) {
        int var4 = this.getBlock(var1, var2, var3);
        return Block.BLOCKS[var4] != null && Block.BLOCKS[var4].hasBlockEntity();
    }

    public int getBlockType(int var1, int var2, int var3) {
        int var4 = this.getBlock(var1, var2, var3);
        return Block.BLOCKS[var4] != null ? Block.BLOCKS[var4].getBlockType() : -1;
    }

    public boolean isPosLoaded(int var1, int var2, int var3) {
        return var2 >= 0 && var2 < 256 ? this.isChunkInsideSpawnChunks(var1 >> 4, var3 >> 4) : false;
    }

    public boolean isRegionAroundLoaded(int var1, int var2, int var3, int var4) {
        return this.isRegionLoaded(var1 - var4, var2 - var4, var3 - var4, var1 + var4, var2 + var4, var3 + var4);
    }

    public boolean isRegionLoaded(int var1, int var2, int var3, int var4, int var5, int var6) {
        if (var5 >= 0 && var2 < 256) {
            var1 >>= 4;
            var3 >>= 4;
            var4 >>= 4;
            var6 >>= 4;

            for (int var7 = var1; var7 <= var4; var7++) {
                for (int var8 = var3; var8 <= var6; var8++) {
                    if (!this.isChunkInsideSpawnChunks(var7, var8)) {
                        return false;
                    }
                }
            }

            return true;
        } else {
            return false;
        }
    }

    protected boolean isChunkInsideSpawnChunks(int var1, int var2) {
        return this.chunkProvider.chunkExists(var1, var2);
    }

    public Chunk getChunkFromPos(int var1, int var2) {
        return this.getChunk(var1 >> 4, var2 >> 4);
    }

    public Chunk getChunk(int var1, int var2) {
        return this.chunkProvider.getChunk(var1, var2);
    }

    public boolean method_4721(int var1, int var2, int var3, int var4, int var5, int var6) {
        if (var1 < -30000000 || var3 < -30000000 || var1 >= 30000000 || var3 >= 30000000) {
            return false;
        }

        if (var2 < 0) {
            return false;
        }

        if (var2 >= 256) {
            return false;
        }

        Chunk var7 = this.getChunk(var1 >> 4, var3 >> 4);
        int var8 = 0;
        if ((var6 & 1) != 0) {
            var8 = var7.getBlock(var1 & 15, var2, var3 & 15);
        }

        boolean var9 = var7.method_3881(var1 & 15, var2, var3 & 15, var4, var5);
        this.profiler.push("checkLight");
        this.method_3736(var1, var2, var3);
        this.profiler.pop();
        if (var9) {
            if ((var6 & 2) != 0 && (!this.isClient || (var6 & 4) == 0)) {
                this.method_3709(var1, var2, var3);
            }

            if (!this.isClient && (var6 & 1) != 0) {
                this.method_3697(var1, var2, var3, var8);
                Block var10 = Block.BLOCKS[var4];
                if (var10 != null && var10.hasComparatorOutput()) {
                    this.method_4725(var1, var2, var3, var4);
                }
            }
        }

        return var9;
    }

    @Override
    public Material getMaterial(int var1, int var2, int var3) {
        int var4 = this.getBlock(var1, var2, var3);
        return var4 == 0 ? Material.AIR : Block.BLOCKS[var4].material;
    }

    @Override
    public int getBlockData(int var1, int var2, int var3) {
        if (var1 < -30000000 || var3 < -30000000 || var1 >= 30000000 || var3 >= 30000000) {
            return 0;
        }

        if (var2 < 0) {
            return 0;
        }

        if (var2 >= 256) {
            return 0;
        }

        Chunk var4 = this.getChunk(var1 >> 4, var3 >> 4);
        var1 &= 15;
        var3 &= 15;
        return var4.getBlockData(var1, var2, var3);
    }

    public boolean method_4718(int var1, int var2, int var3, int var4, int var5) {
        if (var1 < -30000000 || var3 < -30000000 || var1 >= 30000000 || var3 >= 30000000) {
            return false;
        }

        if (var2 < 0) {
            return false;
        }

        if (var2 >= 256) {
            return false;
        }

        Chunk var6 = this.getChunk(var1 >> 4, var3 >> 4);
        int var7 = var1 & 15;
        int var8 = var3 & 15;
        boolean var9 = var6.method_3900(var7, var2, var8, var4);
        if (var9) {
            int var10 = var6.getBlock(var7, var2, var8);
            if ((var5 & 2) != 0 && (!this.isClient || (var5 & 4) == 0)) {
                this.method_3709(var1, var2, var3);
            }

            if (!this.isClient && (var5 & 1) != 0) {
                this.method_3697(var1, var2, var3, var10);
                Block var11 = Block.BLOCKS[var10];
                if (var11 != null && var11.hasComparatorOutput()) {
                    this.method_4725(var1, var2, var3, var10);
                }
            }
        }

        return var9;
    }

    public boolean method_4722(int var1, int var2, int var3) {
        return this.method_4721(var1, var2, var3, 0, 0, 3);
    }

    public boolean method_4715(int var1, int var2, int var3, boolean var4) {
        int var5 = this.getBlock(var1, var2, var3);
        if (var5 > 0) {
            int var6 = this.getBlockData(var1, var2, var3);
            this.dispatchEvent(2001, var1, var2, var3, var5 + (var6 << 12));
            if (var4) {
                Block.BLOCKS[var5].canStayPlaced(this, var1, var2, var3, var6, 0);
            }

            return this.method_4721(var1, var2, var3, 0, 0, 3);
        } else {
            return false;
        }
    }

    public boolean method_4719(int var1, int var2, int var3, int var4) {
        return this.method_4721(var1, var2, var3, var4, 0, 3);
    }

    public void method_3709(int var1, int var2, int var3) {
        for (int var4 = 0; var4 < this.eventListeners.size(); var4++) {
            ((WorldEventListener)this.eventListeners.get(var4)).method_3743(var1, var2, var3);
        }
    }

    public void method_3697(int var1, int var2, int var3, int var4) {
        this.updateNeighbors(var1, var2, var3, var4);
    }

    public void method_3704(int var1, int var2, int var3, int var4) {
        if (var3 > var4) {
            int var5 = var4;
            var4 = var3;
            var3 = var5;
        }

        if (!this.dimension.hasNoSkylight) {
            for (int var6 = var3; var6 <= var4; var6++) {
                this.method_3678(LightType.SKY, var1, var6, var2);
            }
        }

        this.onRenderRegionUpdate(var1, var3, var2, var1, var4, var2);
    }

    public void onRenderRegionUpdate(int var1, int var2, int var3, int var4, int var5, int var6) {
        for (int var7 = 0; var7 < this.eventListeners.size(); var7++) {
            ((WorldEventListener)this.eventListeners.get(var7)).onRenderRegionUpdate(var1, var2, var3, var4, var5, var6);
        }
    }

    public void updateNeighbors(int var1, int var2, int var3, int var4) {
        this.onNeighborUpdate(var1 - 1, var2, var3, var4);
        this.onNeighborUpdate(var1 + 1, var2, var3, var4);
        this.onNeighborUpdate(var1, var2 - 1, var3, var4);
        this.onNeighborUpdate(var1, var2 + 1, var3, var4);
        this.onNeighborUpdate(var1, var2, var3 - 1, var4);
        this.onNeighborUpdate(var1, var2, var3 + 1, var4);
    }

    public void updateNeighbors(int var1, int var2, int var3, int var4, int var5) {
        if (var5 != 4) {
            this.onNeighborUpdate(var1 - 1, var2, var3, var4);
        }

        if (var5 != 5) {
            this.onNeighborUpdate(var1 + 1, var2, var3, var4);
        }

        if (var5 != 0) {
            this.onNeighborUpdate(var1, var2 - 1, var3, var4);
        }

        if (var5 != 1) {
            this.onNeighborUpdate(var1, var2 + 1, var3, var4);
        }

        if (var5 != 2) {
            this.onNeighborUpdate(var1, var2, var3 - 1, var4);
        }

        if (var5 != 3) {
            this.onNeighborUpdate(var1, var2, var3 + 1, var4);
        }
    }

    public void onNeighborUpdate(int var1, int var2, int var3, int var4) {
        if (!this.isClient) {
            int var5 = this.getBlock(var1, var2, var3);
            Block var6 = Block.BLOCKS[var5];
            if (var6 != null) {
                try {
                    var6.onNeighborUpdate(this, var1, var2, var3, var4);
                } catch (Throwable var13) {
                    CrashReport var8 = CrashReport.create(var13, "Exception while updating neighbours");
                    CrashReportSection var9 = var8.addElement("Block being updated");

                    int var10;
                    try {
                        var10 = this.getBlockData(var1, var2, var3);
                    } catch (Throwable var12) {
                        var10 = -1;
                    }

                    var9.add("Source block type", new SourceBlockTypeProvider(this, var4));
                    CrashReportSection.addBlock(var9, var1, var2, var3, var5, var10);
                    throw new CrashException(var8);
                }
            }
        }
    }

    public boolean method_4713(int var1, int var2, int var3, int var4) {
        return false;
    }

    public boolean isAboveHighestBlock(int var1, int var2, int var3) {
        return this.getChunk(var1 >> 4, var3 >> 4).isAboveHighestBlock(var1 & 15, var2, var3 & 15);
    }

    public int method_3718(int var1, int var2, int var3) {
        if (var2 < 0) {
            return 0;
        }

        if (var2 >= 256) {
            var2 = 255;
        }

        return this.getChunk(var1 >> 4, var3 >> 4).method_3905(var1 & 15, var2, var3 & 15, 0);
    }

    public int method_3720(int var1, int var2, int var3) {
        return this.method_3604(var1, var2, var3, true);
    }

    public int method_3604(int var1, int var2, int var3, boolean var4) {
        if (var1 >= -30000000 && var3 >= -30000000 && var1 < 30000000 && var3 < 30000000) {
            if (var4) {
                int var5 = this.getBlock(var1, var2, var3);
                if (Block.field_498[var5]) {
                    int var6 = this.method_3604(var1, var2 + 1, var3, false);
                    int var7 = this.method_3604(var1 + 1, var2, var3, false);
                    int var8 = this.method_3604(var1 - 1, var2, var3, false);
                    int var9 = this.method_3604(var1, var2, var3 + 1, false);
                    int var10 = this.method_3604(var1, var2, var3 - 1, false);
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

            Chunk var13 = this.getChunk(var1 >> 4, var3 >> 4);
            var1 &= 15;
            var3 &= 15;
            return var13.method_3905(var1, var2, var3, this.ambientDarkness);
        } else {
            return 15;
        }
    }

    public int getHighestBlockY(int var1, int var2) {
        if (var1 >= -30000000 && var2 >= -30000000 && var1 < 30000000 && var2 < 30000000) {
            if (!this.isChunkInsideSpawnChunks(var1 >> 4, var2 >> 4)) {
                return 0;
            }

            Chunk var3 = this.getChunk(var1 >> 4, var2 >> 4);
            return var3.getHighestBlockY(var1 & 15, var2 & 15);
        } else {
            return 0;
        }
    }

    public int getMinimumChunkHeightmap(int var1, int var2) {
        if (var1 >= -30000000 && var2 >= -30000000 && var1 < 30000000 && var2 < 30000000) {
            if (!this.isChunkInsideSpawnChunks(var1 >> 4, var2 >> 4)) {
                return 0;
            }

            Chunk var3 = this.getChunk(var1 >> 4, var2 >> 4);
            return var3.minimumHeightmap;
        } else {
            return 0;
        }
    }

    public int method_3667(LightType var1, int var2, int var3, int var4) {
        if (var3 < 0) {
            var3 = 0;
        }

        if (var3 >= 256) {
            var3 = 255;
        }

        if (var2 >= -30000000 && var4 >= -30000000 && var2 < 30000000 && var4 < 30000000) {
            int var5 = var2 >> 4;
            int var6 = var4 >> 4;
            if (!this.isChunkInsideSpawnChunks(var5, var6)) {
                return var1.defaultValue;
            }

            Chunk var7 = this.getChunk(var5, var6);
            return var7.method_3890(var1, var2 & 15, var3, var4 & 15);
        } else {
            return var1.defaultValue;
        }
    }

    @Environment(EnvType.CLIENT)
    public int method_3642(LightType var1, int var2, int var3, int var4) {
        if (this.dimension.hasNoSkylight && var1 == LightType.SKY) {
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
            if (!this.isChunkInsideSpawnChunks(var5, var6)) {
                return var1.defaultValue;
            }

            if (Block.field_498[this.getBlock(var2, var3, var4)]) {
                int var12 = this.method_3667(var1, var2, var3 + 1, var4);
                int var8 = this.method_3667(var1, var2 + 1, var3, var4);
                int var9 = this.method_3667(var1, var2 - 1, var3, var4);
                int var10 = this.method_3667(var1, var2, var3, var4 + 1);
                int var11 = this.method_3667(var1, var2, var3, var4 - 1);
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
                Chunk var7 = this.getChunk(var5, var6);
                return var7.method_3890(var1, var2 & 15, var3, var4 & 15);
            }
        } else {
            return var1.defaultValue;
        }
    }

    public void method_3668(LightType var1, int var2, int var3, int var4, int var5) {
        if (var2 >= -30000000 && var4 >= -30000000 && var2 < 30000000 && var4 < 30000000) {
            if (var3 >= 0) {
                if (var3 < 256) {
                    if (this.isChunkInsideSpawnChunks(var2 >> 4, var4 >> 4)) {
                        Chunk var6 = this.getChunk(var2 >> 4, var4 >> 4);
                        var6.method_3891(var1, var2 & 15, var3, var4 & 15, var5);

                        for (int var7 = 0; var7 < this.eventListeners.size(); var7++) {
                            ((WorldEventListener)this.eventListeners.get(var7)).method_3751(var2, var3, var4);
                        }
                    }
                }
            }
        }
    }

    public void method_3724(int var1, int var2, int var3) {
        for (int var4 = 0; var4 < this.eventListeners.size(); var4++) {
            ((WorldEventListener)this.eventListeners.get(var4)).method_3751(var1, var2, var3);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightmapCoordinates(int var1, int var2, int var3, int var4) {
        int var5 = this.method_3642(LightType.SKY, var1, var2, var3);
        int var6 = this.method_3642(LightType.BLOCK, var1, var2, var3);
        if (var6 < var4) {
            var6 = var4;
        }

        return var5 << 20 | var6 << 4;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float method_3779(int var1, int var2, int var3, int var4) {
        int var5 = this.method_3720(var1, var2, var3);
        if (var5 < var4) {
            var5 = var4;
        }

        return this.dimension.lightLevelToBrightness[var5];
    }

    @Override
    public float getBrightness(int var1, int var2, int var3) {
        return this.dimension.lightLevelToBrightness[this.method_3720(var1, var2, var3)];
    }

    public boolean isDay() {
        return this.ambientDarkness < 4;
    }

    public BlockHitResult rayTrace(Vec3d var1, Vec3d var2) {
        return this.rayTrace(var1, var2, false, false);
    }

    public BlockHitResult rayTrace(Vec3d var1, Vec3d var2, boolean var3) {
        return this.rayTrace(var1, var2, var3, false);
    }

    public BlockHitResult rayTrace(Vec3d var1, Vec3d var2, boolean var3, boolean var4) {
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
            int var12 = this.getBlockData(var8, var9, var10);
            Block var13 = Block.BLOCKS[var11];
            if ((!var4 || var13 == null || var13.getBoundingBox(this, var8, var9, var10) != null) && var11 > 0 && var13.method_400(var12, var3)) {
                BlockHitResult var14 = var13.method_414(this, var8, var9, var10, var1, var2);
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

                Vec3d var34 = this.getVectorPool().getOrCreate(var1.x, var1.y, var1.z);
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
                int var36 = this.getBlockData(var8, var9, var10);
                Block var37 = Block.BLOCKS[var35];
                if ((!var4 || var37 == null || var37.getBoundingBox(this, var8, var9, var10) != null) && var35 > 0 && var37.method_400(var36, var3)) {
                    BlockHitResult var38 = var37.method_414(this, var8, var9, var10, var1, var2);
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
                ((WorldEventListener)this.eventListeners.get(var5)).playSound(var2, var1.x, var1.y - var1.heightOffset, var1.z, var3, var4);
            }
        }
    }

    public void playSound(PlayerEntity var1, String var2, float var3, float var4) {
        if (var1 != null && var2 != null) {
            for (int var5 = 0; var5 < this.eventListeners.size(); var5++) {
                ((WorldEventListener)this.eventListeners.get(var5)).playSound(var1, var2, var1.x, var1.y - var1.heightOffset, var1.z, var3, var4);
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

    public void playRecord(String var1, int var2, int var3, int var4) {
        for (int var5 = 0; var5 < this.eventListeners.size(); var5++) {
            ((WorldEventListener)this.eventListeners.get(var5)).playRecord(var1, var2, var3, var4);
        }
    }

    public void spawnParticle(String var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        for (int var14 = 0; var14 < this.eventListeners.size(); var14++) {
            ((WorldEventListener)this.eventListeners.get(var14)).spawnParticle(var1, var2, var4, var6, var8, var10, var12);
        }
    }

    public boolean addEntity(Entity var1) {
        this.entities.add(var1);
        return true;
    }

    public boolean spawnEntity(Entity var1) {
        int var2 = MathHelper.floor(var1.x / 16.0);
        int var3 = MathHelper.floor(var1.z / 16.0);
        boolean var4 = var1.teleporting;
        if (var1 instanceof PlayerEntity) {
            var4 = true;
        }

        if (!var4 && !this.isChunkInsideSpawnChunks(var2, var3)) {
            return false;
        }

        if (var1 instanceof PlayerEntity) {
            PlayerEntity var5 = (PlayerEntity)var1;
            this.playerEntities.add(var5);
            this.updateSleepingStatus();
        }

        this.getChunk(var2, var3).addEntity(var1);
        this.loadedEntities.add(var1);
        this.onEntitySpawned(var1);
        return true;
    }

    protected void onEntitySpawned(Entity var1) {
        for (int var2 = 0; var2 < this.eventListeners.size(); var2++) {
            ((WorldEventListener)this.eventListeners.get(var2)).onEntitySpawned(var1);
        }
    }

    protected void onEntityRemoved(Entity var1) {
        for (int var2 = 0; var2 < this.eventListeners.size(); var2++) {
            ((WorldEventListener)this.eventListeners.get(var2)).onEntityRemoved(var1);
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
            this.playerEntities.remove(var1);
            this.updateSleepingStatus();
        }
    }

    public void method_3700(Entity var1) {
        var1.remove();
        if (var1 instanceof PlayerEntity) {
            this.playerEntities.remove(var1);
            this.updateSleepingStatus();
        }

        int var2 = var1.chunkX;
        int var3 = var1.chunkZ;
        if (var1.updateNeeded && this.isChunkInsideSpawnChunks(var2, var3)) {
            this.getChunk(var2, var3).removeEntity(var1);
        }

        this.loadedEntities.remove(var1);
        this.onEntityRemoved(var1);
    }

    public void addListener(WorldEventListener var1) {
        this.eventListeners.add(var1);
    }

    @Environment(EnvType.CLIENT)
    public void removeListener(WorldEventListener var1) {
        this.eventListeners.remove(var1);
    }

    public List doesBoxCollide(Entity var1, Box var2) {
        this.field_4539.clear();
        int var3 = MathHelper.floor(var2.minX);
        int var4 = MathHelper.floor(var2.maxX + 1.0);
        int var5 = MathHelper.floor(var2.minY);
        int var6 = MathHelper.floor(var2.maxY + 1.0);
        int var7 = MathHelper.floor(var2.minZ);
        int var8 = MathHelper.floor(var2.maxZ + 1.0);

        for (int var9 = var3; var9 < var4; var9++) {
            for (int var10 = var7; var10 < var8; var10++) {
                if (this.isPosLoaded(var9, 64, var10)) {
                    for (int var11 = var5 - 1; var11 < var6; var11++) {
                        Block var12 = Block.BLOCKS[this.getBlock(var9, var11, var10)];
                        if (var12 != null) {
                            var12.appendCollisionBoxes(this, var9, var11, var10, var2, this.field_4539, var1);
                        }
                    }
                }
            }
        }

        double var14 = 0.25;
        List var15 = this.getEntitiesIn(var1, var2.expand(var14, var14, var14));

        for (int var16 = 0; var16 < var15.size(); var16++) {
            Box var13 = ((Entity)var15.get(var16)).getBox();
            if (var13 != null && var13.intersects(var2)) {
                this.field_4539.add(var13);
            }

            var13 = var1.getHardCollisionBox((Entity)var15.get(var16));
            if (var13 != null && var13.intersects(var2)) {
                this.field_4539.add(var13);
            }
        }

        return this.field_4539;
    }

    public List method_3608(Box var1) {
        this.field_4539.clear();
        int var2 = MathHelper.floor(var1.minX);
        int var3 = MathHelper.floor(var1.maxX + 1.0);
        int var4 = MathHelper.floor(var1.minY);
        int var5 = MathHelper.floor(var1.maxY + 1.0);
        int var6 = MathHelper.floor(var1.minZ);
        int var7 = MathHelper.floor(var1.maxZ + 1.0);

        for (int var8 = var2; var8 < var3; var8++) {
            for (int var9 = var6; var9 < var7; var9++) {
                if (this.isPosLoaded(var8, 64, var9)) {
                    for (int var10 = var4 - 1; var10 < var5; var10++) {
                        Block var11 = Block.BLOCKS[this.getBlock(var8, var10, var9)];
                        if (var11 != null) {
                            var11.appendCollisionBoxes(this, var8, var10, var9, var1, this.field_4539, null);
                        }
                    }
                }
            }
        }

        return this.field_4539;
    }

    public int method_3597(float var1) {
        float var2 = this.getSkyAngle(var1);
        float var3 = 1.0F - (MathHelper.cos(var2 * (float) Math.PI * 2.0F) * 2.0F + 0.5F);
        if (var3 < 0.0F) {
            var3 = 0.0F;
        }

        if (var3 > 1.0F) {
            var3 = 1.0F;
        }

        var3 = 1.0F - var3;
        var3 = (float)(var3 * (1.0 - this.getRainGradient(var1) * 5.0F / 16.0));
        var3 = (float)(var3 * (1.0 - this.getThunderGradient(var1) * 5.0F / 16.0));
        var3 = 1.0F - var3;
        return (int)(var3 * 11.0F);
    }

    public float getSkyAngle(float var1) {
        return this.dimension.getSkyAngle(this.levelProperties.getTimeOfDay(), var1);
    }

    @Environment(EnvType.CLIENT)
    public float method_3649(float var1) {
        float var2 = this.getSkyAngle(var1);
        float var3 = 1.0F - (MathHelper.cos(var2 * (float) Math.PI * 2.0F) * 2.0F + 0.2F);
        if (var3 < 0.0F) {
            var3 = 0.0F;
        }

        if (var3 > 1.0F) {
            var3 = 1.0F;
        }

        var3 = 1.0F - var3;
        var3 = (float)(var3 * (1.0 - this.getRainGradient(var1) * 5.0F / 16.0));
        var3 = (float)(var3 * (1.0 - this.getThunderGradient(var1) * 5.0F / 16.0));
        return var3 * 0.8F + 0.2F;
    }

    @Environment(EnvType.CLIENT)
    public Vec3d method_3631(Entity var1, float var2) {
        float var3 = this.getSkyAngle(var2);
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
        float var8 = var7.getTemperatureValue();
        int var9 = var7.getSkyColor(var8);
        float var10 = (var9 >> 16 & 0xFF) / 255.0F;
        float var11 = (var9 >> 8 & 0xFF) / 255.0F;
        float var12 = (var9 & 0xFF) / 255.0F;
        var10 *= var4;
        var11 *= var4;
        var12 *= var4;
        float var13 = this.getRainGradient(var2);
        if (var13 > 0.0F) {
            float var14 = (var10 * 0.3F + var11 * 0.59F + var12 * 0.11F) * 0.6F;
            float var15 = 1.0F - var13 * 0.75F;
            var10 = var10 * var15 + var14 * (1.0F - var15);
            var11 = var11 * var15 + var14 * (1.0F - var15);
            var12 = var12 * var15 + var14 * (1.0F - var15);
        }

        float var20 = this.getThunderGradient(var2);
        if (var20 > 0.0F) {
            float var21 = (var10 * 0.3F + var11 * 0.59F + var12 * 0.11F) * 0.2F;
            float var16 = 1.0F - var20 * 0.75F;
            var10 = var10 * var16 + var21 * (1.0F - var16);
            var11 = var11 * var16 + var21 * (1.0F - var16);
            var12 = var12 * var16 + var21 * (1.0F - var16);
        }

        if (this.field_4553 > 0) {
            float var22 = this.field_4553 - var2;
            if (var22 > 1.0F) {
                var22 = 1.0F;
            }

            var22 *= 0.45F;
            var10 = var10 * (1.0F - var22) + 0.8F * var22;
            var11 = var11 * (1.0F - var22) + 0.8F * var22;
            var12 = var12 * (1.0F - var22) + 1.0F * var22;
        }

        return this.getVectorPool().getOrCreate(var10, var11, var12);
    }

    @Environment(EnvType.CLIENT)
    public int getMoonPhase() {
        return this.dimension.getMoonPhase(this.levelProperties.getTimeOfDay());
    }

    public float getMoonSize() {
        return Dimension.MOON_PHASE_TO_SIZE[this.dimension.getMoonPhase(this.levelProperties.getTimeOfDay())];
    }

    public float getSkyAngleRadians(float var1) {
        float var2 = this.getSkyAngle(var1);
        return var2 * (float) Math.PI * 2.0F;
    }

    @Environment(EnvType.CLIENT)
    public Vec3d getCloudColor(float var1) {
        float var2 = this.getSkyAngle(var1);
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
        float var7 = this.getRainGradient(var1);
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
        float var14 = this.getThunderGradient(var1);
        if (var14 > 0.0F) {
            float var15 = (var4 * 0.3F + var5 * 0.59F + var6 * 0.11F) * 0.2F;
            float var10 = 1.0F - var14 * 0.95F;
            var4 = var4 * var10 + var15 * (1.0F - var10);
            var5 = var5 * var10 + var15 * (1.0F - var10);
            var6 = var6 * var10 + var15 * (1.0F - var10);
        }

        return this.getVectorPool().getOrCreate(var4, var5, var6);
    }

    @Environment(EnvType.CLIENT)
    public Vec3d getFogColor(float var1) {
        float var2 = this.getSkyAngle(var1);
        return this.dimension.getFogColor(var2, var1);
    }

    public int getSurfaceY(int var1, int var2) {
        return this.getChunkFromPos(var1, var2).getSurfaceY(var1 & 15, var2 & 15);
    }

    public int method_3708(int var1, int var2) {
        Chunk var3 = this.getChunkFromPos(var1, var2);
        int var4 = var3.getHighestNonEmptySectionYOffset() + 15;
        var1 &= 15;
        var2 &= 15;

        while (var4 > 0) {
            int var5 = var3.getBlock(var1, var4, var2);
            if (var5 != 0 && Block.BLOCKS[var5].material.blocksMovement() && Block.BLOCKS[var5].material != Material.FOLIAGE) {
                return var4 + 1;
            }

            var4--;
        }

        return -1;
    }

    @Environment(EnvType.CLIENT)
    public float method_3707(float var1) {
        float var2 = this.getSkyAngle(var1);
        float var3 = 1.0F - (MathHelper.cos(var2 * (float) Math.PI * 2.0F) * 2.0F + 0.25F);
        if (var3 < 0.0F) {
            var3 = 0.0F;
        }

        if (var3 > 1.0F) {
            var3 = 1.0F;
        }

        return var3 * var3 * 0.5F;
    }

    public void method_3599(int var1, int var2, int var3, int var4, int var5) {
    }

    public void method_4682(int var1, int var2, int var3, int var4, int var5, int var6) {
    }

    public void method_3653(int var1, int var2, int var3, int var4, int var5, int var6) {
    }

    public void tickEntities() {
        this.profiler.push("entities");
        this.profiler.push("global");

        for (int var1 = 0; var1 < this.entities.size(); var1++) {
            Entity var2 = (Entity)this.entities.get(var1);

            try {
                var2.ticksAlive++;
                var2.tick();
            } catch (Throwable var8) {
                CrashReport var4 = CrashReport.create(var8, "Ticking entity");
                CrashReportSection var5 = var4.addElement("Entity being ticked");
                if (var2 == null) {
                    var5.add("Entity", "~~NULL~~");
                } else {
                    var2.populateCrashReport(var5);
                }

                throw new CrashException(var4);
            }

            if (var2.removed) {
                this.entities.remove(var1--);
            }
        }

        this.profiler.swap("remove");
        this.loadedEntities.removeAll(this.unloadedEntities);

        for (int var9 = 0; var9 < this.unloadedEntities.size(); var9++) {
            Entity var13 = (Entity)this.unloadedEntities.get(var9);
            int var3 = var13.chunkX;
            int var20 = var13.chunkZ;
            if (var13.updateNeeded && this.isChunkInsideSpawnChunks(var3, var20)) {
                this.getChunk(var3, var20).removeEntity(var13);
            }
        }

        for (int var10 = 0; var10 < this.unloadedEntities.size(); var10++) {
            this.onEntityRemoved((Entity)this.unloadedEntities.get(var10));
        }

        this.unloadedEntities.clear();
        this.profiler.swap("regular");

        for (int var11 = 0; var11 < this.loadedEntities.size(); var11++) {
            Entity var14 = (Entity)this.loadedEntities.get(var11);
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
                    this.checkChunk(var14);
                } catch (Throwable var7) {
                    CrashReport var21 = CrashReport.create(var7, "Ticking entity");
                    CrashReportSection var25 = var21.addElement("Entity being ticked");
                    var14.populateCrashReport(var25);
                    throw new CrashException(var21);
                }
            }

            this.profiler.pop();
            this.profiler.push("remove");
            if (var14.removed) {
                int var17 = var14.chunkX;
                int var22 = var14.chunkZ;
                if (var14.updateNeeded && this.isChunkInsideSpawnChunks(var17, var22)) {
                    this.getChunk(var17, var22).removeEntity(var14);
                }

                this.loadedEntities.remove(var11--);
                this.onEntityRemoved(var14);
            }

            this.profiler.pop();
        }

        this.profiler.swap("tileEntities");
        this.iteratingTickingBlockEntities = true;
        Iterator var12 = this.blockEntities.iterator();

        while (var12.hasNext()) {
            BlockEntity var15 = (BlockEntity)var12.next();
            if (!var15.isRemoved() && var15.hasWorld() && this.isPosLoaded(var15.x, var15.y, var15.z)) {
                try {
                    var15.method_545();
                } catch (Throwable var6) {
                    CrashReport var23 = CrashReport.create(var6, "Ticking tile entity");
                    CrashReportSection var26 = var23.addElement("Tile entity being ticked");
                    var15.populateCrashReport(var26);
                    throw new CrashException(var23);
                }
            }

            if (var15.isRemoved()) {
                var12.remove();
                if (this.isChunkInsideSpawnChunks(var15.x >> 4, var15.z >> 4)) {
                    Chunk var18 = this.getChunk(var15.x >> 4, var15.z >> 4);
                    if (var18 != null) {
                        var18.removeBlockEntity(var15.x & 15, var15.y, var15.z & 15);
                    }
                }
            }
        }

        this.iteratingTickingBlockEntities = false;
        if (!this.unloadedBlockEntities.isEmpty()) {
            this.blockEntities.removeAll(this.unloadedBlockEntities);
            this.unloadedBlockEntities.clear();
        }

        this.profiler.swap("pendingTileEntities");
        if (!this.pendingBlockEntities.isEmpty()) {
            for (int var16 = 0; var16 < this.pendingBlockEntities.size(); var16++) {
                BlockEntity var19 = (BlockEntity)this.pendingBlockEntities.get(var16);
                if (!var19.isRemoved()) {
                    if (!this.blockEntities.contains(var19)) {
                        this.blockEntities.add(var19);
                    }

                    if (this.isChunkInsideSpawnChunks(var19.x >> 4, var19.z >> 4)) {
                        Chunk var24 = this.getChunk(var19.x >> 4, var19.z >> 4);
                        if (var24 != null) {
                            var24.addBlockEntity(var19.x & 15, var19.y, var19.z & 15, var19);
                        }
                    }

                    this.method_3709(var19.x, var19.y, var19.z);
                }
            }

            this.pendingBlockEntities.clear();
        }

        this.profiler.pop();
        this.profiler.pop();
    }

    public void addBlockEntities(Collection var1) {
        if (this.iteratingTickingBlockEntities) {
            this.pendingBlockEntities.addAll(var1);
        } else {
            this.blockEntities.addAll(var1);
        }
    }

    public void checkChunk(Entity var1) {
        this.checkChunk(var1, true);
    }

    public void checkChunk(Entity var1, boolean var2) {
        int var3 = MathHelper.floor(var1.x);
        int var4 = MathHelper.floor(var1.z);
        byte var5 = 32;
        if (!var2 || this.isRegionLoaded(var3 - var5, 0, var4 - var5, var3 + var5, 0, var4 + var5)) {
            var1.prevTickX = var1.x;
            var1.prevTickY = var1.y;
            var1.prevTickZ = var1.z;
            var1.prevYaw = var1.yaw;
            var1.prevPitch = var1.pitch;
            if (var2 && var1.updateNeeded) {
                if (var1.vehicle != null) {
                    var1.tickRiding();
                } else {
                    var1.ticksAlive++;
                    var1.tick();
                }
            }

            this.profiler.push("chunkCheck");
            if (Double.isNaN(var1.x) || Double.isInfinite(var1.x)) {
                var1.x = var1.prevTickX;
            }

            if (Double.isNaN(var1.y) || Double.isInfinite(var1.y)) {
                var1.y = var1.prevTickY;
            }

            if (Double.isNaN(var1.z) || Double.isInfinite(var1.z)) {
                var1.z = var1.prevTickZ;
            }

            if (Double.isNaN(var1.pitch) || Double.isInfinite(var1.pitch)) {
                var1.pitch = var1.prevPitch;
            }

            if (Double.isNaN(var1.yaw) || Double.isInfinite(var1.yaw)) {
                var1.yaw = var1.prevYaw;
            }

            int var6 = MathHelper.floor(var1.x / 16.0);
            int var7 = MathHelper.floor(var1.y / 16.0);
            int var8 = MathHelper.floor(var1.z / 16.0);
            if (!var1.updateNeeded || var1.chunkX != var6 || var1.chunkY != var7 || var1.chunkZ != var8) {
                if (var1.updateNeeded && this.isChunkInsideSpawnChunks(var1.chunkX, var1.chunkZ)) {
                    this.getChunk(var1.chunkX, var1.chunkZ).removeEntity(var1, var1.chunkY);
                }

                if (this.isChunkInsideSpawnChunks(var6, var8)) {
                    var1.updateNeeded = true;
                    this.getChunk(var6, var8).addEntity(var1);
                } else {
                    var1.updateNeeded = false;
                }
            }

            this.profiler.pop();
            if (var2 && var1.updateNeeded && var1.rider != null) {
                if (!var1.rider.removed && var1.rider.vehicle == var1) {
                    this.checkChunk(var1.rider);
                } else {
                    var1.rider.vehicle = null;
                    var1.rider = null;
                }
            }
        }
    }

    public boolean hasEntityIn(Box var1) {
        return this.hasEntityIn(var1, null);
    }

    public boolean hasEntityIn(Box var1, Entity var2) {
        List var3 = this.getEntitiesIn(null, var1);

        for (int var4 = 0; var4 < var3.size(); var4++) {
            Entity var5 = (Entity)var3.get(var4);
            if (!var5.removed && var5.inanimate && var5 != var2) {
                return false;
            }
        }

        return true;
    }

    public boolean isBoxNotEmpty(Box var1) {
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
                    Block var11 = Block.BLOCKS[this.getBlock(var8, var9, var10)];
                    if (var11 != null) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public boolean containsFluid(Box var1) {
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
                    Block var11 = Block.BLOCKS[this.getBlock(var8, var9, var10)];
                    if (var11 != null && var11.material.isFluid()) {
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
        if (this.isRegionLoaded(var2, var4, var6, var3, var5, var7)) {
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

    public boolean method_3610(Box var1, Material var2, Entity var3) {
        int var4 = MathHelper.floor(var1.minX);
        int var5 = MathHelper.floor(var1.maxX + 1.0);
        int var6 = MathHelper.floor(var1.minY);
        int var7 = MathHelper.floor(var1.maxY + 1.0);
        int var8 = MathHelper.floor(var1.minZ);
        int var9 = MathHelper.floor(var1.maxZ + 1.0);
        if (!this.isRegionLoaded(var4, var6, var8, var5, var7, var9)) {
            return false;
        }

        boolean var10 = false;
        Vec3d var11 = this.getVectorPool().getOrCreate(0.0, 0.0, 0.0);

        for (int var12 = var4; var12 < var5; var12++) {
            for (int var13 = var6; var13 < var7; var13++) {
                for (int var14 = var8; var14 < var9; var14++) {
                    Block var15 = Block.BLOCKS[this.getBlock(var12, var13, var14)];
                    if (var15 != null && var15.material == var2) {
                        double var16 = var13 + 1 - AbstractFluidBlock.getHeightPercent(this.getBlockData(var12, var13, var14));
                        if (var7 >= var16) {
                            var10 = true;
                            var15.method_418(this, var12, var13, var14, var3, var11);
                        }
                    }
                }
            }
        }

        if (var11.length() > 0.0 && var3.canFly()) {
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
                    Block var12 = Block.BLOCKS[this.getBlock(var9, var10, var11)];
                    if (var12 != null && var12.material == var2) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public boolean containsBlockWithMaterial(Box var1, Material var2) {
        int var3 = MathHelper.floor(var1.minX);
        int var4 = MathHelper.floor(var1.maxX + 1.0);
        int var5 = MathHelper.floor(var1.minY);
        int var6 = MathHelper.floor(var1.maxY + 1.0);
        int var7 = MathHelper.floor(var1.minZ);
        int var8 = MathHelper.floor(var1.maxZ + 1.0);

        for (int var9 = var3; var9 < var4; var9++) {
            for (int var10 = var5; var10 < var6; var10++) {
                for (int var11 = var7; var11 < var8; var11++) {
                    Block var12 = Block.BLOCKS[this.getBlock(var9, var10, var11)];
                    if (var12 != null && var12.material == var2) {
                        int var13 = this.getBlockData(var9, var10, var11);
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

    public Explosion createExplosion(Entity var1, double var2, double var4, double var6, float var8, boolean var9) {
        return this.createExplosion(var1, var2, var4, var6, var8, false, var9);
    }

    public Explosion createExplosion(Entity var1, double var2, double var4, double var6, float var8, boolean var9, boolean var10) {
        Explosion var11 = new Explosion(this, var1, var2, var4, var6, var8);
        var11.createFire = var9;
        var11.destructive = var10;
        var11.collectBlocksAndDamageEntities();
        var11.affectWorld(true);
        return var11;
    }

    public float method_3612(Vec3d var1, Box var2) {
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
                    if (this.rayTrace(this.getVectorPool().getOrCreate(var14, var16, var18), var1) == null) {
                        var9++;
                    }

                    var10++;
                }
            }
        }

        return (float)var9 / var10;
    }

    public boolean method_3638(PlayerEntity var1, int var2, int var3, int var4, int var5) {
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
            this.dispatchEvent(var1, 1004, var2, var3, var4, 0);
            this.method_4722(var2, var3, var4);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public BlockEntity getBlockEntity(int var1, int var2, int var3) {
        if (var2 >= 0 && var2 < 256) {
            BlockEntity var4 = null;
            if (this.iteratingTickingBlockEntities) {
                for (int var5 = 0; var5 < this.pendingBlockEntities.size(); var5++) {
                    BlockEntity var6 = (BlockEntity)this.pendingBlockEntities.get(var5);
                    if (!var6.isRemoved() && var6.x == var1 && var6.y == var2 && var6.z == var3) {
                        var4 = var6;
                        break;
                    }
                }
            }

            if (var4 == null) {
                Chunk var7 = this.getChunk(var1 >> 4, var3 >> 4);
                if (var7 != null) {
                    var4 = var7.getBlockEntity(var1 & 15, var2, var3 & 15);
                }
            }

            if (var4 == null) {
                for (int var8 = 0; var8 < this.pendingBlockEntities.size(); var8++) {
                    BlockEntity var9 = (BlockEntity)this.pendingBlockEntities.get(var8);
                    if (!var9.isRemoved() && var9.x == var1 && var9.y == var2 && var9.z == var3) {
                        var4 = var9;
                        break;
                    }
                }
            }

            return var4;
        } else {
            return null;
        }
    }

    @Environment(EnvType.CLIENT)
    public String addDetailsToCrashReport() {
        return "All: " + this.loadedEntities.size();
    }

    @Environment(EnvType.CLIENT)
    public String getDebugString() {
        return this.chunkProvider.getChunkProviderName();
    }

    public void method_3603(int var1, int var2, int var3, BlockEntity var4) {
        if (var4 != null && !var4.isRemoved()) {
            if (this.iteratingTickingBlockEntities) {
                var4.x = var1;
                var4.y = var2;
                var4.z = var3;
                Iterator var5 = this.pendingBlockEntities.iterator();

                while (var5.hasNext()) {
                    BlockEntity var6 = (BlockEntity)var5.next();
                    if (var6.x == var1 && var6.y == var2 && var6.z == var3) {
                        var6.markRemoved();
                        var5.remove();
                    }
                }

                this.pendingBlockEntities.add(var4);
            } else {
                this.blockEntities.add(var4);
                Chunk var7 = this.getChunk(var1 >> 4, var3 >> 4);
                if (var7 != null) {
                    var7.addBlockEntity(var1 & 15, var2, var3 & 15, var4);
                }
            }
        }
    }

    public void method_3725(int var1, int var2, int var3) {
        BlockEntity var4 = this.getBlockEntity(var1, var2, var3);
        if (var4 != null && this.iteratingTickingBlockEntities) {
            var4.markRemoved();
            this.pendingBlockEntities.remove(var4);
        } else {
            if (var4 != null) {
                this.pendingBlockEntities.remove(var4);
                this.blockEntities.remove(var4);
            }

            Chunk var5 = this.getChunk(var1 >> 4, var3 >> 4);
            if (var5 != null) {
                var5.removeBlockEntity(var1 & 15, var2, var3 & 15);
            }
        }
    }

    public void queueBlockEntity(BlockEntity var1) {
        this.unloadedBlockEntities.add(var1);
    }

    @Override
    public boolean isTransparent(int var1, int var2, int var3) {
        Block var4 = Block.BLOCKS[this.getBlock(var1, var2, var3)];
        return var4 == null ? false : var4.hasTransparency();
    }

    @Override
    public boolean isBlockSolid(int var1, int var2, int var3) {
        return Block.isSolid(this.getBlock(var1, var2, var3));
    }

    public boolean isLargerThanFullCube(int var1, int var2, int var3) {
        int var4 = this.getBlock(var1, var2, var3);
        if (var4 != 0 && Block.BLOCKS[var4] != null) {
            Box var5 = Block.BLOCKS[var4].getBoundingBox(this, var1, var2, var3);
            return var5 != null && var5.getAverage() >= 1.0;
        } else {
            return false;
        }
    }

    @Override
    public boolean isTopSolid(int var1, int var2, int var3) {
        Block var4 = Block.BLOCKS[this.getBlock(var1, var2, var3)];
        return this.isTopSolid(var4, this.getBlockData(var1, var2, var3));
    }

    public boolean isTopSolid(Block var1, int var2) {
        if (var1 == null) {
            return false;
        } else if (var1.material.isOpaque() && var1.renderAsNormalBlock()) {
            return true;
        } else if (var1 instanceof StairsBlock) {
            return (var2 & 4) == 4;
        } else if (var1 instanceof SlabBlock) {
            return (var2 & 8) == 8;
        } else if (var1 instanceof HopperBlock) {
            return true;
        } else {
            return var1 instanceof SnowLayerBlock ? (var2 & 7) == 7 : false;
        }
    }

    public boolean method_3656(int var1, int var2, int var3, boolean var4) {
        if (var1 >= -30000000 && var3 >= -30000000 && var1 < 30000000 && var3 < 30000000) {
            Chunk var5 = this.chunkProvider.getChunk(var1 >> 4, var3 >> 4);
            if (var5 != null && !var5.isEmpty()) {
                Block var6 = Block.BLOCKS[this.getBlock(var1, var2, var3)];
                return var6 == null ? false : var6.material.isOpaque() && var6.renderAsNormalBlock();
            } else {
                return var4;
            }
        } else {
            return var4;
        }
    }

    public void calculateAmbientDarkness() {
        int var1 = this.method_3597(1.0F);
        if (var1 != this.ambientDarkness) {
            this.ambientDarkness = var1;
        }
    }

    public void setMobSpawning(boolean var1, boolean var2) {
        this.spawnAnimals = var1;
        this.spawnMonsters = var2;
    }

    public void tick() {
        this.tickWeather();
    }

    private void initWeatherGradients() {
        if (this.levelProperties.isRaining()) {
            this.rainGradient = 1.0F;
            if (this.levelProperties.isThundering()) {
                this.thunderGradient = 1.0F;
            }
        }
    }

    protected void tickWeather() {
        if (!this.dimension.hasNoSkylight) {
            int var1 = this.levelProperties.getThunderTime();
            if (var1 <= 0) {
                if (this.levelProperties.isThundering()) {
                    this.levelProperties.setThunderTime(this.random.nextInt(12000) + 3600);
                } else {
                    this.levelProperties.setThunderTime(this.random.nextInt(168000) + 12000);
                }
            } else {
                this.levelProperties.setThunderTime(--var1);
                if (var1 <= 0) {
                    this.levelProperties.setThundering(!this.levelProperties.isThundering());
                }
            }

            int var2 = this.levelProperties.getRainTime();
            if (var2 <= 0) {
                if (this.levelProperties.isRaining()) {
                    this.levelProperties.setRainTime(this.random.nextInt(12000) + 12000);
                } else {
                    this.levelProperties.setRainTime(this.random.nextInt(168000) + 12000);
                }
            } else {
                this.levelProperties.setRainTime(--var2);
                if (var2 <= 0) {
                    this.levelProperties.setRaining(!this.levelProperties.isRaining());
                }
            }

            this.rainGradientPrev = this.rainGradient;
            if (this.levelProperties.isRaining()) {
                this.rainGradient = (float)(this.rainGradient + 0.01);
            } else {
                this.rainGradient = (float)(this.rainGradient - 0.01);
            }

            if (this.rainGradient < 0.0F) {
                this.rainGradient = 0.0F;
            }

            if (this.rainGradient > 1.0F) {
                this.rainGradient = 1.0F;
            }

            this.thunderGradientPrev = this.thunderGradient;
            if (this.levelProperties.isThundering()) {
                this.thunderGradient = (float)(this.thunderGradient + 0.01);
            } else {
                this.thunderGradient = (float)(this.thunderGradient - 0.01);
            }

            if (this.thunderGradient < 0.0F) {
                this.thunderGradient = 0.0F;
            }

            if (this.thunderGradient > 1.0F) {
                this.thunderGradient = 1.0F;
            }
        }
    }

    public void method_3733() {
        this.levelProperties.setRainTime(1);
    }

    protected void updateLighting() {
        this.field_4530.clear();
        this.profiler.push("buildList");

        for (int var1 = 0; var1 < this.playerEntities.size(); var1++) {
            PlayerEntity var2 = (PlayerEntity)this.playerEntities.get(var1);
            int var3 = MathHelper.floor(var2.x / 16.0);
            int var4 = MathHelper.floor(var2.z / 16.0);
            byte var5 = 7;

            for (int var6 = -var5; var6 <= var5; var6++) {
                for (int var7 = -var5; var7 <= var5; var7++) {
                    this.field_4530.add(new ChunkPos(var6 + var3, var7 + var4));
                }
            }
        }

        this.profiler.pop();
        if (this.field_4534 > 0) {
            this.field_4534--;
        }

        this.profiler.push("playerCheckLight");
        if (!this.playerEntities.isEmpty()) {
            int var8 = this.random.nextInt(this.playerEntities.size());
            PlayerEntity var9 = (PlayerEntity)this.playerEntities.get(var8);
            int var10 = MathHelper.floor(var9.x) + this.random.nextInt(11) - 5;
            int var11 = MathHelper.floor(var9.y) + this.random.nextInt(11) - 5;
            int var12 = MathHelper.floor(var9.z) + this.random.nextInt(11) - 5;
            this.method_3736(var10, var11, var12);
        }

        this.profiler.pop();
    }

    protected void method_3605(int var1, int var2, Chunk var3) {
        this.profiler.swap("moodSound");
        if (this.field_4534 == 0 && !this.isClient) {
            this.lcgBlockSeed = this.lcgBlockSeed * 3 + 1013904223;
            int var4 = this.lcgBlockSeed >> 2;
            int var5 = var4 & 15;
            int var6 = var4 >> 8 & 15;
            int var7 = var4 >> 16 & 127;
            int var8 = var3.getBlock(var5, var7, var6);
            var5 += var1;
            var6 += var2;
            if (var8 == 0 && this.method_3718(var5, var7, var6) <= this.random.nextInt(8) && this.method_3667(LightType.SKY, var5, var7, var6) <= 0) {
                PlayerEntity var9 = this.getClosestPlayer(var5 + 0.5, var7 + 0.5, var6 + 0.5, 8.0);
                if (var9 != null && var9.squaredDistanceTo(var5 + 0.5, var7 + 0.5, var6 + 0.5) > 4.0) {
                    this.playSound(var5 + 0.5, var7 + 0.5, var6 + 0.5, "ambient.cave.cave", 0.7F, 0.8F + this.random.nextFloat() * 0.2F);
                    this.field_4534 = this.random.nextInt(12000) + 6000;
                }
            }
        }

        this.profiler.swap("checkLight");
        var3.method_3923();
    }

    protected void tickBlocks() {
        this.updateLighting();
    }

    public boolean method_3730(int var1, int var2, int var3) {
        return this.canWaterFreeze(var1, var2, var3, false);
    }

    public boolean method_3732(int var1, int var2, int var3) {
        return this.canWaterFreeze(var1, var2, var3, true);
    }

    public boolean canWaterFreeze(int var1, int var2, int var3, boolean var4) {
        Biome var5 = this.getBiome(var1, var3);
        float var6 = var5.getTemperatureValue();
        if (var6 > 0.15F) {
            return false;
        }

        if (var2 >= 0 && var2 < 256 && this.method_3667(LightType.BLOCK, var1, var2, var3) < 10) {
            int var7 = this.getBlock(var1, var2, var3);
            if ((var7 == Block.WATER.id || var7 == Block.FLOWING_WATER.id) && this.getBlockData(var1, var2, var3) == 0) {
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

    public boolean canSnowLand(int var1, int var2, int var3) {
        Biome var4 = this.getBiome(var1, var3);
        float var5 = var4.getTemperatureValue();
        if (var5 > 0.15F) {
            return false;
        }

        if (var2 >= 0 && var2 < 256 && this.method_3667(LightType.BLOCK, var1, var2, var3) < 10) {
            int var6 = this.getBlock(var1, var2 - 1, var3);
            int var7 = this.getBlock(var1, var2, var3);
            if (var7 == 0
                && Block.SNOW_LAYER.canPlaceBlockAt(this, var1, var2, var3)
                && var6 != 0
                && var6 != Block.ICE.id
                && Block.BLOCKS[var6].material.blocksMovement()) {
                return true;
            }
        }

        return false;
    }

    public void method_3736(int var1, int var2, int var3) {
        if (!this.dimension.hasNoSkylight) {
            this.method_3678(LightType.SKY, var1, var2, var3);
        }

        this.method_3678(LightType.BLOCK, var1, var2, var3);
    }

    private int method_4714(int var1, int var2, int var3, LightType var4) {
        if (var4 == LightType.SKY && this.isAboveHighestBlock(var1, var2, var3)) {
            return 15;
        }

        int var5 = this.getBlock(var1, var2, var3);
        int var6 = var4 == LightType.SKY ? 0 : Block.field_496[var5];
        int var7 = Block.field_494[var5];
        if (var7 >= 15 && Block.field_496[var5] > 0) {
            var7 = 1;
        }

        if (var7 < 1) {
            var7 = 1;
        }

        if (var7 >= 15) {
            return 0;
        }

        if (var6 >= 14) {
            return var6;
        }

        for (int var8 = 0; var8 < 6; var8++) {
            int var9 = var1 + class_830.field_3062[var8];
            int var10 = var2 + class_830.field_3063[var8];
            int var11 = var3 + class_830.field_3064[var8];
            int var12 = this.method_3667(var4, var9, var10, var11) - var7;
            if (var12 > var6) {
                var6 = var12;
            }

            if (var6 >= 14) {
                return var6;
            }
        }

        return var6;
    }

    public void method_3678(LightType var1, int var2, int var3, int var4) {
        if (this.isRegionAroundLoaded(var2, var3, var4, 17)) {
            int var5 = 0;
            int var6 = 0;
            this.profiler.push("getBrightness");
            int var7 = this.method_3667(var1, var2, var3, var4);
            int var8 = this.method_4714(var2, var3, var4, var1);
            if (var8 > var7) {
                this.updateLightBlocks[var6++] = 133152;
            } else if (var8 < var7) {
                this.updateLightBlocks[var6++] = 133152 | var7 << 18;

                while (var5 < var6) {
                    int var9 = this.updateLightBlocks[var5++];
                    int var10 = (var9 & 63) - 32 + var2;
                    int var11 = (var9 >> 6 & 63) - 32 + var3;
                    int var12 = (var9 >> 12 & 63) - 32 + var4;
                    int var13 = var9 >> 18 & 15;
                    int var14 = this.method_3667(var1, var10, var11, var12);
                    if (var14 == var13) {
                        this.method_3668(var1, var10, var11, var12, 0);
                        if (var13 > 0) {
                            int var15 = MathHelper.abs(var10 - var2);
                            int var16 = MathHelper.abs(var11 - var3);
                            int var17 = MathHelper.abs(var12 - var4);
                            if (var15 + var16 + var17 < 17) {
                                for (int var18 = 0; var18 < 6; var18++) {
                                    int var19 = var10 + class_830.field_3062[var18];
                                    int var20 = var11 + class_830.field_3063[var18];
                                    int var21 = var12 + class_830.field_3064[var18];
                                    int var22 = Math.max(1, Block.field_494[this.getBlock(var19, var20, var21)]);
                                    var14 = this.method_3667(var1, var19, var20, var21);
                                    if (var14 == var13 - var22 && var6 < this.updateLightBlocks.length) {
                                        this.updateLightBlocks[var6++] = var19 - var2 + 32
                                            | var20 - var3 + 32 << 6
                                            | var21 - var4 + 32 << 12
                                            | var13 - var22 << 18;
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
                int var23 = this.updateLightBlocks[var5++];
                int var24 = (var23 & 63) - 32 + var2;
                int var25 = (var23 >> 6 & 63) - 32 + var3;
                int var26 = (var23 >> 12 & 63) - 32 + var4;
                int var27 = this.method_3667(var1, var24, var25, var26);
                int var29 = this.method_4714(var24, var25, var26, var1);
                if (var29 != var27) {
                    this.method_3668(var1, var24, var25, var26, var29);
                    if (var29 > var27) {
                        int var30 = Math.abs(var24 - var2);
                        int var31 = Math.abs(var25 - var3);
                        int var32 = Math.abs(var26 - var4);
                        boolean var33 = var6 < this.updateLightBlocks.length - 6;
                        if (var30 + var31 + var32 < 17 && var33) {
                            if (this.method_3667(var1, var24 - 1, var25, var26) < var29) {
                                this.updateLightBlocks[var6++] = var24 - 1 - var2 + 32 + (var25 - var3 + 32 << 6) + (var26 - var4 + 32 << 12);
                            }

                            if (this.method_3667(var1, var24 + 1, var25, var26) < var29) {
                                this.updateLightBlocks[var6++] = var24 + 1 - var2 + 32 + (var25 - var3 + 32 << 6) + (var26 - var4 + 32 << 12);
                            }

                            if (this.method_3667(var1, var24, var25 - 1, var26) < var29) {
                                this.updateLightBlocks[var6++] = var24 - var2 + 32 + (var25 - 1 - var3 + 32 << 6) + (var26 - var4 + 32 << 12);
                            }

                            if (this.method_3667(var1, var24, var25 + 1, var26) < var29) {
                                this.updateLightBlocks[var6++] = var24 - var2 + 32 + (var25 + 1 - var3 + 32 << 6) + (var26 - var4 + 32 << 12);
                            }

                            if (this.method_3667(var1, var24, var25, var26 - 1) < var29) {
                                this.updateLightBlocks[var6++] = var24 - var2 + 32 + (var25 - var3 + 32 << 6) + (var26 - 1 - var4 + 32 << 12);
                            }

                            if (this.method_3667(var1, var24, var25, var26 + 1) < var29) {
                                this.updateLightBlocks[var6++] = var24 - var2 + 32 + (var25 - var3 + 32 << 6) + (var26 + 1 - var4 + 32 << 12);
                            }
                        }
                    }
                }
            }

            this.profiler.pop();
        }
    }

    public boolean method_3644(boolean var1) {
        return false;
    }

    public List getScheduledTicks(Chunk var1, boolean var2) {
        return null;
    }

    public List getEntitiesIn(Entity var1, Box var2) {
        return this.getEntitiesIn(var1, var2, null);
    }

    public List getEntitiesIn(Entity var1, Box var2, EntityPredicate var3) {
        ArrayList var4 = new ArrayList();
        int var5 = MathHelper.floor((var2.minX - 2.0) / 16.0);
        int var6 = MathHelper.floor((var2.maxX + 2.0) / 16.0);
        int var7 = MathHelper.floor((var2.minZ - 2.0) / 16.0);
        int var8 = MathHelper.floor((var2.maxZ + 2.0) / 16.0);

        for (int var9 = var5; var9 <= var6; var9++) {
            for (int var10 = var7; var10 <= var8; var10++) {
                if (this.isChunkInsideSpawnChunks(var9, var10)) {
                    this.getChunk(var9, var10).getEntitiesInBox(var1, var2, var4, var3);
                }
            }
        }

        return var4;
    }

    public List getEntitiesInBox(Class var1, Box var2) {
        return this.getEntitiesInBox(var1, var2, null);
    }

    public List getEntitiesInBox(Class var1, Box var2, EntityPredicate var3) {
        int var4 = MathHelper.floor((var2.minX - 2.0) / 16.0);
        int var5 = MathHelper.floor((var2.maxX + 2.0) / 16.0);
        int var6 = MathHelper.floor((var2.minZ - 2.0) / 16.0);
        int var7 = MathHelper.floor((var2.maxZ + 2.0) / 16.0);
        ArrayList var8 = new ArrayList();

        for (int var9 = var4; var9 <= var5; var9++) {
            for (int var10 = var6; var10 <= var7; var10++) {
                if (this.isChunkInsideSpawnChunks(var9, var10)) {
                    this.getChunk(var9, var10).getEntitiesInBox(var1, var2, var8, var3);
                }
            }
        }

        return var8;
    }

    public Entity getEntitiesByClass(Class var1, Box var2, Entity var3) {
        List var4 = this.getEntitiesInBox(var1, var2);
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

    public abstract Entity getEntityById(int id);

    public void markDirty(int var1, int var2, int var3, BlockEntity var4) {
        if (this.isPosLoaded(var1, var2, var3)) {
            this.getChunkFromPos(var1, var3).setModified();
        }
    }

    @Environment(EnvType.CLIENT)
    public List getLoadedEntities() {
        return this.loadedEntities;
    }

    public int getPersistentEntityCount(Class var1) {
        int var2 = 0;

        for (int var3 = 0; var3 < this.loadedEntities.size(); var3++) {
            Entity var4 = (Entity)this.loadedEntities.get(var3);
            if ((!(var4 instanceof MobEntity) || !((MobEntity)var4).isPersistent()) && var1.isAssignableFrom(var4.getClass())) {
                var2++;
            }
        }

        return var2;
    }

    public void loadEntities(List var1) {
        this.loadedEntities.addAll(var1);

        for (int var2 = 0; var2 < var1.size(); var2++) {
            this.onEntitySpawned((Entity)var1.get(var2));
        }
    }

    public void unloadEntities(List var1) {
        this.unloadedEntities.addAll(var1);
    }

    public boolean method_3602(int var1, int var2, int var3, int var4, boolean var5, int var6, Entity var7, ItemStack var8) {
        int var9 = this.getBlock(var2, var3, var4);
        Block var10 = Block.BLOCKS[var9];
        Block var11 = Block.BLOCKS[var1];
        Box var12 = var11.getBoundingBox(this, var2, var3, var4);
        if (var5) {
            var12 = null;
        }

        if (var12 != null && !this.hasEntityIn(var12, var7)) {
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

        return var10 != null && var10.material == Material.DECORATION && var11 == Block.ANVIL_BLOCK
            ? true
            : var1 > 0 && var10 == null && var11.method_4790(this, var2, var3, var4, var6, var8);
    }

    public Path method_3635(Entity var1, Entity var2, float var3, boolean var4, boolean var5, boolean var6, boolean var7) {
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
        ChunkCache var18 = new ChunkCache(this, var12, var13, var14, var15, var16, var17, 0);
        Path var19 = new PathNodeNavigator(var18, var4, var5, var6, var7).method_180(var1, var2, var3);
        this.profiler.pop();
        return var19;
    }

    public Path method_3632(Entity var1, int var2, int var3, int var4, float var5, boolean var6, boolean var7, boolean var8, boolean var9) {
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
        ChunkCache var20 = new ChunkCache(this, var14, var15, var16, var17, var18, var19, 0);
        Path var21 = new PathNodeNavigator(var20, var6, var7, var8, var9).method_176(var1, var2, var3, var4, var5);
        this.profiler.pop();
        return var21;
    }

    @Override
    public int getStrongRedstonePower(int var1, int var2, int var3, int var4) {
        int var5 = this.getBlock(var1, var2, var3);
        return var5 == 0 ? 0 : Block.BLOCKS[var5].getStrongRedstonePower(this, var1, var2, var3, var4);
    }

    public int method_4709(int var1, int var2, int var3) {
        int var4 = 0;
        var4 = Math.max(var4, this.getStrongRedstonePower(var1, var2 - 1, var3, 0));
        if (var4 >= 15) {
            return var4;
        }

        var4 = Math.max(var4, this.getStrongRedstonePower(var1, var2 + 1, var3, 1));
        if (var4 >= 15) {
            return var4;
        }

        var4 = Math.max(var4, this.getStrongRedstonePower(var1, var2, var3 - 1, 2));
        if (var4 >= 15) {
            return var4;
        }

        var4 = Math.max(var4, this.getStrongRedstonePower(var1, var2, var3 + 1, 3));
        if (var4 >= 15) {
            return var4;
        }

        var4 = Math.max(var4, this.getStrongRedstonePower(var1 - 1, var2, var3, 4));
        if (var4 >= 15) {
            return var4;
        }

        var4 = Math.max(var4, this.getStrongRedstonePower(var1 + 1, var2, var3, 5));
        return var4 >= 15 ? var4 : var4;
    }

    public boolean isFacePowered(int var1, int var2, int var3, int var4) {
        return this.getPowerAtFace(var1, var2, var3, var4) > 0;
    }

    public int getPowerAtFace(int var1, int var2, int var3, int var4) {
        if (this.isBlockSolid(var1, var2, var3)) {
            return this.method_4709(var1, var2, var3);
        }

        int var5 = this.getBlock(var1, var2, var3);
        return var5 == 0 ? 0 : Block.BLOCKS[var5].getWeakRedstonePower(this, var1, var2, var3, var4);
    }

    public boolean isAnyFacePowered(int var1, int var2, int var3) {
        if (this.getPowerAtFace(var1, var2 - 1, var3, 0) > 0) {
            return true;
        } else if (this.getPowerAtFace(var1, var2 + 1, var3, 1) > 0) {
            return true;
        } else if (this.getPowerAtFace(var1, var2, var3 - 1, 2) > 0) {
            return true;
        } else if (this.getPowerAtFace(var1, var2, var3 + 1, 3) > 0) {
            return true;
        } else {
            return this.getPowerAtFace(var1 - 1, var2, var3, 4) > 0 ? true : this.getPowerAtFace(var1 + 1, var2, var3, 5) > 0;
        }
    }

    public int method_4710(int var1, int var2, int var3) {
        int var4 = 0;

        for (int var5 = 0; var5 < 6; var5++) {
            int var6 = this.getPowerAtFace(var1 + class_830.field_3062[var5], var2 + class_830.field_3063[var5], var3 + class_830.field_3064[var5], var5);
            if (var6 >= 15) {
                return 15;
            }

            if (var6 > var4) {
                var4 = var6;
            }
        }

        return var4;
    }

    public PlayerEntity getClosestPlayer(Entity var1, double var2) {
        return this.getClosestPlayer(var1.x, var1.y, var1.z, var2);
    }

    public PlayerEntity getClosestPlayer(double var1, double var3, double var5, double var7) {
        double var9 = -1.0;
        PlayerEntity var11 = null;

        for (int var12 = 0; var12 < this.playerEntities.size(); var12++) {
            PlayerEntity var13 = (PlayerEntity)this.playerEntities.get(var12);
            double var14 = var13.squaredDistanceTo(var1, var3, var5);
            if ((var7 < 0.0 || var14 < var7 * var7) && (var9 == -1.0 || var14 < var9)) {
                var9 = var14;
                var11 = var13;
            }
        }

        return var11;
    }

    public PlayerEntity getClosestVisiblePlayer(Entity var1, double var2) {
        return this.getClosestVisiblePlayer(var1.x, var1.y, var1.z, var2);
    }

    public PlayerEntity getClosestVisiblePlayer(double var1, double var3, double var5, double var7) {
        double var9 = -1.0;
        PlayerEntity var11 = null;

        for (int var12 = 0; var12 < this.playerEntities.size(); var12++) {
            PlayerEntity var13 = (PlayerEntity)this.playerEntities.get(var12);
            if (!var13.abilities.invulnerable && var13.isAlive()) {
                double var14 = var13.squaredDistanceTo(var1, var3, var5);
                double var16 = var7;
                if (var13.isSneaking()) {
                    var16 *= 0.8F;
                }

                if (var13.isInvisible()) {
                    float var18 = var13.method_4575();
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

    public PlayerEntity getPlayerByName(String var1) {
        for (int var2 = 0; var2 < this.playerEntities.size(); var2++) {
            if (var1.equals(((PlayerEntity)this.playerEntities.get(var2)).getUsername())) {
                return (PlayerEntity)this.playerEntities.get(var2);
            }
        }

        return null;
    }

    public void readSaveLock() {
        this.saveHandler.readSessionLock();
    }

    @Environment(EnvType.CLIENT)
    public void disconnect() {
    }

    @Environment(EnvType.CLIENT)
    public void setTime(long var1) {
        this.levelProperties.setTime(var1);
    }

    public long getSeed() {
        return this.levelProperties.getSeed();
    }

    public long getLastUpdateTime() {
        return this.levelProperties.getTime();
    }

    public long getTimeOfDay() {
        return this.levelProperties.getTimeOfDay();
    }

    public void setTimeOfDay(long var1) {
        this.levelProperties.setDayTime(var1);
    }

    public BlockPos getWorldSpawnPos() {
        return new BlockPos(this.levelProperties.getSpawnX(), this.levelProperties.getSpawnY(), this.levelProperties.getSpawnZ());
    }

    public boolean method_3637(PlayerEntity var1, int var2, int var3, int var4) {
        return true;
    }

    @Environment(EnvType.CLIENT)
    public void setSpawnPos(int var1, int var2, int var3) {
        this.levelProperties.setSpawnPos(var1, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    public void loadEntity(Entity var1) {
        int var2 = MathHelper.floor(var1.x / 16.0);
        int var3 = MathHelper.floor(var1.z / 16.0);
        byte var4 = 2;

        for (int var5 = var2 - var4; var5 <= var2 + var4; var5++) {
            for (int var6 = var3 - var4; var6 <= var3 + var4; var6++) {
                this.getChunk(var5, var6);
            }
        }

        if (!this.loadedEntities.contains(var1)) {
            this.loadedEntities.add(var1);
        }
    }

    public void sendEntityStatus(Entity var1, byte var2) {
    }

    public ChunkProvider getChunkProvider() {
        return this.chunkProvider;
    }

    public void method_3654(int var1, int var2, int var3, int var4, int var5, int var6) {
        if (var4 > 0) {
            Block.BLOCKS[var4].method_435(this, var1, var2, var3, var5, var6);
        }
    }

    public SaveHandler getSaveHandler() {
        return this.saveHandler;
    }

    public LevelProperties getLevelProperties() {
        return this.levelProperties;
    }

    public GameRuleManager getGameRules() {
        return this.levelProperties.getGamerules();
    }

    public void updateSleepingStatus() {
    }

    public float getThunderGradient(float var1) {
        return (this.thunderGradientPrev + (this.thunderGradient - this.thunderGradientPrev) * var1) * this.getRainGradient(var1);
    }

    public float getRainGradient(float var1) {
        return this.rainGradientPrev + (this.rainGradient - this.rainGradientPrev) * var1;
    }

    public boolean isThundering() {
        return this.getThunderGradient(1.0F) > 0.9;
    }

    @Environment(EnvType.CLIENT)
    public void setRainGradient(float var1) {
        this.rainGradientPrev = var1;
        this.rainGradient = var1;
    }

    public boolean isRaining() {
        return this.getRainGradient(1.0F) > 0.2;
    }

    public boolean isBeingRainedOn(int var1, int var2, int var3) {
        if (!this.isRaining()) {
            return false;
        }

        if (!this.isAboveHighestBlock(var1, var2, var3)) {
            return false;
        }

        if (this.getSurfaceY(var1, var3) > var2) {
            return false;
        }

        Biome var4 = this.getBiome(var1, var3);
        return var4.isMutated() ? false : var4.method_3830();
    }

    public boolean isHighHumidity(int var1, int var2, int var3) {
        Biome var4 = this.getBiome(var1, var3);
        return var4.hasHighHumidity();
    }

    public void replaceState(String var1, PersistentState var2) {
        this.persistentStateManager.replace(var1, var2);
    }

    public PersistentState getOrCreateState(Class var1, String var2) {
        return this.persistentStateManager.getOrCreate(var1, var2);
    }

    public int getIntState(String var1) {
        return this.persistentStateManager.getInt(var1);
    }

    public void dispatchWorldEvent(int var1, int var2, int var3, int var4, int var5) {
        for (int var6 = 0; var6 < this.eventListeners.size(); var6++) {
            ((WorldEventListener)this.eventListeners.get(var6)).dispatchWorldEvent(var1, var2, var3, var4, var5);
        }
    }

    public void dispatchEvent(int var1, int var2, int var3, int var4, int var5) {
        this.dispatchEvent(null, var1, var2, var3, var4, var5);
    }

    public void dispatchEvent(PlayerEntity var1, int var2, int var3, int var4, int var5, int var6) {
        try {
            for (int var7 = 0; var7 < this.eventListeners.size(); var7++) {
                ((WorldEventListener)this.eventListeners.get(var7)).dispatchEvent(var1, var2, var3, var4, var5, var6);
            }
        } catch (Throwable var10) {
            CrashReport var8 = CrashReport.create(var10, "Playing level event");
            CrashReportSection var9 = var8.addElement("Level event being played");
            var9.add("Block coordinates", CrashReportSection.createPositionStringInt(var3, var4, var5));
            var9.add("Event source", var1);
            var9.add("Event type", var2);
            var9.add("Event data", var6);
            throw new CrashException(var8);
        }
    }

    @Override
    public int getMaxBuildHeight() {
        return 256;
    }

    public int getEffectiveHeight() {
        return this.dimension.hasNoSkylight ? 128 : 256;
    }

    public Tickable method_4686(AbstractMinecartEntity var1) {
        return null;
    }

    public Random getStructureRandom(int var1, int var2, int var3) {
        long var4 = var1 * 341873128712L + var2 * 132897987541L + this.getLevelProperties().getSeed() + var3;
        this.random.setSeed(var4);
        return this.random;
    }

    public Vec3i getFeatureLocation(String var1, int var2, int var3, int var4) {
        return this.getChunkProvider().getFeatureLocation(this, var1, var2, var3, var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isEmpty() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    public double getHorizonHeight() {
        return this.levelProperties.getGeneratorType() == LevelGeneratorType.FLAT ? 0.0 : 63.0;
    }

    public CrashReportSection addToCrashReport(CrashReport var1) {
        CrashReportSection var2 = var1.method_4083("Affected level", 1);
        var2.add("Level name", this.levelProperties == null ? "????" : this.levelProperties.getLevelName());
        var2.add("All players", new PlayerProvider(this));
        var2.add("Chunk stats", new ChunkStatProvider(this));

        try {
            this.levelProperties.addToCrashReport(var2);
        } catch (Throwable var4) {
            var2.add("Level Data Unobtainable", var4);
        }

        return var2;
    }

    public void method_3698(int var1, int var2, int var3, int var4, int var5) {
        for (int var6 = 0; var6 < this.eventListeners.size(); var6++) {
            WorldEventListener var7 = (WorldEventListener)this.eventListeners.get(var6);
            var7.method_3744(var1, var2, var3, var4, var5);
        }
    }

    @Override
    public Vec3dPool getVectorPool() {
        return this.vectorPool;
    }

    public Calendar getCalenderInstance() {
        if (this.getLastUpdateTime() % 600L == 0L) {
            this.calender.setTimeInMillis(MinecraftServer.getTimeMillis());
        }

        return this.calender;
    }

    @Environment(EnvType.CLIENT)
    public void addFireworkParticle(double var1, double var3, double var5, double var7, double var9, double var11, NbtCompound var13) {
    }

    public Scoreboard getScoreboard() {
        return this.scoreboard;
    }

    public void method_4725(int var1, int var2, int var3, int var4) {
        for (int var5 = 0; var5 < 4; var5++) {
            int var6 = var1 + Axis.OFFSET_X[var5];
            int var7 = var3 + Axis.OFFSET_Z[var5];
            int var8 = this.getBlock(var6, var2, var7);
            if (var8 != 0) {
                Block var9 = Block.BLOCKS[var8];
                if (Block.UNPOWERED_COMPARATOR.method_4762(var8)) {
                    var9.onNeighborUpdate(this, var6, var2, var7, var4);
                } else if (Block.isSolid(var8)) {
                    var6 += Axis.OFFSET_X[var5];
                    var7 += Axis.OFFSET_Z[var5];
                    var8 = this.getBlock(var6, var2, var7);
                    var9 = Block.BLOCKS[var8];
                    if (Block.UNPOWERED_COMPARATOR.method_4762(var8)) {
                        var9.onNeighborUpdate(this, var6, var2, var7, var4);
                    }
                }
            }
        }
    }

    public LogManager getLogger() {
        return this.logger;
    }

    public float getLocalDifficulty(double var1, double var3, double var5) {
        return this.getLocalDifficulty(MathHelper.floor(var1), MathHelper.floor(var3), MathHelper.floor(var5));
    }

    public float getLocalDifficulty(int var1, int var2, int var3) {
        float var4 = 0.0F;
        boolean var5 = this.difficulty == 3;
        if (this.isPosLoaded(var1, var2, var3)) {
            float var6 = this.getMoonSize();
            var4 += MathHelper.clamp((float)this.getChunkFromPos(var1, var3).inhabitedTime / 3600000.0F, 0.0F, 1.0F) * (var5 ? 1.0F : 0.75F);
            var4 += var6 * 0.25F;
        }

        if (this.difficulty < 2) {
            var4 *= this.difficulty / 2.0F;
        }

        return MathHelper.clamp(var4, 0.0F, var5 ? 1.5F : 1.0F);
    }
}

