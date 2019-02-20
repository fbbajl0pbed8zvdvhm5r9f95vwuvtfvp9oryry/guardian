package net.minecraft.unmapped;

import net.minecraft.util.math.SectionPos;

public abstract class C_33562525 extends C_33517948 {
    protected C_33562525(int i, int j, int k) {
        super(i, j, k);
    }

    @Override
    protected boolean m_19391488(long l) {
        return l == Long.MAX_VALUE;
    }

    @Override
    protected void m_43800339(long l, int i, boolean bl) {
        for (int j = -1; j <= 1; j++) {
            for (int k = -1; k <= 1; k++) {
                for (int m = -1; m <= 1; m++) {
                    long n = SectionPos.offset(l, j, k, m);
                    if (n != l) {
                        this.m_50680673(l, n, i, bl);
                    }
                }
            }
        }
    }

    @Override
    protected int m_96527090(long l, long m, int i) {
        int j = i;

        for (int k = -1; k <= 1; k++) {
            for (int n = -1; n <= 1; n++) {
                for (int o = -1; o <= 1; o++) {
                    long p = SectionPos.offset(l, k, n, o);
                    if (p == l) {
                        p = Long.MAX_VALUE;
                    }

                    if (p != m) {
                        int q = this.m_16781641(p, l, this.m_46092813(p));
                        if (j > q) {
                            j = q;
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

    @Override
    protected int m_16781641(long l, long m, int i) {
        return l == Long.MAX_VALUE ? this.m_38391197(m) : i + 1;
    }

    protected abstract int m_38391197(long l);

    public void m_74803547(long l, int i, boolean bl) {
        this.m_47654842(Long.MAX_VALUE, l, i, bl);
    }
}

