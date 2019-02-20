package net.minecraft.unmapped;

import net.minecraft.util.math.SectionPos;

public abstract class C_0956697 extends C_1126235 {
    protected C_0956697(int i, int j, int k) {
        super(i, j, k);
    }

    @Override
    protected boolean m_4295929(long l) {
        return l == Long.MAX_VALUE;
    }

    @Override
    protected void m_9412711(long l, int i, boolean bl) {
        for (int j = -1; j <= 1; j++) {
            for (int k = -1; k <= 1; k++) {
                for (int m = -1; m <= 1; m++) {
                    long n = SectionPos.offset(l, j, k, m);
                    if (n != l) {
                        this.m_5889221(l, n, i, bl);
                    }
                }
            }
        }
    }

    @Override
    protected int m_4689243(long l, long m, int i) {
        int j = i;

        for (int k = -1; k <= 1; k++) {
            for (int n = -1; n <= 1; n++) {
                for (int o = -1; o <= 1; o++) {
                    long p = SectionPos.offset(l, k, n, o);
                    if (p == l) {
                        p = Long.MAX_VALUE;
                    }

                    if (p != m) {
                        int q = this.m_4438850(p, l, this.m_3448744(p));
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
    protected int m_4438850(long l, long m, int i) {
        return l == Long.MAX_VALUE ? this.m_3348420(m) : i + 1;
    }

    protected abstract int m_3348420(long l);

    public void m_8042407(long l, int i, boolean bl) {
        this.m_2385119(Long.MAX_VALUE, l, i, bl);
    }
}

