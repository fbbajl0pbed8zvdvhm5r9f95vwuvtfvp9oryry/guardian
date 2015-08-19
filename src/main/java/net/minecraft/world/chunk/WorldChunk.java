package net.minecraft.world.chunk;

import com.google.common.base.Predicate;
import com.google.common.collect.Maps;
import com.google.common.collect.Queues;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentLinkedQueue;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityProvider;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.TypeInstanceMultiMap;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.source.BiomeSource;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.gen.chunk.DebugChunkGenerator;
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
    private final Map<BlockPos, BlockEntity> blockEntities = Maps.newHashMap();
    private final TypeInstanceMultiMap<Entity>[] entities;
    private boolean terrainPopulated;
    private boolean lightPopulated;
    private boolean hasTicked;
    private boolean dirty;
    private boolean lastSaveHadEntities;
    private long lastSaveTime;
    private int lowestHeight;
    private long inhabitedTime;
    private int nextBorderLightCheck = 4096;
    private ConcurrentLinkedQueue<BlockPos> blockEntitiesToCreate = Queues.newConcurrentLinkedQueue();

    public WorldChunk(World world, int i, int j) {
        this.entities = new TypeInstanceMultiMap[16];
        this.world = world;
        this.chunkX = i;
        this.chunkZ = j;
        this.heightMap = new int[256];

        for (int k = 0; k < this.entities.length; k++) {
            this.entities[k] = new TypeInstanceMultiMap<>(Entity.class);
        }

        Arrays.fill(this.precipitationHeight, -999);
        Arrays.fill(this.biomes, (byte)-1);
    }

    public WorldChunk(World world, BlockStateStorage blockStateStorage, int i, int j) {
        this(world, i, j);
        int k = 256;
        boolean bl = !world.dimension.hasNoSky();

        for (int l = 0; l < 16; l++) {
            for (int m = 0; m < 16; m++) {
                for (int n = 0; n < k; n++) {
                    int o = l * k * 16 | m * k | n;
                    BlockState blockState = blockStateStorage.get(o);
                    if (blockState.getBlock().getMaterial() != Material.AIR) {
                        int p = n >> 4;
                        if (this.sections[p] == null) {
                            this.sections[p] = new WorldChunkSection(p << 4, bl);
                        }

                        this.sections[p].setBlockState(l, n & 15, m, blockState);
                    }
                }
            }
        }
    }

    public boolean isAt(int i, int j) {
        return i == this.chunkX && j == this.chunkZ;
    }

    public int getHeight(BlockPos blockPos) {
        return this.getHeight(blockPos.getX() & 15, blockPos.getZ() & 15);
    }

    public int getHeight(int i, int j) {
        return this.heightMap[j << 4 | i];
    }

    public int getHighestSectionOffset() {
        for (int i = this.sections.length - 1; i >= 0; i--) {
            if (this.sections[i] != null) {
                return this.sections[i].getOffsetY();
            }
        }

        return 0;
    }

    public WorldChunkSection[] getSections() {
        return this.sections;
    }

    @Environment(EnvType.CLIENT)
    protected void populateHeightMapOnly() {
        int i = this.getHighestSectionOffset();
        this.lowestHeight = Integer.MAX_VALUE;

        for (int j = 0; j < 16; j++) {
            for (int k = 0; k < 16; k++) {
                this.precipitationHeight[j + (k << 4)] = -999;

                for (int l = i + 16; l > 0; l--) {
                    Block block = this.getBlockAt(j, l - 1, k);
                    if (block.getOpacity() != 0) {
                        this.heightMap[k << 4 | j] = l;
                        if (l < this.lowestHeight) {
                            this.lowestHeight = l;
                        }
                        break;
                    }
                }
            }
        }

        this.dirty = true;
    }

    public void populateHeightMap() {
        int i = this.getHighestSectionOffset();
        this.lowestHeight = Integer.MAX_VALUE;

        for (int j = 0; j < 16; j++) {
            for (int k = 0; k < 16; k++) {
                this.precipitationHeight[j + (k << 4)] = -999;

                for (int l = i + 16; l > 0; l--) {
                    if (this.getOpacityAt(j, l - 1, k) != 0) {
                        this.heightMap[k << 4 | j] = l;
                        if (l < this.lowestHeight) {
                            this.lowestHeight = l;
                        }
                        break;
                    }
                }

                if (!this.world.dimension.hasNoSky()) {
                    int m = 15;
                    int n = i + 16 - 1;

                    while (true) {
                        int o = this.getOpacityAt(j, n, k);
                        if (o == 0 && m != 15) {
                            o = 1;
                        }

                        m -= o;
                        if (m > 0) {
                            WorldChunkSection worldChunkSection = this.sections[n >> 4];
                            if (worldChunkSection != null) {
                                worldChunkSection.setSkyLight(j, n & 15, k, m);
                                this.world.notifyLightChanged(new BlockPos((this.chunkX << 4) + j, n, (this.chunkZ << 4) + k));
                            }
                        }

                        if (--n <= 0 || m <= 0) {
                            break;
                        }
                    }
                }
            }
        }

        this.dirty = true;
    }

    private void recheckGap(int i, int j) {
        this.recheckGap[i + j * 16] = true;
        this.recheckGaps = true;
    }

    private void lightGaps(boolean bl) {
        this.world.profiler.push("recheckGaps");
        if (this.world.isAreaLoaded(new BlockPos(this.chunkX * 16 + 8, 0, this.chunkZ * 16 + 8), 16)) {
            for (int i = 0; i < 16; i++) {
                for (int j = 0; j < 16; j++) {
                    if (this.recheckGap[i + j * 16]) {
                        this.recheckGap[i + j * 16] = false;
                        int k = this.getHeight(i, j);
                        int l = this.chunkX * 16 + i;
                        int m = this.chunkZ * 16 + j;
                        int n = Integer.MAX_VALUE;

                        for (Direction direction : Direction.Plane.HORIZONTAL) {
                            n = Math.min(n, this.world.getLowestHeight(l + direction.getOffsetX(), m + direction.getOffsetZ()));
                        }

                        this.lightGap(l, m, n);

                        for (Direction direction2 : Direction.Plane.HORIZONTAL) {
                            this.lightGap(l + direction2.getOffsetX(), m + direction2.getOffsetZ(), k);
                        }

                        if (bl) {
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

    private void lightGap(int i, int j, int k) {
        int l = this.world.getHeight(new BlockPos(i, 0, j)).getY();
        if (l > k) {
            this.updateSkyLight(i, j, k, l + 1);
        } else if (l < k) {
            this.updateSkyLight(i, j, l, k + 1);
        }
    }

    private void updateSkyLight(int i, int j, int k, int l) {
        if (l > k && this.world.isAreaLoaded(new BlockPos(i, 0, j), 16)) {
            for (int m = k; m < l; m++) {
                this.world.updateLight(LightType.SKY, new BlockPos(i, m, j));
            }

            this.dirty = true;
        }
    }

    private void updateHeightMap(int i, int j, int k) {
        int l = this.heightMap[k << 4 | i] & 0xFF;
        int m = l;
        if (j > l) {
            m = j;
        }

        while (m > 0 && this.getOpacityAt(i, m - 1, k) == 0) {
            m--;
        }

        if (m != l) {
            this.world.onHeightMapChanged(i + this.chunkX * 16, k + this.chunkZ * 16, m, l);
            this.heightMap[k << 4 | i] = m;
            int n = this.chunkX * 16 + i;
            int o = this.chunkZ * 16 + k;
            if (!this.world.dimension.hasNoSky()) {
                if (m < l) {
                    for (int p = m; p < l; p++) {
                        WorldChunkSection worldChunkSection = this.sections[p >> 4];
                        if (worldChunkSection != null) {
                            worldChunkSection.setSkyLight(i, p & 15, k, 15);
                            this.world.notifyLightChanged(new BlockPos((this.chunkX << 4) + i, p, (this.chunkZ << 4) + k));
                        }
                    }
                } else {
                    for (int q = l; q < m; q++) {
                        WorldChunkSection worldChunkSection2 = this.sections[q >> 4];
                        if (worldChunkSection2 != null) {
                            worldChunkSection2.setSkyLight(i, q & 15, k, 0);
                            this.world.notifyLightChanged(new BlockPos((this.chunkX << 4) + i, q, (this.chunkZ << 4) + k));
                        }
                    }
                }

                int r = 15;

                while (m > 0 && r > 0) {
                    int s = this.getOpacityAt(i, --m, k);
                    if (s == 0) {
                        s = 1;
                    }

                    r -= s;
                    if (r < 0) {
                        r = 0;
                    }

                    WorldChunkSection worldChunkSection3 = this.sections[m >> 4];
                    if (worldChunkSection3 != null) {
                        worldChunkSection3.setSkyLight(i, m & 15, k, r);
                    }
                }
            }

            int t = this.heightMap[k << 4 | i];
            int u = l;
            int v = t;
            if (v < u) {
                int w = u;
                u = v;
                v = w;
            }

            if (t < this.lowestHeight) {
                this.lowestHeight = t;
            }

            if (!this.world.dimension.hasNoSky()) {
                for (Direction direction : Direction.Plane.HORIZONTAL) {
                    this.updateSkyLight(n + direction.getOffsetX(), o + direction.getOffsetZ(), u, v);
                }

                this.updateSkyLight(n, o, u, v);
            }

            this.dirty = true;
        }
    }

    public int getOpacity(BlockPos blockPos) {
        return this.getBlock(blockPos).getOpacity();
    }

    private int getOpacityAt(int i, int j, int k) {
        return this.getBlockAt(i, j, k).getOpacity();
    }

    private Block getBlockAt(int i, int j, int k) {
        Block block = Blocks.AIR;
        if (j >= 0 && j >> 4 < this.sections.length) {
            WorldChunkSection worldChunkSection = this.sections[j >> 4];
            if (worldChunkSection != null) {
                try {
                    block = worldChunkSection.getBlock(i, j & 15, k);
                } catch (Throwable throwable) {
                    CrashReport crashReport = CrashReport.of(throwable, "Getting block");
                    throw new CrashException(crashReport);
                }
            }
        }

        return block;
    }

    public Block getBlock(final int i, final int j, final int k) {
        try {
            return this.getBlockAt(i & 15, j, k & 15);
        } catch (CrashException crashException) {
            CrashReportCategory crashReportCategory = crashException.getReport().addCategory("Block being got");
            crashReportCategory.add("Location", new Callable<String>() {
                public String call() throws Exception {
                    return CrashReportCategory.formatPosition(new BlockPos(WorldChunk.this.chunkX * 16 + i, j, WorldChunk.this.chunkZ * 16 + k));
                }
            });
            throw crashException;
        }
    }

    public Block getBlock(final BlockPos blockPos) {
        try {
            return this.getBlockAt(blockPos.getX() & 15, blockPos.getY(), blockPos.getZ() & 15);
        } catch (CrashException crashException) {
            CrashReportCategory crashReportCategory = crashException.getReport().addCategory("Block being got");
            crashReportCategory.add("Location", new Callable<String>() {
                public String call() throws Exception {
                    return CrashReportCategory.formatPosition(blockPos);
                }
            });
            throw crashException;
        }
    }

    public BlockState getBlockState(final BlockPos blockPos) {
        if (this.world.getGeneratorType() == WorldGeneratorType.DEBUG_ALL_BLOCK_STATES) {
            BlockState blockState = null;
            if (blockPos.getY() == 60) {
                blockState = Blocks.BARRIER.defaultState();
            }

            if (blockPos.getY() == 70) {
                blockState = DebugChunkGenerator.getBlockState(blockPos.getX(), blockPos.getZ());
            }

            return blockState == null ? Blocks.AIR.defaultState() : blockState;
        } else {
            try {
                if (blockPos.getY() >= 0 && blockPos.getY() >> 4 < this.sections.length) {
                    WorldChunkSection worldChunkSection = this.sections[blockPos.getY() >> 4];
                    if (worldChunkSection != null) {
                        int i = blockPos.getX() & 15;
                        int j = blockPos.getY() & 15;
                        int k = blockPos.getZ() & 15;
                        return worldChunkSection.getBlockState(i, j, k);
                    }
                }

                return Blocks.AIR.defaultState();
            } catch (Throwable throwable) {
                CrashReport crashReport = CrashReport.of(throwable, "Getting block state");
                CrashReportCategory crashReportCategory = crashReport.addCategory("Block being got");
                crashReportCategory.add("Location", new Callable<String>() {
                    public String call() throws Exception {
                        return CrashReportCategory.formatPosition(blockPos);
                    }
                });
                throw new CrashException(crashReport);
            }
        }
    }

    private int getBlockMetadataAt(int i, int j, int k) {
        if (j >> 4 >= this.sections.length) {
            return 0;
        }

        WorldChunkSection worldChunkSection = this.sections[j >> 4];
        return worldChunkSection != null ? worldChunkSection.getBlockMetadata(i, j & 15, k) : 0;
    }

    public int getBlockMetadata(BlockPos blockPos) {
        return this.getBlockMetadataAt(blockPos.getX() & 15, blockPos.getY(), blockPos.getZ() & 15);
    }

    public BlockState setBlockState(BlockPos blockPos, BlockState blockState) {
        int i = blockPos.getX() & 15;
        int j = blockPos.getY();
        int k = blockPos.getZ() & 15;
        int l = k << 4 | i;
        if (j >= this.precipitationHeight[l] - 1) {
            this.precipitationHeight[l] = -999;
        }

        int m = this.heightMap[l];
        BlockState blockState2 = this.getBlockState(blockPos);
        if (blockState2 == blockState) {
            return null;
        }

        Block block = blockState.getBlock();
        Block block2 = blockState2.getBlock();
        WorldChunkSection worldChunkSection = this.sections[j >> 4];
        boolean bl = false;
        if (worldChunkSection == null) {
            if (block == Blocks.AIR) {
                return null;
            }

            worldChunkSection = this.sections[j >> 4] = new WorldChunkSection(j >> 4 << 4, !this.world.dimension.hasNoSky());
            bl = j >= m;
        }

        worldChunkSection.setBlockState(i, j & 15, k, blockState);
        if (block2 != block) {
            if (!this.world.isClient) {
                block2.onRemoved(this.world, blockPos, blockState2);
            } else if (block2 instanceof BlockEntityProvider) {
                this.world.removeBlockEntity(blockPos);
            }
        }

        if (worldChunkSection.getBlock(i, j & 15, k) != block) {
            return null;
        }

        if (bl) {
            this.populateHeightMap();
        } else {
            int n = block.getOpacity();
            int o = block2.getOpacity();
            if (n > 0) {
                if (j >= m) {
                    this.updateHeightMap(i, j + 1, k);
                }
            } else if (j == m - 1) {
                this.updateHeightMap(i, j, k);
            }

            if (n != o && (n < o || this.getLight(LightType.SKY, blockPos) > 0 || this.getLight(LightType.BLOCK, blockPos) > 0)) {
                this.recheckGap(i, k);
            }
        }

        if (block2 instanceof BlockEntityProvider) {
            BlockEntity blockEntity = this.getBlockEntity(blockPos, WorldChunk.BlockEntityCreationType.CHECK);
            if (blockEntity != null) {
                blockEntity.clearBlockCache();
            }
        }

        if (!this.world.isClient && block2 != block) {
            block.onAdded(this.world, blockPos, blockState);
        }

        if (block instanceof BlockEntityProvider) {
            BlockEntity blockEntity2 = this.getBlockEntity(blockPos, WorldChunk.BlockEntityCreationType.CHECK);
            if (blockEntity2 == null) {
                blockEntity2 = ((BlockEntityProvider)block).createBlockEntity(this.world, block.getMetadataFromState(blockState));
                this.world.setBlockEntity(blockPos, blockEntity2);
            }

            if (blockEntity2 != null) {
                blockEntity2.clearBlockCache();
            }
        }

        this.dirty = true;
        return blockState2;
    }

    public int getLight(LightType lightType, BlockPos blockPos) {
        int i = blockPos.getX() & 15;
        int j = blockPos.getY();
        int k = blockPos.getZ() & 15;
        WorldChunkSection worldChunkSection = this.sections[j >> 4];
        if (worldChunkSection == null) {
            return this.hasSkyAccess(blockPos) ? lightType.defaultValue : 0;
        } else if (lightType == LightType.SKY) {
            return this.world.dimension.hasNoSky() ? 0 : worldChunkSection.getSkyLight(i, j & 15, k);
        } else {
            return lightType == LightType.BLOCK ? worldChunkSection.getBlockLight(i, j & 15, k) : lightType.defaultValue;
        }
    }

    public void setLight(LightType lightType, BlockPos blockPos, int i) {
        int j = blockPos.getX() & 15;
        int k = blockPos.getY();
        int l = blockPos.getZ() & 15;
        WorldChunkSection worldChunkSection = this.sections[k >> 4];
        if (worldChunkSection == null) {
            worldChunkSection = this.sections[k >> 4] = new WorldChunkSection(k >> 4 << 4, !this.world.dimension.hasNoSky());
            this.populateHeightMap();
        }

        this.dirty = true;
        if (lightType == LightType.SKY) {
            if (!this.world.dimension.hasNoSky()) {
                worldChunkSection.setSkyLight(j, k & 15, l, i);
            }
        } else if (lightType == LightType.BLOCK) {
            worldChunkSection.setBlockLight(j, k & 15, l, i);
        }
    }

    public int getLight(BlockPos blockPos, int i) {
        int j = blockPos.getX() & 15;
        int k = blockPos.getY();
        int l = blockPos.getZ() & 15;
        WorldChunkSection worldChunkSection = this.sections[k >> 4];
        if (worldChunkSection == null) {
            return !this.world.dimension.hasNoSky() && i < LightType.SKY.defaultValue ? LightType.SKY.defaultValue - i : 0;
        }

        int m = this.world.dimension.hasNoSky() ? 0 : worldChunkSection.getSkyLight(j, k & 15, l);
        m -= i;
        int n = worldChunkSection.getBlockLight(j, k & 15, l);
        if (n > m) {
            m = n;
        }

        return m;
    }

    public void addEntity(Entity entity) {
        this.lastSaveHadEntities = true;
        int i = MathHelper.floor(entity.x / 16.0);
        int j = MathHelper.floor(entity.z / 16.0);
        if (i != this.chunkX || j != this.chunkZ) {
            LOGGER.warn("Wrong location! (" + i + ", " + j + ") should be (" + this.chunkX + ", " + this.chunkZ + "), " + entity, new Object[]{entity});
            entity.remove();
        }

        int k = MathHelper.floor(entity.y / 16.0);
        if (k < 0) {
            k = 0;
        }

        if (k >= this.entities.length) {
            k = this.entities.length - 1;
        }

        entity.inChunk = true;
        entity.chunkX = this.chunkX;
        entity.chunkY = k;
        entity.chunkZ = this.chunkZ;
        this.entities[k].add(entity);
    }

    public void removeEntity(Entity entity) {
        this.removeEntity(entity, entity.chunkY);
    }

    public void removeEntity(Entity entity, int i) {
        if (i < 0) {
            i = 0;
        }

        if (i >= this.entities.length) {
            i = this.entities.length - 1;
        }

        this.entities[i].remove(entity);
    }

    public boolean hasSkyAccess(BlockPos blockPos) {
        int i = blockPos.getX() & 15;
        int j = blockPos.getY();
        int k = blockPos.getZ() & 15;
        return j >= this.heightMap[k << 4 | i];
    }

    private BlockEntity createBlockEntity(BlockPos blockPos) {
        Block block = this.getBlock(blockPos);
        return !block.hasBlockEntity() ? null : ((BlockEntityProvider)block).createBlockEntity(this.world, this.getBlockMetadata(blockPos));
    }

    public BlockEntity getBlockEntity(BlockPos blockPos, WorldChunk.BlockEntityCreationType blockEntityCreationType) {
        BlockEntity blockEntity = this.blockEntities.get(blockPos);
        if (blockEntity == null) {
            if (blockEntityCreationType == WorldChunk.BlockEntityCreationType.IMMEDIATE) {
                blockEntity = this.createBlockEntity(blockPos);
                this.world.setBlockEntity(blockPos, blockEntity);
            } else if (blockEntityCreationType == WorldChunk.BlockEntityCreationType.QUEUED) {
                this.blockEntitiesToCreate.add(blockPos);
            }
        } else if (blockEntity.isRemoved()) {
            this.blockEntities.remove(blockPos);
            return null;
        }

        return blockEntity;
    }

    public void addBlockEntity(BlockEntity blockEntity) {
        this.setBlockEntity(blockEntity.getPos(), blockEntity);
        if (this.loaded) {
            this.world.addBlockEntity(blockEntity);
        }
    }

    public void setBlockEntity(BlockPos blockPos, BlockEntity blockEntity) {
        blockEntity.setWorld(this.world);
        blockEntity.setPos(blockPos);
        if (this.getBlock(blockPos) instanceof BlockEntityProvider) {
            if (this.blockEntities.containsKey(blockPos)) {
                this.blockEntities.get(blockPos).markRemoved();
            }

            blockEntity.cancelRemoval();
            this.blockEntities.put(blockPos, blockEntity);
        }
    }

    public void removeBlockEntity(BlockPos blockPos) {
        if (this.loaded) {
            BlockEntity blockEntity = this.blockEntities.remove(blockPos);
            if (blockEntity != null) {
                blockEntity.markRemoved();
            }
        }
    }

    public void load() {
        this.loaded = true;
        this.world.loadBlockEntities(this.blockEntities.values());

        for (int i = 0; i < this.entities.length; i++) {
            for (Entity entity : this.entities[i]) {
                entity.load();
            }

            this.world.loadEntities(this.entities[i]);
        }
    }

    public void unload() {
        this.loaded = false;

        for (BlockEntity blockEntity : this.blockEntities.values()) {
            this.world.unloadBlockEntity(blockEntity);
        }

        for (int i = 0; i < this.entities.length; i++) {
            this.world.unloadEntities(this.entities[i]);
        }
    }

    public void markDirty() {
        this.dirty = true;
    }

    public void getEntities(Entity entity, Box box, List<Entity> list, Predicate<? super Entity> predicate) {
        int i = MathHelper.floor((box.minY - 2.0) / 16.0);
        int j = MathHelper.floor((box.maxY + 2.0) / 16.0);
        i = MathHelper.clamp(i, 0, this.entities.length - 1);
        j = MathHelper.clamp(j, 0, this.entities.length - 1);

        for (int k = i; k <= j; k++) {
            if (!this.entities[k].isEmpty()) {
                for (Entity entity2 : this.entities[k]) {
                    if (entity2.getShape().intersects(box) && entity2 != entity) {
                        if (predicate == null || predicate.apply(entity2)) {
                            list.add(entity2);
                        }

                        Entity[] entitys = entity2.getParts();
                        if (entitys != null) {
                            for (int l = 0; l < entitys.length; l++) {
                                entity2 = entitys[l];
                                if (entity2 != entity && entity2.getShape().intersects(box) && (predicate == null || predicate.apply(entity2))) {
                                    list.add(entity2);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public <T extends Entity> void getEntitiesOfType(Class<? extends T> class_, Box box, List<T> list, Predicate<? super T> predicate) {
        int i = MathHelper.floor((box.minY - 2.0) / 16.0);
        int j = MathHelper.floor((box.maxY + 2.0) / 16.0);
        i = MathHelper.clamp(i, 0, this.entities.length - 1);
        j = MathHelper.clamp(j, 0, this.entities.length - 1);

        for (int k = i; k <= j; k++) {
            for (T entity : this.entities[k].find(class_)) {
                if (entity.getShape().intersects(box) && (predicate == null || predicate.apply(entity))) {
                    list.add(entity);
                }
            }
        }
    }

    public boolean shouldSave(boolean bl) {
        if (bl) {
            if (this.lastSaveHadEntities && this.world.getTime() != this.lastSaveTime || this.dirty) {
                return true;
            }
        } else if (this.lastSaveHadEntities && this.world.getTime() >= this.lastSaveTime + 600L) {
            return true;
        }

        return this.dirty;
    }

    public Random getRandomForSlime(long l) {
        return new Random(
            this.world.getSeed() + this.chunkX * this.chunkX * 4987142 + this.chunkX * 5947611 + this.chunkZ * this.chunkZ * 4392871L + this.chunkZ * 389711
                ^ l
        );
    }

    public boolean isEmpty() {
        return false;
    }

    public void populate(ChunkSource chunkSource, ChunkSource chunkSource2, int i, int j) {
        boolean bl = chunkSource.hasChunk(i, j - 1);
        boolean bl2 = chunkSource.hasChunk(i + 1, j);
        boolean bl3 = chunkSource.hasChunk(i, j + 1);
        boolean bl4 = chunkSource.hasChunk(i - 1, j);
        boolean bl5 = chunkSource.hasChunk(i - 1, j - 1);
        boolean bl6 = chunkSource.hasChunk(i + 1, j + 1);
        boolean bl7 = chunkSource.hasChunk(i - 1, j + 1);
        boolean bl8 = chunkSource.hasChunk(i + 1, j - 1);
        if (bl2 && bl3 && bl6) {
            if (!this.terrainPopulated) {
                chunkSource.populateChunk(chunkSource2, i, j);
            } else {
                chunkSource.populateChunkAfterTerrain(chunkSource2, this, i, j);
            }
        }

        if (bl4 && bl3 && bl7) {
            WorldChunk worldChunk = chunkSource.getChunk(i - 1, j);
            if (!worldChunk.terrainPopulated) {
                chunkSource.populateChunk(chunkSource2, i - 1, j);
            } else {
                chunkSource.populateChunkAfterTerrain(chunkSource2, worldChunk, i - 1, j);
            }
        }

        if (bl && bl2 && bl8) {
            WorldChunk worldChunk2 = chunkSource.getChunk(i, j - 1);
            if (!worldChunk2.terrainPopulated) {
                chunkSource.populateChunk(chunkSource2, i, j - 1);
            } else {
                chunkSource.populateChunkAfterTerrain(chunkSource2, worldChunk2, i, j - 1);
            }
        }

        if (bl5 && bl && bl4) {
            WorldChunk worldChunk3 = chunkSource.getChunk(i - 1, j - 1);
            if (!worldChunk3.terrainPopulated) {
                chunkSource.populateChunk(chunkSource2, i - 1, j - 1);
            } else {
                chunkSource.populateChunkAfterTerrain(chunkSource2, worldChunk3, i - 1, j - 1);
            }
        }
    }

    public BlockPos getPrecipitationHeight(BlockPos blockPos) {
        int i = blockPos.getX() & 15;
        int j = blockPos.getZ() & 15;
        int k = i | j << 4;
        BlockPos blockPos2 = new BlockPos(blockPos.getX(), this.precipitationHeight[k], blockPos.getZ());
        if (blockPos2.getY() == -999) {
            int l = this.getHighestSectionOffset() + 15;
            blockPos2 = new BlockPos(blockPos.getX(), l, blockPos.getZ());
            int m = -1;

            while (blockPos2.getY() > 0 && m == -1) {
                Block block = this.getBlock(blockPos2);
                Material material = block.getMaterial();
                if (!material.blocksMovement() && !material.isLiquid()) {
                    blockPos2 = blockPos2.down();
                } else {
                    m = blockPos2.getY() + 1;
                }
            }

            this.precipitationHeight[k] = m;
        }

        return new BlockPos(blockPos.getX(), this.precipitationHeight[k], blockPos.getZ());
    }

    public void tick(boolean bl) {
        if (this.recheckGaps && !this.world.dimension.hasNoSky() && !bl) {
            this.lightGaps(this.world.isClient);
        }

        this.hasTicked = true;
        if (!this.lightPopulated && this.terrainPopulated) {
            this.populateLight();
        }

        while (!this.blockEntitiesToCreate.isEmpty()) {
            BlockPos blockPos = this.blockEntitiesToCreate.poll();
            if (this.getBlockEntity(blockPos, WorldChunk.BlockEntityCreationType.CHECK) == null && this.getBlock(blockPos).hasBlockEntity()) {
                BlockEntity blockEntity = this.createBlockEntity(blockPos);
                this.world.setBlockEntity(blockPos, blockEntity);
                this.world.notifyRegionChanged(blockPos, blockPos);
            }
        }
    }

    public boolean isPopulated() {
        return this.hasTicked && this.terrainPopulated && this.lightPopulated;
    }

    public boolean hasTicked() {
        return this.hasTicked;
    }

    public ChunkPos getPos() {
        return new ChunkPos(this.chunkX, this.chunkZ);
    }

    public boolean isEmpty(int i, int j) {
        if (i < 0) {
            i = 0;
        }

        if (j >= 256) {
            j = 255;
        }

        for (int k = i; k <= j; k += 16) {
            WorldChunkSection worldChunkSection = this.sections[k >> 4];
            if (worldChunkSection != null && !worldChunkSection.isEmpty()) {
                return false;
            }
        }

        return true;
    }

    public void setSections(WorldChunkSection[] worldChunkSections) {
        if (this.sections.length != worldChunkSections.length) {
            LOGGER.warn("Could not set level chunk sections, array length is " + worldChunkSections.length + " instead of " + this.sections.length);
        } else {
            for (int i = 0; i < this.sections.length; i++) {
                this.sections[i] = worldChunkSections[i];
            }
        }
    }

    public Biome getBiome(BlockPos blockPos, BiomeSource biomeSource) {
        int i = blockPos.getX() & 15;
        int j = blockPos.getZ() & 15;
        int k = this.biomes[j << 4 | i] & 255;
        if (k == 255) {
            Biome biome = biomeSource.getBiome(blockPos, Biome.PLAINS);
            k = biome.id;
            this.biomes[j << 4 | i] = (byte)(k & 0xFF);
        }

        Biome biome2 = Biome.byId(k);
        return biome2 == null ? Biome.PLAINS : biome2;
    }

    @Environment(EnvType.CLIENT)
    public void update(byte[] bs, int i, boolean bl) {
        int j = 0;
        boolean bl2 = !this.world.dimension.hasNoSky();

        for (int k = 0; k < this.sections.length; k++) {
            if ((i & 1 << k) != 0) {
                if (this.sections[k] == null) {
                    this.sections[k] = new WorldChunkSection(k << 4, bl2);
                }

                char[] cs = this.sections[k].getBlockStates();

                for (int l = 0; l < cs.length; l++) {
                    cs[l] = (char)((bs[j + 1] & 255) << 8 | bs[j] & 0xFF);
                    j += 2;
                }
            } else if (bl && this.sections[k] != null) {
                this.sections[k] = null;
            }
        }

        for (int m = 0; m < this.sections.length; m++) {
            if ((i & 1 << m) != 0 && this.sections[m] != null) {
                ChunkNibbleStorage chunkNibbleStorage = this.sections[m].getBlockLightStorage();
                System.arraycopy(bs, j, chunkNibbleStorage.getData(), 0, chunkNibbleStorage.getData().length);
                j += chunkNibbleStorage.getData().length;
            }
        }

        if (bl2) {
            for (int n = 0; n < this.sections.length; n++) {
                if ((i & 1 << n) != 0 && this.sections[n] != null) {
                    ChunkNibbleStorage chunkNibbleStorage2 = this.sections[n].getSkyLightStorage();
                    System.arraycopy(bs, j, chunkNibbleStorage2.getData(), 0, chunkNibbleStorage2.getData().length);
                    j += chunkNibbleStorage2.getData().length;
                }
            }
        }

        if (bl) {
            System.arraycopy(bs, j, this.biomes, 0, this.biomes.length);
            j += this.biomes.length;
        }

        for (int o = 0; o < this.sections.length; o++) {
            if (this.sections[o] != null && (i & 1 << o) != 0) {
                this.sections[o].validateBlockCounters();
            }
        }

        this.lightPopulated = true;
        this.terrainPopulated = true;
        this.populateHeightMapOnly();

        for (BlockEntity blockEntity : this.blockEntities.values()) {
            blockEntity.clearBlockCache();
        }
    }

    public byte[] getBiomes() {
        return this.biomes;
    }

    public void setBiomes(byte[] bs) {
        if (this.biomes.length != bs.length) {
            LOGGER.warn("Could not set level chunk biomes, array length is " + bs.length + " instead of " + this.biomes.length);
        } else {
            for (int i = 0; i < this.biomes.length; i++) {
                this.biomes[i] = bs[i];
            }
        }
    }

    public void resetBorderLightChecks() {
        this.nextBorderLightCheck = 0;
    }

    public void checkBorderLight() {
        if (this.nextBorderLightCheck < 4096) {
            BlockPos blockPos = new BlockPos(this.chunkX << 4, 0, this.chunkZ << 4);

            for (int i = 0; i < 8; i++) {
                if (this.nextBorderLightCheck >= 4096) {
                    return;
                }

                int j = this.nextBorderLightCheck % 16;
                int k = this.nextBorderLightCheck / 16 % 16;
                int l = this.nextBorderLightCheck / 256;
                this.nextBorderLightCheck++;

                for (int m = 0; m < 16; m++) {
                    BlockPos blockPos2 = blockPos.add(k, (j << 4) + m, l);
                    boolean bl = m == 0 || m == 15 || k == 0 || k == 15 || l == 0 || l == 15;
                    if (this.sections[j] == null && bl || this.sections[j] != null && this.sections[j].getBlock(k, m, l).getMaterial() == Material.AIR) {
                        for (Direction direction : Direction.values()) {
                            BlockPos blockPos3 = blockPos2.offset(direction);
                            if (this.world.getBlockState(blockPos3).getBlock().getLight() > 0) {
                                this.world.checkLight(blockPos3);
                            }
                        }

                        this.world.checkLight(blockPos2);
                    }
                }
            }
        }
    }

    public void populateLight() {
        this.terrainPopulated = true;
        this.lightPopulated = true;
        BlockPos blockPos = new BlockPos(this.chunkX << 4, 0, this.chunkZ << 4);
        if (!this.world.dimension.hasNoSky()) {
            if (this.world.isAreaLoaded(blockPos.add(-1, 0, -1), blockPos.add(16, this.world.getSeaLevel(), 16))) {
                label44:
                for (int i = 0; i < 16; i++) {
                    for (int j = 0; j < 16; j++) {
                        if (!this.checkLightAt(i, j)) {
                            this.lightPopulated = false;
                            break label44;
                        }
                    }
                }

                if (this.lightPopulated) {
                    for (Direction direction : Direction.Plane.HORIZONTAL) {
                        int k = direction.getAxisDirection() == Direction.AxisDirection.POSITIVE ? 16 : 1;
                        this.world.getChunk(blockPos.offset(direction, k)).checkBorderLight(direction.getOpposite());
                    }

                    this.queueLightUpdates();
                }
            } else {
                this.lightPopulated = false;
            }
        }
    }

    private void queueLightUpdates() {
        for (int i = 0; i < this.recheckGap.length; i++) {
            this.recheckGap[i] = true;
        }

        this.lightGaps(false);
    }

    private void checkBorderLight(Direction direction) {
        if (this.terrainPopulated) {
            if (direction == Direction.EAST) {
                for (int i = 0; i < 16; i++) {
                    this.checkLightAt(15, i);
                }
            } else if (direction == Direction.WEST) {
                for (int j = 0; j < 16; j++) {
                    this.checkLightAt(0, j);
                }
            } else if (direction == Direction.SOUTH) {
                for (int k = 0; k < 16; k++) {
                    this.checkLightAt(k, 15);
                }
            } else if (direction == Direction.NORTH) {
                for (int l = 0; l < 16; l++) {
                    this.checkLightAt(l, 0);
                }
            }
        }
    }

    private boolean checkLightAt(int i, int j) {
        int k = this.getHighestSectionOffset();
        boolean bl = false;
        boolean bl2 = false;
        BlockPos.Mutable mutable = new BlockPos.Mutable((this.chunkX << 4) + i, 0, (this.chunkZ << 4) + j);

        for (int l = k + 16 - 1; l > this.world.getSeaLevel() || l > 0 && !bl2; l--) {
            mutable.set(mutable.getX(), l, mutable.getZ());
            int m = this.getOpacity(mutable);
            if (m == 255 && mutable.getY() < this.world.getSeaLevel()) {
                bl2 = true;
            }

            if (!bl && m > 0) {
                bl = true;
            } else if (bl && m == 0 && !this.world.checkLight(mutable)) {
                return false;
            }
        }

        for (int n = mutable.getY(); n > 0; n--) {
            mutable.set(mutable.getX(), n, mutable.getZ());
            if (this.getBlock(mutable).getLight() > 0) {
                this.world.checkLight(mutable);
            }
        }

        return true;
    }

    public boolean isLoaded() {
        return this.loaded;
    }

    public World getWorld() {
        return this.world;
    }

    @Environment(EnvType.CLIENT)
    public void setLoaded(boolean bl) {
        this.loaded = bl;
    }

    public int[] getHeightMap() {
        return this.heightMap;
    }

    public void setHeightMap(int[] is) {
        if (this.heightMap.length != is.length) {
            LOGGER.warn("Could not set level chunk heightmap, array length is " + is.length + " instead of " + this.heightMap.length);
        } else {
            for (int i = 0; i < this.heightMap.length; i++) {
                this.heightMap[i] = is[i];
            }
        }
    }

    public Map<BlockPos, BlockEntity> getBlockEntities() {
        return this.blockEntities;
    }

    public TypeInstanceMultiMap<Entity>[] getEntities() {
        return this.entities;
    }

    public boolean isTerrainPopulated() {
        return this.terrainPopulated;
    }

    public void setTerrainPopulated(boolean bl) {
        this.terrainPopulated = bl;
    }

    public boolean isLightPopulated() {
        return this.lightPopulated;
    }

    public void setLightPopulated(boolean bl) {
        this.lightPopulated = bl;
    }

    public void setDirty(boolean bl) {
        this.dirty = bl;
    }

    public void setHasEntities(boolean bl) {
        this.lastSaveHadEntities = bl;
    }

    public void setLastSaveTime(long l) {
        this.lastSaveTime = l;
    }

    public int getLowestHeight() {
        return this.lowestHeight;
    }

    public long getInhabitedTime() {
        return this.inhabitedTime;
    }

    public void setInhabitedTime(long l) {
        this.inhabitedTime = l;
    }

    public enum BlockEntityCreationType {
        IMMEDIATE,
        QUEUED,
        CHECK;
    }
}

