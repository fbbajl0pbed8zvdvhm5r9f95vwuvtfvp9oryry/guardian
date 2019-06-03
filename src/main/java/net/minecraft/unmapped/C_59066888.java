package net.minecraft.unmapped;

import java.util.concurrent.atomic.AtomicInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.SectionPos;
import net.minecraft.world.LightType;
import net.minecraft.world.chunk.ChunkNibbleStorage;

public final class C_59066888 extends C_71862855<C_48904445.C_64117059, C_48904445> {
    private static final Direction[] f_87469064 = Direction.values();
    private static final Direction[] f_55216217 = new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};

    public C_59066888(C_23010493 c_23010493) {
        super(c_23010493, LightType.SKY, new C_48904445(c_23010493));
    }

    @Override
    protected int m_16781641(long l, long m, int i) {
        if (m == Long.MAX_VALUE) {
            return 15;
        }

        if (l == Long.MAX_VALUE) {
            if (!this.f_09061425.m_37512503(m)) {
                return 15;
            }

            i = 0;
        }

        if (i >= 15) {
            return i;
        }

        AtomicInteger atomicInteger = new AtomicInteger();
        BlockState blockState = this.m_91262735(m, atomicInteger);
        if (atomicInteger.get() >= 15) {
            return 15;
        }

        int j = BlockPos.parseX(l);
        int k = BlockPos.parseY(l);
        int n = BlockPos.parseZ(l);
        int o = BlockPos.parseX(m);
        int p = BlockPos.parseY(m);
        int q = BlockPos.parseZ(m);
        boolean bl = j == o && n == q;
        int r = Integer.signum(o - j);
        int s = Integer.signum(p - k);
        int t = Integer.signum(q - n);
        Direction direction;
        if (l == Long.MAX_VALUE) {
            direction = Direction.DOWN;
        } else {
            direction = Direction.m_03449521(r, s, t);
        }

        BlockState blockState2 = this.m_91262735(l, null);
        if (direction != null) {
            VoxelShape voxelShape = this.m_62763706(blockState2, l, direction);
            VoxelShape voxelShape2 = this.m_62763706(blockState, m, direction.getOpposite());
            if (VoxelShapes.m_24017381(voxelShape, voxelShape2)) {
                return 15;
            }
        } else {
            VoxelShape voxelShape3 = this.m_62763706(blockState2, l, Direction.DOWN);
            if (VoxelShapes.m_24017381(voxelShape3, VoxelShapes.empty())) {
                return 15;
            }

            int u = bl ? -1 : 0;
            Direction direction3 = Direction.m_03449521(r, u, t);
            if (direction3 == null) {
                return 15;
            }

            VoxelShape voxelShape4 = this.m_62763706(blockState, m, direction3.getOpposite());
            if (VoxelShapes.m_24017381(VoxelShapes.empty(), voxelShape4)) {
                return 15;
            }
        }

        boolean bl2 = l == Long.MAX_VALUE || bl && k > p;
        return bl2 && i == 0 && atomicInteger.get() == 0 ? 0 : i + Math.max(1, atomicInteger.get());
    }

    @Override
    protected void m_43800339(long l, int i, boolean bl) {
        long m = SectionPos.blockToSectionPos(l);
        int j = BlockPos.parseY(l);
        int k = SectionPos.blockToLocalCoord(j);
        int n = SectionPos.blockToSectionCoord(j);
        int o;
        if (k != 0) {
            o = 0;
        } else {
            int p = 0;

            while (!this.f_09061425.m_01360377(SectionPos.offset(m, 0, -p - 1, 0)) && this.f_09061425.m_12749469(n - p - 1)) {
                p++;
            }

            o = p;
        }

        long r = BlockPos.offset(l, 0, -1 - o * 16, 0);
        long s = SectionPos.blockToSectionPos(r);
        if (m == s || this.f_09061425.m_01360377(s)) {
            this.m_50680673(l, r, i, bl);
        }

        long t = BlockPos.offset(l, Direction.UP);
        long u = SectionPos.blockToSectionPos(t);
        if (m == u || this.f_09061425.m_01360377(u)) {
            this.m_50680673(l, t, i, bl);
        }

        for (Direction direction : f_55216217) {
            int v = 0;

            do {
                long w = BlockPos.offset(l, direction.getOffsetX(), -v, direction.getOffsetZ());
                long x = SectionPos.blockToSectionPos(w);
                if (m == x) {
                    this.m_50680673(l, w, i, bl);
                    break;
                }

                if (this.f_09061425.m_01360377(x)) {
                    this.m_50680673(l, w, i, bl);
                }
            } while (++v <= o * 16);
        }
    }

    @Override
    protected int m_96527090(long l, long m, int i) {
        int j = i;
        if (Long.MAX_VALUE != m) {
            int k = this.m_16781641(Long.MAX_VALUE, l, 0);
            if (j > k) {
                j = k;
            }

            if (j == 0) {
                return j;
            }
        }

        long n = SectionPos.blockToSectionPos(l);
        ChunkNibbleStorage chunkNibbleStorage = this.f_09061425.m_46496608(n, true);

        for (Direction direction : f_87469064) {
            long o = BlockPos.offset(l, direction);
            long p = SectionPos.blockToSectionPos(o);
            ChunkNibbleStorage chunkNibbleStorage2;
            if (n == p) {
                chunkNibbleStorage2 = chunkNibbleStorage;
            } else {
                chunkNibbleStorage2 = this.f_09061425.m_46496608(p, true);
            }

            if (chunkNibbleStorage2 != null) {
                if (o != m) {
                    int q = this.m_16781641(o, l, this.m_69599760(chunkNibbleStorage2, o));
                    if (j > q) {
                        j = q;
                    }

                    if (j == 0) {
                        return j;
                    }
                }
            } else if (direction != Direction.DOWN) {
                for (o = BlockPos.m_75178776(o); !this.f_09061425.m_01360377(p) && !this.f_09061425.m_72335368(p); o = BlockPos.offset(o, 0, 16, 0)) {
                    p = SectionPos.offset(p, Direction.UP);
                }

                ChunkNibbleStorage chunkNibbleStorage4 = this.f_09061425.m_46496608(p, true);
                if (o != m) {
                    int r;
                    if (chunkNibbleStorage4 != null) {
                        r = this.m_16781641(o, l, this.m_69599760(chunkNibbleStorage4, o));
                    } else {
                        r = this.f_09061425.m_97771809(p) ? 0 : 15;
                    }

                    if (j > r) {
                        j = r;
                    }

                    if (j == 0) {
                        return j;
                    }
                }
            }
        }

        return j;
    }

    @Override
    protected void m_88520906(long l) {
        this.f_09061425.m_12183393();
        long m = SectionPos.blockToSectionPos(l);
        if (this.f_09061425.m_01360377(m)) {
            super.m_88520906(l);
        } else {
            for (l = BlockPos.m_75178776(l); !this.f_09061425.m_01360377(m) && !this.f_09061425.m_72335368(m); l = BlockPos.offset(l, 0, 16, 0)) {
                m = SectionPos.offset(m, Direction.UP);
            }

            if (this.f_09061425.m_01360377(m)) {
                super.m_88520906(l);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String m_37827194(long l) {
        return super.m_37827194(l) + (this.f_09061425.m_72335368(l) ? "*" : "");
    }
}

