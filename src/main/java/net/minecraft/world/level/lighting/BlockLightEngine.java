package net.minecraft.world.level.lighting;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.apache.commons.lang3.mutable.MutableInt;

public final class BlockLightEngine extends LayerLightEngine<BlockLightSectionStorage.BlockDataLayerStorageMap, BlockLightSectionStorage> {
    private static final Direction[] DIRECTIONS = Direction.values();
    private final BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

    public BlockLightEngine(LightChunkGetter lightChunkGetter) {
        super(lightChunkGetter, LightLayer.BLOCK, new BlockLightSectionStorage(lightChunkGetter));
    }

    private int getLightEmission(long levelPos) {
        int i = BlockPos.getX(levelPos);
        int j = BlockPos.getY(levelPos);
        int k = BlockPos.getZ(levelPos);
        BlockGetter blockGetter = this.chunkSource.getChunkForLighting(SectionPos.blockToSectionCoord(i), SectionPos.blockToSectionCoord(k));
        return blockGetter != null ? blockGetter.getLightEmission(this.pos.set(i, j, k)) : 0;
    }

    /**
     * Returns level propagated from start position with specified level to the neighboring end position.
     */
    @Override
    protected int computeLevelFromNeighbor(long startPos, long endPos, int startLevel) {
        if (endPos == Long.MAX_VALUE) {
            return 15;
        }

        if (startPos == Long.MAX_VALUE) {
            return startLevel + 15 - this.getLightEmission(endPos);
        }

        if (startLevel >= 15) {
            return startLevel;
        }

        int i = Integer.signum(BlockPos.getX(endPos) - BlockPos.getX(startPos));
        int j = Integer.signum(BlockPos.getY(endPos) - BlockPos.getY(startPos));
        int k = Integer.signum(BlockPos.getZ(endPos) - BlockPos.getZ(startPos));
        Direction direction = Direction.fromNormal(i, j, k);
        if (direction == null) {
            return 15;
        }

        MutableInt mutableInt = new MutableInt();
        BlockState blockState = this.getStateAndOpacity(endPos, mutableInt);
        if (mutableInt.getValue() >= 15) {
            return 15;
        }

        BlockState blockState2 = this.getStateAndOpacity(startPos, null);
        VoxelShape voxelShape = this.getShape(blockState2, startPos, direction);
        VoxelShape voxelShape2 = this.getShape(blockState, endPos, direction.getOpposite());
        return Shapes.faceShapeOccludes(voxelShape, voxelShape2) ? 15 : startLevel + Math.max(1, mutableInt.getValue());
    }

    @Override
    protected void checkNeighborsAfterUpdate(long pos, int level, boolean isDecreasing) {
        long l = SectionPos.blockToSection(pos);

        for (Direction direction : DIRECTIONS) {
            long m = BlockPos.offset(pos, direction);
            long n = SectionPos.blockToSection(m);
            if (l == n || this.storage.storingLightForSection(n)) {
                this.checkNeighbor(pos, m, level, isDecreasing);
            }
        }
    }

    /**
     * Computes level propagated from neighbors of specified position with given existing level, excluding the given source position.
     */
    @Override
    protected int getComputedLevel(long pos, long excludedSourcePos, int level) {
        int i = level;
        if (Long.MAX_VALUE != excludedSourcePos) {
            int j = this.computeLevelFromNeighbor(Long.MAX_VALUE, pos, 0);
            if (i > j) {
                i = j;
            }

            if (i == 0) {
                return i;
            }
        }

        long l = SectionPos.blockToSection(pos);
        DataLayer dataLayer = this.storage.getDataLayer(l, true);

        for (Direction direction : DIRECTIONS) {
            long m = BlockPos.offset(pos, direction);
            if (m != excludedSourcePos) {
                long n = SectionPos.blockToSection(m);
                DataLayer dataLayer2;
                if (l == n) {
                    dataLayer2 = dataLayer;
                } else {
                    dataLayer2 = this.storage.getDataLayer(n, true);
                }

                if (dataLayer2 != null) {
                    int k = this.computeLevelFromNeighbor(m, pos, this.getLevel(dataLayer2, m));
                    if (i > k) {
                        i = k;
                    }

                    if (i == 0) {
                        return i;
                    }
                }
            }
        }

        return i;
    }

    @Override
    public void onBlockEmissionIncrease(BlockPos blockPos, int i) {
        this.storage.runAllUpdates();
        this.checkEdge(Long.MAX_VALUE, blockPos.asLong(), 15 - i, true);
    }
}

