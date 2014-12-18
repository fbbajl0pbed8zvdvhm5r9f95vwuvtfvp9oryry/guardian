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
import net.minecraft.class_2192;
import net.minecraft.class_2214;
import net.minecraft.class_2251;
import net.minecraft.class_2553;
import net.minecraft.class_2560;
import net.minecraft.class_4604;
import net.minecraft.class_4605;
import net.minecraft.class_4606;
import net.minecraft.class_4607;
import net.minecraft.block.AbstractFluidBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.HopperBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.SnowLayerBlock;
import net.minecraft.block.StairsBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.predicate.EntityPredicate;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Tickable;
import net.minecraft.util.collection.IntObjectStorage;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResultType;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.profiler.Profiler;
import net.minecraft.village.VillageState;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.ChunkProvider;
import net.minecraft.world.dimension.Dimension;
import net.minecraft.world.explosion.Explosion;
import net.minecraft.world.level.LevelGeneratorType;
import net.minecraft.world.level.LevelInfo;
import net.minecraft.world.level.LevelProperties;

public abstract class World implements BlockView {
    protected boolean immediateUpdates;
    public final List loadedEntities = Lists.newArrayList();
    protected final List unloadedEntities = Lists.newArrayList();
    public final List blockEntities = Lists.newArrayList();
    public final List tickingBlockEntities = Lists.newArrayList();
    private final List pendingBlockEntities = Lists.newArrayList();
    private final List unloadedBlockEntities = Lists.newArrayList();
    public final List playerEntities = Lists.newArrayList();
    public final List entities = Lists.newArrayList();
    protected final IntObjectStorage idToEntity = new IntObjectStorage();
    private long cloudColor = 16777215L;
    private int ambientDarkness;
    protected int lcgBlockSeed = new Random().nextInt();
    protected final int unusedIncrement = 1013904223;
    protected float rainGradientPrev;
    protected float rainGradient;
    protected float thunderGradientPrev;
    protected float thunderGradient;
    private int field_4553;
    public final Random random = new Random();
    public final Dimension dimension;
    protected List eventListeners = Lists.newArrayList();
    protected ChunkProvider chunkProvider;
    protected final SaveHandler saveHandler;
    protected LevelProperties levelProperties;
    protected boolean field_4523;
    protected PersistentStateManager persistentStateManager;
    protected VillageState villageState;
    public final Profiler profiler;
    private final Calendar calender = Calendar.getInstance();
    protected Scoreboard scoreboard = new Scoreboard();
    public final boolean isClient;
    protected Set field_4530 = Sets.newHashSet();
    private int field_4534 = this.random.nextInt(12000);
    protected boolean spawnAnimals = true;
    protected boolean spawnMonsters = true;
    private boolean iteratingTickingBlockEntities;
    private final WorldBorder border;
    int[] updateLightBlocks = new int[32768];

    protected World(SaveHandler var1, LevelProperties var2, Dimension var3, Profiler var4, boolean var5) {
        this.saveHandler = var1;
        this.profiler = var4;
        this.levelProperties = var2;
        this.dimension = var3;
        this.isClient = var5;
        this.border = var3.createWorldBorder();
    }

    public World getWorld() {
        return this;
    }

    @Override
    public Biome getBiome(BlockPos var1) {
        if (this.blockExists(var1)) {
            Chunk var2 = this.getChunk(var1);

            try {
                return var2.getBiomeAt(var1, this.dimension.getBiomeSource());
            } catch (Throwable var6) {
                CrashReport var4 = CrashReport.create(var6, "Getting biome");
                CrashReportSection var5 = var4.addElement("Coordinates of biome request");
                var5.add("Location", new class_4604(this, var1));
                throw new CrashException(var4);
            }
        } else {
            return this.dimension.getBiomeSource().getBiomeAt(var1, Biome.PLAINS);
        }
    }

    public LayeredBiomeSource getBiomeSource() {
        return this.dimension.getBiomeSource();
    }

    protected abstract ChunkProvider getChunkCache();

    public void setPropertiesInitialized(LevelInfo var1) {
        this.levelProperties.setInitialized(true);
    }

    @Environment(EnvType.CLIENT)
    public void setDefaultSpawnClient() {
        this.setSpawnPos(new BlockPos(8, 64, 8));
    }

    public Block getBlockAt(BlockPos var1) {
        BlockPos var2 = new BlockPos(var1.getX(), 63, var1.getZ());

        while (!this.isAir(var2.up())) {
            var2 = var2.up();
        }

        return this.getBlockState(var2).getBlock();
    }

    private boolean isValidPos(BlockPos var1) {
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

    public boolean blockExists(BlockPos var1) {
        return this.isLoaded(var1, true);
    }

    public boolean isLoaded(BlockPos var1, boolean var2) {
        return !this.isValidPos(var1) ? false : this.isChunkLoaded(var1.getX() >> 4, var1.getZ() >> 4, var2);
    }

    public boolean isRegionLoaded(BlockPos var1, int var2) {
        return this.isRegionLoaded(var1, var2, true);
    }

    public boolean isRegionLoaded(BlockPos var1, int var2, boolean var3) {
        return this.isRegionLoaded(var1.getX() - var2, var1.getY() - var2, var1.getZ() - var2, var1.getX() + var2, var1.getY() + var2, var1.getZ() + var2, var3);
    }

    public boolean isRegionLoaded(BlockPos var1, BlockPos var2) {
        return this.isRegionLoaded(var1, var2, true);
    }

    public boolean isRegionLoaded(BlockPos var1, BlockPos var2, boolean var3) {
        return this.isRegionLoaded(var1.getX(), var1.getY(), var1.getZ(), var2.getX(), var2.getY(), var2.getZ(), var3);
    }

    public boolean isRegionLoaded(BlockBox var1) {
        return this.isRegionLoaded(var1, true);
    }

    public boolean isRegionLoaded(BlockBox var1, boolean var2) {
        return this.isRegionLoaded(var1.minX, var1.minY, var1.minZ, var1.maxX, var1.maxY, var1.maxZ, var2);
    }

    private boolean isRegionLoaded(int var1, int var2, int var3, int var4, int var5, int var6, boolean var7) {
        if (var5 >= 0 && var2 < 256) {
            var1 >>= 4;
            var3 >>= 4;
            var4 >>= 4;
            var6 >>= 4;

            for (int var8 = var1; var8 <= var4; var8++) {
                for (int var9 = var3; var9 <= var6; var9++) {
                    if (!this.isChunkLoaded(var8, var9, var7)) {
                        return false;
                    }
                }
            }

            return true;
        } else {
            return false;
        }
    }

    protected boolean isChunkLoaded(int var1, int var2, boolean var3) {
        return this.chunkProvider.chunkExists(var1, var2) && (var3 || !this.chunkProvider.getChunk(var1, var2).isEmpty());
    }

    public Chunk getChunk(BlockPos var1) {
        return this.getChunk(var1.getX() >> 4, var1.getZ() >> 4);
    }

    public Chunk getChunk(int var1, int var2) {
        return this.chunkProvider.getChunk(var1, var2);
    }

    public boolean setBlockState(BlockPos var1, BlockState var2, int var3) {
        if (!this.isValidPos(var1)) {
            return false;
        }

        if (!this.isClient && this.levelProperties.getGeneratorType() == LevelGeneratorType.DEBUG) {
            return false;
        }

        Chunk var4 = this.getChunk(var1);
        Block var5 = var2.getBlock();
        BlockState var6 = var4.getBlockState(var1, var2);
        if (var6 == null) {
            return false;
        }

        Block var7 = var6.getBlock();
        if (var5.getOpacity() != var7.getOpacity() || var5.getLightLevel() != var7.getLightLevel()) {
            this.profiler.push("checkLight");
            this.method_8568(var1);
            this.profiler.pop();
        }

        if ((var3 & 2) != 0 && (!this.isClient || (var3 & 4) == 0) && var4.isPopulated()) {
            this.onBlockUpdate(var1);
        }

        if (!this.isClient && (var3 & 1) != 0) {
            this.updateNeighbors(var1, var6.getBlock());
            if (var5.hasComparatorOutput()) {
                this.updateHorizontalAdjacent(var1, var5);
            }
        }

        return true;
    }

    public boolean setAir(BlockPos var1) {
        return this.setBlockState(var1, Blocks.AIR.getDefaultState(), 3);
    }

    public boolean removeBlock(BlockPos var1, boolean var2) {
        BlockState var3 = this.getBlockState(var1);
        Block var4 = var3.getBlock();
        if (var4.getMaterial() == Material.AIR) {
            return false;
        }

        this.syncGlobalEvent(2001, var1, Block.getByBlockState(var3));
        if (var2) {
            var4.dropAsItem(this, var1, var3, 0);
        }

        return this.setBlockState(var1, Blocks.AIR.getDefaultState(), 3);
    }

    public boolean setBlockState(BlockPos var1, BlockState var2) {
        return this.setBlockState(var1, var2, 3);
    }

    public void onBlockUpdate(BlockPos var1) {
        for (int var2 = 0; var2 < this.eventListeners.size(); var2++) {
            ((WorldEventListener)this.eventListeners.get(var2)).onBlockUpdate(var1);
        }
    }

    public void updateNeighbors(BlockPos var1, Block var2) {
        if (this.levelProperties.getGeneratorType() != LevelGeneratorType.DEBUG) {
            this.updateNeighborsAlways(var1, var2);
        }
    }

    public void method_3704(int var1, int var2, int var3, int var4) {
        if (var3 > var4) {
            int var5 = var4;
            var4 = var3;
            var3 = var5;
        }

        if (!this.dimension.hasNoSkylight()) {
            for (int var6 = var3; var6 <= var4; var6++) {
                this.calculateLightAtPos(LightType.SKY, new BlockPos(var1, var6, var2));
            }
        }

        this.onRenderRegionUpdate(var1, var3, var2, var1, var4, var2);
    }

    public void onRenderRegionUpdate(BlockPos var1, BlockPos var2) {
        this.onRenderRegionUpdate(var1.getX(), var1.getY(), var1.getZ(), var2.getX(), var2.getY(), var2.getZ());
    }

    public void onRenderRegionUpdate(int var1, int var2, int var3, int var4, int var5, int var6) {
        for (int var7 = 0; var7 < this.eventListeners.size(); var7++) {
            ((WorldEventListener)this.eventListeners.get(var7)).onRenderRegionUpdate(var1, var2, var3, var4, var5, var6);
        }
    }

    public void updateNeighborsAlways(BlockPos var1, Block var2) {
        this.neighbourUpdate(var1.west(), var2);
        this.neighbourUpdate(var1.east(), var2);
        this.neighbourUpdate(var1.down(), var2);
        this.neighbourUpdate(var1.up(), var2);
        this.neighbourUpdate(var1.north(), var2);
        this.neighbourUpdate(var1.south(), var2);
    }

    public void updateNeighborsExcept(BlockPos var1, Block var2, Direction var3) {
        if (var3 != Direction.WEST) {
            this.neighbourUpdate(var1.west(), var2);
        }

        if (var3 != Direction.EAST) {
            this.neighbourUpdate(var1.east(), var2);
        }

        if (var3 != Direction.DOWN) {
            this.neighbourUpdate(var1.down(), var2);
        }

        if (var3 != Direction.UP) {
            this.neighbourUpdate(var1.up(), var2);
        }

        if (var3 != Direction.NORTH) {
            this.neighbourUpdate(var1.north(), var2);
        }

        if (var3 != Direction.SOUTH) {
            this.neighbourUpdate(var1.south(), var2);
        }
    }

    public void neighbourUpdate(BlockPos var1, Block var2) {
        if (!this.isClient) {
            BlockState var3 = this.getBlockState(var1);

            try {
                var3.getBlock().neighborUpdate(this, var1, var3, var2);
            } catch (Throwable var7) {
                CrashReport var5 = CrashReport.create(var7, "Exception while updating neighbours");
                CrashReportSection var6 = var5.addElement("Block being updated");
                var6.add("Source block type", new class_4605(this, var2));
                CrashReportSection.addBlockInfo(var6, var1, var3);
                throw new CrashException(var5);
            }
        }
    }

    public boolean hasScheduledTick(BlockPos var1, Block var2) {
        return false;
    }

    public boolean hasDirectSunlight(BlockPos var1) {
        return this.getChunk(var1).hasDirectSunlight(var1);
    }

    public boolean receivesSunlight(BlockPos var1) {
        if (var1.getY() >= 63) {
            return this.hasDirectSunlight(var1);
        }

        BlockPos var2 = new BlockPos(var1.getX(), 63, var1.getZ());
        if (!this.hasDirectSunlight(var2)) {
            return false;
        }

        for (BlockPos var4 = var2.down(); var4.getY() > var1.getY(); var4 = var4.down()) {
            Block var3 = this.getBlockState(var4).getBlock();
            if (var3.getOpacity() > 0 && !var3.getMaterial().isFluid()) {
                return false;
            }
        }

        return true;
    }

    public int getLightLevel(BlockPos var1) {
        if (var1.getY() < 0) {
            return 0;
        }

        if (var1.getY() >= 256) {
            var1 = new BlockPos(var1.getX(), 255, var1.getZ());
        }

        return this.getChunk(var1).getLightLevel(var1, 0);
    }

    public int getLightLevelWithNeighbours(BlockPos var1) {
        return this.getLightLevel(var1, true);
    }

    public int getLightLevel(BlockPos var1, boolean var2) {
        if (var1.getX() < -30000000 || var1.getZ() < -30000000 || var1.getX() >= 30000000 || var1.getZ() >= 30000000) {
            return 15;
        }

        if (var2 && this.getBlockState(var1).getBlock().usesNeighbourLight()) {
            int var8 = this.getLightLevel(var1.up(), false);
            int var4 = this.getLightLevel(var1.east(), false);
            int var5 = this.getLightLevel(var1.west(), false);
            int var6 = this.getLightLevel(var1.south(), false);
            int var7 = this.getLightLevel(var1.north(), false);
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

            Chunk var3 = this.getChunk(var1);
            return var3.getLightLevel(var1, this.ambientDarkness);
        }
    }

    public BlockPos getHighestBlock(BlockPos var1) {
        int var2;
        if (var1.getX() >= -30000000 && var1.getZ() >= -30000000 && var1.getX() < 30000000 && var1.getZ() < 30000000) {
            if (this.isChunkLoaded(var1.getX() >> 4, var1.getZ() >> 4, true)) {
                var2 = this.getChunk(var1.getX() >> 4, var1.getZ() >> 4).getHighestBlockY(var1.getX() & 15, var1.getZ() & 15);
            } else {
                var2 = 0;
            }
        } else {
            var2 = 64;
        }

        return new BlockPos(var1.getX(), var2, var1.getZ());
    }

    public int getMinimumChunkHeightmap(int var1, int var2) {
        if (var1 >= -30000000 && var2 >= -30000000 && var1 < 30000000 && var2 < 30000000) {
            if (!this.isChunkLoaded(var1 >> 4, var2 >> 4, true)) {
                return 0;
            }

            Chunk var3 = this.getChunk(var1 >> 4, var2 >> 4);
            return var3.getMinimumHeightMap();
        } else {
            return 64;
        }
    }

    public int getLightAtPos(LightType var1, BlockPos var2) {
        if (var2.getY() < 0) {
            var2 = new BlockPos(var2.getX(), 0, var2.getZ());
        }

        if (!this.isValidPos(var2)) {
            return var1.defaultValue;
        }

        if (!this.blockExists(var2)) {
            return var1.defaultValue;
        }

        Chunk var3 = this.getChunk(var2);
        return var3.getLightAtPos(var1, var2);
    }

    @Environment(EnvType.CLIENT)
    public int getLuminance(LightType var1, BlockPos var2) {
        if (this.dimension.hasNoSkylight() && var1 == LightType.SKY) {
            return 0;
        }

        if (var2.getY() < 0) {
            var2 = new BlockPos(var2.getX(), 0, var2.getZ());
        }

        if (!this.isValidPos(var2)) {
            return var1.defaultValue;
        }

        if (!this.blockExists(var2)) {
            return var1.defaultValue;
        }

        if (this.getBlockState(var2).getBlock().usesNeighbourLight()) {
            int var8 = this.getLightAtPos(var1, var2.up());
            int var4 = this.getLightAtPos(var1, var2.east());
            int var5 = this.getLightAtPos(var1, var2.west());
            int var6 = this.getLightAtPos(var1, var2.south());
            int var7 = this.getLightAtPos(var1, var2.north());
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
            Chunk var3 = this.getChunk(var2);
            return var3.getLightAtPos(var1, var2);
        }
    }

    public void method_8491(LightType var1, BlockPos var2, int var3) {
        if (this.isValidPos(var2)) {
            if (this.blockExists(var2)) {
                Chunk var4 = this.getChunk(var2);
                var4.setLightAtPos(var1, var2, var3);
                this.onLightUpdate(var2);
            }
        }
    }

    public void onLightUpdate(BlockPos var1) {
        for (int var2 = 0; var2 < this.eventListeners.size(); var2++) {
            ((WorldEventListener)this.eventListeners.get(var2)).onLightUpdate(var1);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLight(BlockPos var1, int var2) {
        int var3 = this.getLuminance(LightType.SKY, var1);
        int var4 = this.getLuminance(LightType.BLOCK, var1);
        if (var4 < var2) {
            var4 = var2;
        }

        return var3 << 20 | var4 << 4;
    }

    public float getBrightness(BlockPos var1) {
        return this.dimension.getLightLevelToBrightness()[this.getLightLevelWithNeighbours(var1)];
    }

    @Override
    public BlockState getBlockState(BlockPos var1) {
        if (!this.isValidPos(var1)) {
            return Blocks.AIR.getDefaultState();
        }

        Chunk var2 = this.getChunk(var1);
        return var2.method_9154(var1);
    }

    public boolean isDay() {
        return this.ambientDarkness < 4;
    }

    public BlockHitResult rayTrace(Vec3d var1, Vec3d var2) {
        return this.rayTrace(var1, var2, false, false, false);
    }

    public BlockHitResult rayTrace(Vec3d var1, Vec3d var2, boolean var3) {
        return this.rayTrace(var1, var2, var3, false, false);
    }

    public BlockHitResult rayTrace(Vec3d var1, Vec3d var2, boolean var3, boolean var4, boolean var5) {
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
            BlockState var13 = this.getBlockState(var12);
            Block var14 = var13.getBlock();
            if ((!var4 || var14.getCollisionBox(this, var12, var13) != null) && var14.canCollide(var13, var3)) {
                BlockHitResult var15 = var14.rayTrace(this, var12, var1, var2);
                if (var15 != null) {
                    return var15;
                }
            }

            BlockHitResult var41 = null;
            int var42 = 200;

            while (var42-- >= 0) {
                if (Double.isNaN(var1.x) || Double.isNaN(var1.y) || Double.isNaN(var1.z)) {
                    return null;
                }

                if (var9 == var6 && var10 == var7 && var11 == var8) {
                    return var5 ? var41 : null;
                }

                boolean var43 = true;
                boolean var16 = true;
                boolean var17 = true;
                double var18 = 999.0;
                double var20 = 999.0;
                double var22 = 999.0;
                if (var6 > var9) {
                    var18 = var9 + 1.0;
                } else if (var6 < var9) {
                    var18 = var9 + 0.0;
                } else {
                    var43 = false;
                }

                if (var7 > var10) {
                    var20 = var10 + 1.0;
                } else if (var7 < var10) {
                    var20 = var10 + 0.0;
                } else {
                    var16 = false;
                }

                if (var8 > var11) {
                    var22 = var11 + 1.0;
                } else if (var8 < var11) {
                    var22 = var11 + 0.0;
                } else {
                    var17 = false;
                }

                double var24 = 999.0;
                double var26 = 999.0;
                double var28 = 999.0;
                double var30 = var2.x - var1.x;
                double var32 = var2.y - var1.y;
                double var34 = var2.z - var1.z;
                if (var43) {
                    var24 = (var18 - var1.x) / var30;
                }

                if (var16) {
                    var26 = (var20 - var1.y) / var32;
                }

                if (var17) {
                    var28 = (var22 - var1.z) / var34;
                }

                if (var24 == -0.0) {
                    var24 = -1.0E-4;
                }

                if (var26 == -0.0) {
                    var26 = -1.0E-4;
                }

                if (var28 == -0.0) {
                    var28 = -1.0E-4;
                }

                Direction var36;
                if (var24 < var26 && var24 < var28) {
                    var36 = var6 > var9 ? Direction.WEST : Direction.EAST;
                    var1 = new Vec3d(var18, var1.y + var32 * var24, var1.z + var34 * var24);
                } else if (var26 < var28) {
                    var36 = var7 > var10 ? Direction.DOWN : Direction.UP;
                    var1 = new Vec3d(var1.x + var30 * var26, var20, var1.z + var34 * var26);
                } else {
                    var36 = var8 > var11 ? Direction.NORTH : Direction.SOUTH;
                    var1 = new Vec3d(var1.x + var30 * var28, var1.y + var32 * var28, var22);
                }

                var9 = MathHelper.floor(var1.x) - (var36 == Direction.EAST ? 1 : 0);
                var10 = MathHelper.floor(var1.y) - (var36 == Direction.UP ? 1 : 0);
                var11 = MathHelper.floor(var1.z) - (var36 == Direction.SOUTH ? 1 : 0);
                var12 = new BlockPos(var9, var10, var11);
                BlockState var37 = this.getBlockState(var12);
                Block var38 = var37.getBlock();
                if (!var4 || var38.getCollisionBox(this, var12, var37) != null) {
                    if (var38.canCollide(var37, var3)) {
                        BlockHitResult var39 = var38.rayTrace(this, var12, var1, var2);
                        if (var39 != null) {
                            return var39;
                        }
                    } else {
                        var41 = new BlockHitResult(HitResultType.MISS, var1, var36, var12);
                    }
                }
            }

            return var5 ? var41 : null;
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

    public void playMusicDisc(BlockPos var1, String var2) {
        for (int var3 = 0; var3 < this.eventListeners.size(); var3++) {
            ((WorldEventListener)this.eventListeners.get(var3)).playMusicDisc(var2, var1);
        }
    }

    public void addParticle(ParticleType var1, double var2, double var4, double var6, double var8, double var10, double var12, int... var14) {
        this.addParticle(var1.getId(), var1.getAlwaysShow(), var2, var4, var6, var8, var10, var12, var14);
    }

    @Environment(EnvType.CLIENT)
    public void addParticle(ParticleType var1, boolean var2, double var3, double var5, double var7, double var9, double var11, double var13, int... var15) {
        this.addParticle(var1.getId(), var1.getAlwaysShow() | var2, var3, var5, var7, var9, var11, var13, var15);
    }

    private void addParticle(int var1, boolean var2, double var3, double var5, double var7, double var9, double var11, double var13, int... var15) {
        for (int var16 = 0; var16 < this.eventListeners.size(); var16++) {
            ((WorldEventListener)this.eventListeners.get(var16)).addParticle(var1, var2, var3, var5, var7, var9, var11, var13, var15);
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

        if (!var4 && !this.isChunkLoaded(var2, var3, true)) {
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
            this.onEntityRemoved(var1);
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
        if (var1.updateNeeded && this.isChunkLoaded(var2, var3, true)) {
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
        ArrayList var3 = Lists.newArrayList();
        int var4 = MathHelper.floor(var2.minX);
        int var5 = MathHelper.floor(var2.maxX + 1.0);
        int var6 = MathHelper.floor(var2.minY);
        int var7 = MathHelper.floor(var2.maxY + 1.0);
        int var8 = MathHelper.floor(var2.minZ);
        int var9 = MathHelper.floor(var2.maxZ + 1.0);
        WorldBorder var10 = this.getWorldBorder();
        boolean var11 = var1.isOutsideWorldBorder();
        boolean var12 = this.isInsideWorld(var10, var1);
        BlockState var13 = Blocks.STONE.getDefaultState();
        class_2553 var14 = new class_2553();

        for (int var15 = var4; var15 < var5; var15++) {
            for (int var16 = var8; var16 < var9; var16++) {
                if (this.blockExists(var14.method_10512(var15, 64, var16))) {
                    for (int var17 = var6 - 1; var17 < var7; var17++) {
                        var14.method_10512(var15, var17, var16);
                        if (var11 && var12) {
                            var1.setOutsideWorldBorder(false);
                        } else if (!var11 && !var12) {
                            var1.setOutsideWorldBorder(true);
                        }

                        BlockState var18 = var13;
                        if (var10.contains(var14) || !var12) {
                            var18 = this.getBlockState(var14);
                        }

                        var18.getBlock().appendCollisionBoxes(this, var14, var18, var2, var3, var1);
                    }
                }
            }
        }

        double var20 = 0.25;
        List var21 = this.getEntitiesIn(var1, var2.expand(var20, var20, var20));

        for (int var22 = 0; var22 < var21.size(); var22++) {
            if (var1.rider != var21 && var1.vehicle != var21) {
                Box var19 = ((Entity)var21.get(var22)).getBox();
                if (var19 != null && var19.intersects(var2)) {
                    var3.add(var19);
                }

                var19 = var1.getHardCollisionBox((Entity)var21.get(var22));
                if (var19 != null && var19.intersects(var2)) {
                    var3.add(var19);
                }
            }
        }

        return var3;
    }

    public boolean isInsideWorld(WorldBorder var1, Entity var2) {
        double var3 = var1.getBoundWest();
        double var5 = var1.getBoundNorth();
        double var7 = var1.getBoundEast();
        double var9 = var1.getBoundSouth();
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

    public List method_3608(Box var1) {
        ArrayList var2 = Lists.newArrayList();
        int var3 = MathHelper.floor(var1.minX);
        int var4 = MathHelper.floor(var1.maxX + 1.0);
        int var5 = MathHelper.floor(var1.minY);
        int var6 = MathHelper.floor(var1.maxY + 1.0);
        int var7 = MathHelper.floor(var1.minZ);
        int var8 = MathHelper.floor(var1.maxZ + 1.0);
        class_2553 var9 = new class_2553();

        for (int var10 = var3; var10 < var4; var10++) {
            for (int var11 = var7; var11 < var8; var11++) {
                if (this.blockExists(var9.method_10512(var10, 64, var11))) {
                    for (int var12 = var5 - 1; var12 < var6; var12++) {
                        var9.method_10512(var10, var12, var11);
                        BlockState var13;
                        if (var10 >= -30000000 && var10 < 30000000 && var11 >= -30000000 && var11 < 30000000) {
                            var13 = this.getBlockState(var9);
                        } else {
                            var13 = Blocks.BEDROCK.getDefaultState();
                        }

                        var13.getBlock().appendCollisionBoxes(this, var9, var13, var1, var2, null);
                    }
                }
            }
        }

        return var2;
    }

    public int method_3597(float var1) {
        float var2 = this.getSkyAngle(var1);
        float var3 = 1.0F - (MathHelper.cos(var2 * (float) Math.PI * 2.0F) * 2.0F + 0.5F);
        var3 = MathHelper.clamp(var3, 0.0F, 1.0F);
        var3 = 1.0F - var3;
        var3 = (float)(var3 * (1.0 - this.getRainGradient(var1) * 5.0F / 16.0));
        var3 = (float)(var3 * (1.0 - this.getThunderGradient(var1) * 5.0F / 16.0));
        var3 = 1.0F - var3;
        return (int)(var3 * 11.0F);
    }

    @Environment(EnvType.CLIENT)
    public float method_3649(float var1) {
        float var2 = this.getSkyAngle(var1);
        float var3 = 1.0F - (MathHelper.cos(var2 * (float) Math.PI * 2.0F) * 2.0F + 0.2F);
        var3 = MathHelper.clamp(var3, 0.0F, 1.0F);
        var3 = 1.0F - var3;
        var3 = (float)(var3 * (1.0 - this.getRainGradient(var1) * 5.0F / 16.0));
        var3 = (float)(var3 * (1.0 - this.getThunderGradient(var1) * 5.0F / 16.0));
        return var3 * 0.8F + 0.2F;
    }

    @Environment(EnvType.CLIENT)
    public Vec3d method_3631(Entity var1, float var2) {
        float var3 = this.getSkyAngle(var2);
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
        float var15 = this.getRainGradient(var2);
        if (var15 > 0.0F) {
            float var16 = (var12 * 0.3F + var13 * 0.59F + var14 * 0.11F) * 0.6F;
            float var17 = 1.0F - var15 * 0.75F;
            var12 = var12 * var17 + var16 * (1.0F - var17);
            var13 = var13 * var17 + var16 * (1.0F - var17);
            var14 = var14 * var17 + var16 * (1.0F - var17);
        }

        float var23 = this.getThunderGradient(var2);
        if (var23 > 0.0F) {
            float var24 = (var12 * 0.3F + var13 * 0.59F + var14 * 0.11F) * 0.2F;
            float var18 = 1.0F - var23 * 0.75F;
            var12 = var12 * var18 + var24 * (1.0F - var18);
            var13 = var13 * var18 + var24 * (1.0F - var18);
            var14 = var14 * var18 + var24 * (1.0F - var18);
        }

        if (this.field_4553 > 0) {
            float var25 = this.field_4553 - var2;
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

    public float getSkyAngle(float var1) {
        return this.dimension.getSkyAngle(this.levelProperties.getTimeOfDay(), var1);
    }

    public float getMoonSize() {
        return Dimension.MOON_PHASE_TO_SIZE[this.dimension.getMoonPhase(this.levelProperties.getTimeOfDay())];
    }

    @Environment(EnvType.CLIENT)
    public int getMoonPhase() {
        return this.dimension.getMoonPhase(this.levelProperties.getTimeOfDay());
    }

    public float getSkyAngleRadians(float var1) {
        float var2 = this.getSkyAngle(var1);
        return var2 * (float) Math.PI * 2.0F;
    }

    public BlockPos method_8562(BlockPos var1) {
        return this.getChunk(var1).method_9156(var1);
    }

    @Environment(EnvType.CLIENT)
    public Vec3d getCloudColor(float var1) {
        float var2 = this.getSkyAngle(var1);
        float var3 = MathHelper.cos(var2 * (float) Math.PI * 2.0F) * 2.0F + 0.5F;
        var3 = MathHelper.clamp(var3, 0.0F, 1.0F);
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
        float var15 = this.getThunderGradient(var1);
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
        float var2 = this.getSkyAngle(var1);
        return this.dimension.getFogColor(var2, var1);
    }

    public BlockPos getTopPosition(BlockPos var1) {
        Chunk var2 = this.getChunk(var1);
        BlockPos var3 = new BlockPos(var1.getX(), var2.getHighestNonEmptySectionYOffset() + 16, var1.getZ());

        while (var3.getY() >= 0) {
            BlockPos var4 = var3.down();
            Material var5 = var2.getBlockAtPos(var4).getMaterial();
            if (var5.blocksMovement() && var5 != Material.FOLIAGE) {
                break;
            }

            var3 = var4;
        }

        return var3;
    }

    public void createAndScheduleBlockTick(BlockPos var1, Block var2, int var3) {
    }

    @Environment(EnvType.CLIENT)
    public float method_3707(float var1) {
        float var2 = this.getSkyAngle(var1);
        float var3 = 1.0F - (MathHelper.cos(var2 * (float) Math.PI * 2.0F) * 2.0F + 0.25F);
        var3 = MathHelper.clamp(var3, 0.0F, 1.0F);
        return var3 * var3 * 0.5F;
    }

    public void createAndScheduleBlockTick(BlockPos var1, Block var2, int var3, int var4) {
    }

    public void scheduleTick(BlockPos var1, Block var2, int var3, int var4) {
    }

    public void tickEntities() {
        this.profiler.push("entities");
        this.profiler.push("global");

        for (int var1 = 0; var1 < this.entities.size(); var1++) {
            Entity var2 = (Entity)this.entities.get(var1);

            try {
                var2.ticksAlive++;
                var2.tick();
            } catch (Throwable var9) {
                CrashReport var4 = CrashReport.create(var9, "Ticking entity");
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

        for (int var10 = 0; var10 < this.unloadedEntities.size(); var10++) {
            Entity var14 = (Entity)this.unloadedEntities.get(var10);
            int var3 = var14.chunkX;
            int var21 = var14.chunkZ;
            if (var14.updateNeeded && this.isChunkLoaded(var3, var21, true)) {
                this.getChunk(var3, var21).removeEntity(var14);
            }
        }

        for (int var11 = 0; var11 < this.unloadedEntities.size(); var11++) {
            this.onEntityRemoved((Entity)this.unloadedEntities.get(var11));
        }

        this.unloadedEntities.clear();
        this.profiler.swap("regular");

        for (int var12 = 0; var12 < this.loadedEntities.size(); var12++) {
            Entity var15 = (Entity)this.loadedEntities.get(var12);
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
                    this.checkChunk(var15);
                } catch (Throwable var8) {
                    CrashReport var22 = CrashReport.create(var8, "Ticking entity");
                    CrashReportSection var24 = var22.addElement("Entity being ticked");
                    var15.populateCrashReport(var24);
                    throw new CrashException(var22);
                }
            }

            this.profiler.pop();
            this.profiler.push("remove");
            if (var15.removed) {
                int var18 = var15.chunkX;
                int var23 = var15.chunkZ;
                if (var15.updateNeeded && this.isChunkLoaded(var18, var23, true)) {
                    this.getChunk(var18, var23).removeEntity(var15);
                }

                this.loadedEntities.remove(var12--);
                this.onEntityRemoved(var15);
            }

            this.profiler.pop();
        }

        this.profiler.swap("blockEntities");
        this.iteratingTickingBlockEntities = true;
        Iterator var13 = this.tickingBlockEntities.iterator();

        while (var13.hasNext()) {
            BlockEntity var16 = (BlockEntity)var13.next();
            if (!var16.isRemoved() && var16.hasWorld()) {
                BlockPos var19 = var16.getPos();
                if (this.blockExists(var19) && this.border.contains(var19)) {
                    try {
                        ((Tickable)var16).tick();
                    } catch (Throwable var7) {
                        CrashReport var25 = CrashReport.create(var7, "Ticking block entity");
                        CrashReportSection var6 = var25.addElement("Block entity being ticked");
                        var16.populateCrashReport(var6);
                        throw new CrashException(var25);
                    }
                }
            }

            if (var16.isRemoved()) {
                var13.remove();
                this.blockEntities.remove(var16);
                if (this.blockExists(var16.getPos())) {
                    this.getChunk(var16.getPos()).method_9150(var16.getPos());
                }
            }
        }

        this.iteratingTickingBlockEntities = false;
        if (!this.unloadedBlockEntities.isEmpty()) {
            this.tickingBlockEntities.removeAll(this.unloadedBlockEntities);
            this.blockEntities.removeAll(this.unloadedBlockEntities);
            this.unloadedBlockEntities.clear();
        }

        this.profiler.swap("pendingBlockEntities");
        if (!this.pendingBlockEntities.isEmpty()) {
            for (int var17 = 0; var17 < this.pendingBlockEntities.size(); var17++) {
                BlockEntity var20 = (BlockEntity)this.pendingBlockEntities.get(var17);
                if (!var20.isRemoved()) {
                    if (!this.blockEntities.contains(var20)) {
                        this.addBlockEntity(var20);
                    }

                    if (this.blockExists(var20.getPos())) {
                        this.getChunk(var20.getPos()).method_9136(var20.getPos(), var20);
                    }

                    this.onBlockUpdate(var20.getPos());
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

    public void addBlockEntities(Collection var1) {
        if (this.iteratingTickingBlockEntities) {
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

    public void checkChunk(Entity var1) {
        this.checkChunk(var1, true);
    }

    public void checkChunk(Entity var1, boolean var2) {
        int var3 = MathHelper.floor(var1.x);
        int var4 = MathHelper.floor(var1.z);
        byte var5 = 32;
        if (!var2 || this.isRegionLoaded(var3 - var5, 0, var4 - var5, var3 + var5, 0, var4 + var5, true)) {
            var1.prevTickX = var1.x;
            var1.prevTickY = var1.y;
            var1.prevTickZ = var1.z;
            var1.prevYaw = var1.yaw;
            var1.prevPitch = var1.pitch;
            if (var2 && var1.updateNeeded) {
                var1.ticksAlive++;
                if (var1.vehicle != null) {
                    var1.tickRiding();
                } else {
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
                if (var1.updateNeeded && this.isChunkLoaded(var1.chunkX, var1.chunkZ, true)) {
                    this.getChunk(var1.chunkX, var1.chunkZ).removeEntity(var1, var1.chunkY);
                }

                if (this.isChunkLoaded(var6, var8, true)) {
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
            if (!var5.removed && var5.inanimate && var5 != var2 && (var2 == null || var2.vehicle != var5 && var2.rider != var5)) {
                return false;
            }
        }

        return true;
    }

    public boolean isBoxNotEmpty(Box var1) {
        int var2 = MathHelper.floor(var1.minX);
        int var3 = MathHelper.floor(var1.maxX);
        int var4 = MathHelper.floor(var1.minY);
        int var5 = MathHelper.floor(var1.maxY);
        int var6 = MathHelper.floor(var1.minZ);
        int var7 = MathHelper.floor(var1.maxZ);
        class_2553 var8 = new class_2553();

        for (int var9 = var2; var9 <= var3; var9++) {
            for (int var10 = var4; var10 <= var5; var10++) {
                for (int var11 = var6; var11 <= var7; var11++) {
                    Block var12 = this.getBlockState(var8.method_10512(var9, var10, var11)).getBlock();
                    if (var12.getMaterial() != Material.AIR) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public boolean containsFluid(Box var1) {
        int var2 = MathHelper.floor(var1.minX);
        int var3 = MathHelper.floor(var1.maxX);
        int var4 = MathHelper.floor(var1.minY);
        int var5 = MathHelper.floor(var1.maxY);
        int var6 = MathHelper.floor(var1.minZ);
        int var7 = MathHelper.floor(var1.maxZ);
        class_2553 var8 = new class_2553();

        for (int var9 = var2; var9 <= var3; var9++) {
            for (int var10 = var4; var10 <= var5; var10++) {
                for (int var11 = var6; var11 <= var7; var11++) {
                    Block var12 = this.getBlockState(var8.method_10512(var9, var10, var11)).getBlock();
                    if (var12.getMaterial().isFluid()) {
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
        if (this.isRegionLoaded(var2, var4, var6, var3, var5, var7, true)) {
            class_2553 var8 = new class_2553();

            for (int var9 = var2; var9 < var3; var9++) {
                for (int var10 = var4; var10 < var5; var10++) {
                    for (int var11 = var6; var11 < var7; var11++) {
                        Block var12 = this.getBlockState(var8.method_10512(var9, var10, var11)).getBlock();
                        if (var12 == Blocks.FIRE || var12 == Blocks.FLOWING_LAVA || var12 == Blocks.LAVA) {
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
        if (!this.isRegionLoaded(var4, var6, var8, var5, var7, var9, true)) {
            return false;
        }

        boolean var10 = false;
        Vec3d var11 = new Vec3d(0.0, 0.0, 0.0);
        class_2553 var12 = new class_2553();

        for (int var13 = var4; var13 < var5; var13++) {
            for (int var14 = var6; var14 < var7; var14++) {
                for (int var15 = var8; var15 < var9; var15++) {
                    var12.method_10512(var13, var14, var15);
                    BlockState var16 = this.getBlockState(var12);
                    Block var17 = var16.getBlock();
                    if (var17.getMaterial() == var2) {
                        double var18 = var14 + 1 - AbstractFluidBlock.getHeightPercent((Integer)var16.get(AbstractFluidBlock.LEVEL));
                        if (var7 >= var18) {
                            var10 = true;
                            var11 = var17.onEntityCollision(this, var12, var3, var11);
                        }
                    }
                }
            }
        }

        if (var11.length() > 0.0 && var3.canFly()) {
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
        class_2553 var9 = new class_2553();

        for (int var10 = var3; var10 < var4; var10++) {
            for (int var11 = var5; var11 < var6; var11++) {
                for (int var12 = var7; var12 < var8; var12++) {
                    if (this.getBlockState(var9.method_10512(var10, var11, var12)).getBlock().getMaterial() == var2) {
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
        class_2553 var9 = new class_2553();

        for (int var10 = var3; var10 < var4; var10++) {
            for (int var11 = var5; var11 < var6; var11++) {
                for (int var12 = var7; var12 < var8; var12++) {
                    BlockState var13 = this.getBlockState(var9.method_10512(var10, var11, var12));
                    Block var14 = var13.getBlock();
                    if (var14.getMaterial() == var2) {
                        int var15 = (Integer)var13.get(AbstractFluidBlock.LEVEL);
                        double var16 = var11 + 1;
                        if (var15 < 8) {
                            var16 = var11 + 1 - var15 / 8.0;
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

    public Explosion createExplosion(Entity var1, double var2, double var4, double var6, float var8, boolean var9) {
        return this.createExplosion(var1, var2, var4, var6, var8, false, var9);
    }

    public Explosion createExplosion(Entity var1, double var2, double var4, double var6, float var8, boolean var9, boolean var10) {
        Explosion var11 = new Explosion(this, var1, var2, var4, var6, var8, var9, var10);
        var11.collectBlocksAndDamageEntities();
        var11.affectWorld(true);
        return var11;
    }

    public float method_3612(Vec3d var1, Box var2) {
        double var3 = 1.0 / ((var2.maxX - var2.minX) * 2.0 + 1.0);
        double var5 = 1.0 / ((var2.maxY - var2.minY) * 2.0 + 1.0);
        double var7 = 1.0 / ((var2.maxZ - var2.minZ) * 2.0 + 1.0);
        double var9 = (1.0 - Math.floor(1.0 / var3) * var3) / 2.0;
        double var11 = (1.0 - Math.floor(1.0 / var7) * var7) / 2.0;
        if (!(var3 < 0.0) && !(var5 < 0.0) && !(var7 < 0.0)) {
            int var13 = 0;
            int var14 = 0;

            for (float var15 = 0.0F; var15 <= 1.0F; var15 = (float)(var15 + var3)) {
                for (float var16 = 0.0F; var16 <= 1.0F; var16 = (float)(var16 + var5)) {
                    for (float var17 = 0.0F; var17 <= 1.0F; var17 = (float)(var17 + var7)) {
                        double var18 = var2.minX + (var2.maxX - var2.minX) * var15;
                        double var20 = var2.minY + (var2.maxY - var2.minY) * var16;
                        double var22 = var2.minZ + (var2.maxZ - var2.minZ) * var17;
                        if (this.rayTrace(new Vec3d(var18 + var9, var20, var22 + var11), var1) == null) {
                            var13++;
                        }

                        var14++;
                    }
                }
            }

            return (float)var13 / var14;
        } else {
            return 0.0F;
        }
    }

    public boolean extinguishFire(PlayerEntity var1, BlockPos var2, Direction var3) {
        var2 = var2.offset(var3);
        if (this.getBlockState(var2).getBlock() == Blocks.FIRE) {
            this.syncWorldEvent(var1, 1004, var2, 0);
            this.setAir(var2);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public BlockEntity getBlockEntity(BlockPos var1) {
        if (!this.isValidPos(var1)) {
            return null;
        }

        BlockEntity var2 = null;
        if (this.iteratingTickingBlockEntities) {
            for (int var3 = 0; var3 < this.pendingBlockEntities.size(); var3++) {
                BlockEntity var4 = (BlockEntity)this.pendingBlockEntities.get(var3);
                if (!var4.isRemoved() && var4.getPos().equals(var1)) {
                    var2 = var4;
                    break;
                }
            }
        }

        if (var2 == null) {
            var2 = this.getChunk(var1).method_9138(var1, class_2251.IMMEDIATE);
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
    public String addDetailsToCrashReport() {
        return "All: " + this.loadedEntities.size();
    }

    @Environment(EnvType.CLIENT)
    public String getDebugString() {
        return this.chunkProvider.getChunkProviderName();
    }

    public void setBlockEntity(BlockPos var1, BlockEntity var2) {
        if (var2 != null && !var2.isRemoved()) {
            if (this.iteratingTickingBlockEntities) {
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
                this.getChunk(var1).method_9136(var1, var2);
            }
        }
    }

    public void removeBlockEntity(BlockPos var1) {
        BlockEntity var2 = this.getBlockEntity(var1);
        if (var2 != null && this.iteratingTickingBlockEntities) {
            var2.markRemoved();
            this.pendingBlockEntities.remove(var2);
        } else {
            if (var2 != null) {
                this.pendingBlockEntities.remove(var2);
                this.blockEntities.remove(var2);
                this.tickingBlockEntities.remove(var2);
            }

            this.getChunk(var1).method_9150(var1);
        }
    }

    public void queueBlockEntity(BlockEntity var1) {
        this.unloadedBlockEntities.add(var1);
    }

    public boolean method_8565(BlockPos var1) {
        BlockState var2 = this.getBlockState(var1);
        Box var3 = var2.getBlock().getCollisionBox(this, var1, var2);
        return var3 != null && var3.getAverage() >= 1.0;
    }

    public static boolean isOpaque(BlockView var0, BlockPos var1) {
        BlockState var2 = var0.getBlockState(var1);
        Block var3 = var2.getBlock();
        if (var3.getMaterial().isOpaque() && var3.renderAsNormalBlock()) {
            return true;
        } else if (var3 instanceof StairsBlock) {
            return var2.get(StairsBlock.HALF) == class_2214.TOP;
        } else if (var3 instanceof SlabBlock) {
            return var2.get(SlabBlock.HALF) == class_2192.TOP;
        } else if (var3 instanceof HopperBlock) {
            return true;
        } else {
            return var3 instanceof SnowLayerBlock ? (Integer)var2.get(SnowLayerBlock.LAYERS) == 7 : false;
        }
    }

    public boolean renderAsNormalBlock(BlockPos var1, boolean var2) {
        if (!this.isValidPos(var1)) {
            return var2;
        }

        Chunk var3 = this.chunkProvider.getChunk(var1);
        if (var3.isEmpty()) {
            return var2;
        }

        Block var4 = this.getBlockState(var1).getBlock();
        return var4.getMaterial().isOpaque() && var4.renderAsNormalBlock();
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

    protected void initWeatherGradients() {
        if (this.levelProperties.isRaining()) {
            this.rainGradient = 1.0F;
            if (this.levelProperties.isThundering()) {
                this.thunderGradient = 1.0F;
            }
        }
    }

    protected void tickWeather() {
        if (!this.dimension.hasNoSkylight()) {
            if (!this.isClient) {
                int var1 = this.levelProperties.getClearWeatherTime();
                if (var1 > 0) {
                    this.levelProperties.setClearWeatherTime(--var1);
                    this.levelProperties.setThunderTime(this.levelProperties.isThundering() ? 1 : 2);
                    this.levelProperties.setRainTime(this.levelProperties.isRaining() ? 1 : 2);
                }

                int var2 = this.levelProperties.getThunderTime();
                if (var2 <= 0) {
                    if (this.levelProperties.isThundering()) {
                        this.levelProperties.setThunderTime(this.random.nextInt(12000) + 3600);
                    } else {
                        this.levelProperties.setThunderTime(this.random.nextInt(168000) + 12000);
                    }
                } else {
                    this.levelProperties.setThunderTime(--var2);
                    if (var2 <= 0) {
                        this.levelProperties.setThundering(!this.levelProperties.isThundering());
                    }
                }

                this.thunderGradientPrev = this.thunderGradient;
                if (this.levelProperties.isThundering()) {
                    this.thunderGradient = (float)(this.thunderGradient + 0.01);
                } else {
                    this.thunderGradient = (float)(this.thunderGradient - 0.01);
                }

                this.thunderGradient = MathHelper.clamp(this.thunderGradient, 0.0F, 1.0F);
                int var3 = this.levelProperties.getRainTime();
                if (var3 <= 0) {
                    if (this.levelProperties.isRaining()) {
                        this.levelProperties.setRainTime(this.random.nextInt(12000) + 12000);
                    } else {
                        this.levelProperties.setRainTime(this.random.nextInt(168000) + 12000);
                    }
                } else {
                    this.levelProperties.setRainTime(--var3);
                    if (var3 <= 0) {
                        this.levelProperties.setRaining(!this.levelProperties.isRaining());
                    }
                }

                this.rainGradientPrev = this.rainGradient;
                if (this.levelProperties.isRaining()) {
                    this.rainGradient = (float)(this.rainGradient + 0.01);
                } else {
                    this.rainGradient = (float)(this.rainGradient - 0.01);
                }

                this.rainGradient = MathHelper.clamp(this.rainGradient, 0.0F, 1.0F);
            }
        }
    }

    protected void updateLighting() {
        this.field_4530.clear();
        this.profiler.push("buildList");

        for (int var1 = 0; var1 < this.playerEntities.size(); var1++) {
            PlayerEntity var2 = (PlayerEntity)this.playerEntities.get(var1);
            int var3 = MathHelper.floor(var2.x / 16.0);
            int var4 = MathHelper.floor(var2.z / 16.0);
            int var5 = this.getNextMapId();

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
            this.method_8568(new BlockPos(var10, var11, var12));
        }

        this.profiler.pop();
    }

    protected abstract int getNextMapId();

    protected void method_3605(int var1, int var2, Chunk var3) {
        this.profiler.swap("moodSound");
        if (this.field_4534 == 0 && !this.isClient) {
            this.lcgBlockSeed = this.lcgBlockSeed * 3 + 1013904223;
            int var4 = this.lcgBlockSeed >> 2;
            int var5 = var4 & 15;
            int var6 = var4 >> 8 & 15;
            int var7 = var4 >> 16 & 0xFF;
            BlockPos var8 = new BlockPos(var5, var7, var6);
            Block var9 = var3.getBlockAtPos(var8);
            var5 += var1;
            var6 += var2;
            if (var9.getMaterial() == Material.AIR && this.getLightLevel(var8) <= this.random.nextInt(8) && this.getLightAtPos(LightType.SKY, var8) <= 0) {
                PlayerEntity var10 = this.getClosestPlayer(var5 + 0.5, var7 + 0.5, var6 + 0.5, 8.0);
                if (var10 != null && var10.squaredDistanceTo(var5 + 0.5, var7 + 0.5, var6 + 0.5) > 4.0) {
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

    public void scheduleTick(Block var1, BlockPos var2, Random var3) {
        this.immediateUpdates = true;
        var1.onScheduledTick(this, var2, this.getBlockState(var2), var3);
        this.immediateUpdates = false;
    }

    public boolean canWaterFreezeAt(BlockPos var1) {
        return this.canWaterFreezeAt(var1, false);
    }

    public boolean canWaterNotFreezeAt(BlockPos var1) {
        return this.canWaterFreezeAt(var1, true);
    }

    public boolean canWaterFreezeAt(BlockPos var1, boolean var2) {
        Biome var3 = this.getBiome(var1);
        float var4 = var3.getTemperature(var1);
        if (var4 > 0.15F) {
            return false;
        }

        if (var1.getY() >= 0 && var1.getY() < 256 && this.getLightAtPos(LightType.BLOCK, var1) < 10) {
            BlockState var5 = this.getBlockState(var1);
            Block var6 = var5.getBlock();
            if ((var6 == Blocks.WATER || var6 == Blocks.FLOWING_WATER) && (Integer)var5.get(AbstractFluidBlock.LEVEL) == 0) {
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

    public boolean method_8552(BlockPos var1, boolean var2) {
        Biome var3 = this.getBiome(var1);
        float var4 = var3.getTemperature(var1);
        if (var4 > 0.15F) {
            return false;
        }

        if (!var2) {
            return true;
        }

        if (var1.getY() >= 0 && var1.getY() < 256 && this.getLightAtPos(LightType.BLOCK, var1) < 10) {
            Block var5 = this.getBlockState(var1).getBlock();
            if (var5.getMaterial() == Material.AIR && Blocks.SNOW_LAYER.canBePlacedAtPos(this, var1)) {
                return true;
            }
        }

        return false;
    }

    public boolean method_8568(BlockPos var1) {
        boolean var2 = false;
        if (!this.dimension.hasNoSkylight()) {
            var2 |= this.calculateLightAtPos(LightType.SKY, var1);
        }

        return var2 | this.calculateLightAtPos(LightType.BLOCK, var1);
    }

    private int getLightAtPos(BlockPos var1, LightType var2) {
        if (var2 == LightType.SKY && this.hasDirectSunlight(var1)) {
            return 15;
        }

        Block var3 = this.getBlockState(var1).getBlock();
        int var4 = var2 == LightType.SKY ? 0 : var3.getLightLevel();
        int var5 = var3.getOpacity();
        if (var5 >= 15 && var3.getLightLevel() > 0) {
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
            int var11 = this.getLightAtPos(var2, var10) - var5;
            if (var11 > var4) {
                var4 = var11;
            }

            if (var4 >= 14) {
                return var4;
            }
        }

        return var4;
    }

    public boolean calculateLightAtPos(LightType var1, BlockPos var2) {
        if (!this.isRegionLoaded(var2, 17, false)) {
            return false;
        }

        int var3 = 0;
        int var4 = 0;
        this.profiler.push("getBrightness");
        int var5 = this.getLightAtPos(var1, var2);
        int var6 = this.getLightAtPos(var2, var1);
        int var7 = var2.getX();
        int var8 = var2.getY();
        int var9 = var2.getZ();
        if (var6 > var5) {
            this.updateLightBlocks[var4++] = 133152;
        } else if (var6 < var5) {
            this.updateLightBlocks[var4++] = 133152 | var5 << 18;

            while (var3 < var4) {
                int var10 = this.updateLightBlocks[var3++];
                int var11 = (var10 & 63) - 32 + var7;
                int var12 = (var10 >> 6 & 63) - 32 + var8;
                int var13 = (var10 >> 12 & 63) - 32 + var9;
                int var14 = var10 >> 18 & 15;
                BlockPos var15 = new BlockPos(var11, var12, var13);
                int var16 = this.getLightAtPos(var1, var15);
                if (var16 == var14) {
                    this.method_8491(var1, var15, 0);
                    if (var14 > 0) {
                        int var17 = MathHelper.abs(var11 - var7);
                        int var18 = MathHelper.abs(var12 - var8);
                        int var19 = MathHelper.abs(var13 - var9);
                        if (var17 + var18 + var19 < 17) {
                            class_2553 var20 = new class_2553();

                            for (Direction var24 : Direction.values()) {
                                int var25 = var11 + var24.getOffsetX();
                                int var26 = var12 + var24.getOffsetY();
                                int var27 = var13 + var24.getOffsetZ();
                                var20.method_10512(var25, var26, var27);
                                int var28 = Math.max(1, this.getBlockState(var20).getBlock().getOpacity());
                                var16 = this.getLightAtPos(var1, var20);
                                if (var16 == var14 - var28 && var4 < this.updateLightBlocks.length) {
                                    this.updateLightBlocks[var4++] = var25 - var7 + 32 | var26 - var8 + 32 << 6 | var27 - var9 + 32 << 12 | var14 - var28 << 18;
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
            int var29 = this.updateLightBlocks[var3++];
            int var30 = (var29 & 63) - 32 + var7;
            int var31 = (var29 >> 6 & 63) - 32 + var8;
            int var32 = (var29 >> 12 & 63) - 32 + var9;
            BlockPos var33 = new BlockPos(var30, var31, var32);
            int var34 = this.getLightAtPos(var1, var33);
            int var36 = this.getLightAtPos(var33, var1);
            if (var36 != var34) {
                this.method_8491(var1, var33, var36);
                if (var36 > var34) {
                    int var37 = Math.abs(var30 - var7);
                    int var38 = Math.abs(var31 - var8);
                    int var39 = Math.abs(var32 - var9);
                    boolean var40 = var4 < this.updateLightBlocks.length - 6;
                    if (var37 + var38 + var39 < 17 && var40) {
                        if (this.getLightAtPos(var1, var33.west()) < var36) {
                            this.updateLightBlocks[var4++] = var30 - 1 - var7 + 32 + (var31 - var8 + 32 << 6) + (var32 - var9 + 32 << 12);
                        }

                        if (this.getLightAtPos(var1, var33.east()) < var36) {
                            this.updateLightBlocks[var4++] = var30 + 1 - var7 + 32 + (var31 - var8 + 32 << 6) + (var32 - var9 + 32 << 12);
                        }

                        if (this.getLightAtPos(var1, var33.down()) < var36) {
                            this.updateLightBlocks[var4++] = var30 - var7 + 32 + (var31 - 1 - var8 + 32 << 6) + (var32 - var9 + 32 << 12);
                        }

                        if (this.getLightAtPos(var1, var33.up()) < var36) {
                            this.updateLightBlocks[var4++] = var30 - var7 + 32 + (var31 + 1 - var8 + 32 << 6) + (var32 - var9 + 32 << 12);
                        }

                        if (this.getLightAtPos(var1, var33.north()) < var36) {
                            this.updateLightBlocks[var4++] = var30 - var7 + 32 + (var31 - var8 + 32 << 6) + (var32 - 1 - var9 + 32 << 12);
                        }

                        if (this.getLightAtPos(var1, var33.south()) < var36) {
                            this.updateLightBlocks[var4++] = var30 - var7 + 32 + (var31 - var8 + 32 << 6) + (var32 + 1 - var9 + 32 << 12);
                        }
                    }
                }
            }
        }

        this.profiler.pop();
        return true;
    }

    public boolean method_3644(boolean var1) {
        return false;
    }

    public List getScheduledTicks(Chunk var1, boolean var2) {
        return null;
    }

    public List getScheduledTicks(BlockBox var1, boolean var2) {
        return null;
    }

    public List getEntitiesIn(Entity var1, Box var2) {
        return this.getEntitiesIn(var1, var2, EntityPredicate.EXCEPT_SPECTATOR);
    }

    public List getEntitiesIn(Entity var1, Box var2, Predicate var3) {
        ArrayList var4 = Lists.newArrayList();
        int var5 = MathHelper.floor((var2.minX - 2.0) / 16.0);
        int var6 = MathHelper.floor((var2.maxX + 2.0) / 16.0);
        int var7 = MathHelper.floor((var2.minZ - 2.0) / 16.0);
        int var8 = MathHelper.floor((var2.maxZ + 2.0) / 16.0);

        for (int var9 = var5; var9 <= var6; var9++) {
            for (int var10 = var7; var10 <= var8; var10++) {
                if (this.isChunkLoaded(var9, var10, true)) {
                    this.getChunk(var9, var10).method_9141(var1, var2, var4, var3);
                }
            }
        }

        return var4;
    }

    public List method_8514(Class var1, Predicate var2) {
        ArrayList var3 = Lists.newArrayList();

        for (Entity var5 : this.loadedEntities) {
            if (var1.isAssignableFrom(var5.getClass()) && var2.apply(var5)) {
                var3.add(var5);
            }
        }

        return var3;
    }

    public List method_8536(Class var1, Predicate var2) {
        ArrayList var3 = Lists.newArrayList();

        for (Entity var5 : this.playerEntities) {
            if (var1.isAssignableFrom(var5.getClass()) && var2.apply(var5)) {
                var3.add(var5);
            }
        }

        return var3;
    }

    public List getEntitiesInBox(Class var1, Box var2) {
        return this.getEntitiesInBox(var1, var2, EntityPredicate.EXCEPT_SPECTATOR);
    }

    public List getEntitiesInBox(Class var1, Box var2, Predicate var3) {
        int var4 = MathHelper.floor((var2.minX - 2.0) / 16.0);
        int var5 = MathHelper.floor((var2.maxX + 2.0) / 16.0);
        int var6 = MathHelper.floor((var2.minZ - 2.0) / 16.0);
        int var7 = MathHelper.floor((var2.maxZ + 2.0) / 16.0);
        ArrayList var8 = Lists.newArrayList();

        for (int var9 = var4; var9 <= var5; var9++) {
            for (int var10 = var6; var10 <= var7; var10++) {
                if (this.isChunkLoaded(var9, var10, true)) {
                    this.getChunk(var9, var10).method_9140(var1, var2, var8, var3);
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
            if (var9 != var3 && EntityPredicate.EXCEPT_SPECTATOR.apply(var9)) {
                double var10 = var3.squaredDistanceTo(var9);
                if (!(var10 > var6)) {
                    var5 = var9;
                    var6 = var10;
                }
            }
        }

        return var5;
    }

    public Entity getEntityById(int var1) {
        return (Entity)this.idToEntity.get(var1);
    }

    public void markDirty(BlockPos var1, BlockEntity var2) {
        if (this.blockExists(var1)) {
            this.getChunk(var1).setModified();
        }
    }

    @Environment(EnvType.CLIENT)
    public List getLoadedEntities() {
        return this.loadedEntities;
    }

    public int getPersistentEntityCount(Class var1) {
        int var2 = 0;

        for (Entity var4 : this.loadedEntities) {
            if ((!(var4 instanceof MobEntity) || !((MobEntity)var4).isPersistent()) && var1.isAssignableFrom(var4.getClass())) {
                var2++;
            }
        }

        return var2;
    }

    public void method_8537(Collection var1) {
        this.loadedEntities.addAll(var1);

        for (Entity var3 : var1) {
            this.onEntitySpawned(var3);
        }
    }

    public void unloadEntities(Collection var1) {
        this.unloadedEntities.addAll(var1);
    }

    public boolean canBlockBePlaced(Block var1, BlockPos var2, boolean var3, Direction var4, Entity var5, ItemStack var6) {
        Block var7 = this.getBlockState(var2).getBlock();
        Box var8 = var3 ? null : var1.getCollisionBox(this, var2, var1.getDefaultState());
        if (var8 != null && !this.hasEntityIn(var8, var5)) {
            return false;
        } else {
            return var7.getMaterial() == Material.DECORATION && var1 == Blocks.ANVIL
                ? true
                : var7.getMaterial().isReplaceable() && var1.canBeReplaced(this, var2, var4, var6);
        }
    }

    @Override
    public int getStrongRedstonePower(BlockPos var1, Direction var2) {
        BlockState var3 = this.getBlockState(var1);
        return var3.getBlock().getStrongRedstonePower(this, var1, var3, var2);
    }

    @Override
    public LevelGeneratorType getGeneratorType() {
        return this.levelProperties.getGeneratorType();
    }

    public int getReceivedStrongRedstonePower(BlockPos var1) {
        int var2 = 0;
        var2 = Math.max(var2, this.getStrongRedstonePower(var1.down(), Direction.DOWN));
        if (var2 >= 15) {
            return var2;
        }

        var2 = Math.max(var2, this.getStrongRedstonePower(var1.up(), Direction.UP));
        if (var2 >= 15) {
            return var2;
        }

        var2 = Math.max(var2, this.getStrongRedstonePower(var1.north(), Direction.NORTH));
        if (var2 >= 15) {
            return var2;
        }

        var2 = Math.max(var2, this.getStrongRedstonePower(var1.south(), Direction.SOUTH));
        if (var2 >= 15) {
            return var2;
        }

        var2 = Math.max(var2, this.getStrongRedstonePower(var1.west(), Direction.WEST));
        if (var2 >= 15) {
            return var2;
        }

        var2 = Math.max(var2, this.getStrongRedstonePower(var1.east(), Direction.EAST));
        return var2 >= 15 ? var2 : var2;
    }

    public boolean isEmittingRedstonePower(BlockPos var1, Direction var2) {
        return this.getEmittedRedstonePower(var1, var2) > 0;
    }

    public int getEmittedRedstonePower(BlockPos var1, Direction var2) {
        BlockState var3 = this.getBlockState(var1);
        Block var4 = var3.getBlock();
        return var4.isFullCube() ? this.getReceivedStrongRedstonePower(var1) : var4.getWeakRedstonePower(this, var1, var3, var2);
    }

    public boolean isReceivingRedstonePower(BlockPos var1) {
        if (this.getEmittedRedstonePower(var1.down(), Direction.DOWN) > 0) {
            return true;
        } else if (this.getEmittedRedstonePower(var1.up(), Direction.UP) > 0) {
            return true;
        } else if (this.getEmittedRedstonePower(var1.north(), Direction.NORTH) > 0) {
            return true;
        } else if (this.getEmittedRedstonePower(var1.south(), Direction.SOUTH) > 0) {
            return true;
        } else {
            return this.getEmittedRedstonePower(var1.west(), Direction.WEST) > 0 ? true : this.getEmittedRedstonePower(var1.east(), Direction.EAST) > 0;
        }
    }

    public int getReceivedRedstonePower(BlockPos var1) {
        int var2 = 0;

        for (Direction var6 : Direction.values()) {
            int var7 = this.getEmittedRedstonePower(var1.offset(var6), var6);
            if (var7 >= 15) {
                return 15;
            }

            if (var7 > var2) {
                var2 = var7;
            }
        }

        return var2;
    }

    public PlayerEntity getClosestPlayer(Entity var1, double var2) {
        return this.getClosestPlayer(var1.x, var1.y, var1.z, var2);
    }

    public PlayerEntity getClosestPlayer(double var1, double var3, double var5, double var7) {
        double var9 = -1.0;
        PlayerEntity var11 = null;

        for (int var12 = 0; var12 < this.playerEntities.size(); var12++) {
            PlayerEntity var13 = (PlayerEntity)this.playerEntities.get(var12);
            if (EntityPredicate.EXCEPT_SPECTATOR.apply(var13)) {
                double var14 = var13.squaredDistanceTo(var1, var3, var5);
                if ((var7 < 0.0 || var14 < var7 * var7) && (var9 == -1.0 || var14 < var9)) {
                    var9 = var14;
                    var11 = var13;
                }
            }
        }

        return var11;
    }

    public boolean isPlayerInRange(double var1, double var3, double var5, double var7) {
        for (int var9 = 0; var9 < this.playerEntities.size(); var9++) {
            PlayerEntity var10 = (PlayerEntity)this.playerEntities.get(var9);
            if (EntityPredicate.EXCEPT_SPECTATOR.apply(var10)) {
                double var11 = var10.squaredDistanceTo(var1, var3, var5);
                if (var7 < 0.0 || var11 < var7 * var7) {
                    return true;
                }
            }
        }

        return false;
    }

    public PlayerEntity getPlayerByName(String var1) {
        for (int var2 = 0; var2 < this.playerEntities.size(); var2++) {
            PlayerEntity var3 = (PlayerEntity)this.playerEntities.get(var2);
            if (var1.equals(var3.getTranslationKey())) {
                return var3;
            }
        }

        return null;
    }

    public PlayerEntity getPlayerByUuid(UUID var1) {
        for (int var2 = 0; var2 < this.playerEntities.size(); var2++) {
            PlayerEntity var3 = (PlayerEntity)this.playerEntities.get(var2);
            if (var1.equals(var3.getUuid())) {
                return var3;
            }
        }

        return null;
    }

    @Environment(EnvType.CLIENT)
    public void disconnect() {
    }

    public void readSaveLock() {
        this.saveHandler.readSessionLock();
    }

    public long getSeed() {
        return this.levelProperties.getSeed();
    }

    @Environment(EnvType.CLIENT)
    public void setTime(long var1) {
        this.levelProperties.setTime(var1);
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

    public BlockPos getSpawnPos() {
        BlockPos var1 = new BlockPos(this.levelProperties.getSpawnX(), this.levelProperties.getSpawnY(), this.levelProperties.getSpawnZ());
        if (!this.getWorldBorder().contains(var1)) {
            var1 = this.getHighestBlock(new BlockPos(this.getWorldBorder().getCenterX(), 0.0, this.getWorldBorder().getCenterZ()));
        }

        return var1;
    }

    public void setSpawnPos(BlockPos var1) {
        this.levelProperties.setSpawnPos(var1);
    }

    public boolean canPlayerModifyAt(PlayerEntity var1, BlockPos var2) {
        return true;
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

    public void addBlockAction(BlockPos var1, Block var2, int var3, int var4) {
        var2.onEvent(this, var1, this.getBlockState(var1), var3, var4);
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

    @Environment(EnvType.CLIENT)
    public void setThunderGradient(float var1) {
        this.thunderGradientPrev = var1;
        this.thunderGradient = var1;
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

    public boolean hasRain(BlockPos var1) {
        if (!this.isRaining()) {
            return false;
        } else if (!this.hasDirectSunlight(var1)) {
            return false;
        } else if (this.method_8562(var1).getY() > var1.getY()) {
            return false;
        } else {
            Biome var2 = this.getBiome(var1);
            if (var2.isMutated()) {
                return false;
            } else {
                return this.method_8552(var1, false) ? false : var2.method_3830();
            }
        }
    }

    public boolean hasHighHumidity(BlockPos var1) {
        Biome var2 = this.getBiome(var1);
        return var2.hasHighHumidity();
    }

    public PersistentStateManager getPersistentStateManager() {
        return this.persistentStateManager;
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

    public void method_4689(int var1, BlockPos var2, int var3) {
        for (int var4 = 0; var4 < this.eventListeners.size(); var4++) {
            ((WorldEventListener)this.eventListeners.get(var4)).processGlobalEvent(var1, var2, var3);
        }
    }

    public void syncGlobalEvent(int var1, BlockPos var2, int var3) {
        this.syncWorldEvent(null, var1, var2, var3);
    }

    public void syncWorldEvent(PlayerEntity var1, int var2, BlockPos var3, int var4) {
        try {
            for (int var5 = 0; var5 < this.eventListeners.size(); var5++) {
                ((WorldEventListener)this.eventListeners.get(var5)).processWorldEvent(var1, var2, var3, var4);
            }
        } catch (Throwable var8) {
            CrashReport var6 = CrashReport.create(var8, "Playing level event");
            CrashReportSection var7 = var6.addElement("Level event being played");
            var7.add("Block coordinates", CrashReportSection.addBlockData(var3));
            var7.add("Event source", var1);
            var7.add("Event type", var2);
            var7.add("Event data", var4);
            throw new CrashException(var6);
        }
    }

    public int getMaxBuildHeight() {
        return 256;
    }

    public int getEffectiveHeight() {
        return this.dimension.hasNoSkylight() ? 128 : 256;
    }

    public Random getStructureRandom(int var1, int var2, int var3) {
        long var4 = var1 * 341873128712L + var2 * 132897987541L + this.getLevelProperties().getSeed() + var3;
        this.random.setSeed(var4);
        return this.random;
    }

    public BlockPos getNearestStructurePos(String var1, BlockPos var2) {
        return this.getChunkProvider().getNearestStructurePos(this, var1, var2);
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
        CrashReportSection var2 = var1.addElement("Affected level", 1);
        var2.add("Level name", this.levelProperties == null ? "????" : this.levelProperties.getLevelName());
        var2.add("All players", new class_4606(this));
        var2.add("Chunk stats", new class_4607(this));

        try {
            this.levelProperties.addToCrashReport(var2);
        } catch (Throwable var4) {
            var2.add("Level Data Unobtainable", var4);
        }

        return var2;
    }

    public void setBlockBreakingInfo(int var1, BlockPos var2, int var3) {
        for (int var4 = 0; var4 < this.eventListeners.size(); var4++) {
            WorldEventListener var5 = (WorldEventListener)this.eventListeners.get(var4);
            var5.setBlockBreakInfo(var1, var2, var3);
        }
    }

    public Calendar getCalenderInstance() {
        if (this.getLastUpdateTime() % 600L == 0L) {
            this.calender.setTimeInMillis(MinecraftServer.getTimeMillis());
        }

        return this.calender;
    }

    public Scoreboard getScoreboard() {
        return this.scoreboard;
    }

    @Environment(EnvType.CLIENT)
    public void addFireworkParticle(double var1, double var3, double var5, double var7, double var9, double var11, NbtCompound var13) {
    }

    public void updateHorizontalAdjacent(BlockPos var1, Block var2) {
        for (Direction var4 : class_2560.HORIZONTAL) {
            BlockPos var5 = var1.offset(var4);
            if (this.blockExists(var5)) {
                BlockState var6 = this.getBlockState(var5);
                if (Blocks.UNPOWERED_COMPARATOR.isComparator(var6.getBlock())) {
                    var6.getBlock().neighborUpdate(this, var5, var6, var2);
                } else if (var6.getBlock().isFullCube()) {
                    var5 = var5.offset(var4);
                    var6 = this.getBlockState(var5);
                    if (Blocks.UNPOWERED_COMPARATOR.isComparator(var6.getBlock())) {
                        var6.getBlock().neighborUpdate(this, var5, var6, var2);
                    }
                }
            }
        }
    }

    public LocalDifficulty getLocalDifficulty(BlockPos var1) {
        long var2 = 0L;
        float var4 = 0.0F;
        if (this.blockExists(var1)) {
            var4 = this.getMoonSize();
            var2 = this.getChunk(var1).getInhabitedTime();
        }

        return new LocalDifficulty(this.getGlobalDifficulty(), this.getTimeOfDay(), var2, var4);
    }

    public Difficulty getGlobalDifficulty() {
        return this.getLevelProperties().getDifficulty();
    }

    public int getAmbientDarkness() {
        return this.ambientDarkness;
    }

    public void setAmbientDarkness(int var1) {
        this.ambientDarkness = var1;
    }

    public void setLightningTicksLeft(int var1) {
        this.field_4553 = var1;
    }

    @Environment(EnvType.CLIENT)
    public int getLightningTicksLeft() {
        return this.field_4553;
    }

    public boolean method_8522() {
        return this.field_4523;
    }

    public VillageState getVillageState() {
        return this.villageState;
    }

    public WorldBorder getWorldBorder() {
        return this.border;
    }

    public boolean isChunkInsideSpawnChunks(int var1, int var2) {
        BlockPos var3 = this.getSpawnPos();
        int var4 = var1 * 16 + 8 - var3.getX();
        int var5 = var2 * 16 + 8 - var3.getZ();
        short var6 = 128;
        return var4 >= -var6 && var4 <= var6 && var5 >= -var6 && var5 <= var6;
    }
}

