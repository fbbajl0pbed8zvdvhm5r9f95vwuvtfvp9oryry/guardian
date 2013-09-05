package net.minecraft.world.chunk;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFilter;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;

public class WorldChunk {
    public static boolean hasSkyLight;
    private WorldChunkSection[] sections = new WorldChunkSection[16];
    private byte[] biomes = new byte[256];
    public int[] precipitationHeight = new int[256];
    public boolean[] recheckGap = new boolean[256];
    public boolean loaded;
    public World world;
    public int[] heightMap;
    public final int chunkX;
    public final int chunkZ;
    private boolean recheckGaps;
    public Map blockEntities = new HashMap();
    public List[] entities;
    public boolean terrainPopulated;
    public boolean lightPopulated;
    public boolean hasTicked;
    public boolean dirty;
    public boolean lastSaveHadEntities;
    public long lastSaveTime;
    public boolean full;
    public int lowestHeight;
    public long inhabitedTime;
    private int nextBorderLightCheck = 4096;

    public WorldChunk(World var1, int var2, int var3) {
        this.entities = new List[16];
        this.world = var1;
        this.chunkX = var2;
        this.chunkZ = var3;
        this.heightMap = new int[256];

        for (int var4 = 0; var4 < this.entities.length; var4++) {
            this.entities[var4] = new ArrayList();
        }

        Arrays.fill(this.precipitationHeight, -999);
        Arrays.fill(this.biomes, (byte)-1);
    }

    public WorldChunk(World var1, byte[] var2, int var3, int var4) {
        this(var1, var3, var4);
        int var5 = var2.length / 256;
        boolean var6 = !var1.dimension.noSky;

        for (int var7 = 0; var7 < 16; var7++) {
            for (int var8 = 0; var8 < 16; var8++) {
                for (int var9 = 0; var9 < var5; var9++) {
                    Block var10 = Block.byId(var2[var7 << 11 | var8 << 7 | var9]);
                    if (var10 != null) {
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

    public WorldChunk(World var1, byte[] var2, byte[] var3, int var4, int var5) {
        this(var1, var4, var5);
        int var6 = var2.length / 256;
        boolean var7 = !var1.dimension.noSky;

        for (int var8 = 0; var8 < 16; var8++) {
            for (int var9 = 0; var9 < 16; var9++) {
                for (int var10 = 0; var10 < var6; var10++) {
                    int var11 = var8 * var6 * 16 | var9 * var6 | var10;
                    Block var12 = Block.byId(var2[var11]);
                    if (var12 != null) {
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
    public void populateHeightMapOnly() {
        int var1 = this.getHighestSectionOffset();
        this.lowestHeight = Integer.MAX_VALUE;

        for (int var2 = 0; var2 < 16; var2++) {
            for (int var3 = 0; var3 < 16; var3++) {
                this.precipitationHeight[var2 + (var3 << 4)] = -999;

                for (int var4 = var1 + 16 - 1; var4 > 0; var4--) {
                    Block var5 = this.getBlockAt(var2, var4 - 1, var3);
                    if (Block.getOpacity(var5) != 0) {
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

                if (!this.world.dimension.noSky) {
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
                                this.world.notifyLightChanged((this.chunkX << 4) + var2, var5, (this.chunkZ << 4) + var3);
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
        if (this.world.isAreaLoaded(this.chunkX * 16 + 8, 0, this.chunkZ * 16 + 8, 16)) {
            for (int var2 = 0; var2 < 16; var2++) {
                for (int var3 = 0; var3 < 16; var3++) {
                    if (this.recheckGap[var2 + var3 * 16]) {
                        this.recheckGap[var2 + var3 * 16] = false;
                        int var4 = this.getHeight(var2, var3);
                        int var5 = this.chunkX * 16 + var2;
                        int var6 = this.chunkZ * 16 + var3;
                        int var7 = this.world.getLowestHeight(var5 - 1, var6);
                        int var8 = this.world.getLowestHeight(var5 + 1, var6);
                        int var9 = this.world.getLowestHeight(var5, var6 - 1);
                        int var10 = this.world.getLowestHeight(var5, var6 + 1);
                        if (var8 < var7) {
                            var7 = var8;
                        }

                        if (var9 < var7) {
                            var7 = var9;
                        }

                        if (var10 < var7) {
                            var7 = var10;
                        }

                        this.lightGap(var5, var6, var7);
                        this.lightGap(var5 - 1, var6, var4);
                        this.lightGap(var5 + 1, var6, var4);
                        this.lightGap(var5, var6 - 1, var4);
                        this.lightGap(var5, var6 + 1, var4);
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
        int var4 = this.world.getHeight(var1, var2);
        if (var4 > var3) {
            this.updateSkyLight(var1, var2, var3, var4 + 1);
        } else if (var4 < var3) {
            this.updateSkyLight(var1, var2, var4, var3 + 1);
        }
    }

    private void updateSkyLight(int var1, int var2, int var3, int var4) {
        if (var4 > var3 && this.world.isAreaLoaded(var1, 0, var2, 16)) {
            for (int var5 = var3; var5 < var4; var5++) {
                this.world.updateLight(LightType.SKY, var1, var5, var2);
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
            if (!this.world.dimension.noSky) {
                if (var5 < var4) {
                    for (int var12 = var5; var12 < var4; var12++) {
                        WorldChunkSection var15 = this.sections[var12 >> 4];
                        if (var15 != null) {
                            var15.setSkyLight(var1, var12 & 15, var3, 15);
                            this.world.notifyLightChanged((this.chunkX << 4) + var1, var12, (this.chunkZ << 4) + var3);
                        }
                    }
                } else {
                    for (int var8 = var4; var8 < var5; var8++) {
                        WorldChunkSection var9 = this.sections[var8 >> 4];
                        if (var9 != null) {
                            var9.setSkyLight(var1, var8 & 15, var3, 0);
                            this.world.notifyLightChanged((this.chunkX << 4) + var1, var8, (this.chunkZ << 4) + var3);
                        }
                    }
                }

                int var13 = 15;

                while (var5 > 0 && var13 > 0) {
                    int var16 = this.getOpacityAt(var1, --var5, var3);
                    if (var16 == 0) {
                        var16 = 1;
                    }

                    var13 -= var16;
                    if (var13 < 0) {
                        var13 = 0;
                    }

                    WorldChunkSection var10 = this.sections[var5 >> 4];
                    if (var10 != null) {
                        var10.setSkyLight(var1, var5 & 15, var3, var13);
                    }
                }
            }

            int var14 = this.heightMap[var3 << 4 | var1];
            int var17 = var4;
            int var18 = var14;
            if (var18 < var17) {
                int var11 = var17;
                var17 = var18;
                var18 = var11;
            }

            if (var14 < this.lowestHeight) {
                this.lowestHeight = var14;
            }

            if (!this.world.dimension.noSky) {
                this.updateSkyLight(var6 - 1, var7, var17, var18);
                this.updateSkyLight(var6 + 1, var7, var17, var18);
                this.updateSkyLight(var6, var7 - 1, var17, var18);
                this.updateSkyLight(var6, var7 + 1, var17, var18);
                this.updateSkyLight(var6, var7, var17, var18);
            }

            this.dirty = true;
        }
    }

    public int getOpacityAt(int var1, int var2, int var3) {
        return Block.getOpacity(this.getBlockAt(var1, var2, var3));
    }

    public Block getBlockAt(int var1, int var2, int var3) {
        Block var4 = null;
        if (var2 >> 4 < this.sections.length) {
            WorldChunkSection var5 = this.sections[var2 >> 4];
            if (var5 != null) {
                try {
                    var4 = var5.getBlock(var1, var2 & 15, var3);
                } catch (Throwable var9) {
                    CrashReport var7 = CrashReport.of(var9, "Getting tile");
                    CrashReportCategory var8 = var7.addCategory("Tile being got");
                    var8.add("Location", new WorldChunk__1365692(this, var1, var2, var3));
                    throw new CrashException(var7);
                }
            }
        }

        return var4;
    }

    public int getBlockMetadataAt(int var1, int var2, int var3) {
        if (var2 >> 4 >= this.sections.length) {
            return 0;
        }

        WorldChunkSection var4 = this.sections[var2 >> 4];
        return var4 != null ? var4.getBlockMetadata(var1, var2 & 15, var3) : 0;
    }

    public boolean setBlockWithMetadataAt(int var1, int var2, int var3, Block var4, int var5) {
        int var6 = var3 << 4 | var1;
        if (var2 >= this.precipitationHeight[var6] - 1) {
            this.precipitationHeight[var6] = -999;
        }

        int var7 = this.heightMap[var6];
        Block var8 = this.getBlockAt(var1, var2, var3);
        int var9 = this.getBlockMetadataAt(var1, var2, var3);
        if (var8 == var4 && var9 == var5) {
            return false;
        }

        WorldChunkSection var10 = this.sections[var2 >> 4];
        boolean var11 = false;
        if (var10 == null) {
            if (var4 == null) {
                return false;
            }

            var10 = this.sections[var2 >> 4] = new WorldChunkSection(var2 >> 4 << 4, !this.world.dimension.noSky);
            var11 = var2 >= var7;
        }

        int var12 = this.chunkX * 16 + var1;
        int var13 = this.chunkZ * 16 + var3;
        if (var8 != null && !this.world.isMultiplayer) {
            var8.beforeRemoved(this.world, var12, var2, var13, var9);
        }

        var10.setBlock(var1, var2 & 15, var3, var4);
        if (var8 != null) {
            if (!this.world.isMultiplayer) {
                var8.onRemoved(this.world, var12, var2, var13, var8, var9);
            } else if (var8 instanceof BlockEntityProvider && var8 != var4) {
                this.world.removeBlockEntity(var12, var2, var13);
            }
        }

        if (var10.getBlock(var1, var2 & 15, var3) != var4) {
            return false;
        }

        var10.setBlockMetadata(var1, var2 & 15, var3, var5);
        if (var11) {
            this.populateHeightMap();
        } else {
            int var14 = Block.getOpacity(var4);
            int var15 = Block.getOpacity(var8);
            if (var14 > 0) {
                if (var2 >= var7) {
                    this.updateHeightMap(var1, var2 + 1, var3);
                }
            } else if (var2 == var7 - 1) {
                this.updateHeightMap(var1, var2, var3);
            }

            if (var14 != var15
                && (var14 < var15 || this.getLightAt(LightType.SKY, var1, var2, var3) > 0 || this.getLightAt(LightType.BLOCK, var1, var2, var3) > 0)) {
                this.recheckGap(var1, var3);
            }
        }

        if (var4 != null) {
            if (!this.world.isMultiplayer) {
                var4.onAdded(this.world, var12, var2, var13);
            }

            if (var4 instanceof BlockEntityProvider) {
                BlockEntity var16 = this.getBlockEntityAt(var1, var2, var3);
                if (var16 == null) {
                    var16 = ((BlockEntityProvider)var4).createBlockEntity(this.world, var5);
                    this.world.setBlockEntity(var12, var2, var13, var16);
                }

                if (var16 != null) {
                    var16.clearBlockCache();
                }
            }
        } else if (var8 != null && var8 instanceof BlockEntityProvider) {
            BlockEntity var17 = this.getBlockEntityAt(var1, var2, var3);
            if (var17 != null) {
                var17.clearBlockCache();
            }
        }

        this.dirty = true;
        return true;
    }

    public boolean setBlockMetadataAt(int var1, int var2, int var3, int var4) {
        WorldChunkSection var5 = this.sections[var2 >> 4];
        if (var5 == null) {
            return false;
        }

        int var6 = var5.getBlockMetadata(var1, var2 & 15, var3);
        if (var6 == var4) {
            return false;
        }

        this.dirty = true;
        var5.setBlockMetadata(var1, var2 & 15, var3, var4);
        if (var5.getBlock(var1, var2 & 15, var3) instanceof BlockEntityProvider) {
            BlockEntity var7 = this.getBlockEntityAt(var1, var2, var3);
            if (var7 != null) {
                var7.clearBlockCache();
                var7.metadata = var4;
            }
        }

        return true;
    }

    public int getLightAt(LightType var1, int var2, int var3, int var4) {
        WorldChunkSection var5 = this.sections[var3 >> 4];
        if (var5 == null) {
            return this.hasSkyAccessAt(var2, var3, var4) ? var1.defaultValue : 0;
        } else if (var1 == LightType.SKY) {
            return this.world.dimension.noSky ? 0 : var5.getSkyLight(var2, var3 & 15, var4);
        } else {
            return var1 == LightType.BLOCK ? var5.getBlockLight(var2, var3 & 15, var4) : var1.defaultValue;
        }
    }

    public void setLightAt(LightType var1, int var2, int var3, int var4, int var5) {
        WorldChunkSection var6 = this.sections[var3 >> 4];
        if (var6 == null) {
            var6 = this.sections[var3 >> 4] = new WorldChunkSection(var3 >> 4 << 4, !this.world.dimension.noSky);
            this.populateHeightMap();
        }

        this.dirty = true;
        if (var1 == LightType.SKY) {
            if (!this.world.dimension.noSky) {
                var6.setSkyLight(var2, var3 & 15, var4, var5);
            }
        } else if (var1 == LightType.BLOCK) {
            var6.setBlockLight(var2, var3 & 15, var4, var5);
        }
    }

    public int getActualLightAt(int var1, int var2, int var3, int var4) {
        WorldChunkSection var5 = this.sections[var2 >> 4];
        if (var5 == null) {
            return !this.world.dimension.noSky && var4 < LightType.SKY.defaultValue ? LightType.SKY.defaultValue - var4 : 0;
        }

        int var6 = this.world.dimension.noSky ? 0 : var5.getSkyLight(var1, var2 & 15, var3);
        if (var6 > 0) {
            hasSkyLight = true;
        }

        var6 -= var4;
        int var7 = var5.getBlockLight(var1, var2 & 15, var3);
        if (var7 > var6) {
            var6 = var7;
        }

        return var6;
    }

    public void addEntity(Entity var1) {
        this.lastSaveHadEntities = true;
        int var2 = MathHelper.floor(var1.x / 16.0);
        int var3 = MathHelper.floor(var1.z / 16.0);
        if (var2 != this.chunkX || var3 != this.chunkZ) {
            this.world.getLogger().severe("Wrong location! " + var1);
            Thread.dumpStack();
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

    public boolean hasSkyAccessAt(int var1, int var2, int var3) {
        return var2 >= this.heightMap[var3 << 4 | var1];
    }

    public BlockEntity getBlockEntityAt(int var1, int var2, int var3) {
        BlockPos var4 = new BlockPos(var1, var2, var3);
        BlockEntity var5 = (BlockEntity)this.blockEntities.get(var4);
        if (var5 == null) {
            Block var6 = this.getBlockAt(var1, var2, var3);
            if (var6 == null || !var6.hasBlockEntity()) {
                return null;
            }

            if (var5 == null) {
                var5 = ((BlockEntityProvider)var6).createBlockEntity(this.world, this.getBlockMetadataAt(var1, var2, var3));
                this.world.setBlockEntity(this.chunkX * 16 + var1, var2, this.chunkZ * 16 + var3, var5);
            }

            var5 = (BlockEntity)this.blockEntities.get(var4);
        }

        if (var5 != null && var5.isRemoved()) {
            this.blockEntities.remove(var4);
            return null;
        } else {
            return var5;
        }
    }

    public void addBlockEntity(BlockEntity var1) {
        int var2 = var1.x - this.chunkX * 16;
        int var3 = var1.y;
        int var4 = var1.z - this.chunkZ * 16;
        this.setBlockEntityAt(var2, var3, var4, var1);
        if (this.loaded) {
            this.world.blockEntities.add(var1);
        }
    }

    public void setBlockEntityAt(int var1, int var2, int var3, BlockEntity var4) {
        BlockPos var5 = new BlockPos(var1, var2, var3);
        var4.setWorld(this.world);
        var4.x = this.chunkX * 16 + var1;
        var4.y = var2;
        var4.z = this.chunkZ * 16 + var3;
        if (this.getBlockAt(var1, var2, var3) != null && this.getBlockAt(var1, var2, var3) instanceof BlockEntityProvider) {
            if (this.blockEntities.containsKey(var5)) {
                ((BlockEntity)this.blockEntities.get(var5)).markRemoved();
            }

            var4.cancelRemoval();
            this.blockEntities.put(var5, var4);
        }
    }

    public void removeBlockEntityAt(int var1, int var2, int var3) {
        BlockPos var4 = new BlockPos(var1, var2, var3);
        if (this.loaded) {
            BlockEntity var5 = (BlockEntity)this.blockEntities.remove(var4);
            if (var5 != null) {
                var5.markRemoved();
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

    public void getEntities(Entity var1, Box var2, List var3, EntityFilter var4) {
        int var5 = MathHelper.floor((var2.minY - 2.0) / 16.0);
        int var6 = MathHelper.floor((var2.maxY + 2.0) / 16.0);
        var5 = MathHelper.clamp(var5, 0, this.entities.length - 1);
        var6 = MathHelper.clamp(var6, 0, this.entities.length - 1);

        for (int var7 = var5; var7 <= var6; var7++) {
            List var8 = this.entities[var7];

            for (int var9 = 0; var9 < var8.size(); var9++) {
                Entity var10 = (Entity)var8.get(var9);
                if (var10 != var1 && var10.shape.intersects(var2) && (var4 == null || var4.apply(var10))) {
                    var3.add(var10);
                    Entity[] var11 = var10.getParts();
                    if (var11 != null) {
                        for (int var12 = 0; var12 < var11.length; var12++) {
                            var10 = var11[var12];
                            if (var10 != var1 && var10.shape.intersects(var2) && (var4 == null || var4.apply(var10))) {
                                var3.add(var10);
                            }
                        }
                    }
                }
            }
        }
    }

    public void getEntitiesOfType(Class var1, Box var2, List var3, EntityFilter var4) {
        int var5 = MathHelper.floor((var2.minY - 2.0) / 16.0);
        int var6 = MathHelper.floor((var2.maxY + 2.0) / 16.0);
        var5 = MathHelper.clamp(var5, 0, this.entities.length - 1);
        var6 = MathHelper.clamp(var6, 0, this.entities.length - 1);

        for (int var7 = var5; var7 <= var6; var7++) {
            List var8 = this.entities[var7];

            for (int var9 = 0; var9 < var8.size(); var9++) {
                Entity var10 = (Entity)var8.get(var9);
                if (var1.isAssignableFrom(var10.getClass()) && var10.shape.intersects(var2) && (var4 == null || var4.apply(var10))) {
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
        if (!this.terrainPopulated && var1.hasChunk(var3 + 1, var4 + 1) && var1.hasChunk(var3, var4 + 1) && var1.hasChunk(var3 + 1, var4)) {
            var1.populateChunk(var2, var3, var4);
        }

        if (var1.hasChunk(var3 - 1, var4)
            && !var1.getChunk(var3 - 1, var4).terrainPopulated
            && var1.hasChunk(var3 - 1, var4 + 1)
            && var1.hasChunk(var3, var4 + 1)
            && var1.hasChunk(var3 - 1, var4 + 1)) {
            var1.populateChunk(var2, var3 - 1, var4);
        }

        if (var1.hasChunk(var3, var4 - 1)
            && !var1.getChunk(var3, var4 - 1).terrainPopulated
            && var1.hasChunk(var3 + 1, var4 - 1)
            && var1.hasChunk(var3 + 1, var4 - 1)
            && var1.hasChunk(var3 + 1, var4)) {
            var1.populateChunk(var2, var3, var4 - 1);
        }

        if (var1.hasChunk(var3 - 1, var4 - 1)
            && !var1.getChunk(var3 - 1, var4 - 1).terrainPopulated
            && var1.hasChunk(var3, var4 - 1)
            && var1.hasChunk(var3 - 1, var4)) {
            var1.populateChunk(var2, var3 - 1, var4 - 1);
        }
    }

    public int getPrecipitationHeightAt(int var1, int var2) {
        int var3 = var1 | var2 << 4;
        int var4 = this.precipitationHeight[var3];
        if (var4 == -999) {
            int var5 = this.getHighestSectionOffset() + 15;
            var4 = -1;

            while (var5 > 0 && var4 == -1) {
                Block var6 = this.getBlockAt(var1, var5, var2);
                Material var7 = var6 == null ? Material.AIR : var6.material;
                if (!var7.blocksMovement() && !var7.isLiquid()) {
                    var5--;
                } else {
                    var4 = var5 + 1;
                }
            }

            this.precipitationHeight[var3] = var4;
        }

        return var4;
    }

    public void tick(boolean var1) {
        if (this.recheckGaps && !this.world.dimension.noSky && !var1) {
            this.lightGaps(this.world.isMultiplayer);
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
        this.sections = var1;
    }

    public Biome getBiomeAt(int var1, int var2, BiomeSource var3) {
        int var4 = this.biomes[var2 << 4 | var1] & 255;
        if (var4 == 255) {
            Biome var5 = var3.getBiome((this.chunkX << 4) + var1, (this.chunkZ << 4) + var2);
            var4 = var5.id;
            this.biomes[var2 << 4 | var1] = (byte)(var4 & 0xFF);
        }

        return Biome.BY_ID[var4] == null ? Biome.PLAINS : Biome.BY_ID[var4];
    }

    @Environment(EnvType.CLIENT)
    public void update(byte[] var1, int var2, int var3, boolean var4) {
        int var5 = 0;
        boolean var6 = !this.world.dimension.noSky;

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
                System.arraycopy(var1, var5, var16.data, 0, var16.data.length);
                var5 += var16.data.length;
            }
        }

        for (int var11 = 0; var11 < this.sections.length; var11++) {
            if ((var2 & 1 << var11) != 0 && this.sections[var11] != null) {
                ChunkNibbleStorage var17 = this.sections[var11].getBlockLightStorage();
                System.arraycopy(var1, var5, var17.data, 0, var17.data.length);
                var5 += var17.data.length;
            }
        }

        if (var6) {
            for (int var12 = 0; var12 < this.sections.length; var12++) {
                if ((var2 & 1 << var12) != 0 && this.sections[var12] != null) {
                    ChunkNibbleStorage var18 = this.sections[var12].getSkyLightStorage();
                    System.arraycopy(var1, var5, var18.data, 0, var18.data.length);
                    var5 += var18.data.length;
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

                    System.arraycopy(var1, var5, var19.data, 0, var19.data.length);
                    var5 += var19.data.length;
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
        this.biomes = var1;
    }

    public void resetBorderLightChecks() {
        this.nextBorderLightCheck = 0;
    }

    public void checkBorderLight() {
        for (int var1 = 0; var1 < 8; var1++) {
            if (this.nextBorderLightCheck >= 4096) {
                return;
            }

            int var2 = this.nextBorderLightCheck % 16;
            int var3 = this.nextBorderLightCheck / 16 % 16;
            int var4 = this.nextBorderLightCheck / 256;
            this.nextBorderLightCheck++;
            int var5 = (this.chunkX << 4) + var3;
            int var6 = (this.chunkZ << 4) + var4;

            for (int var7 = 0; var7 < 16; var7++) {
                int var8 = (var2 << 4) + var7;
                if (this.sections[var2] == null && (var7 == 0 || var7 == 15 || var3 == 0 || var3 == 15 || var4 == 0 || var4 == 15)
                    || this.sections[var2] != null && this.sections[var2].getBlock(var3, var7, var4) == null) {
                    if (Block.getLight(this.world.getBlock(var5, var8 - 1, var6)) > 0) {
                        this.world.checkLight(var5, var8 - 1, var6);
                    }

                    if (Block.getLight(this.world.getBlock(var5, var8 + 1, var6)) > 0) {
                        this.world.checkLight(var5, var8 + 1, var6);
                    }

                    if (Block.getLight(this.world.getBlock(var5 - 1, var8, var6)) > 0) {
                        this.world.checkLight(var5 - 1, var8, var6);
                    }

                    if (Block.getLight(this.world.getBlock(var5 + 1, var8, var6)) > 0) {
                        this.world.checkLight(var5 + 1, var8, var6);
                    }

                    if (Block.getLight(this.world.getBlock(var5, var8, var6 - 1)) > 0) {
                        this.world.checkLight(var5, var8, var6 - 1);
                    }

                    if (Block.getLight(this.world.getBlock(var5, var8, var6 + 1)) > 0) {
                        this.world.checkLight(var5, var8, var6 + 1);
                    }

                    this.world.checkLight(var5, var8, var6);
                }
            }
        }
    }

    public void populateLight() {
        this.terrainPopulated = true;
        this.lightPopulated = true;
        if (!this.world.dimension.noSky) {
            if (this.world.isAreaLoaded(this.chunkX * 16 - 1, 0, this.chunkZ * 16 - 1, this.chunkX * 16 + 1, 63, this.chunkZ * 16 + 1)) {
                for (int var1 = 0; var1 < 16; var1++) {
                    for (int var2 = 0; var2 < 16; var2++) {
                        if (!this.checkLightAt(var1, var2)) {
                            this.lightPopulated = false;
                            break;
                        }
                    }
                }

                if (this.lightPopulated) {
                    WorldChunk var3 = this.world.getChunk(this.chunkX * 16 - 1, this.chunkZ * 16);
                    var3.checkBorderLight(3);
                    var3 = this.world.getChunk(this.chunkX * 16 + 16, this.chunkZ * 16);
                    var3.checkBorderLight(1);
                    var3 = this.world.getChunk(this.chunkX * 16, this.chunkZ * 16 - 1);
                    var3.checkBorderLight(0);
                    var3 = this.world.getChunk(this.chunkX * 16, this.chunkZ * 16 + 16);
                    var3.checkBorderLight(2);
                }
            } else {
                this.lightPopulated = false;
            }
        }
    }

    private void checkBorderLight(int var1) {
        if (this.terrainPopulated) {
            if (var1 == 3) {
                for (int var2 = 0; var2 < 16; var2++) {
                    this.checkLightAt(15, var2);
                }
            } else if (var1 == 1) {
                for (int var3 = 0; var3 < 16; var3++) {
                    this.checkLightAt(0, var3);
                }
            } else if (var1 == 0) {
                for (int var4 = 0; var4 < 16; var4++) {
                    this.checkLightAt(var4, 15);
                }
            } else if (var1 == 2) {
                for (int var5 = 0; var5 < 16; var5++) {
                    this.checkLightAt(var5, 0);
                }
            }
        }
    }

    private boolean checkLightAt(int var1, int var2) {
        int var3 = this.getHighestSectionOffset();
        boolean var4 = false;
        boolean var5 = false;

        int var6;
        for (var6 = var3 + 16 - 1; var6 > 63 || var6 > 0 && !var5; var6--) {
            int var7 = this.getOpacityAt(var1, var6, var2);
            if (var7 == 255 && var6 < 63) {
                var5 = true;
            }

            if (!var4 && var7 > 0) {
                var4 = true;
            } else if (var4 && var7 == 0 && !this.world.checkLight(this.chunkX * 16 + var1, var6, this.chunkZ * 16 + var2)) {
                return false;
            }
        }

        for (; var6 > 0; var6--) {
            if (Block.getLight(this.getBlockAt(var1, var6, var2)) > 0) {
                this.world.checkLight(this.chunkX * 16 + var1, var6, this.chunkZ * 16 + var2);
            }
        }

        return true;
    }
}

