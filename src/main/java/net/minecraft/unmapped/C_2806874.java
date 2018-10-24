package net.minecraft.unmapped;

import net.minecraft.util.math.ChunkPos;

public abstract class C_2806874 extends C_1126235 {
    protected static final long f_4833977 = ChunkPos.toLong(1875016, 1875016);

    protected C_2806874(int i, int j, int k) {
        super(i, j, k);
    }

    @Override
    protected boolean m_4295929(long l) {
        return l == f_4833977;
    }

    @Override
    protected void m_9412711(long l, int i, boolean bl) {
        ChunkPos chunkPos = new ChunkPos(l);
        int j = chunkPos.x;
        int k = chunkPos.z;

        for (int m = -1; m <= 1; m++) {
            for (int n = -1; n <= 1; n++) {
                long o = ChunkPos.toLong(j + m, k + n);
                if (o != l) {
                    this.m_5889221(l, o, i, bl);
                }
            }
        }
    }

    @Override
    protected int m_4689243(long l, long m, int i) {
        int j = i;
        ChunkPos chunkPos = new ChunkPos(l);
        int k = chunkPos.x;
        int n = chunkPos.z;

        for (int o = -1; o <= 1; o++) {
            for (int p = -1; p <= 1; p++) {
                long q = ChunkPos.toLong(k + o, n + p);
                if (q == l) {
                    q = f_4833977;
                }

                if (q != m) {
                    int r = this.m_4438850(q, l, this.m_3448744(q));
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
    protected int m_4438850(long l, long m, int i) {
        return l == f_4833977 ? this.m_9054999(m) : i + 1;
    }

    protected abstract int m_9054999(long l);

    public void m_6041496(long l, int i, boolean bl) {
        this.m_2385119(f_4833977, l, i, bl);
    }
}

