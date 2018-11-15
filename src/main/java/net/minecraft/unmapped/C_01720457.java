package net.minecraft.unmapped;

import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.LightType;
import net.minecraft.world.chunk.ChunkNibbleStorage;

public final class C_01720457 extends C_71862855<C_64609550.C_49127402, C_64609550> {
    private static final Direction[] f_26859322 = Direction.values();
    private final BlockPos.Mutable f_33417923 = new BlockPos.Mutable();

    public C_01720457(C_23010493 c_23010493) {
        super(c_23010493, LightType.BLOCK, new C_64609550(c_23010493));
    }

    private int m_53333502(long l) {
        int i = BlockPos.parseX(l);
        int j = BlockPos.parseY(l);
        int k = BlockPos.parseZ(l);
        BlockView blockView = this.f_44876715.m_16648713(i >> 4, k >> 4);
        return blockView != null ? blockView.getBlockLight(this.f_33417923.set(i, j, k)) : 0;
    }

    @Override
    protected int m_16781641(long l, long m, int i) {
        if (m == -1L) {
            return 15;
        } else if (l == -1L) {
            return i + 15 - this.m_53333502(m);
        } else {
            return i >= 15 ? i : i + Math.max(1, this.m_40608457(l, m));
        }
    }

    @Override
    protected void m_43800339(long l, int i, boolean bl) {
        long m = BlockPos.blockToSectionPos(l);

        for (Direction direction : f_26859322) {
            long n = BlockPos.offset(l, direction);
            long o = BlockPos.blockToSectionPos(n);
            if (m == o || this.f_09061425.m_01360377(o)) {
                this.m_50680673(l, n, i, bl);
            }
        }
    }

    @Override
    protected int m_96527090(long l, long m, int i) {
        int j = i;
        if (-1L != m) {
            int k = this.m_16781641(-1L, l, 0);
            if (j > k) {
                j = k;
            }

            if (j == 0) {
                return j;
            }
        }

        long n = BlockPos.blockToSectionPos(l);
        ChunkNibbleStorage chunkNibbleStorage = this.f_09061425.m_46496608(n, true);

        for (Direction direction : f_26859322) {
            long o = BlockPos.offset(l, direction);
            if (o != m) {
                long p = BlockPos.blockToSectionPos(o);
                ChunkNibbleStorage chunkNibbleStorage2;
                if (n == p) {
                    chunkNibbleStorage2 = chunkNibbleStorage;
                } else {
                    chunkNibbleStorage2 = this.f_09061425.m_46496608(p, true);
                }

                if (chunkNibbleStorage2 != null) {
                    int q = this.m_16781641(o, l, this.m_69599760(chunkNibbleStorage2, o));
                    if (j > q) {
                        j = q;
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
    public void m_46881776(BlockPos blockPos, int i) {
        this.f_09061425.m_12183393();
        this.m_47654842(-1L, blockPos.toLong(), 15 - i, true);
    }
}

