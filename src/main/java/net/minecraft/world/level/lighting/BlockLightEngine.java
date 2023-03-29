package net.minecraft.world.level.lighting;

import com.google.common.annotations.VisibleForTesting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LightChunkGetter;

public final class BlockLightEngine extends LayerLightEngine<BlockLightSectionStorage.BlockDataLayerStorageMap, BlockLightSectionStorage> {
    private static final Direction[] DIRECTIONS = Direction.values();
    private final BlockPos.MutableBlockPos pos;

    public BlockLightEngine(LightChunkGetter lightChunkGetter) {
        this(lightChunkGetter, new BlockLightSectionStorage(lightChunkGetter));
    }

    @VisibleForTesting
    public BlockLightEngine(LightChunkGetter lightChunkGetter, BlockLightSectionStorage blockLightSectionStorage) {
        super(lightChunkGetter, blockLightSectionStorage);
        this.pos = new BlockPos.MutableBlockPos();
    }

    private int getLightEmission(long l) {
        return this.getState(this.pos.set(l)).getLightEmission();
    }

    protected int computeLevelFromNeighbor(long l, long m, int i) {
        if (this.isSource(m)) {
            return 15;
        } else if (this.isSource(l)) {
            return i + 15 - this.getLightEmission(m);
        } else if (i >= 14) {
            return 15;
        } else {
            this.pos.set(m);
            BlockState blockState = this.getState(this.pos);
            int j = this.getOpacity(blockState, this.pos);
            if (j >= 15) {
                return 15;
            } else {
                Direction direction = getDirection(l, m);
                if (direction == null) {
                    return 15;
                } else {
                    this.pos.set(l);
                    BlockState blockState2 = this.getState(this.pos);
                    return this.shapeOccludes(l, blockState2, m, blockState, direction) ? 15 : i + Math.max(1, j);
                }
            }
        }
    }

    protected void checkNeighborsAfterUpdate(long l, int i, boolean bl) {
        if (!bl || i < this.levelCount - 2) {
            long m = SectionPos.blockToSection(l);
            Direction[] var7 = DIRECTIONS;
            int var8 = var7.length;

            for(int var9 = 0; var9 < var8; ++var9) {
                Direction direction = var7[var9];
                long n = BlockPos.offset(l, direction);
                long o = SectionPos.blockToSection(n);
                if (m == o || ((BlockLightSectionStorage)this.storage).storingLightForSection(o)) {
                    this.checkNeighbor(l, n, i, bl);
                }
            }

        }
    }

    protected int getComputedLevel(long l, long m, int i) {
        int j = i;
        if (!this.isSource(m)) {
            int k = this.computeLevelFromNeighbor(Long.MAX_VALUE, l, 0);
            if (i > k) {
                j = k;
            }

            if (j == 0) {
                return j;
            }
        }

        long n = SectionPos.blockToSection(l);
        DataLayer dataLayer = ((BlockLightSectionStorage)this.storage).getDataLayer(n, true);
        Direction[] var10 = DIRECTIONS;
        int var11 = var10.length;

        for(int var12 = 0; var12 < var11; ++var12) {
            Direction direction = var10[var12];
            long o = BlockPos.offset(l, direction);
            if (o != m) {
                long p = SectionPos.blockToSection(o);
                DataLayer dataLayer3;
                if (n == p) {
                    dataLayer3 = dataLayer;
                } else {
                    dataLayer3 = ((BlockLightSectionStorage)this.storage).getDataLayer(p, true);
                }

                if (dataLayer3 != null) {
                    int q = this.getLevel(dataLayer3, o);
                    if (q + 1 < j) {
                        int r = this.computeLevelFromNeighbor(o, l, q);
                        if (j > r) {
                            j = r;
                        }

                        if (j == 0) {
                            return j;
                        }
                    }
                }
            }
        }

        return j;
    }

    public void onBlockEmissionIncrease(BlockPos blockPos, int i) {
        ((BlockLightSectionStorage)this.storage).runAllUpdates();
        this.checkEdge(Long.MAX_VALUE, blockPos.asLong(), 15 - i, true);
    }
}

