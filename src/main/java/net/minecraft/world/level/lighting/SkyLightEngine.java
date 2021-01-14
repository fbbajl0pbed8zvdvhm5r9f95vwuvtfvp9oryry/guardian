package net.minecraft.world.level.lighting;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LightChunkGetter;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.apache.commons.lang3.mutable.MutableInt;

public final class SkyLightEngine extends LayerLightEngine<SkyLightSectionStorage.SkyDataLayerStorageMap, SkyLightSectionStorage> {
    private static final Direction[] DIRECTIONS = Direction.values();
    private static final Direction[] HORIZONTALS = new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};

    public SkyLightEngine(LightChunkGetter lightChunkGetter) {
        super(lightChunkGetter, LightLayer.SKY, new SkyLightSectionStorage(lightChunkGetter));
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
            if (!this.storage.hasLightSource(endPos)) {
                return 15;
            }

            startLevel = 0;
        }

        if (startLevel >= 15) {
            return startLevel;
        }

        MutableInt mutableInt = new MutableInt();
        BlockState blockState = this.getStateAndOpacity(endPos, mutableInt);
        if (mutableInt.getValue() >= 15) {
            return 15;
        }

        int i = BlockPos.getX(startPos);
        int j = BlockPos.getY(startPos);
        int k = BlockPos.getZ(startPos);
        int l = BlockPos.getX(endPos);
        int m = BlockPos.getY(endPos);
        int n = BlockPos.getZ(endPos);
        boolean bl = i == l && k == n;
        int o = Integer.signum(l - i);
        int p = Integer.signum(m - j);
        int q = Integer.signum(n - k);
        Direction direction;
        if (startPos == Long.MAX_VALUE) {
            direction = Direction.DOWN;
        } else {
            direction = Direction.fromNormal(o, p, q);
        }

        BlockState blockState2 = this.getStateAndOpacity(startPos, null);
        if (direction != null) {
            VoxelShape voxelShape = this.getShape(blockState2, startPos, direction);
            VoxelShape voxelShape2 = this.getShape(blockState, endPos, direction.getOpposite());
            if (Shapes.faceShapeOccludes(voxelShape, voxelShape2)) {
                return 15;
            }
        } else {
            VoxelShape voxelShape3 = this.getShape(blockState2, startPos, Direction.DOWN);
            if (Shapes.faceShapeOccludes(voxelShape3, Shapes.empty())) {
                return 15;
            }

            int r = bl ? -1 : 0;
            Direction direction3 = Direction.fromNormal(o, r, q);
            if (direction3 == null) {
                return 15;
            }

            VoxelShape voxelShape4 = this.getShape(blockState, endPos, direction3.getOpposite());
            if (Shapes.faceShapeOccludes(Shapes.empty(), voxelShape4)) {
                return 15;
            }
        }

        boolean bl2 = startPos == Long.MAX_VALUE || bl && j > m;
        return bl2 && startLevel == 0 && mutableInt.getValue() == 0 ? 0 : startLevel + Math.max(1, mutableInt.getValue());
    }

    @Override
    protected void checkNeighborsAfterUpdate(long pos, int level, boolean isDecreasing) {
        long l = SectionPos.blockToSection(pos);
        int i = BlockPos.getY(pos);
        int j = SectionPos.sectionRelative(i);
        int k = SectionPos.blockToSectionCoord(i);
        int m;
        if (j != 0) {
            m = 0;
        } else {
            int n = 0;

            while (!this.storage.storingLightForSection(SectionPos.offset(l, 0, -n - 1, 0)) && this.storage.hasSectionsBelow(k - n - 1)) {
                n++;
            }

            m = n;
        }

        long p = BlockPos.offset(pos, 0, -1 - m * 16, 0);
        long q = SectionPos.blockToSection(p);
        if (l == q || this.storage.storingLightForSection(q)) {
            this.checkNeighbor(pos, p, level, isDecreasing);
        }

        long r = BlockPos.offset(pos, Direction.UP);
        long s = SectionPos.blockToSection(r);
        if (l == s || this.storage.storingLightForSection(s)) {
            this.checkNeighbor(pos, r, level, isDecreasing);
        }

        for (Direction direction : HORIZONTALS) {
            int t = 0;

            do {
                long u = BlockPos.offset(pos, direction.getStepX(), -t, direction.getStepZ());
                long v = SectionPos.blockToSection(u);
                if (l == v) {
                    this.checkNeighbor(pos, u, level, isDecreasing);
                    break;
                }

                if (this.storage.storingLightForSection(v)) {
                    this.checkNeighbor(pos, u, level, isDecreasing);
                }
            } while (++t <= m * 16);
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
            long n = SectionPos.blockToSection(m);
            DataLayer dataLayer2;
            if (l == n) {
                dataLayer2 = dataLayer;
            } else {
                dataLayer2 = this.storage.getDataLayer(n, true);
            }

            if (dataLayer2 != null) {
                if (m != excludedSourcePos) {
                    int k = this.computeLevelFromNeighbor(m, pos, this.getLevel(dataLayer2, m));
                    if (i > k) {
                        i = k;
                    }

                    if (i == 0) {
                        return i;
                    }
                }
            } else if (direction != Direction.DOWN) {
                for (m = BlockPos.getFlatIndex(m); !this.storage.storingLightForSection(n) && !this.storage.isAboveData(n); m = BlockPos.offset(m, 0, 16, 0)) {
                    n = SectionPos.offset(n, Direction.UP);
                }

                DataLayer dataLayer4 = this.storage.getDataLayer(n, true);
                if (m != excludedSourcePos) {
                    int o;
                    if (dataLayer4 != null) {
                        o = this.computeLevelFromNeighbor(m, pos, this.getLevel(dataLayer4, m));
                    } else {
                        o = this.storage.lightOnInSection(n) ? 0 : 15;
                    }

                    if (i > o) {
                        i = o;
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
    protected void checkNode(long levelPos) {
        this.storage.runAllUpdates();
        long l = SectionPos.blockToSection(levelPos);
        if (this.storage.storingLightForSection(l)) {
            super.checkNode(levelPos);
        } else {
            for (levelPos = BlockPos.getFlatIndex(levelPos);
                !this.storage.storingLightForSection(l) && !this.storage.isAboveData(l);
                levelPos = BlockPos.offset(levelPos, 0, 16, 0)
            ) {
                l = SectionPos.offset(l, Direction.UP);
            }

            if (this.storage.storingLightForSection(l)) {
                super.checkNode(levelPos);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String getDebugData(long sectionPos) {
        return super.getDebugData(sectionPos) + (this.storage.isAboveData(sectionPos) ? "*" : "");
    }
}

