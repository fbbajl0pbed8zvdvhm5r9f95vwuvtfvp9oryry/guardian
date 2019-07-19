package net.minecraft.world.level.lighting;

import java.util.concurrent.atomic.AtomicInteger;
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

public final class SkyLightEngine extends LayerLightEngine<SkyLightSectionStorage.SkyDataLayerStorageMap, SkyLightSectionStorage> {
    private static final Direction[] DIRECTIONS = Direction.values();
    private static final Direction[] HORIZONTALS;

    public SkyLightEngine(LightChunkGetter lightChunkGetter) {
        super(lightChunkGetter, LightLayer.SKY, new SkyLightSectionStorage(lightChunkGetter));
    }

    protected int computeLevelFromNeighbor(long l, long m, int i) {
        if (m == Long.MAX_VALUE) {
            return 15;
        } else {
            if (l == Long.MAX_VALUE) {
                if (!((SkyLightSectionStorage)this.storage).hasLightSource(m)) {
                    return 15;
                }

                i = 0;
            }

            if (i >= 15) {
                return i;
            } else {
                AtomicInteger atomicInteger = new AtomicInteger();
                BlockState blockState = this.getStateAndOpacity(m, atomicInteger);
                if (atomicInteger.get() >= 15) {
                    return 15;
                } else {
                    int j = BlockPos.getX(l);
                    int k = BlockPos.getY(l);
                    int n = BlockPos.getZ(l);
                    int o = BlockPos.getX(m);
                    int p = BlockPos.getY(m);
                    int q = BlockPos.getZ(m);
                    boolean bl = j == o && n == q;
                    int r = Integer.signum(o - j);
                    int s = Integer.signum(p - k);
                    int t = Integer.signum(q - n);
                    Direction direction2;
                    if (l == Long.MAX_VALUE) {
                        direction2 = Direction.DOWN;
                    } else {
                        direction2 = Direction.fromNormal(r, s, t);
                    }

                    BlockState blockState2 = this.getStateAndOpacity(l, (AtomicInteger)null);
                    VoxelShape voxelShape;
                    if (direction2 != null) {
                        voxelShape = this.getShape(blockState2, l, direction2);
                        VoxelShape voxelShape2 = this.getShape(blockState, m, direction2.getOpposite());
                        if (Shapes.faceShapeOccludes(voxelShape, voxelShape2)) {
                            return 15;
                        }
                    } else {
                        voxelShape = this.getShape(blockState2, l, Direction.DOWN);
                        if (Shapes.faceShapeOccludes(voxelShape, Shapes.empty())) {
                            return 15;
                        }

                        int u = bl ? -1 : 0;
                        Direction direction3 = Direction.fromNormal(r, u, t);
                        if (direction3 == null) {
                            return 15;
                        }

                        VoxelShape voxelShape4 = this.getShape(blockState, m, direction3.getOpposite());
                        if (Shapes.faceShapeOccludes(Shapes.empty(), voxelShape4)) {
                            return 15;
                        }
                    }

                    boolean bl2 = l == Long.MAX_VALUE || bl && k > p;
                    return bl2 && i == 0 && atomicInteger.get() == 0 ? 0 : i + Math.max(1, atomicInteger.get());
                }
            }
        }
    }

    protected void checkNeighborsAfterUpdate(long l, int i, boolean bl) {
        long m = SectionPos.blockToSection(l);
        int j = BlockPos.getY(l);
        int k = SectionPos.sectionRelative(j);
        int n = SectionPos.blockToSectionCoord(j);
        int q;
        if (k != 0) {
            q = 0;
        } else {
            int p;
            for(p = 0; !((SkyLightSectionStorage)this.storage).storingLightForSection(SectionPos.offset(m, 0, -p - 1, 0)) && ((SkyLightSectionStorage)this.storage).hasSectionsBelow(n - p - 1); ++p) {
            }

            q = p;
        }

        long r = BlockPos.offset(l, 0, -1 - q * 16, 0);
        long s = SectionPos.blockToSection(r);
        if (m == s || ((SkyLightSectionStorage)this.storage).storingLightForSection(s)) {
            this.checkNeighbor(l, r, i, bl);
        }

        long t = BlockPos.offset(l, Direction.UP);
        long u = SectionPos.blockToSection(t);
        if (m == u || ((SkyLightSectionStorage)this.storage).storingLightForSection(u)) {
            this.checkNeighbor(l, t, i, bl);
        }

        Direction[] var19 = HORIZONTALS;
        int var20 = var19.length;

        for(int var21 = 0; var21 < var20; ++var21) {
            Direction direction = var19[var21];
            int v = 0;

            while(true) {
                long w = BlockPos.offset(l, direction.getStepX(), -v, direction.getStepZ());
                long x = SectionPos.blockToSection(w);
                if (m == x) {
                    this.checkNeighbor(l, w, i, bl);
                    break;
                }

                if (((SkyLightSectionStorage)this.storage).storingLightForSection(x)) {
                    this.checkNeighbor(l, w, i, bl);
                }

                ++v;
                if (v > q * 16) {
                    break;
                }
            }
        }

    }

    protected int getComputedLevel(long l, long m, int i) {
        int j = i;
        if (Long.MAX_VALUE != m) {
            int k = this.computeLevelFromNeighbor(Long.MAX_VALUE, l, 0);
            if (i > k) {
                j = k;
            }

            if (j == 0) {
                return j;
            }
        }

        long n = SectionPos.blockToSection(l);
        DataLayer dataLayer = ((SkyLightSectionStorage)this.storage).getDataLayer(n, true);
        Direction[] var10 = DIRECTIONS;
        int var11 = var10.length;

        for(int var12 = 0; var12 < var11; ++var12) {
            Direction direction = var10[var12];
            long o = BlockPos.offset(l, direction);
            long p = SectionPos.blockToSection(o);
            DataLayer dataLayer3;
            if (n == p) {
                dataLayer3 = dataLayer;
            } else {
                dataLayer3 = ((SkyLightSectionStorage)this.storage).getDataLayer(p, true);
            }

            if (dataLayer3 != null) {
                if (o != m) {
                    int q = this.computeLevelFromNeighbor(o, l, this.getLevel(dataLayer3, o));
                    if (j > q) {
                        j = q;
                    }

                    if (j == 0) {
                        return j;
                    }
                }
            } else if (direction != Direction.DOWN) {
                for(o = BlockPos.getFlatIndex(o); !((SkyLightSectionStorage)this.storage).storingLightForSection(p) && !((SkyLightSectionStorage)this.storage).isAboveData(p); o = BlockPos.offset(o, 0, 16, 0)) {
                    p = SectionPos.offset(p, Direction.UP);
                }

                DataLayer dataLayer4 = ((SkyLightSectionStorage)this.storage).getDataLayer(p, true);
                if (o != m) {
                    int s;
                    if (dataLayer4 != null) {
                        s = this.computeLevelFromNeighbor(o, l, this.getLevel(dataLayer4, o));
                    } else {
                        s = ((SkyLightSectionStorage)this.storage).lightOnInSection(p) ? 0 : 15;
                    }

                    if (j > s) {
                        j = s;
                    }

                    if (j == 0) {
                        return j;
                    }
                }
            }
        }

        return j;
    }

    protected void checkNode(long l) {
        ((SkyLightSectionStorage)this.storage).runAllUpdates();
        long m = SectionPos.blockToSection(l);
        if (((SkyLightSectionStorage)this.storage).storingLightForSection(m)) {
            super.checkNode(l);
        } else {
            for(l = BlockPos.getFlatIndex(l); !((SkyLightSectionStorage)this.storage).storingLightForSection(m) && !((SkyLightSectionStorage)this.storage).isAboveData(m); l = BlockPos.offset(l, 0, 16, 0)) {
                m = SectionPos.offset(m, Direction.UP);
            }

            if (((SkyLightSectionStorage)this.storage).storingLightForSection(m)) {
                super.checkNode(l);
            }
        }

    }

    @Environment(EnvType.CLIENT)
    public String getDebugData(long l) {
        return super.getDebugData(l) + (((SkyLightSectionStorage)this.storage).isAboveData(l) ? "*" : "");
    }

    static {
        HORIZONTALS = new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};
    }
}

