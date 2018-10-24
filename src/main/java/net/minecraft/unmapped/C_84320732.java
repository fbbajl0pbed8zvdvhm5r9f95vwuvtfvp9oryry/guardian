package net.minecraft.unmapped;

import net.minecraft.util.math.ChunkPos;

public abstract class C_84320732 extends C_33517948 {
    protected static final long f_03929134 = ChunkPos.toLong(1875016, 1875016);

    protected C_84320732(int i, int j, int k) {
        super(i, j, k);
    }

    @Override
    protected boolean m_19391488(long l) {
        return l == f_03929134;
    }

    @Override
    protected void m_43800339(long l, int i, boolean bl) {
        ChunkPos chunkPos = new ChunkPos(l);
        int j = chunkPos.x;
        int k = chunkPos.z;

        for (int m = -1; m <= 1; m++) {
            for (int n = -1; n <= 1; n++) {
                long o = ChunkPos.toLong(j + m, k + n);
                if (o != l) {
                    this.m_50680673(l, o, i, bl);
                }
            }
        }
    }

    @Override
    protected int m_96527090(long l, long m, int i) {
        int j = i;
        ChunkPos chunkPos = new ChunkPos(l);
        int k = chunkPos.x;
        int n = chunkPos.z;

        for (int o = -1; o <= 1; o++) {
            for (int p = -1; p <= 1; p++) {
                long q = ChunkPos.toLong(k + o, n + p);
                if (q == l) {
                    q = f_03929134;
                }

                if (q != m) {
                    int r = this.m_16781641(q, l, this.m_46092813(q));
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
    protected int m_16781641(long l, long m, int i) {
        return l == f_03929134 ? this.m_11446406(m) : i + 1;
    }

    protected abstract int m_11446406(long l);

    public void m_50140656(long l, int i, boolean bl) {
        this.m_47654842(f_03929134, l, i, bl);
    }
}

