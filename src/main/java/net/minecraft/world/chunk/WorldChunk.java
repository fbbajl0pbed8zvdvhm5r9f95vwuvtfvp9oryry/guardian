package net.minecraft.world.chunk;

import com.google.common.base.Predicate;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__AxisDirection;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class WorldChunk {
    private static final Logger LOGGER = LogManager.getLogger();
    private final WorldChunkSection[] sections = new WorldChunkSection[16];
    private final byte[] biomes = new byte[256];
    private final int[] precipitationHeight = new int[256];
    private final boolean[] recheckGap = new boolean[256];
    private boolean loaded;
    private final World world;
    private final int[] heightMap;
    public final int chunkX;
    public final int chunkZ;
    private boolean recheckGaps;
    private final Map blockEntities = Maps.newHashMap();
    private final List[] entities;
    private boolean terrainPopulated;
    private boolean lightPopulated;
    private boolean hasTicked;
    private boolean dirty;
    private boolean lastSaveHadEntities;
    private long lastSaveTime;
    private int lowestHeight;
    private long inhabitedTime;
    private int nextBorderLightCheck = 4096;

    public WorldChunk(World var1, int var2, int var3) {
        this.entities = new List[16];
        this.world = var1;
        this.chunkX = var2;
        this.chunkZ = var3;
        this.heightMap = new int[256];

        for (int var4 = 0; var4 < this.entities.length; var4++) {
            this.entities[var4] = Lists.newArrayList();
        }

        Arrays.fill(this.precipitationHeight, -999);
        Arrays.fill(this.biomes, (byte)-1);
    }

    public WorldChunk(World var1, Block[] var2, int var3, int var4) {
        this(var1, var3, var4);
        int var5 = var2.length / 256;
        boolean var6 = !var1.dimension.hasNoSky();

        for (int var7 = 0; var7 < 16; var7++) {
            for (int var8 = 0; var8 < 16; var8++) {
                for (int var9 = 0; var9 < var5; var9++) {
                    Block var10 = var2[var7 << 11 | var8 << 7 | var9];
                    if (var10 != null && var10.getMaterial() != Material.AIR) {
                        int var11 = var9 >> 4;
                        if (this.sections[var11] == null) {
                            this.sections[var11] = new WorldChunkSection(var11 << 4, var6);
                        }

                        this.sections[var11].setBlock(var7, var9 & 15, var8, var10);
                    }
                }
            }
        }
    }

    public WorldChunk(World var1, Block[] var2, byte[] var3, int var4, int var5) {
        this(var1, var4, var5);
        int var6 = var2.length / 256;
        boolean var7 = !var1.dimension.hasNoSky();

        for (int var8 = 0; var8 < 16; var8++) {
            for (int var9 = 0; var9 < 16; var9++) {
                for (int var10 = 0; var10 < var6; var10++) {
                    int var11 = var8 * var6 * 16 | var9 * var6 | var10;
                    Block var12 = var2[var11];
                    if (var12 != null && var12 != Blocks.AIR) {
                        int var13 = var10 >> 4;
                        if (this.sections[var13] == null) {
                            this.sections[var13] = new WorldChunkSection(var13 << 4, var7);
                        }

                        this.sections[var13].setBlock(var8, var10 & 15, var9, var12);
                        this.sections[var13].setBlockMetadata(var8, var10 & 15, var9, var3[var11]);
                    }
                }
            }
        }
    }

    public boolean isAt(int var1, int var2) {
        return var1 == this.chunkX && var2 == this.chunkZ;
    }

    public int getHeight(BlockPos var1) {
        return this.getHeight(var1.getX() & 15, var1.getZ() & 15);
    }

    public int getHeight(int var1, int var2) {
        return this.heightMap[var2 << 4 | var1];
    }

    public int getHighestSectionOffset() {
        for (int var1 = this.sections.length - 1; var1 >= 0; var1--) {
            if (this.sections[var1] != null) {
                return this.sections[var1].getOffsetY();
            }
        }

        return 0;
    }

    public WorldChunkSection[] getSections() {
        return this.sections;
    }

    @Environment(EnvType.CLIENT)
    protected void populateHeightMapOnly() {
        int var1 = this.getHighestSectionOffset();
        this.lowestHeight = Integer.MAX_VALUE;

        for (int var2 = 0; var2 < 16; var2++) {
            for (int var3 = 0; var3 < 16; var3++) {
                this.precipitationHeight[var2 + (var3 << 4)] = -999;

                for (int var4 = var1 + 16 - 1; var4 > 0; var4--) {
                    Block var5 = this.getBlockAt(var2, var4 - 1, var3);
                    if (var5.getOpacity() != 0) {
                        this.heightMap[var3 << 4 | var2] = var4;
                        if (var4 < this.lowestHeight) {
                            this.lowestHeight = var4;
                        }
                        break;
                    }
                }
            }
        }

        this.dirty = true;
    }

    public void populateHeightMap() {
        int var1 = this.getHighestSectionOffset();
        this.lowestHeight = Integer.MAX_VALUE;

        for (int var2 = 0; var2 < 16; var2++) {
            for (int var3 = 0; var3 < 16; var3++) {
                this.precipitationHeight[var2 + (var3 << 4)] = -999;

                for (int var4 = var1 + 16 - 1; var4 > 0; var4--) {
                    if (this.getOpacityAt(var2, var4 - 1, var3) != 0) {
                        this.heightMap[var3 << 4 | var2] = var4;
                        if (var4 < this.lowestHeight) {
                            this.lowestHeight = var4;
                        }
                        break;
                    }
                }

                if (!this.world.dimension.hasNoSky()) {
                    int var8 = 15;
                    int var5 = var1 + 16 - 1;

                    while (true) {
                        int var6 = this.getOpacityAt(var2, var5, var3);
                        if (var6 == 0 && var8 != 15) {
                            var6 = 1;
                        }

                        var8 -= var6;
                        if (var8 > 0) {
                            WorldChunkSection var7 = this.sections[var5 >> 4];
                            if (var7 != null) {
                                var7.setSkyLight(var2, var5 & 15, var3, var8);
                                this.world.notifyLightChanged(new BlockPos((this.chunkX << 4) + var2, var5, (this.chunkZ << 4) + var3));
                            }
                        }

                        if (--var5 <= 0 || var8 <= 0) {
                            break;
                        }
                    }
                }
            }
        }

        this.dirty = true;
    }

    private void recheckGap(int var1, int var2) {
        this.recheckGap[var1 + var2 * 16] = true;
        this.recheckGaps = true;
    }

    private void lightGaps(boolean var1) {
        this.world.profiler.push("recheckGaps");
        if (this.world.isAreaLoaded(new BlockPos(this.chunkX * 16 + 8, 0, this.chunkZ * 16 + 8), 16)) {
            for (int var2 = 0; var2 < 16; var2++) {
                for (int var3 = 0; var3 < 16; var3++) {
                    if (this.recheckGap[var2 + var3 * 16]) {
                        this.recheckGap[var2 + var3 * 16] = false;
                        int var4 = this.getHeight(var2, var3);
                        int var5 = this.chunkX * 16 + var2;
                        int var6 = this.chunkZ * 16 + var3;
                        int var7 = Integer.MAX_VALUE;

                        for (Direction var11 : Direction__Plane.HORIZONTAL.get()) {
                            var7 = Math.min(var7, this.world.getLowestHeight(var5 + var11.getOffsetX(), var6 + var11.getOffsetZ()));
                        }

                        this.lightGap(var5, var6, var7);

                        for (Direction var15 : Direction__Plane.HORIZONTAL.get()) {
                            this.lightGap(var5 + var15.getOffsetX(), var6 + var15.getOffsetZ(), var4);
                        }

                        if (var1) {
                            this.world.profiler.pop();
                            return;
                        }
                    }
                }
            }

            this.recheckGaps = false;
        }

        this.world.profiler.pop();
    }

    private void lightGap(int var1, int var2, int var3) {
        int var4 = this.world.getHeight(new BlockPos(var1, 0, var2)).getY();
        if (var4 > var3) {
            this.updateSkyLight(var1, var2, var3, var4 + 1);
        } else if (var4 < var3) {
            this.updateSkyLight(var1, var2, var4, var3 + 1);
        }
    }

    private void updateSkyLight(int var1, int var2, int var3, int var4) {
        if (var4 > var3 && this.world.isAreaLoaded(new BlockPos(var1, 0, var2), 16)) {
            for (int var5 = var3; var5 < var4; var5++) {
                this.world.updateLight(LightType.SKY, new BlockPos(var1, var5, var2));
            }

            this.dirty = true;
        }
    }

    private void updateHeightMap(int var1, int var2, int var3) {
        int var4 = this.heightMap[var3 << 4 | var1] & 0xFF;
        int var5 = var4;
        if (var2 > var4) {
            var5 = var2;
        }

        while (var5 > 0 && this.getOpacityAt(var1, var5 - 1, var3) == 0) {
            var5--;
        }

        if (var5 != var4) {
            this.world.onHeightMapChanged(var1 + this.chunkX * 16, var3 + this.chunkZ * 16, var5, var4);
            this.heightMap[var3 << 4 | var1] = var5;
            int var6 = this.chunkX * 16 + var1;
            int var7 = this.chunkZ * 16 + var3;
            if (!this.world.dimension.hasNoSky()) {
                if (var5 < var4) {
                    for (int var15 = var5; var15 < var4; var15++) {
                        WorldChunkSection var18 = this.sections[var15 >> 4];
                        if (var18 != null) {
                            var18.setSkyLight(var1, var15 & 15, var3, 15);
                            this.world.notifyLightChanged(new BlockPos((this.chunkX << 4) + var1, var15, (this.chunkZ << 4) + var3));
                        }
                    }
                } else {
                    for (int var8 = var4; var8 < var5; var8++) {
                        WorldChunkSection var9 = this.sections[var8 >> 4];
                        if (var9 != null) {
                            var9.setSkyLight(var1, var8 & 15, var3, 0);
                            this.world.notifyLightChanged(new BlockPos((this.chunkX << 4) + var1, var8, (this.chunkZ << 4) + var3));
                        }
                    }
                }

                int var16 = 15;

                while (var5 > 0 && var16 > 0) {
                    int var19 = this.getOpacityAt(var1, --var5, var3);
                    if (var19 == 0) {
                        var19 = 1;
                    }

                    var16 -= var19;
                    if (var16 < 0) {
                        var16 = 0;
                    }

                    WorldChunkSection var10 = this.sections[var5 >> 4];
                    if (var10 != null) {
                        var10.setSkyLight(var1, var5 & 15, var3, var16);
                    }
                }
            }

            int var17 = this.heightMap[var3 << 4 | var1];
            int var20 = var4;
            int var21 = var17;
            if (var21 < var20) {
                int var11 = var20;
                var20 = var21;
                var21 = var11;
            }

            if (var17 < this.lowestHeight) {
                this.lowestHeight = var17;
            }

            if (!this.world.dimension.hasNoSky()) {
                for (Direction var14 : Direction__Plane.HORIZONTAL.get()) {
                    this.updateSkyLight(var6 + var14.getOffsetX(), var7 + var14.getOffsetZ(), var20, var21);
                }

                this.updateSkyLight(var6, var7, var20, var21);
            }

            this.dirty = true;
        }
    }

    public int getOpacity(BlockPos var1) {
        return this.getBlock(var1).getOpacity();
    }

    private int getOpacityAt(int var1, int var2, int var3) {
        return this.getBlockAt(var1, var2, var3).getOpacity();
    }

    private Block getBlockAt(int var1, int var2, int var3) {
        Block var4 = Blocks.AIR;
        if (var2 >= 0 && var2 >> 4 < this.sections.length) {
            WorldChunkSection var5 = this.sections[var2 >> 4];
            if (var5 != null) {
                try {
                    var4 = var5.getBlock(var1, var2 & 15, var3);
                } catch (Throwable var8) {
                    CrashReport var7 = CrashReport.of(var8, "Getting block");
                    throw new CrashException(var7);
                }
            }
        }

        return var4;
    }

    public Block getBlock(int var1, int var2, int var3) {
        try {
            return this.getBlockAt(var1 & 15, var2, var3 & 15);
        } catch (CrashException var6) {
            CrashReportCategory var5 = var6.getReport().addCategory("Block being got");
            var5.add("Location", new WorldChunk__56180208(this, var1, var2, var3));
            throw var6;
        }
    }

    public Block getBlock(BlockPos var1) {
        try {
            return this.getBlockAt(var1.getX() & 15, var1.getY(), var1.getZ() & 15);
        } catch (CrashException var4) {
            CrashReportCategory var3 = var4.getReport().addCategory("Block being got");
            var3.add("Location", new WorldChunk__36763599(this, var1));
            throw var4;
        }
    }

    public BlockState getBlockState(BlockPos var1) {
        try {
            if (var1.getY() >= 0 && var1.getY() >> 4 < this.sections.length) {
                WorldChunkSection var2 = this.sections[var1.getY() >> 4];
                if (var2 != null) {
                    int var9 = var1.getX() & 15;
                    int var10 = var1.getY() & 15;
                    int var5 = var1.getZ() & 15;
                    Block var6 = var2.getBlock(var9, var10, var5);
                    int var7 = var2.getBlockMetadata(var9, var10, var5);
                    return var6.getStateFromMetadata(this.world, var1, var7);
                }
            }

            return Blocks.AIR.getStateFromMetadata(this.world, var1, 0);
        } catch (Throwable var8) {
            CrashReport var3 = CrashReport.of(var8, "Getting block state");
            CrashReportCategory var4 = var3.addCategory("Block being got");
            var4.add("Location", new WorldChunk__41630866(this, var1));
            throw new CrashException(var3);
        }
    }

    private int getBlockMetadataAt(int var1, int var2, int var3) {
        if (var2 >> 4 >= this.sections.length) {
            return 0;
        }

        WorldChunkSection var4 = this.sections[var2 >> 4];
        return var4 != null ? var4.getBlockMetadata(var1, var2 & 15, var3) : 0;
    }

    public int getBlockMetadata(int var1, int var2, int var3) {
        return this.getBlockMetadataAt(var1 & 15, var2, var3 & 15);
    }

    public int getBlockMetadata(BlockPos var1) {
        return this.getBlockMetadataAt(var1.getX() & 15, var1.getY(), var1.getZ() & 15);
    }

    public BlockState setBlockState(BlockPos var1, BlockState var2) {
        int var3 = var1.getX() & 15;
        int var4 = var1.getY();
        int var5 = var1.getZ() & 15;
        int var6 = var5 << 4 | var3;
        if (var4 >= this.precipitationHeight[var6] - 1) {
            this.precipitationHeight[var6] = -999;
        }

        int var7 = this.heightMap[var6];
        BlockState var8 = this.getBlockState(var1);
        if (var8.equals(var2)) {
            return null;
        }

        Block var9 = var2.getBlock();
        Block var10 = var8.getBlock();
        int var11 = var9.getMetadataFromState(var2);
        WorldChunkSection var12 = this.sections[var4 >> 4];
        boolean var13 = false;
        if (var12 == null) {
            if (var9 == Blocks.AIR) {
                return null;
            }

            var12 = this.sections[var4 >> 4] = new WorldChunkSection(var4 >> 4 << 4, !this.world.dimension.hasNoSky());
            var13 = var4 >= var7;
        }

        var12.setBlock(var3, var4 & 15, var5, var9);
        if (var10 != var9) {
            if (!this.world.isClient) {
                var10.onRemoved(this.world, var1, var8);
            } else if (var10 instanceof BlockEntityProvider) {
                this.world.removeBlockEntity(var1);
            }
        }

        if (var12.getBlock(var3, var4 & 15, var5) != var9) {
            return null;
        }

        var12.setBlockMetadata(var3, var4 & 15, var5, var11);
        if (var13) {
            this.populateHeightMap();
        } else {
            int var14 = var9.getOpacity();
            int var15 = var10.getOpacity();
            if (var14 > 0) {
                if (var4 >= var7) {
                    this.updateHeightMap(var3, var4 + 1, var5);
                }
            } else if (var4 == var7 - 1) {
                this.updateHeightMap(var3, var4, var5);
            }

            if (var14 != var15 && (var14 < var15 || this.getLight(LightType.SKY, var1) > 0 || this.getLight(LightType.BLOCK, var1) > 0)) {
                this.recheckGap(var3, var5);
            }
        }

        if (var10 instanceof BlockEntityProvider) {
            BlockEntity var16 = this.getBlockEntity(var1);
            if (var16 != null) {
                var16.clearBlockCache();
            }
        }

        if (!this.world.isClient && var10 != var9) {
            var9.onAdded(this.world, var1, var2);
        }

        if (var9 instanceof BlockEntityProvider) {
            BlockEntity var17 = this.getBlockEntity(var1);
            if (var17 == null) {
                var17 = ((BlockEntityProvider)var9).createBlockEntity(this.world, var11);
                this.world.setBlockEntity(var1, var17);
            }

            if (var17 != null) {
                var17.clearBlockCache();
            }
        }

        this.dirty = true;
        return var8;
    }

    public boolean setBlockWithMetadata(BlockPos var1, Block var2, int var3) {
        int var4 = var1.getX() & 15;
        int var5 = var1.getY();
        int var6 = var1.getZ() & 15;
        int var7 = var6 << 4 | var4;
        if (var5 >= this.precipitationHeight[var7] - 1) {
            this.precipitationHeight[var7] = -999;
        }

        int var8 = this.heightMap[var7];
        Block var9 = this.getBlockAt(var4, var5, var6);
        int var10 = this.getBlockMetadataAt(var4, var5, var6);
        if (var9 == var2 && var10 == var3) {
            return false;
        }

        WorldChunkSection var11 = this.sections[var5 >> 4];
        boolean var12 = false;
        if (var11 == null) {
            if (var2 == Blocks.AIR) {
                return false;
            }

            var11 = this.sections[var5 >> 4] = new WorldChunkSection(var5 >> 4 << 4, !this.world.dimension.hasNoSky());
            var12 = var5 >= var8;
        }

        try {
            BlockState var17 = var2.getStateFromMetadata(this.world, var1, var3);
        } catch (RuntimeException var16) {
            BlockState var13 = var2.defaultState();
            int var15 = var3;
            var3 = var2.getMetadataFromState(var13);
            LOGGER.error(
                "Can't setBlockAndData("
                    + Block.REGISTRY.getKey(var2)
                    + ", "
                    + var15
                    + ") as it's an invalid block state. Defaulting to "
                    + var13
                    + " instead (data "
                    + var3
                    + ")",
                var16
            );
        }

        var11.setBlock(var4, var5 & 15, var6, var2);
        var11.setBlockMetadata(var4, var5 & 15, var6, var3);
        if (!this.world.isClient) {
            var9.onRemoved(this.world, var1, var9.getStateFromMetadata(this.world, var1, var10));
        } else if (var9 instanceof BlockEntityProvider && var9 != var2) {
            this.world.removeBlockEntity(var1);
        }

        if (var11.getBlock(var4, var5 & 15, var6) != var2) {
            return false;
        }

        if (var12) {
            this.populateHeightMap();
        } else {
            int var14 = var2.getOpacity();
            int var20 = var9.getOpacity();
            if (var14 > 0) {
                if (var5 >= var8) {
                    this.updateHeightMap(var4, var5 + 1, var6);
                }
            } else if (var5 == var8 - 1) {
                this.updateHeightMap(var4, var5, var6);
            }

            if (var14 != var20 && (var14 < var20 || this.getLight(LightType.SKY, var1) > 0 || this.getLight(LightType.BLOCK, var1) > 0)) {
                this.recheckGap(var4, var6);
            }
        }

        if (var9 instanceof BlockEntityProvider) {
            BlockEntity var18 = this.getBlockEntity(var1);
            if (var18 != null) {
                var18.clearBlockCache();
            }
        }

        if (!this.world.isClient) {
            var2.onAdded(this.world, var1, this.getBlockState(var1));
        }

        if (var2 instanceof BlockEntityProvider) {
            BlockEntity var19 = this.getBlockEntity(var1);
            if (var19 == null) {
                var19 = ((BlockEntityProvider)var2).createBlockEntity(this.world, var3);
                this.world.setBlockEntity(var1, var19);
            }

            if (var19 != null) {
                var19.clearBlockCache();
            }
        }

        this.dirty = true;
        return true;
    }

    public int getLight(LightType var1, BlockPos var2) {
        int var3 = var2.getX() & 15;
        int var4 = var2.getY();
        int var5 = var2.getZ() & 15;
        WorldChunkSection var6 = this.sections[var4 >> 4];
        if (var6 == null) {
            return this.hasSkyAccess(var2) ? var1.defaultValue : 0;
        } else if (var1 == LightType.SKY) {
            return this.world.dimension.hasNoSky() ? 0 : var6.getSkyLight(var3, var4 & 15, var5);
        } else {
            return var1 == LightType.BLOCK ? var6.getBlockLight(var3, var4 & 15, var5) : var1.defaultValue;
        }
    }

    public void setLight(LightType var1, BlockPos var2, int var3) {
        int var4 = var2.getX() & 15;
        int var5 = var2.getY();
        int var6 = var2.getZ() & 15;
        WorldChunkSection var7 = this.sections[var5 >> 4];
        if (var7 == null) {
            var7 = this.sections[var5 >> 4] = new WorldChunkSection(var5 >> 4 << 4, !this.world.dimension.hasNoSky());
            this.populateHeightMap();
        }

        this.dirty = true;
        if (var1 == LightType.SKY) {
            if (!this.world.dimension.hasNoSky()) {
                var7.setSkyLight(var4, var5 & 15, var6, var3);
            }
        } else if (var1 == LightType.BLOCK) {
            var7.setBlockLight(var4, var5 & 15, var6, var3);
        }
    }

    public int getLight(BlockPos var1, int var2) {
        int var3 = var1.getX() & 15;
        int var4 = var1.getY();
        int var5 = var1.getZ() & 15;
        WorldChunkSection var6 = this.sections[var4 >> 4];
        if (var6 == null) {
            return !this.world.dimension.hasNoSky() && var2 < LightType.SKY.defaultValue ? LightType.SKY.defaultValue - var2 : 0;
        }

        int var7 = this.world.dimension.hasNoSky() ? 0 : var6.getSkyLight(var3, var4 & 15, var5);
        var7 -= var2;
        int var8 = var6.getBlockLight(var3, var4 & 15, var5);
        if (var8 > var7) {
            var7 = var8;
        }

        return var7;
    }

    public void addEntity(Entity var1) {
        this.lastSaveHadEntities = true;
        int var2 = MathHelper.floor(var1.x / 16.0);
        int var3 = MathHelper.floor(var1.z / 16.0);
        if (var2 != this.chunkX || var3 != this.chunkZ) {
            LOGGER.warn("Wrong location! (" + var2 + ", " + var3 + ") should be (" + this.chunkX + ", " + this.chunkZ + "), " + var1);
            Thread.dumpStack();
            var1.remove();
        }

        int var4 = MathHelper.floor(var1.y / 16.0);
        if (var4 < 0) {
            var4 = 0;
        }

        if (var4 >= this.entities.length) {
            var4 = this.entities.length - 1;
        }

        var1.inChunk = true;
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

    public boolean hasSkyAccess(BlockPos var1) {
        int var2 = var1.getX() & 15;
        int var3 = var1.getY();
        int var4 = var1.getZ() & 15;
        return var3 >= this.heightMap[var4 << 4 | var2];
    }

    public BlockEntity getBlockEntity(BlockPos var1) {
        BlockEntity var2 = (BlockEntity)this.blockEntities.get(var1);
        if (var2 == null) {
            Block var3 = this.getBlock(var1);
            if (!var3.hasBlockEntity()) {
                return null;
            }

            var2 = ((BlockEntityProvider)var3).createBlockEntity(this.world, this.getBlockMetadata(var1));
            this.world.setBlockEntity(var1, var2);
        }

        if (var2 != null && var2.isRemoved()) {
            this.blockEntities.remove(var1);
            return null;
        } else {
            return var2;
        }
    }

    public void addBlockEntity(BlockEntity var1) {
        this.setBlockEntity(var1.getPos(), var1);
        if (this.loaded) {
            this.world.addBlockEntity(var1);
        }
    }

    public void setBlockEntity(BlockPos var1, BlockEntity var2) {
        var2.setWorld(this.world);
        var2.setPos(var1);
        if (this.getBlock(var1) instanceof BlockEntityProvider) {
            if (this.blockEntities.containsKey(var1)) {
                ((BlockEntity)this.blockEntities.get(var1)).markRemoved();
            }

            var2.cancelRemoval();
            this.blockEntities.put(var1, var2);
        }
    }

    public void removeBlockEntity(BlockPos var1) {
        if (this.loaded) {
            BlockEntity var2 = (BlockEntity)this.blockEntities.remove(var1);
            if (var2 != null) {
                var2.markRemoved();
            }
        }
    }

    public void load() {
        this.loaded = true;
        this.world.loadBlockEntities(this.blockEntities.values());

        for (int var1 = 0; var1 < this.entities.length; var1++) {
            for (Entity var3 : this.entities[var1]) {
                var3.load();
            }

            this.world.loadEntities(this.entities[var1]);
        }
    }

    public void unload() {
        this.loaded = false;

        for (BlockEntity var2 : this.blockEntities.values()) {
            this.world.unloadBlockEntity(var2);
        }

        for (int var3 = 0; var3 < this.entities.length; var3++) {
            this.world.unloadEntities(this.entities[var3]);
        }
    }

    public void markDirty() {
        this.dirty = true;
    }

    public void getEntities(Entity var1, Box var2, List var3, Predicate var4) {
        int var5 = MathHelper.floor((var2.minY - 2.0) / 16.0);
        int var6 = MathHelper.floor((var2.maxY + 2.0) / 16.0);
        var5 = MathHelper.clamp(var5, 0, this.entities.length - 1);
        var6 = MathHelper.clamp(var6, 0, this.entities.length - 1);

        for (int var7 = var5; var7 <= var6; var7++) {
            List var8 = this.entities[var7];

            for (int var9 = 0; var9 < var8.size(); var9++) {
                Entity var10 = (Entity)var8.get(var9);
                if (var10 != var1 && var10.getShape().intersects(var2) && (var4 == null || var4.apply(var10))) {
                    var3.add(var10);
                    Entity[] var11 = var10.getParts();
                    if (var11 != null) {
                        for (int var12 = 0; var12 < var11.length; var12++) {
                            var10 = var11[var12];
                            if (var10 != var1 && var10.getShape().intersects(var2) && (var4 == null || var4.apply(var10))) {
                                var3.add(var10);
                            }
                        }
                    }
                }
            }
        }
    }

    public void getEntitiesOfType(Class var1, Box var2, List var3, Predicate var4) {
        int var5 = MathHelper.floor((var2.minY - 2.0) / 16.0);
        int var6 = MathHelper.floor((var2.maxY + 2.0) / 16.0);
        var5 = MathHelper.clamp(var5, 0, this.entities.length - 1);
        var6 = MathHelper.clamp(var6, 0, this.entities.length - 1);

        for (int var7 = var5; var7 <= var6; var7++) {
            List var8 = this.entities[var7];

            for (int var9 = 0; var9 < var8.size(); var9++) {
                Entity var10 = (Entity)var8.get(var9);
                if (var1.isAssignableFrom(var10.getClass()) && var10.getShape().intersects(var2) && (var4 == null || var4.apply(var10))) {
                    var3.add(var10);
                }
            }
        }
    }

    public boolean shouldSave(boolean var1) {
        if (var1) {
            if (this.lastSaveHadEntities && this.world.getTime() != this.lastSaveTime || this.dirty) {
                return true;
            }
        } else if (this.lastSaveHadEntities && this.world.getTime() >= this.lastSaveTime + 600L) {
            return true;
        }

        return this.dirty;
    }

    public Random getRandomForSlime(long var1) {
        return new Random(
            this.world.getSeed() + this.chunkX * this.chunkX * 4987142 + this.chunkX * 5947611 + this.chunkZ * this.chunkZ * 4392871L + this.chunkZ * 389711
                ^ var1
        );
    }

    public boolean isEmpty() {
        return false;
    }

    public void populate(ChunkSource var1, ChunkSource var2, int var3, int var4) {
        boolean var5 = var1.hasChunk(var3, var4 - 1);
        boolean var6 = var1.hasChunk(var3 + 1, var4);
        boolean var7 = var1.hasChunk(var3, var4 + 1);
        boolean var8 = var1.hasChunk(var3 - 1, var4);
        boolean var9 = var1.hasChunk(var3 - 1, var4 - 1);
        boolean var10 = var1.hasChunk(var3 + 1, var4 + 1);
        boolean var11 = var1.hasChunk(var3 - 1, var4 + 1);
        boolean var12 = var1.hasChunk(var3 + 1, var4 - 1);
        if (var6 && var7 && var10) {
            if (!this.terrainPopulated) {
                var1.populateChunk(var2, var3, var4);
            } else {
                var1.populateChunkAfterTerrain(var2, this, var3, var4);
            }
        }

        if (var8 && var7 && var11) {
            WorldChunk var13 = var1.getChunk(var3 - 1, var4);
            if (!var13.terrainPopulated) {
                var1.populateChunk(var2, var3 - 1, var4);
            } else {
                var1.populateChunkAfterTerrain(var2, var13, var3 - 1, var4);
            }
        }

        if (var5 && var6 && var12) {
            WorldChunk var14 = var1.getChunk(var3, var4 - 1);
            if (!var14.terrainPopulated) {
                var1.populateChunk(var2, var3, var4 - 1);
            } else {
                var1.populateChunkAfterTerrain(var2, var14, var3, var4 - 1);
            }
        }

        if (var9 && var5 && var8) {
            WorldChunk var15 = var1.getChunk(var3 - 1, var4 - 1);
            if (!var15.terrainPopulated) {
                var1.populateChunk(var2, var3 - 1, var4 - 1);
            } else {
                var1.populateChunkAfterTerrain(var2, var15, var3 - 1, var4 - 1);
            }
        }
    }

    public BlockPos getPrecipitationHeight(BlockPos var1) {
        int var2 = var1.getX() & 15;
        int var3 = var1.getZ() & 15;
        int var4 = var2 | var3 << 4;
        BlockPos var5 = new BlockPos(var1.getX(), this.precipitationHeight[var4], var1.getZ());
        if (var5.getY() == -999) {
            int var6 = this.getHighestSectionOffset() + 15;
            var5 = new BlockPos(var1.getX(), var6, var1.getZ());
            int var7 = -1;

            while (var5.getY() > 0 && var7 == -1) {
                Block var8 = this.getBlock(var5);
                Material var9 = var8.getMaterial();
                if (!var9.blocksMovement() && !var9.isLiquid()) {
                    var5 = var5.down();
                } else {
                    var7 = var5.getY() + 1;
                }
            }

            this.precipitationHeight[var4] = var7;
        }

        return new BlockPos(var1.getX(), this.precipitationHeight[var4], var1.getZ());
    }

    public void tick(boolean var1) {
        if (this.recheckGaps && !this.world.dimension.hasNoSky() && !var1) {
            this.lightGaps(this.world.isClient);
        }

        this.hasTicked = true;
        if (!this.lightPopulated && this.terrainPopulated) {
            this.populateLight();
        }
    }

    public boolean isPopulated() {
        return this.hasTicked && this.terrainPopulated && this.lightPopulated;
    }

    public ChunkPos getPos() {
        return new ChunkPos(this.chunkX, this.chunkZ);
    }

    public boolean isEmpty(int var1, int var2) {
        if (var1 < 0) {
            var1 = 0;
        }

        if (var2 >= 256) {
            var2 = 255;
        }

        for (int var3 = var1; var3 <= var2; var3 += 16) {
            WorldChunkSection var4 = this.sections[var3 >> 4];
            if (var4 != null && !var4.isEmpty()) {
                return false;
            }
        }

        return true;
    }

    public void setSections(WorldChunkSection[] var1) {
        if (this.sections.length != var1.length) {
            LOGGER.warn("Could not set level chunk sections, array length is " + var1.length + " instead of " + this.sections.length);
        } else {
            for (int var2 = 0; var2 < this.sections.length; var2++) {
                this.sections[var2] = var1[var2];
            }
        }
    }

    public Biome getBiome(BlockPos var1, BiomeSource var2) {
        int var3 = var1.getX() & 15;
        int var4 = var1.getZ() & 15;
        int var5 = this.biomes[var4 << 4 | var3] & 255;
        if (var5 == 255) {
            Biome var6 = var2.getBiome(var1, Biome.PLAINS);
            var5 = var6.id;
            this.biomes[var4 << 4 | var3] = (byte)(var5 & 0xFF);
        }

        Biome var7 = Biome.byId(var5);
        return var7 == null ? Biome.PLAINS : var7;
    }

    @Environment(EnvType.CLIENT)
    public void update(byte[] var1, int var2, int var3, boolean var4) {
        int var5 = 0;
        boolean var6 = !this.world.dimension.hasNoSky();

        for (int var7 = 0; var7 < this.sections.length; var7++) {
            if ((var2 & 1 << var7) != 0) {
                if (this.sections[var7] == null) {
                    this.sections[var7] = new WorldChunkSection(var7 << 4, var6);
                }

                byte[] var8 = this.sections[var7].getBlockIdsLower();
                System.arraycopy(var1, var5, var8, 0, var8.length);
                var5 += var8.length;
            } else if (var4 && this.sections[var7] != null) {
                this.sections[var7] = null;
            }
        }

        for (int var10 = 0; var10 < this.sections.length; var10++) {
            if ((var2 & 1 << var10) != 0 && this.sections[var10] != null) {
                ChunkNibbleStorage var16 = this.sections[var10].getBlockMetadataStorage();
                System.arraycopy(var1, var5, var16.getData(), 0, var16.getData().length);
                var5 += var16.getData().length;
            }
        }

        for (int var11 = 0; var11 < this.sections.length; var11++) {
            if ((var2 & 1 << var11) != 0 && this.sections[var11] != null) {
                ChunkNibbleStorage var17 = this.sections[var11].getBlockLightStorage();
                System.arraycopy(var1, var5, var17.getData(), 0, var17.getData().length);
                var5 += var17.getData().length;
            }
        }

        if (var6) {
            for (int var12 = 0; var12 < this.sections.length; var12++) {
                if ((var2 & 1 << var12) != 0 && this.sections[var12] != null) {
                    ChunkNibbleStorage var18 = this.sections[var12].getSkyLightStorage();
                    System.arraycopy(var1, var5, var18.getData(), 0, var18.getData().length);
                    var5 += var18.getData().length;
                }
            }
        }

        for (int var13 = 0; var13 < this.sections.length; var13++) {
            if ((var3 & 1 << var13) != 0) {
                if (this.sections[var13] == null) {
                    var5 += 2048;
                } else {
                    ChunkNibbleStorage var19 = this.sections[var13].getBlockIdsUpperStorage();
                    if (var19 == null) {
                        var19 = this.sections[var13].clearBlockIdsUpper();
                    }

                    System.arraycopy(var1, var5, var19.getData(), 0, var19.getData().length);
                    var5 += var19.getData().length;
                }
            } else if (var4 && this.sections[var13] != null && this.sections[var13].getBlockIdsUpperStorage() != null) {
                this.sections[var13].removeBlockIdsUpper();
            }
        }

        if (var4) {
            System.arraycopy(var1, var5, this.biomes, 0, this.biomes.length);
            var5 += this.biomes.length;
        }

        for (int var14 = 0; var14 < this.sections.length; var14++) {
            if (this.sections[var14] != null && (var2 & 1 << var14) != 0) {
                this.sections[var14].validateBlockCounters();
            }
        }

        this.lightPopulated = true;
        this.terrainPopulated = true;
        this.populateHeightMapOnly();

        for (BlockEntity var20 : this.blockEntities.values()) {
            var20.clearBlockCache();
        }
    }

    public byte[] getBiomes() {
        return this.biomes;
    }

    public void setBiomes(byte[] var1) {
        if (this.biomes.length != var1.length) {
            LOGGER.warn("Could not set level chunk biomes, array length is " + var1.length + " instead of " + this.biomes.length);
        } else {
            for (int var2 = 0; var2 < this.biomes.length; var2++) {
                this.biomes[var2] = var1[var2];
            }
        }
    }

    public void resetBorderLightChecks() {
        this.nextBorderLightCheck = 0;
    }

    public void checkBorderLight() {
        BlockPos var1 = new BlockPos(this.chunkX << 4, 0, this.chunkZ << 4);

        for (int var2 = 0; var2 < 8; var2++) {
            if (this.nextBorderLightCheck >= 4096) {
                return;
            }

            int var3 = this.nextBorderLightCheck % 16;
            int var4 = this.nextBorderLightCheck / 16 % 16;
            int var5 = this.nextBorderLightCheck / 256;
            this.nextBorderLightCheck++;

            for (int var6 = 0; var6 < 16; var6++) {
                BlockPos var7 = var1.add(var4, (var3 << 4) + var6, var5);
                boolean var8 = var6 == 0 || var6 == 15 || var4 == 0 || var4 == 15 || var5 == 0 || var5 == 15;
                if (this.sections[var3] == null && var8
                    || this.sections[var3] != null && this.sections[var3].getBlock(var4, var6, var5).getMaterial() == Material.AIR) {
                    for (Direction var12 : Direction.values()) {
                        BlockPos var13 = var7.offset(var12);
                        if (this.world.getBlock(var13).getLight() > 0) {
                            this.world.checkLight(var13);
                        }
                    }

                    this.world.checkLight(var7);
                }
            }
        }
    }

    public void populateLight() {
        this.terrainPopulated = true;
        this.lightPopulated = true;
        BlockPos var1 = new BlockPos(this.chunkX << 4, 0, this.chunkZ << 4);
        if (!this.world.dimension.hasNoSky()) {
            if (this.world.isAreaLoaded(var1.add(-1, 0, -1), var1.add(1, 63, 1))) {
                for (int var2 = 0; var2 < 16; var2++) {
                    for (int var3 = 0; var3 < 16; var3++) {
                        if (!this.checkLightAt(var2, var3)) {
                            this.lightPopulated = false;
                            break;
                        }
                    }
                }

                if (this.lightPopulated) {
                    for (Direction var5 : Direction__Plane.HORIZONTAL.get()) {
                        int var6 = var5.getAxisDirection() == Direction__AxisDirection.POSITIVE ? 16 : 1;
                        this.world.getChunk(var1.offset(var5, var6)).checkBorderLight(var5.getOpposite());
                    }
                }
            } else {
                this.lightPopulated = false;
            }
        }
    }

    private void checkBorderLight(Direction var1) {
        if (this.terrainPopulated) {
            if (var1 == Direction.EAST) {
                for (int var2 = 0; var2 < 16; var2++) {
                    this.checkLightAt(15, var2);
                }
            } else if (var1 == Direction.WEST) {
                for (int var3 = 0; var3 < 16; var3++) {
                    this.checkLightAt(0, var3);
                }
            } else if (var1 == Direction.SOUTH) {
                for (int var4 = 0; var4 < 16; var4++) {
                    this.checkLightAt(var4, 15);
                }
            } else if (var1 == Direction.NORTH) {
                for (int var5 = 0; var5 < 16; var5++) {
                    this.checkLightAt(var5, 0);
                }
            }
        }
    }

    private boolean checkLightAt(int var1, int var2) {
        BlockPos var3 = new BlockPos(this.chunkX << 4, 0, this.chunkZ << 4);
        int var4 = this.getHighestSectionOffset();
        boolean var5 = false;
        boolean var6 = false;

        int var7;
        for (var7 = var4 + 16 - 1; var7 > 63 || var7 > 0 && !var6; var7--) {
            BlockPos var8 = var3.add(var1, var7, var2);
            int var9 = this.getOpacity(var8);
            if (var9 == 255 && var7 < 63) {
                var6 = true;
            }

            if (!var5 && var9 > 0) {
                var5 = true;
            } else if (var5 && var9 == 0 && !this.world.checkLight(var8)) {
                return false;
            }
        }

        for (; var7 > 0; var7--) {
            BlockPos var10 = var3.add(var1, var7, var2);
            if (this.getBlock(var10).getLight() > 0) {
                this.world.checkLight(var10);
            }
        }

        return true;
    }

    public boolean isLoaded() {
        return this.loaded;
    }

    @Environment(EnvType.CLIENT)
    public void setLoaded(boolean var1) {
        this.loaded = var1;
    }

    public World getWorld() {
        return this.world;
    }

    public int[] getHeightMap() {
        return this.heightMap;
    }

    public void setHeightMap(int[] var1) {
        if (this.heightMap.length != var1.length) {
            LOGGER.warn("Could not set level chunk heightmap, array length is " + var1.length + " instead of " + this.heightMap.length);
        } else {
            for (int var2 = 0; var2 < this.heightMap.length; var2++) {
                this.heightMap[var2] = var1[var2];
            }
        }
    }

    public Map getBlockEntities() {
        return this.blockEntities;
    }

    public List[] getEntities() {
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

    public void setDirty(boolean var1) {
        this.dirty = var1;
    }

    public void setHasEntities(boolean var1) {
        this.lastSaveHadEntities = var1;
    }

    public void setLastSaveTime(long var1) {
        this.lastSaveTime = var1;
    }

    public int getLowestHeight() {
        return this.lowestHeight;
    }

    public long getInhabitedTime() {
        return this.inhabitedTime;
    }

    public void setInhabitedTime(long var1) {
        this.inhabitedTime = var1;
    }
}

