package net.minecraft.world.level.lighting;

import java.util.Arrays;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.apache.commons.lang3.mutable.MutableInt;

public abstract class LayerLightEngine<M extends DataLayerStorageMap<M>, S extends LayerLightSectionStorage<M>>
    extends DynamicGraphMinFixedPoint
    implements LayerLightEventListener {
    public static final long SELF_SOURCE = Long.MAX_VALUE;
    private static final Direction[] DIRECTIONS = Direction.values();
    protected final LightChunkGetter chunkSource;
    protected final LightLayer layer;
    protected final S storage;
    private boolean runningLightUpdates;
    protected final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
    private static final int CACHE_SIZE = 2;
    private final long[] lastChunkPos = new long[2];
    private final BlockGetter[] lastChunk = new BlockGetter[2];

    public LayerLightEngine(LightChunkGetter lightChunkGetter, LightLayer lightLayer, S layerLightSectionStorage) {
        super(16, 256, 8192);
        this.chunkSource = lightChunkGetter;
        this.layer = lightLayer;
        this.storage = layerLightSectionStorage;
        this.clearCache();
    }

    @Override
    protected void checkNode(long levelPos) {
        this.storage.runAllUpdates();
        if (this.storage.storingLightForSection(SectionPos.blockToSection(levelPos))) {
            super.checkNode(levelPos);
        }
    }

    @Nullable
    private BlockGetter getChunk(int chunkX, int chunkZ) {
        long l = ChunkPos.asLong(chunkX, chunkZ);

        for (int i = 0; i < 2; i++) {
            if (l == this.lastChunkPos[i]) {
                return this.lastChunk[i];
            }
        }

        BlockGetter blockGetter = this.chunkSource.getChunkForLighting(chunkX, chunkZ);

        for (int j = 1; j > 0; j--) {
            this.lastChunkPos[j] = this.lastChunkPos[j - 1];
            this.lastChunk[j] = this.lastChunk[j - 1];
        }

        this.lastChunkPos[0] = l;
        this.lastChunk[0] = blockGetter;
        return blockGetter;
    }

    private void clearCache() {
        Arrays.fill(this.lastChunkPos, ChunkPos.INVALID_CHUNK_POS);
        Arrays.fill(this.lastChunk, null);
    }

    protected BlockState getStateAndOpacity(long pos, @Nullable MutableInt opacityOut) {
        if (pos == Long.MAX_VALUE) {
            if (opacityOut != null) {
                opacityOut.setValue(0);
            }

            return Blocks.AIR.defaultBlockState();
        } else {
            int i = SectionPos.blockToSectionCoord(BlockPos.getX(pos));
            int j = SectionPos.blockToSectionCoord(BlockPos.getZ(pos));
            BlockGetter blockGetter = this.getChunk(i, j);
            if (blockGetter == null) {
                if (opacityOut != null) {
                    opacityOut.setValue(16);
                }

                return Blocks.BEDROCK.defaultBlockState();
            } else {
                this.pos.set(pos);
                BlockState blockState = blockGetter.getBlockState(this.pos);
                boolean bl = blockState.canOcclude() && blockState.useShapeForLightOcclusion();
                if (opacityOut != null) {
                    opacityOut.setValue(blockState.getLightBlock(this.chunkSource.getLevel(), this.pos));
                }

                return bl ? blockState : Blocks.AIR.defaultBlockState();
            }
        }
    }

    protected VoxelShape getShape(BlockState blockState, long levelPos, Direction direction) {
        return blockState.canOcclude() ? blockState.getFaceOcclusionShape(this.chunkSource.getLevel(), this.pos.set(levelPos), direction) : Shapes.empty();
    }

    public static int getLightBlockInto(
        BlockGetter blockGetter, BlockState blockState, BlockPos blockPos, BlockState blockState2, BlockPos blockPos2, Direction direction, int i
    ) {
        boolean bl = blockState.canOcclude() && blockState.useShapeForLightOcclusion();
        boolean bl2 = blockState2.canOcclude() && blockState2.useShapeForLightOcclusion();
        if (!bl && !bl2) {
            return i;
        }

        VoxelShape voxelShape = bl ? blockState.getOcclusionShape(blockGetter, blockPos) : Shapes.empty();
        VoxelShape voxelShape2 = bl2 ? blockState2.getOcclusionShape(blockGetter, blockPos2) : Shapes.empty();
        return Shapes.mergedFaceOccludes(voxelShape, voxelShape2, direction) ? 16 : i;
    }

    @Override
    protected boolean isSource(long pos) {
        return pos == Long.MAX_VALUE;
    }

    /**
     * Computes level propagated from neighbors of specified position with given existing level, excluding the given source position.
     */
    @Override
    protected int getComputedLevel(long pos, long excludedSourcePos, int level) {
        return 0;
    }

    @Override
    protected int getLevel(long sectionPos) {
        return sectionPos == Long.MAX_VALUE ? 0 : 15 - this.storage.getStoredLevel(sectionPos);
    }

    protected int getLevel(DataLayer array, long levelPos) {
        return 15
            - array.get(
                SectionPos.sectionRelative(BlockPos.getX(levelPos)),
                SectionPos.sectionRelative(BlockPos.getY(levelPos)),
                SectionPos.sectionRelative(BlockPos.getZ(levelPos))
            );
    }

    @Override
    protected void setLevel(long sectionPos, int level) {
        this.storage.setStoredLevel(sectionPos, Math.min(15, 15 - level));
    }

    /**
     * Returns level propagated from start position with specified level to the neighboring end position.
     */
    @Override
    protected int computeLevelFromNeighbor(long startPos, long endPos, int startLevel) {
        return 0;
    }

    @Override
    public boolean hasLightWork() {
        return this.hasWork() || this.storage.hasWork() || this.storage.hasInconsistencies();
    }

    @Override
    public int runUpdates(int i, boolean bl, boolean bl2) {
        if (!this.runningLightUpdates) {
            if (this.storage.hasWork()) {
                i = this.storage.runUpdates(i);
                if (i == 0) {
                    return i;
                }
            }

            this.storage.markNewInconsistencies(this, bl, bl2);
        }

        this.runningLightUpdates = true;
        if (this.hasWork()) {
            i = this.runUpdates(i);
            this.clearCache();
            if (i == 0) {
                return i;
            }
        }

        this.runningLightUpdates = false;
        this.storage.swapSectionMap();
        return i;
    }

    protected void queueSectionData(long sectionPos, @Nullable DataLayer array, boolean bl) {
        this.storage.queueSectionData(sectionPos, array, bl);
    }

    @Nullable
    @Override
    public DataLayer getDataLayerData(SectionPos sectionPos) {
        return this.storage.getDataLayerData(sectionPos.asLong());
    }

    @Override
    public int getLightValue(BlockPos levelPos) {
        return this.storage.getLightValue(levelPos.asLong());
    }

    public String getDebugData(long sectionPos) {
        return this.storage.getLevel(sectionPos) + "";
    }

    @Override
    public void checkBlock(BlockPos blockPos) {
        long l = blockPos.asLong();
        this.checkNode(l);

        for (Direction direction : DIRECTIONS) {
            this.checkNode(BlockPos.offset(l, direction));
        }
    }

    @Override
    public void onBlockEmissionIncrease(BlockPos blockPos, int i) {
    }

    @Override
    public void updateSectionStatus(SectionPos pos, boolean isEmpty) {
        this.storage.updateSectionStatus(pos.asLong(), isEmpty);
    }

    @Override
    public void enableLightSources(ChunkPos chunkPos, boolean bl) {
        long l = SectionPos.getZeroNode(SectionPos.asLong(chunkPos.x, 0, chunkPos.z));
        this.storage.enableLightSources(l, bl);
    }

    public void retainData(ChunkPos pos, boolean retain) {
        long l = SectionPos.getZeroNode(SectionPos.asLong(pos.x, 0, pos.z));
        this.storage.retainData(l, retain);
    }
}

