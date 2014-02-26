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
import net.minecraft.block.BlockEntityProvider;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.predicate.EntityPredicate;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.crash.provider.class_1768;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.LayeredBiomeSource;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Chunk {
    private static final Logger LOGGER = LogManager.getLogger();
    public static boolean field_4724;
    private ChunkSection[] chunkSections = new ChunkSection[16];
    private byte[] biomeArray = new byte[256];
    public int[] surfaceCache = new int[256];
    /**
     * A list of columns which need their skylight to be checked
     */
    public boolean[] columnSkyLightOutdated = new boolean[256];
    public boolean loaded;
    public World world;
    public int[] heightmap;
    public final int chunkX;
    public final int chunkZ;
    private boolean isSkyLightOutdated;
    public Map blockEntities = new HashMap();
    public List[] entities;
    public boolean terrainPopulated;
    public boolean lightPopulated;
    public boolean blockEntitiesPopulated;
    public boolean modified;
    public boolean containsEntities;
    public long lastSaveTime;
    public boolean field_4738;
    public int minimumHeightmap;
    public long inhabitedTime;
    private int field_4743 = 4096;

    public Chunk(World var1, int var2, int var3) {
        this.entities = new List[16];
        this.world = var1;
        this.chunkX = var2;
        this.chunkZ = var3;
        this.heightmap = new int[256];

        for (int var4 = 0; var4 < this.entities.length; var4++) {
            this.entities[var4] = new ArrayList();
        }

        Arrays.fill(this.surfaceCache, -999);
        Arrays.fill(this.biomeArray, (byte)-1);
    }

    public Chunk(World var1, Block[] var2, int var3, int var4) {
        this(var1, var3, var4);
        int var5 = var2.length / 256;
        boolean var6 = !var1.dimension.hasNoSkylight;

        for (int var7 = 0; var7 < 16; var7++) {
            for (int var8 = 0; var8 < 16; var8++) {
                for (int var9 = 0; var9 < var5; var9++) {
                    Block var10 = var2[var7 << 11 | var8 << 7 | var9];
                    if (var10 != null && var10.getMaterial() != Material.AIR) {
                        int var11 = var9 >> 4;
                        if (this.chunkSections[var11] == null) {
                            this.chunkSections[var11] = new ChunkSection(var11 << 4, var6);
                        }

                        this.chunkSections[var11].method_3927(var7, var9 & 15, var8, var10);
                    }
                }
            }
        }
    }

    public Chunk(World var1, Block[] var2, byte[] var3, int var4, int var5) {
        this(var1, var4, var5);
        int var6 = var2.length / 256;
        boolean var7 = !var1.dimension.hasNoSkylight;

        for (int var8 = 0; var8 < 16; var8++) {
            for (int var9 = 0; var9 < 16; var9++) {
                for (int var10 = 0; var10 < var6; var10++) {
                    int var11 = var8 * var6 * 16 | var9 * var6 | var10;
                    Block var12 = var2[var11];
                    if (var12 != null && var12 != Blocks.AIR) {
                        int var13 = var10 >> 4;
                        if (this.chunkSections[var13] == null) {
                            this.chunkSections[var13] = new ChunkSection(var13 << 4, var7);
                        }

                        this.chunkSections[var13].method_3927(var8, var10 & 15, var9, var12);
                        this.chunkSections[var13].setBlockData(var8, var10 & 15, var9, var3[var11]);
                    }
                }
            }
        }
    }

    public boolean isChunkEqual(int var1, int var2) {
        return var1 == this.chunkX && var2 == this.chunkZ;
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
    public void generateHeightmap() {
        int var1 = this.getHighestNonEmptySectionYOffset();
        this.minimumHeightmap = Integer.MAX_VALUE;

        for (int var2 = 0; var2 < 16; var2++) {
            for (int var3 = 0; var3 < 16; var3++) {
                this.surfaceCache[var2 + (var3 << 4)] = -999;

                for (int var4 = var1 + 16 - 1; var4 > 0; var4--) {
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

                for (int var4 = var1 + 16 - 1; var4 > 0; var4--) {
                    if (this.getBlockOpacity(var2, var4 - 1, var3) != 0) {
                        this.heightmap[var3 << 4 | var2] = var4;
                        if (var4 < this.minimumHeightmap) {
                            this.minimumHeightmap = var4;
                        }
                        break;
                    }
                }

                if (!this.world.dimension.hasNoSkylight) {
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
                                this.world.method_3724((this.chunkX << 4) + var2, var5, (this.chunkZ << 4) + var3);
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
        if (this.world.isRegionAroundLoaded(this.chunkX * 16 + 8, 0, this.chunkZ * 16 + 8, 16)) {
            for (int var2 = 0; var2 < 16; var2++) {
                for (int var3 = 0; var3 < 16; var3++) {
                    if (this.columnSkyLightOutdated[var2 + var3 * 16]) {
                        this.columnSkyLightOutdated[var2 + var3 * 16] = false;
                        int var4 = this.getHighestBlockY(var2, var3);
                        int var5 = this.chunkX * 16 + var2;
                        int var6 = this.chunkZ * 16 + var3;
                        int var7 = this.world.getMinimumChunkHeightmap(var5 - 1, var6);
                        int var8 = this.world.getMinimumChunkHeightmap(var5 + 1, var6);
                        int var9 = this.world.getMinimumChunkHeightmap(var5, var6 - 1);
                        int var10 = this.world.getMinimumChunkHeightmap(var5, var6 + 1);
                        if (var8 < var7) {
                            var7 = var8;
                        }

                        if (var9 < var7) {
                            var7 = var9;
                        }

                        if (var10 < var7) {
                            var7 = var10;
                        }

                        this.calculateSkyLightForColumn(var5, var6, var7);
                        this.calculateSkyLightForColumn(var5 - 1, var6, var4);
                        this.calculateSkyLightForColumn(var5 + 1, var6, var4);
                        this.calculateSkyLightForColumn(var5, var6 - 1, var4);
                        this.calculateSkyLightForColumn(var5, var6 + 1, var4);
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
        int var4 = this.world.getHighestBlockY(var1, var2);
        if (var4 > var3) {
            this.calculateSkyLightForRegion(var1, var2, var3, var4 + 1);
        } else if (var4 < var3) {
            this.calculateSkyLightForRegion(var1, var2, var4, var3 + 1);
        }
    }

    private void calculateSkyLightForRegion(int var1, int var2, int var3, int var4) {
        if (var4 > var3 && this.world.isRegionAroundLoaded(var1, 0, var2, 16)) {
            for (int var5 = var3; var5 < var4; var5++) {
                this.world.method_3678(LightType.SKY, var1, var5, var2);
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
            if (!this.world.dimension.hasNoSkylight) {
                if (var5 < var4) {
                    for (int var12 = var5; var12 < var4; var12++) {
                        ChunkSection var15 = this.chunkSections[var12 >> 4];
                        if (var15 != null) {
                            var15.setSkyLight(var1, var12 & 15, var3, 15);
                            this.world.method_3724((this.chunkX << 4) + var1, var12, (this.chunkZ << 4) + var3);
                        }
                    }
                } else {
                    for (int var8 = var4; var8 < var5; var8++) {
                        ChunkSection var9 = this.chunkSections[var8 >> 4];
                        if (var9 != null) {
                            var9.setSkyLight(var1, var8 & 15, var3, 0);
                            this.world.method_3724((this.chunkX << 4) + var1, var8, (this.chunkZ << 4) + var3);
                        }
                    }
                }

                int var13 = 15;

                while (var5 > 0 && var13 > 0) {
                    int var16 = this.getBlockOpacity(var1, --var5, var3);
                    if (var16 == 0) {
                        var16 = 1;
                    }

                    var13 -= var16;
                    if (var13 < 0) {
                        var13 = 0;
                    }

                    ChunkSection var10 = this.chunkSections[var5 >> 4];
                    if (var10 != null) {
                        var10.setSkyLight(var1, var5 & 15, var3, var13);
                    }
                }
            }

            int var14 = this.heightmap[var3 << 4 | var1];
            int var17 = var4;
            int var18 = var14;
            if (var18 < var17) {
                int var11 = var17;
                var17 = var18;
                var18 = var11;
            }

            if (var14 < this.minimumHeightmap) {
                this.minimumHeightmap = var14;
            }

            if (!this.world.dimension.hasNoSkylight) {
                this.calculateSkyLightForRegion(var6 - 1, var7, var17, var18);
                this.calculateSkyLightForRegion(var6 + 1, var7, var17, var18);
                this.calculateSkyLightForRegion(var6, var7 - 1, var17, var18);
                this.calculateSkyLightForRegion(var6, var7 + 1, var17, var18);
                this.calculateSkyLightForRegion(var6, var7, var17, var18);
            }

            this.modified = true;
        }
    }

    public int getBlockOpacity(int var1, int var2, int var3) {
        return this.getBlock(var1, var2, var3).getOpacity();
    }

    public Block getBlock(int var1, int var2, int var3) {
        Block var4 = Blocks.AIR;
        if (var2 >> 4 < this.chunkSections.length) {
            ChunkSection var5 = this.chunkSections[var2 >> 4];
            if (var5 != null) {
                try {
                    var4 = var5.getBlock(var1, var2 & 15, var3);
                } catch (Throwable var9) {
                    CrashReport var7 = CrashReport.create(var9, "Getting block");
                    CrashReportSection var8 = var7.addElement("Block being got");
                    var8.add("Location", new class_1768(this, var1, var2, var3));
                    throw new CrashException(var7);
                }
            }
        }

        return var4;
    }

    public int getBlockData(int var1, int var2, int var3) {
        if (var2 >> 4 >= this.chunkSections.length) {
            return 0;
        }

        ChunkSection var4 = this.chunkSections[var2 >> 4];
        return var4 != null ? var4.getBlockData(var1, var2 & 15, var3) : 0;
    }

    public boolean method_3881(int var1, int var2, int var3, Block var4, int var5) {
        int var6 = var3 << 4 | var1;
        if (var2 >= this.surfaceCache[var6] - 1) {
            this.surfaceCache[var6] = -999;
        }

        int var7 = this.heightmap[var6];
        Block var8 = this.getBlock(var1, var2, var3);
        int var9 = this.getBlockData(var1, var2, var3);
        if (var8 == var4 && var9 == var5) {
            return false;
        }

        ChunkSection var10 = this.chunkSections[var2 >> 4];
        boolean var11 = false;
        if (var10 == null) {
            if (var4 == Blocks.AIR) {
                return false;
            }

            var10 = this.chunkSections[var2 >> 4] = new ChunkSection(var2 >> 4 << 4, !this.world.dimension.hasNoSkylight);
            var11 = var2 >= var7;
        }

        int var12 = this.chunkX * 16 + var1;
        int var13 = this.chunkZ * 16 + var3;
        if (!this.world.isClient) {
            var8.method_464(this.world, var12, var2, var13, var9);
        }

        var10.method_3927(var1, var2 & 15, var3, var4);
        if (!this.world.isClient) {
            var8.method_411(this.world, var12, var2, var13, var8, var9);
        } else if (var8 instanceof BlockEntityProvider && var8 != var4) {
            this.world.method_3725(var12, var2, var13);
        }

        if (var10.getBlock(var1, var2 & 15, var3) != var4) {
            return false;
        }

        var10.setBlockData(var1, var2 & 15, var3, var5);
        if (var11) {
            this.calculateSkyLight();
        } else {
            int var14 = var4.getOpacity();
            int var15 = var8.getOpacity();
            if (var14 > 0) {
                if (var2 >= var7) {
                    this.lightBlock(var1, var2 + 1, var3);
                }
            } else if (var2 == var7 - 1) {
                this.lightBlock(var1, var2, var3);
            }

            if (var14 != var15
                && (var14 < var15 || this.method_3890(LightType.SKY, var1, var2, var3) > 0 || this.method_3890(LightType.BLOCK, var1, var2, var3) > 0)) {
                this.setColumnLightOutdated(var1, var3);
            }
        }

        if (var8 instanceof BlockEntityProvider) {
            BlockEntity var16 = this.getBlockEntity(var1, var2, var3);
            if (var16 != null) {
                var16.resetBlock();
            }
        }

        if (!this.world.isClient) {
            var4.breakNaturally(this.world, var12, var2, var13);
        }

        if (var4 instanceof BlockEntityProvider) {
            BlockEntity var17 = this.getBlockEntity(var1, var2, var3);
            if (var17 == null) {
                var17 = ((BlockEntityProvider)var4).createBlockEntity(this.world, var5);
                this.world.method_3603(var12, var2, var13, var17);
            }

            if (var17 != null) {
                var17.resetBlock();
            }
        }

        this.modified = true;
        return true;
    }

    public boolean method_3900(int var1, int var2, int var3, int var4) {
        ChunkSection var5 = this.chunkSections[var2 >> 4];
        if (var5 == null) {
            return false;
        }

        int var6 = var5.getBlockData(var1, var2 & 15, var3);
        if (var6 == var4) {
            return false;
        }

        this.modified = true;
        var5.setBlockData(var1, var2 & 15, var3, var4);
        if (var5.getBlock(var1, var2 & 15, var3) instanceof BlockEntityProvider) {
            BlockEntity var7 = this.getBlockEntity(var1, var2, var3);
            if (var7 != null) {
                var7.resetBlock();
                var7.dataValue = var4;
            }
        }

        return true;
    }

    public int method_3890(LightType var1, int var2, int var3, int var4) {
        ChunkSection var5 = this.chunkSections[var3 >> 4];
        if (var5 == null) {
            return this.isAboveHighestBlock(var2, var3, var4) ? var1.defaultValue : 0;
        } else if (var1 == LightType.SKY) {
            return this.world.dimension.hasNoSkylight ? 0 : var5.getSkyLight(var2, var3 & 15, var4);
        } else {
            return var1 == LightType.BLOCK ? var5.getBlockLight(var2, var3 & 15, var4) : var1.defaultValue;
        }
    }

    public void method_3891(LightType var1, int var2, int var3, int var4, int var5) {
        ChunkSection var6 = this.chunkSections[var3 >> 4];
        if (var6 == null) {
            var6 = this.chunkSections[var3 >> 4] = new ChunkSection(var3 >> 4 << 4, !this.world.dimension.hasNoSkylight);
            this.calculateSkyLight();
        }

        this.modified = true;
        if (var1 == LightType.SKY) {
            if (!this.world.dimension.hasNoSkylight) {
                var6.setSkyLight(var2, var3 & 15, var4, var5);
            }
        } else if (var1 == LightType.BLOCK) {
            var6.setBlockLight(var2, var3 & 15, var4, var5);
        }
    }

    public int method_3905(int var1, int var2, int var3, int var4) {
        ChunkSection var5 = this.chunkSections[var2 >> 4];
        if (var5 == null) {
            return !this.world.dimension.hasNoSkylight && var4 < LightType.SKY.defaultValue ? LightType.SKY.defaultValue - var4 : 0;
        }

        int var6 = this.world.dimension.hasNoSkylight ? 0 : var5.getSkyLight(var1, var2 & 15, var3);
        if (var6 > 0) {
            field_4724 = true;
        }

        var6 -= var4;
        int var7 = var5.getBlockLight(var1, var2 & 15, var3);
        if (var7 > var6) {
            var6 = var7;
        }

        return var6;
    }

    public void addEntity(Entity var1) {
        this.containsEntities = true;
        int var2 = MathHelper.floor(var1.x / 16.0);
        int var3 = MathHelper.floor(var1.z / 16.0);
        if (var2 != this.chunkX || var3 != this.chunkZ) {
            LOGGER.warn("Wrong location! " + var1 + " (at " + var2 + ", " + var3 + " instead of " + this.chunkX + ", " + this.chunkZ + ")");
            Thread.dumpStack();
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

    public boolean isAboveHighestBlock(int var1, int var2, int var3) {
        return var2 >= this.heightmap[var3 << 4 | var1];
    }

    public BlockEntity getBlockEntity(int var1, int var2, int var3) {
        Vec3i var4 = new Vec3i(var1, var2, var3);
        BlockEntity var5 = (BlockEntity)this.blockEntities.get(var4);
        if (var5 == null) {
            Block var6 = this.getBlock(var1, var2, var3);
            if (!var6.hasBlockEntity()) {
                return null;
            }

            var5 = ((BlockEntityProvider)var6).createBlockEntity(this.world, this.getBlockData(var1, var2, var3));
            this.world.method_3603(this.chunkX * 16 + var1, var2, this.chunkZ * 16 + var3, var5);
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
        this.addBlockEntity(var2, var3, var4, var1);
        if (this.loaded) {
            this.world.blockEntities.add(var1);
        }
    }

    public void addBlockEntity(int var1, int var2, int var3, BlockEntity var4) {
        Vec3i var5 = new Vec3i(var1, var2, var3);
        var4.setWorld(this.world);
        var4.x = this.chunkX * 16 + var1;
        var4.y = var2;
        var4.z = this.chunkZ * 16 + var3;
        if (this.getBlock(var1, var2, var3) instanceof BlockEntityProvider) {
            if (this.blockEntities.containsKey(var5)) {
                ((BlockEntity)this.blockEntities.get(var5)).markRemoved();
            }

            var4.cancelRemoval();
            this.blockEntities.put(var5, var4);
        }
    }

    public void removeBlockEntity(int var1, int var2, int var3) {
        Vec3i var4 = new Vec3i(var1, var2, var3);
        if (this.loaded) {
            BlockEntity var5 = (BlockEntity)this.blockEntities.remove(var4);
            if (var5 != null) {
                var5.markRemoved();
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

            this.world.loadEntities(this.entities[var1]);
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

    public void getEntitiesInBox(Entity var1, Box var2, List var3, EntityPredicate var4) {
        int var5 = MathHelper.floor((var2.minY - 2.0) / 16.0);
        int var6 = MathHelper.floor((var2.maxY + 2.0) / 16.0);
        var5 = MathHelper.clamp(var5, 0, this.entities.length - 1);
        var6 = MathHelper.clamp(var6, 0, this.entities.length - 1);

        for (int var7 = var5; var7 <= var6; var7++) {
            List var8 = this.entities[var7];

            for (int var9 = 0; var9 < var8.size(); var9++) {
                Entity var10 = (Entity)var8.get(var9);
                if (var10 != var1 && var10.boundingBox.intersects(var2) && (var4 == null || var4.test(var10))) {
                    var3.add(var10);
                    Entity[] var11 = var10.getParts();
                    if (var11 != null) {
                        for (int var12 = 0; var12 < var11.length; var12++) {
                            var10 = var11[var12];
                            if (var10 != var1 && var10.boundingBox.intersects(var2) && (var4 == null || var4.test(var10))) {
                                var3.add(var10);
                            }
                        }
                    }
                }
            }
        }
    }

    public void getEntitiesInBox(Class var1, Box var2, List var3, EntityPredicate var4) {
        int var5 = MathHelper.floor((var2.minY - 2.0) / 16.0);
        int var6 = MathHelper.floor((var2.maxY + 2.0) / 16.0);
        var5 = MathHelper.clamp(var5, 0, this.entities.length - 1);
        var6 = MathHelper.clamp(var6, 0, this.entities.length - 1);

        for (int var7 = var5; var7 <= var6; var7++) {
            List var8 = this.entities[var7];

            for (int var9 = 0; var9 < var8.size(); var9++) {
                Entity var10 = (Entity)var8.get(var9);
                if (var1.isAssignableFrom(var10.getClass()) && var10.boundingBox.intersects(var2) && (var4 == null || var4.test(var10))) {
                    var3.add(var10);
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
        if (!this.terrainPopulated && var1.chunkExists(var3 + 1, var4 + 1) && var1.chunkExists(var3, var4 + 1) && var1.chunkExists(var3 + 1, var4)) {
            var1.decorateChunk(var2, var3, var4);
        }

        if (var1.chunkExists(var3 - 1, var4)
            && !var1.getChunk(var3 - 1, var4).terrainPopulated
            && var1.chunkExists(var3 - 1, var4 + 1)
            && var1.chunkExists(var3, var4 + 1)
            && var1.chunkExists(var3 - 1, var4 + 1)) {
            var1.decorateChunk(var2, var3 - 1, var4);
        }

        if (var1.chunkExists(var3, var4 - 1)
            && !var1.getChunk(var3, var4 - 1).terrainPopulated
            && var1.chunkExists(var3 + 1, var4 - 1)
            && var1.chunkExists(var3 + 1, var4 - 1)
            && var1.chunkExists(var3 + 1, var4)) {
            var1.decorateChunk(var2, var3, var4 - 1);
        }

        if (var1.chunkExists(var3 - 1, var4 - 1)
            && !var1.getChunk(var3 - 1, var4 - 1).terrainPopulated
            && var1.chunkExists(var3, var4 - 1)
            && var1.chunkExists(var3 - 1, var4)) {
            var1.decorateChunk(var2, var3 - 1, var4 - 1);
        }
    }

    public int getSurfaceY(int var1, int var2) {
        int var3 = var1 | var2 << 4;
        int var4 = this.surfaceCache[var3];
        if (var4 == -999) {
            int var5 = this.getHighestNonEmptySectionYOffset() + 15;
            var4 = -1;

            while (var5 > 0 && var4 == -1) {
                Block var6 = this.getBlock(var1, var5, var2);
                Material var7 = var6.getMaterial();
                if (!var7.blocksMovement() && !var7.isFluid()) {
                    var5--;
                } else {
                    var4 = var5 + 1;
                }
            }

            this.surfaceCache[var3] = var4;
        }

        return var4;
    }

    public void populateBlockEntities(boolean var1) {
        if (this.isSkyLightOutdated && !this.world.dimension.hasNoSkylight && !var1) {
            this.recheckSkyLightGaps(this.world.isClient);
        }

        this.blockEntitiesPopulated = true;
        if (!this.lightPopulated && this.terrainPopulated) {
            this.populate();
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
        this.chunkSections = var1;
    }

    public Biome getBiome(int var1, int var2, LayeredBiomeSource var3) {
        int var4 = this.biomeArray[var2 << 4 | var1] & 255;
        if (var4 == 255) {
            Biome var5 = var3.method_3853((this.chunkX << 4) + var1, (this.chunkZ << 4) + var2);
            var4 = var5.id;
            this.biomeArray[var2 << 4 | var1] = (byte)(var4 & 0xFF);
        }

        return Biome.byId(var4) == null ? Biome.PLAINS : Biome.byId(var4);
    }

    @Environment(EnvType.CLIENT)
    public void method_3895(byte[] var1, int var2, int var3, boolean var4) {
        int var5 = 0;
        boolean var6 = !this.world.dimension.hasNoSkylight;

        for (int var7 = 0; var7 < this.chunkSections.length; var7++) {
            if ((var2 & 1 << var7) != 0) {
                if (this.chunkSections[var7] == null) {
                    this.chunkSections[var7] = new ChunkSection(var7 << 4, var6);
                }

                byte[] var8 = this.chunkSections[var7].getBlocks();
                System.arraycopy(var1, var5, var8, 0, var8.length);
                var5 += var8.length;
            } else if (var4 && this.chunkSections[var7] != null) {
                this.chunkSections[var7] = null;
            }
        }

        for (int var10 = 0; var10 < this.chunkSections.length; var10++) {
            if ((var2 & 1 << var10) != 0 && this.chunkSections[var10] != null) {
                ChunkNibbleArray var16 = this.chunkSections[var10].getBlockData();
                System.arraycopy(var1, var5, var16.bytes, 0, var16.bytes.length);
                var5 += var16.bytes.length;
            }
        }

        for (int var11 = 0; var11 < this.chunkSections.length; var11++) {
            if ((var2 & 1 << var11) != 0 && this.chunkSections[var11] != null) {
                ChunkNibbleArray var17 = this.chunkSections[var11].getBlockLight();
                System.arraycopy(var1, var5, var17.bytes, 0, var17.bytes.length);
                var5 += var17.bytes.length;
            }
        }

        if (var6) {
            for (int var12 = 0; var12 < this.chunkSections.length; var12++) {
                if ((var2 & 1 << var12) != 0 && this.chunkSections[var12] != null) {
                    ChunkNibbleArray var18 = this.chunkSections[var12].getSkyLight();
                    System.arraycopy(var1, var5, var18.bytes, 0, var18.bytes.length);
                    var5 += var18.bytes.length;
                }
            }
        }

        for (int var13 = 0; var13 < this.chunkSections.length; var13++) {
            if ((var3 & 1 << var13) != 0) {
                if (this.chunkSections[var13] == null) {
                    var5 += 2048;
                } else {
                    ChunkNibbleArray var19 = this.chunkSections[var13].method_3944();
                    if (var19 == null) {
                        var19 = this.chunkSections[var13].method_3948();
                    }

                    System.arraycopy(var1, var5, var19.bytes, 0, var19.bytes.length);
                    var5 += var19.bytes.length;
                }
            } else if (var4 && this.chunkSections[var13] != null && this.chunkSections[var13].method_3944() != null) {
                this.chunkSections[var13].method_3943();
            }
        }

        if (var4) {
            System.arraycopy(var1, var5, this.biomeArray, 0, this.biomeArray.length);
            var5 += this.biomeArray.length;
        }

        for (int var14 = 0; var14 < this.chunkSections.length; var14++) {
            if (this.chunkSections[var14] != null && (var2 & 1 << var14) != 0) {
                this.chunkSections[var14].calculateCounts();
            }
        }

        this.lightPopulated = true;
        this.terrainPopulated = true;
        this.generateHeightmap();

        for (BlockEntity var20 : this.blockEntities.values()) {
            var20.resetBlock();
        }
    }

    public byte[] getBiomeArray() {
        return this.biomeArray;
    }

    public void setBiomeArray(byte[] var1) {
        this.biomeArray = var1;
    }

    public void method_3922() {
        this.field_4743 = 0;
    }

    public void method_3923() {
        for (int var1 = 0; var1 < 8; var1++) {
            if (this.field_4743 >= 4096) {
                return;
            }

            int var2 = this.field_4743 % 16;
            int var3 = this.field_4743 / 16 % 16;
            int var4 = this.field_4743 / 256;
            this.field_4743++;
            int var5 = (this.chunkX << 4) + var3;
            int var6 = (this.chunkZ << 4) + var4;

            for (int var7 = 0; var7 < 16; var7++) {
                int var8 = (var2 << 4) + var7;
                if (this.chunkSections[var2] == null && (var7 == 0 || var7 == 15 || var3 == 0 || var3 == 15 || var4 == 0 || var4 == 15)
                    || this.chunkSections[var2] != null && this.chunkSections[var2].getBlock(var3, var7, var4).getMaterial() == Material.AIR) {
                    if (this.world.getBlock(var5, var8 - 1, var6).getLightLevel() > 0) {
                        this.world.method_3736(var5, var8 - 1, var6);
                    }

                    if (this.world.getBlock(var5, var8 + 1, var6).getLightLevel() > 0) {
                        this.world.method_3736(var5, var8 + 1, var6);
                    }

                    if (this.world.getBlock(var5 - 1, var8, var6).getLightLevel() > 0) {
                        this.world.method_3736(var5 - 1, var8, var6);
                    }

                    if (this.world.getBlock(var5 + 1, var8, var6).getLightLevel() > 0) {
                        this.world.method_3736(var5 + 1, var8, var6);
                    }

                    if (this.world.getBlock(var5, var8, var6 - 1).getLightLevel() > 0) {
                        this.world.method_3736(var5, var8, var6 - 1);
                    }

                    if (this.world.getBlock(var5, var8, var6 + 1).getLightLevel() > 0) {
                        this.world.method_3736(var5, var8, var6 + 1);
                    }

                    this.world.method_3736(var5, var8, var6);
                }
            }
        }
    }

    public void populate() {
        this.terrainPopulated = true;
        this.lightPopulated = true;
        if (!this.world.dimension.hasNoSkylight) {
            if (this.world.isRegionLoaded(this.chunkX * 16 - 1, 0, this.chunkZ * 16 - 1, this.chunkX * 16 + 1, 63, this.chunkZ * 16 + 1)) {
                for (int var1 = 0; var1 < 16; var1++) {
                    for (int var2 = 0; var2 < 16; var2++) {
                        if (!this.updateLight(var1, var2)) {
                            this.lightPopulated = false;
                            break;
                        }
                    }
                }

                if (this.lightPopulated) {
                    Chunk var3 = this.world.getChunkFromPos(this.chunkX * 16 - 1, this.chunkZ * 16);
                    var3.method_6531(3);
                    var3 = this.world.getChunkFromPos(this.chunkX * 16 + 16, this.chunkZ * 16);
                    var3.method_6531(1);
                    var3 = this.world.getChunkFromPos(this.chunkX * 16, this.chunkZ * 16 - 1);
                    var3.method_6531(0);
                    var3 = this.world.getChunkFromPos(this.chunkX * 16, this.chunkZ * 16 + 16);
                    var3.method_6531(2);
                }
            } else {
                this.lightPopulated = false;
            }
        }
    }

    private void method_6531(int var1) {
        if (this.terrainPopulated) {
            if (var1 == 3) {
                for (int var2 = 0; var2 < 16; var2++) {
                    this.updateLight(15, var2);
                }
            } else if (var1 == 1) {
                for (int var3 = 0; var3 < 16; var3++) {
                    this.updateLight(0, var3);
                }
            } else if (var1 == 0) {
                for (int var4 = 0; var4 < 16; var4++) {
                    this.updateLight(var4, 15);
                }
            } else if (var1 == 2) {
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

        int var6;
        for (var6 = var3 + 16 - 1; var6 > 63 || var6 > 0 && !var5; var6--) {
            int var7 = this.getBlockOpacity(var1, var6, var2);
            if (var7 == 255 && var6 < 63) {
                var5 = true;
            }

            if (!var4 && var7 > 0) {
                var4 = true;
            } else if (var4 && var7 == 0 && !this.world.method_3736(this.chunkX * 16 + var1, var6, this.chunkZ * 16 + var2)) {
                return false;
            }
        }

        for (; var6 > 0; var6--) {
            if (this.getBlock(var1, var6, var2).getLightLevel() > 0) {
                this.world.method_3736(this.chunkX * 16 + var1, var6, this.chunkZ * 16 + var2);
            }
        }

        return true;
    }
}

