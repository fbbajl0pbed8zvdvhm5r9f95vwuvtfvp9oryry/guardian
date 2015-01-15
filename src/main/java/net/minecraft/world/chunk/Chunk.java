package net.minecraft.world.chunk;

import com.google.common.base.Predicate;
import com.google.common.collect.Maps;
import com.google.common.collect.Queues;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2251;
import net.minecraft.class_2553;
import net.minecraft.class_2559;
import net.minecraft.class_2560;
import net.minecraft.class_4682;
import net.minecraft.class_4683;
import net.minecraft.class_4684;
import net.minecraft.block.Block;
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.util.TypeFilterableList;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.LayeredBiomeSource;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.level.LevelGeneratorType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Chunk {
    private static final Logger LOGGER = LogManager.getLogger();
    private final ChunkSection[] chunkSections = new ChunkSection[16];
    private final byte[] biomeArray = new byte[256];
    private final int[] surfaceCache = new int[256];
    /**
     * A list of columns which need their skylight to be checked
     */
    private final boolean[] columnSkyLightOutdated = new boolean[256];
    private boolean loaded;
    private final World world;
    private final int[] heightmap;
    public final int chunkX;
    public final int chunkZ;
    private boolean isSkyLightOutdated;
    private final Map blockEntities = Maps.newHashMap();
    private final TypeFilterableList[] entities;
    private boolean terrainPopulated;
    private boolean lightPopulated;
    private boolean blockEntitiesPopulated;
    private boolean modified;
    private boolean containsEntities;
    private long lastSaveTime;
    private int minimumHeightmap;
    private long inhabitedTime;
    private int field_4743 = 4096;
    private ConcurrentLinkedQueue blocks = Queues.newConcurrentLinkedQueue();

    public Chunk(World var1, int var2, int var3) {
        this.entities = new TypeFilterableList[16];
        this.world = var1;
        this.chunkX = var2;
        this.chunkZ = var3;
        this.heightmap = new int[256];

        for (int var4 = 0; var4 < this.entities.length; var4++) {
            this.entities[var4] = new TypeFilterableList(Entity.class);
        }

        Arrays.fill(this.surfaceCache, -999);
        Arrays.fill(this.biomeArray, (byte)-1);
    }

    public Chunk(World var1, ChunkBlockStateStorage var2, int var3, int var4) {
        this(var1, var3, var4);
        short var5 = 256;
        boolean var6 = !var1.dimension.hasNoSkylight();

        for (int var7 = 0; var7 < 16; var7++) {
            for (int var8 = 0; var8 < 16; var8++) {
                for (int var9 = 0; var9 < var5; var9++) {
                    int var10 = var7 * var5 * 16 | var8 * var5 | var9;
                    BlockState var11 = var2.get(var10);
                    if (var11.getBlock().getMaterial() != Material.AIR) {
                        int var12 = var9 >> 4;
                        if (this.chunkSections[var12] == null) {
                            this.chunkSections[var12] = new ChunkSection(var12 << 4, var6);
                        }

                        this.chunkSections[var12].setBlockState(var7, var9 & 15, var8, var11);
                    }
                }
            }
        }
    }

    public boolean isChunkEqual(int var1, int var2) {
        return var1 == this.chunkX && var2 == this.chunkZ;
    }

    public int getHighestBlockY(BlockPos var1) {
        return this.getHighestBlockY(var1.getX() & 15, var1.getZ() & 15);
    }

    public int getHighestBlockY(int var1, int var2) {
        return this.heightmap[var2 << 4 | var1];
    }

    public int getHighestNonEmptySectionYOffset() {
        for (int var1 = this.chunkSections.length - 1; var1 >= 0; var1--) {
            if (this.chunkSections[var1] != null) {
                return this.chunkSections[var1].getYOffset();
            }
        }

        return 0;
    }

    public ChunkSection[] getBlockStorage() {
        return this.chunkSections;
    }

    @Environment(EnvType.CLIENT)
    protected void generateHeightmap() {
        int var1 = this.getHighestNonEmptySectionYOffset();
        this.minimumHeightmap = Integer.MAX_VALUE;

        for (int var2 = 0; var2 < 16; var2++) {
            for (int var3 = 0; var3 < 16; var3++) {
                this.surfaceCache[var2 + (var3 << 4)] = -999;

                for (int var4 = var1 + 16; var4 > 0; var4--) {
                    Block var5 = this.getBlock(var2, var4 - 1, var3);
                    if (var5.getOpacity() != 0) {
                        this.heightmap[var3 << 4 | var2] = var4;
                        if (var4 < this.minimumHeightmap) {
                            this.minimumHeightmap = var4;
                        }
                        break;
                    }
                }
            }
        }

        this.modified = true;
    }

    public void calculateSkyLight() {
        int var1 = this.getHighestNonEmptySectionYOffset();
        this.minimumHeightmap = Integer.MAX_VALUE;

        for (int var2 = 0; var2 < 16; var2++) {
            for (int var3 = 0; var3 < 16; var3++) {
                this.surfaceCache[var2 + (var3 << 4)] = -999;

                for (int var4 = var1 + 16; var4 > 0; var4--) {
                    if (this.getBlockOpacity(var2, var4 - 1, var3) != 0) {
                        this.heightmap[var3 << 4 | var2] = var4;
                        if (var4 < this.minimumHeightmap) {
                            this.minimumHeightmap = var4;
                        }
                        break;
                    }
                }

                if (!this.world.dimension.hasNoSkylight()) {
                    int var8 = 15;
                    int var5 = var1 + 16 - 1;

                    while (true) {
                        int var6 = this.getBlockOpacity(var2, var5, var3);
                        if (var6 == 0 && var8 != 15) {
                            var6 = 1;
                        }

                        var8 -= var6;
                        if (var8 > 0) {
                            ChunkSection var7 = this.chunkSections[var5 >> 4];
                            if (var7 != null) {
                                var7.setSkyLight(var2, var5 & 15, var3, var8);
                                this.world.onLightUpdate(new BlockPos((this.chunkX << 4) + var2, var5, (this.chunkZ << 4) + var3));
                            }
                        }

                        if (--var5 <= 0 || var8 <= 0) {
                            break;
                        }
                    }
                }
            }
        }

        this.modified = true;
    }

    private void setColumnLightOutdated(int var1, int var2) {
        this.columnSkyLightOutdated[var1 + var2 * 16] = true;
        this.isSkyLightOutdated = true;
    }

    private void recheckSkyLightGaps(boolean var1) {
        this.world.profiler.push("recheckGaps");
        if (this.world.isRegionLoaded(new BlockPos(this.chunkX * 16 + 8, 0, this.chunkZ * 16 + 8), 16)) {
            for (int var2 = 0; var2 < 16; var2++) {
                for (int var3 = 0; var3 < 16; var3++) {
                    if (this.columnSkyLightOutdated[var2 + var3 * 16]) {
                        this.columnSkyLightOutdated[var2 + var3 * 16] = false;
                        int var4 = this.getHighestBlockY(var2, var3);
                        int var5 = this.chunkX * 16 + var2;
                        int var6 = this.chunkZ * 16 + var3;
                        int var7 = Integer.MAX_VALUE;

                        for (Direction var9 : class_2560.HORIZONTAL) {
                            var7 = Math.min(var7, this.world.getMinimumChunkHeightmap(var5 + var9.getOffsetX(), var6 + var9.getOffsetZ()));
                        }

                        this.calculateSkyLightForColumn(var5, var6, var7);

                        for (Direction var11 : class_2560.HORIZONTAL) {
                            this.calculateSkyLightForColumn(var5 + var11.getOffsetX(), var6 + var11.getOffsetZ(), var4);
                        }

                        if (var1) {
                            this.world.profiler.pop();
                            return;
                        }
                    }
                }
            }

            this.isSkyLightOutdated = false;
        }

        this.world.profiler.pop();
    }

    private void calculateSkyLightForColumn(int var1, int var2, int var3) {
        int var4 = this.world.getHighestBlock(new BlockPos(var1, 0, var2)).getY();
        if (var4 > var3) {
            this.calculateSkyLightForRegion(var1, var2, var3, var4 + 1);
        } else if (var4 < var3) {
            this.calculateSkyLightForRegion(var1, var2, var4, var3 + 1);
        }
    }

    private void calculateSkyLightForRegion(int var1, int var2, int var3, int var4) {
        if (var4 > var3 && this.world.isRegionLoaded(new BlockPos(var1, 0, var2), 16)) {
            for (int var5 = var3; var5 < var4; var5++) {
                this.world.calculateLightAtPos(LightType.SKY, new BlockPos(var1, var5, var2));
            }

            this.modified = true;
        }
    }

    private void lightBlock(int var1, int var2, int var3) {
        int var4 = this.heightmap[var3 << 4 | var1] & 0xFF;
        int var5 = var4;
        if (var2 > var4) {
            var5 = var2;
        }

        while (var5 > 0 && this.getBlockOpacity(var1, var5 - 1, var3) == 0) {
            var5--;
        }

        if (var5 != var4) {
            this.world.method_3704(var1 + this.chunkX * 16, var3 + this.chunkZ * 16, var5, var4);
            this.heightmap[var3 << 4 | var1] = var5;
            int var6 = this.chunkX * 16 + var1;
            int var7 = this.chunkZ * 16 + var3;
            if (!this.world.dimension.hasNoSkylight()) {
                if (var5 < var4) {
                    for (int var13 = var5; var13 < var4; var13++) {
                        ChunkSection var16 = this.chunkSections[var13 >> 4];
                        if (var16 != null) {
                            var16.setSkyLight(var1, var13 & 15, var3, 15);
                            this.world.onLightUpdate(new BlockPos((this.chunkX << 4) + var1, var13, (this.chunkZ << 4) + var3));
                        }
                    }
                } else {
                    for (int var8 = var4; var8 < var5; var8++) {
                        ChunkSection var9 = this.chunkSections[var8 >> 4];
                        if (var9 != null) {
                            var9.setSkyLight(var1, var8 & 15, var3, 0);
                            this.world.onLightUpdate(new BlockPos((this.chunkX << 4) + var1, var8, (this.chunkZ << 4) + var3));
                        }
                    }
                }

                int var14 = 15;

                while (var5 > 0 && var14 > 0) {
                    int var17 = this.getBlockOpacity(var1, --var5, var3);
                    if (var17 == 0) {
                        var17 = 1;
                    }

                    var14 -= var17;
                    if (var14 < 0) {
                        var14 = 0;
                    }

                    ChunkSection var10 = this.chunkSections[var5 >> 4];
                    if (var10 != null) {
                        var10.setSkyLight(var1, var5 & 15, var3, var14);
                    }
                }
            }

            int var15 = this.heightmap[var3 << 4 | var1];
            int var18 = var4;
            int var19 = var15;
            if (var19 < var18) {
                int var11 = var18;
                var18 = var19;
                var19 = var11;
            }

            if (var15 < this.minimumHeightmap) {
                this.minimumHeightmap = var15;
            }

            if (!this.world.dimension.hasNoSkylight()) {
                for (Direction var12 : class_2560.HORIZONTAL) {
                    this.calculateSkyLightForRegion(var6 + var12.getOffsetX(), var7 + var12.getOffsetZ(), var18, var19);
                }

                this.calculateSkyLightForRegion(var6, var7, var18, var19);
            }

            this.modified = true;
        }
    }

    public int getBlockOpacityAtPos(BlockPos var1) {
        return this.getBlockAtPos(var1).getOpacity();
    }

    private int getBlockOpacity(int var1, int var2, int var3) {
        return this.getBlock(var1, var2, var3).getOpacity();
    }

    private Block getBlock(int var1, int var2, int var3) {
        Block var4 = Blocks.AIR;
        if (var2 >= 0 && var2 >> 4 < this.chunkSections.length) {
            ChunkSection var5 = this.chunkSections[var2 >> 4];
            if (var5 != null) {
                try {
                    var4 = var5.getBlock(var1, var2 & 15, var3);
                } catch (Throwable var8) {
                    CrashReport var7 = CrashReport.create(var8, "Getting block");
                    throw new CrashException(var7);
                }
            }
        }

        return var4;
    }

    public Block method_9131(int var1, int var2, int var3) {
        try {
            return this.getBlock(var1 & 15, var2, var3 & 15);
        } catch (CrashException var6) {
            CrashReportSection var5 = var6.getReport().addElement("Block being got");
            var5.add("Location", new class_4682(this, var1, var2, var3));
            throw var6;
        }
    }

    public Block getBlockAtPos(BlockPos var1) {
        try {
            return this.getBlock(var1.getX() & 15, var1.getY(), var1.getZ() & 15);
        } catch (CrashException var4) {
            CrashReportSection var3 = var4.getReport().addElement("Block being got");
            var3.add("Location", new class_4683(this, var1));
            throw var4;
        }
    }

    public BlockState method_9154(BlockPos var1) {
        if (this.world.getGeneratorType() == LevelGeneratorType.DEBUG) {
            BlockState var7 = null;
            if (var1.getY() == 60) {
                var7 = Blocks.BARRIER.getDefaultState();
            }

            if (var1.getY() == 70) {
                var7 = DebugChunkGenerator.method_9190(var1.getX(), var1.getZ());
            }

            return var7 == null ? Blocks.AIR.getDefaultState() : var7;
        } else {
            try {
                if (var1.getY() >= 0 && var1.getY() >> 4 < this.chunkSections.length) {
                    ChunkSection var2 = this.chunkSections[var1.getY() >> 4];
                    if (var2 != null) {
                        int var8 = var1.getX() & 15;
                        int var9 = var1.getY() & 15;
                        int var5 = var1.getZ() & 15;
                        return var2.getBlockState(var8, var9, var5);
                    }
                }

                return Blocks.AIR.getDefaultState();
            } catch (Throwable var6) {
                CrashReport var3 = CrashReport.create(var6, "Getting block state");
                CrashReportSection var4 = var3.addElement("Block being got");
                var4.add("Location", new class_4684(this, var1));
                throw new CrashException(var3);
            }
        }
    }

    private int getBlockData(int var1, int var2, int var3) {
        if (var2 >> 4 >= this.chunkSections.length) {
            return 0;
        }

        ChunkSection var4 = this.chunkSections[var2 >> 4];
        return var4 != null ? var4.getBlockData(var1, var2 & 15, var3) : 0;
    }

    public int getBlockData(BlockPos var1) {
        return this.getBlockData(var1.getX() & 15, var1.getY(), var1.getZ() & 15);
    }

    public BlockState getBlockState(BlockPos var1, BlockState var2) {
        int var3 = var1.getX() & 15;
        int var4 = var1.getY();
        int var5 = var1.getZ() & 15;
        int var6 = var5 << 4 | var3;
        if (var4 >= this.surfaceCache[var6] - 1) {
            this.surfaceCache[var6] = -999;
        }

        int var7 = this.heightmap[var6];
        BlockState var8 = this.method_9154(var1);
        if (var8 == var2) {
            return null;
        }

        Block var9 = var2.getBlock();
        Block var10 = var8.getBlock();
        ChunkSection var11 = this.chunkSections[var4 >> 4];
        boolean var12 = false;
        if (var11 == null) {
            if (var9 == Blocks.AIR) {
                return null;
            }

            var11 = this.chunkSections[var4 >> 4] = new ChunkSection(var4 >> 4 << 4, !this.world.dimension.hasNoSkylight());
            var12 = var4 >= var7;
        }

        var11.setBlockState(var3, var4 & 15, var5, var2);
        if (var10 != var9) {
            if (!this.world.isClient) {
                var10.onBreaking(this.world, var1, var8);
            } else if (var10 instanceof BlockEntityProvider) {
                this.world.removeBlockEntity(var1);
            }
        }

        if (var11.getBlock(var3, var4 & 15, var5) != var9) {
            return null;
        }

        if (var12) {
            this.calculateSkyLight();
        } else {
            int var13 = var9.getOpacity();
            int var14 = var10.getOpacity();
            if (var13 > 0) {
                if (var4 >= var7) {
                    this.lightBlock(var3, var4 + 1, var5);
                }
            } else if (var4 == var7 - 1) {
                this.lightBlock(var3, var4, var5);
            }

            if (var13 != var14 && (var13 < var14 || this.getLightAtPos(LightType.SKY, var1) > 0 || this.getLightAtPos(LightType.BLOCK, var1) > 0)) {
                this.setColumnLightOutdated(var3, var5);
            }
        }

        if (var10 instanceof BlockEntityProvider) {
            BlockEntity var15 = this.method_9138(var1, class_2251.CHECK);
            if (var15 != null) {
                var15.resetBlock();
            }
        }

        if (!this.world.isClient && var10 != var9) {
            var9.onCreation(this.world, var1, var2);
        }

        if (var9 instanceof BlockEntityProvider) {
            BlockEntity var16 = this.method_9138(var1, class_2251.CHECK);
            if (var16 == null) {
                var16 = ((BlockEntityProvider)var9).createBlockEntity(this.world, var9.getData(var2));
                this.world.setBlockEntity(var1, var16);
            }

            if (var16 != null) {
                var16.resetBlock();
            }
        }

        this.modified = true;
        return var8;
    }

    public int getLightAtPos(LightType var1, BlockPos var2) {
        int var3 = var2.getX() & 15;
        int var4 = var2.getY();
        int var5 = var2.getZ() & 15;
        ChunkSection var6 = this.chunkSections[var4 >> 4];
        if (var6 == null) {
            return this.hasDirectSunlight(var2) ? var1.defaultValue : 0;
        } else if (var1 == LightType.SKY) {
            return this.world.dimension.hasNoSkylight() ? 0 : var6.getSkyLight(var3, var4 & 15, var5);
        } else {
            return var1 == LightType.BLOCK ? var6.getBlockLight(var3, var4 & 15, var5) : var1.defaultValue;
        }
    }

    public void setLightAtPos(LightType var1, BlockPos var2, int var3) {
        int var4 = var2.getX() & 15;
        int var5 = var2.getY();
        int var6 = var2.getZ() & 15;
        ChunkSection var7 = this.chunkSections[var5 >> 4];
        if (var7 == null) {
            var7 = this.chunkSections[var5 >> 4] = new ChunkSection(var5 >> 4 << 4, !this.world.dimension.hasNoSkylight());
            this.calculateSkyLight();
        }

        this.modified = true;
        if (var1 == LightType.SKY) {
            if (!this.world.dimension.hasNoSkylight()) {
                var7.setSkyLight(var4, var5 & 15, var6, var3);
            }
        } else if (var1 == LightType.BLOCK) {
            var7.setBlockLight(var4, var5 & 15, var6, var3);
        }
    }

    public int getLightLevel(BlockPos var1, int var2) {
        int var3 = var1.getX() & 15;
        int var4 = var1.getY();
        int var5 = var1.getZ() & 15;
        ChunkSection var6 = this.chunkSections[var4 >> 4];
        if (var6 == null) {
            return !this.world.dimension.hasNoSkylight() && var2 < LightType.SKY.defaultValue ? LightType.SKY.defaultValue - var2 : 0;
        }

        int var7 = this.world.dimension.hasNoSkylight() ? 0 : var6.getSkyLight(var3, var4 & 15, var5);
        var7 -= var2;
        int var8 = var6.getBlockLight(var3, var4 & 15, var5);
        if (var8 > var7) {
            var7 = var8;
        }

        return var7;
    }

    public void addEntity(Entity var1) {
        this.containsEntities = true;
        int var2 = MathHelper.floor(var1.x / 16.0);
        int var3 = MathHelper.floor(var1.z / 16.0);
        if (var2 != this.chunkX || var3 != this.chunkZ) {
            LOGGER.warn("Wrong location! (" + var2 + ", " + var3 + ") should be (" + this.chunkX + ", " + this.chunkZ + "), " + var1, new Object[]{var1});
            var1.remove();
        }

        int var4 = MathHelper.floor(var1.y / 16.0);
        if (var4 < 0) {
            var4 = 0;
        }

        if (var4 >= this.entities.length) {
            var4 = this.entities.length - 1;
        }

        var1.updateNeeded = true;
        var1.chunkX = this.chunkX;
        var1.chunkY = var4;
        var1.chunkZ = this.chunkZ;
        this.entities[var4].add(var1);
    }

    public void removeEntity(Entity var1) {
        this.removeEntity(var1, var1.chunkY);
    }

    public void removeEntity(Entity var1, int var2) {
        if (var2 < 0) {
            var2 = 0;
        }

        if (var2 >= this.entities.length) {
            var2 = this.entities.length - 1;
        }

        this.entities[var2].remove(var1);
    }

    public boolean hasDirectSunlight(BlockPos var1) {
        int var2 = var1.getX() & 15;
        int var3 = var1.getY();
        int var4 = var1.getZ() & 15;
        return var3 >= this.heightmap[var4 << 4 | var2];
    }

    private BlockEntity createBlockEntity(BlockPos var1) {
        Block var2 = this.getBlockAtPos(var1);
        return !var2.hasBlockEntity() ? null : ((BlockEntityProvider)var2).createBlockEntity(this.world, this.getBlockData(var1));
    }

    public BlockEntity method_9138(BlockPos var1, class_2251 var2) {
        BlockEntity var3 = (BlockEntity)this.blockEntities.get(var1);
        if (var3 == null) {
            if (var2 == class_2251.IMMEDIATE) {
                var3 = this.createBlockEntity(var1);
                this.world.setBlockEntity(var1, var3);
            } else if (var2 == class_2251.QUEUED) {
                this.blocks.add(var1);
            }
        } else if (var3.isRemoved()) {
            this.blockEntities.remove(var1);
            return null;
        }

        return var3;
    }

    public void addBlockEntity(BlockEntity var1) {
        this.method_9136(var1.getPos(), var1);
        if (this.loaded) {
            this.world.addBlockEntity(var1);
        }
    }

    public void method_9136(BlockPos var1, BlockEntity var2) {
        var2.setWorld(this.world);
        var2.setPos(var1);
        if (this.getBlockAtPos(var1) instanceof BlockEntityProvider) {
            if (this.blockEntities.containsKey(var1)) {
                ((BlockEntity)this.blockEntities.get(var1)).markRemoved();
            }

            var2.cancelRemoval();
            this.blockEntities.put(var1, var2);
        }
    }

    public void method_9150(BlockPos var1) {
        if (this.loaded) {
            BlockEntity var2 = (BlockEntity)this.blockEntities.remove(var1);
            if (var2 != null) {
                var2.markRemoved();
            }
        }
    }

    public void loadToWorld() {
        this.loaded = true;
        this.world.addBlockEntities(this.blockEntities.values());

        for (int var1 = 0; var1 < this.entities.length; var1++) {
            for (Entity var3 : this.entities[var1]) {
                var3.method_6097();
            }

            this.world.method_8537(this.entities[var1]);
        }
    }

    public void unloadFromWorld() {
        this.loaded = false;

        for (BlockEntity var2 : this.blockEntities.values()) {
            this.world.queueBlockEntity(var2);
        }

        for (int var3 = 0; var3 < this.entities.length; var3++) {
            this.world.unloadEntities(this.entities[var3]);
        }
    }

    public void setModified() {
        this.modified = true;
    }

    public void method_9141(Entity var1, Box var2, List var3, Predicate var4) {
        int var5 = MathHelper.floor((var2.minY - 2.0) / 16.0);
        int var6 = MathHelper.floor((var2.maxY + 2.0) / 16.0);
        var5 = MathHelper.clamp(var5, 0, this.entities.length - 1);
        var6 = MathHelper.clamp(var6, 0, this.entities.length - 1);

        for (int var7 = var5; var7 <= var6; var7++) {
            if (!this.entities[var7].isEmpty()) {
                for (Entity var9 : this.entities[var7]) {
                    if (var9.getBoundingBox().intersects(var2) && var9 != var1) {
                        if (var4 == null || var4.apply(var9)) {
                            var3.add(var9);
                        }

                        Entity[] var10 = var9.getParts();
                        if (var10 != null) {
                            for (int var11 = 0; var11 < var10.length; var11++) {
                                var9 = var10[var11];
                                if (var9 != var1 && var9.getBoundingBox().intersects(var2) && (var4 == null || var4.apply(var9))) {
                                    var3.add(var9);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public void method_9140(Class var1, Box var2, List var3, Predicate var4) {
        int var5 = MathHelper.floor((var2.minY - 2.0) / 16.0);
        int var6 = MathHelper.floor((var2.maxY + 2.0) / 16.0);
        var5 = MathHelper.clamp(var5, 0, this.entities.length - 1);
        var6 = MathHelper.clamp(var6, 0, this.entities.length - 1);

        for (int var7 = var5; var7 <= var6; var7++) {
            for (Entity var9 : this.entities[var7].method_10806(var1)) {
                if (var9.getBoundingBox().intersects(var2) && (var4 == null || var4.apply(var9))) {
                    var3.add(var9);
                }
            }
        }
    }

    public boolean shouldSave(boolean var1) {
        if (var1) {
            if (this.containsEntities && this.world.getLastUpdateTime() != this.lastSaveTime || this.modified) {
                return true;
            }
        } else if (this.containsEntities && this.world.getLastUpdateTime() >= this.lastSaveTime + 600L) {
            return true;
        }

        return this.modified;
    }

    public Random getRandom(long var1) {
        return new Random(
            this.world.getSeed() + this.chunkX * this.chunkX * 4987142 + this.chunkX * 5947611 + this.chunkZ * this.chunkZ * 4392871L + this.chunkZ * 389711
                ^ var1
        );
    }

    public boolean isEmpty() {
        return false;
    }

    public void decorateChunk(ChunkProvider var1, ChunkProvider var2, int var3, int var4) {
        boolean var5 = var1.chunkExists(var3, var4 - 1);
        boolean var6 = var1.chunkExists(var3 + 1, var4);
        boolean var7 = var1.chunkExists(var3, var4 + 1);
        boolean var8 = var1.chunkExists(var3 - 1, var4);
        boolean var9 = var1.chunkExists(var3 - 1, var4 - 1);
        boolean var10 = var1.chunkExists(var3 + 1, var4 + 1);
        boolean var11 = var1.chunkExists(var3 - 1, var4 + 1);
        boolean var12 = var1.chunkExists(var3 + 1, var4 - 1);
        if (var6 && var7 && var10) {
            if (!this.terrainPopulated) {
                var1.decorateChunk(var2, var3, var4);
            } else {
                var1.isChunkModified(var2, this, var3, var4);
            }
        }

        if (var8 && var7 && var11) {
            Chunk var13 = var1.getChunk(var3 - 1, var4);
            if (!var13.terrainPopulated) {
                var1.decorateChunk(var2, var3 - 1, var4);
            } else {
                var1.isChunkModified(var2, var13, var3 - 1, var4);
            }
        }

        if (var5 && var6 && var12) {
            Chunk var14 = var1.getChunk(var3, var4 - 1);
            if (!var14.terrainPopulated) {
                var1.decorateChunk(var2, var3, var4 - 1);
            } else {
                var1.isChunkModified(var2, var14, var3, var4 - 1);
            }
        }

        if (var9 && var5 && var8) {
            Chunk var15 = var1.getChunk(var3 - 1, var4 - 1);
            if (!var15.terrainPopulated) {
                var1.decorateChunk(var2, var3 - 1, var4 - 1);
            } else {
                var1.isChunkModified(var2, var15, var3 - 1, var4 - 1);
            }
        }
    }

    public BlockPos method_9156(BlockPos var1) {
        int var2 = var1.getX() & 15;
        int var3 = var1.getZ() & 15;
        int var4 = var2 | var3 << 4;
        BlockPos var5 = new BlockPos(var1.getX(), this.surfaceCache[var4], var1.getZ());
        if (var5.getY() == -999) {
            int var6 = this.getHighestNonEmptySectionYOffset() + 15;
            var5 = new BlockPos(var1.getX(), var6, var1.getZ());
            int var7 = -1;

            while (var5.getY() > 0 && var7 == -1) {
                Block var8 = this.getBlockAtPos(var5);
                Material var9 = var8.getMaterial();
                if (!var9.blocksMovement() && !var9.isFluid()) {
                    var5 = var5.down();
                } else {
                    var7 = var5.getY() + 1;
                }
            }

            this.surfaceCache[var4] = var7;
        }

        return new BlockPos(var1.getX(), this.surfaceCache[var4], var1.getZ());
    }

    public void populateBlockEntities(boolean var1) {
        if (this.isSkyLightOutdated && !this.world.dimension.hasNoSkylight() && !var1) {
            this.recheckSkyLightGaps(this.world.isClient);
        }

        this.blockEntitiesPopulated = true;
        if (!this.lightPopulated && this.terrainPopulated) {
            this.populate();
        }

        while (!this.blocks.isEmpty()) {
            BlockPos var2 = (BlockPos)this.blocks.poll();
            if (this.method_9138(var2, class_2251.CHECK) == null && this.getBlockAtPos(var2).hasBlockEntity()) {
                BlockEntity var3 = this.createBlockEntity(var2);
                this.world.setBlockEntity(var2, var3);
                this.world.onRenderRegionUpdate(var2, var2);
            }
        }
    }

    public boolean isPopulated() {
        return this.blockEntitiesPopulated && this.terrainPopulated && this.lightPopulated;
    }

    public ChunkPos getChunkPos() {
        return new ChunkPos(this.chunkX, this.chunkZ);
    }

    public boolean areSectionsEmptyBetween(int var1, int var2) {
        if (var1 < 0) {
            var1 = 0;
        }

        if (var2 >= 256) {
            var2 = 255;
        }

        for (int var3 = var1; var3 <= var2; var3 += 16) {
            ChunkSection var4 = this.chunkSections[var3 >> 4];
            if (var4 != null && !var4.isEmpty()) {
                return false;
            }
        }

        return true;
    }

    public void setLevelChunkSections(ChunkSection[] var1) {
        if (this.chunkSections.length != var1.length) {
            LOGGER.warn("Could not set level chunk sections, array length is " + var1.length + " instead of " + this.chunkSections.length);
        } else {
            for (int var2 = 0; var2 < this.chunkSections.length; var2++) {
                this.chunkSections[var2] = var1[var2];
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public void method_3895(byte[] var1, int var2, boolean var3) {
        int var4 = 0;
        boolean var5 = !this.world.dimension.hasNoSkylight();

        for (int var6 = 0; var6 < this.chunkSections.length; var6++) {
            if ((var2 & 1 << var6) != 0) {
                if (this.chunkSections[var6] == null) {
                    this.chunkSections[var6] = new ChunkSection(var6 << 4, var5);
                }

                char[] var7 = this.chunkSections[var6].getBlockStates();

                for (int var8 = 0; var8 < var7.length; var8++) {
                    var7[var8] = (char)((var1[var4 + 1] & 255) << 8 | var1[var4] & 0xFF);
                    var4 += 2;
                }
            } else if (var3 && this.chunkSections[var6] != null) {
                this.chunkSections[var6] = null;
            }
        }

        for (int var10 = 0; var10 < this.chunkSections.length; var10++) {
            if ((var2 & 1 << var10) != 0 && this.chunkSections[var10] != null) {
                ChunkNibbleArray var14 = this.chunkSections[var10].getBlockLight();
                System.arraycopy(var1, var4, var14.getValue(), 0, var14.getValue().length);
                var4 += var14.getValue().length;
            }
        }

        if (var5) {
            for (int var11 = 0; var11 < this.chunkSections.length; var11++) {
                if ((var2 & 1 << var11) != 0 && this.chunkSections[var11] != null) {
                    ChunkNibbleArray var15 = this.chunkSections[var11].getSkyLight();
                    System.arraycopy(var1, var4, var15.getValue(), 0, var15.getValue().length);
                    var4 += var15.getValue().length;
                }
            }
        }

        if (var3) {
            System.arraycopy(var1, var4, this.biomeArray, 0, this.biomeArray.length);
            var4 += this.biomeArray.length;
        }

        for (int var12 = 0; var12 < this.chunkSections.length; var12++) {
            if (this.chunkSections[var12] != null && (var2 & 1 << var12) != 0) {
                this.chunkSections[var12].calculateCounts();
            }
        }

        this.lightPopulated = true;
        this.terrainPopulated = true;
        this.generateHeightmap();

        for (BlockEntity var16 : this.blockEntities.values()) {
            var16.resetBlock();
        }
    }

    public Biome getBiomeAt(BlockPos var1, LayeredBiomeSource var2) {
        int var3 = var1.getX() & 15;
        int var4 = var1.getZ() & 15;
        int var5 = this.biomeArray[var4 << 4 | var3] & 255;
        if (var5 == 255) {
            Biome var6 = var2.getBiomeAt(var1, Biome.PLAINS);
            var5 = var6.id;
            this.biomeArray[var4 << 4 | var3] = (byte)(var5 & 0xFF);
        }

        Biome var7 = Biome.byId(var5);
        return var7 == null ? Biome.PLAINS : var7;
    }

    public byte[] getBiomeArray() {
        return this.biomeArray;
    }

    public void setBiomeArray(byte[] var1) {
        if (this.biomeArray.length != var1.length) {
            LOGGER.warn("Could not set level chunk biomes, array length is " + var1.length + " instead of " + this.biomeArray.length);
        } else {
            for (int var2 = 0; var2 < this.biomeArray.length; var2++) {
                this.biomeArray[var2] = var1[var2];
            }
        }
    }

    public void method_3922() {
        this.field_4743 = 0;
    }

    public void method_3923() {
        BlockPos var1 = new BlockPos(this.chunkX << 4, 0, this.chunkZ << 4);

        for (int var2 = 0; var2 < 8; var2++) {
            if (this.field_4743 >= 4096) {
                return;
            }

            int var3 = this.field_4743 % 16;
            int var4 = this.field_4743 / 16 % 16;
            int var5 = this.field_4743 / 256;
            this.field_4743++;

            for (int var6 = 0; var6 < 16; var6++) {
                BlockPos var7 = var1.add(var4, (var3 << 4) + var6, var5);
                boolean var8 = var6 == 0 || var6 == 15 || var4 == 0 || var4 == 15 || var5 == 0 || var5 == 15;
                if (this.chunkSections[var3] == null && var8
                    || this.chunkSections[var3] != null && this.chunkSections[var3].getBlock(var4, var6, var5).getMaterial() == Material.AIR) {
                    for (Direction var12 : Direction.values()) {
                        BlockPos var13 = var7.offset(var12);
                        if (this.world.getBlockState(var13).getBlock().getLightLevel() > 0) {
                            this.world.method_8568(var13);
                        }
                    }

                    this.world.method_8568(var7);
                }
            }
        }
    }

    public void populate() {
        this.terrainPopulated = true;
        this.lightPopulated = true;
        BlockPos var1 = new BlockPos(this.chunkX << 4, 0, this.chunkZ << 4);
        if (!this.world.dimension.hasNoSkylight()) {
            if (this.world.isRegionLoaded(var1.add(-1, 0, -1), var1.add(16, 63, 16))) {
                label44:
                for (int var2 = 0; var2 < 16; var2++) {
                    for (int var3 = 0; var3 < 16; var3++) {
                        if (!this.updateLight(var2, var3)) {
                            this.lightPopulated = false;
                            break label44;
                        }
                    }
                }

                if (this.lightPopulated) {
                    for (Direction var6 : class_2560.HORIZONTAL) {
                        int var4 = var6.method_10533() == class_2559.POSITIVE ? 16 : 1;
                        this.world.getChunk(var1.offset(var6, var4)).updateLight(var6.getOpposite());
                    }

                    this.method_9167();
                }
            } else {
                this.lightPopulated = false;
            }
        }
    }

    private void method_9167() {
        for (int var1 = 0; var1 < this.columnSkyLightOutdated.length; var1++) {
            this.columnSkyLightOutdated[var1] = true;
        }

        this.recheckSkyLightGaps(false);
    }

    private void updateLight(Direction var1) {
        if (this.terrainPopulated) {
            if (var1 == Direction.EAST) {
                for (int var2 = 0; var2 < 16; var2++) {
                    this.updateLight(15, var2);
                }
            } else if (var1 == Direction.WEST) {
                for (int var3 = 0; var3 < 16; var3++) {
                    this.updateLight(0, var3);
                }
            } else if (var1 == Direction.SOUTH) {
                for (int var4 = 0; var4 < 16; var4++) {
                    this.updateLight(var4, 15);
                }
            } else if (var1 == Direction.NORTH) {
                for (int var5 = 0; var5 < 16; var5++) {
                    this.updateLight(var5, 0);
                }
            }
        }
    }

    private boolean updateLight(int var1, int var2) {
        int var3 = this.getHighestNonEmptySectionYOffset();
        boolean var4 = false;
        boolean var5 = false;
        class_2553 var6 = new class_2553((this.chunkX << 4) + var1, 0, (this.chunkZ << 4) + var2);

        for (int var7 = var3 + 16 - 1; var7 > 63 || var7 > 0 && !var5; var7--) {
            var6.method_10512(var6.getX(), var7, var6.getZ());
            int var8 = this.getBlockOpacityAtPos(var6);
            if (var8 == 255 && var6.getY() < 63) {
                var5 = true;
            }

            if (!var4 && var8 > 0) {
                var4 = true;
            } else if (var4 && var8 == 0 && !this.world.method_8568(var6)) {
                return false;
            }
        }

        for (int var9 = var6.getY(); var9 > 0; var9--) {
            var6.method_10512(var6.getX(), var9, var6.getZ());
            if (this.getBlockAtPos(var6).getLightLevel() > 0) {
                this.world.method_8568(var6);
            }
        }

        return true;
    }

    public boolean isLoaded() {
        return this.loaded;
    }

    @Environment(EnvType.CLIENT)
    public void setChunkLoaded(boolean var1) {
        this.loaded = var1;
    }

    public World getWorld() {
        return this.world;
    }

    public int[] getLevelHeightmap() {
        return this.heightmap;
    }

    public void setLevelHeightmap(int[] var1) {
        if (this.heightmap.length != var1.length) {
            LOGGER.warn("Could not set level chunk heightmap, array length is " + var1.length + " instead of " + this.heightmap.length);
        } else {
            for (int var2 = 0; var2 < this.heightmap.length; var2++) {
                this.heightmap[var2] = var1[var2];
            }
        }
    }

    public Map getBlockEntities() {
        return this.blockEntities;
    }

    public TypeFilterableList[] getEntities() {
        return this.entities;
    }

    public boolean isTerrainPopulated() {
        return this.terrainPopulated;
    }

    public void setTerrainPopulated(boolean var1) {
        this.terrainPopulated = var1;
    }

    public boolean isLightPopulated() {
        return this.lightPopulated;
    }

    public void setLightPopulated(boolean var1) {
        this.lightPopulated = var1;
    }

    public void setModified(boolean var1) {
        this.modified = var1;
    }

    public void setHasEntities(boolean var1) {
        this.containsEntities = var1;
    }

    public void setLastSaveTime(long var1) {
        this.lastSaveTime = var1;
    }

    public int getMinimumHeightMap() {
        return this.minimumHeightmap;
    }

    public long getInhabitedTime() {
        return this.inhabitedTime;
    }

    public void setInhabitedTime(long var1) {
        this.inhabitedTime = var1;
    }
}

