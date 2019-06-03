package net.minecraft.unmapped;

import it.unimi.dsi.fastutil.longs.Long2ByteFunction;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;
import net.minecraft.util.math.MathHelper;

public abstract class C_1126235 {
    private final int f_5831464;
    private final LongLinkedOpenHashSet[] f_4837674;
    private final Long2ByteFunction f_1993126;
    private int f_8132522;
    private volatile boolean f_4774877;

    protected C_1126235(int i, final int j, final int k) {
        if (i >= 254) {
            throw new IllegalArgumentException("Level count must be < 254.");
        }

        this.f_5831464 = i;
        this.f_4837674 = new LongLinkedOpenHashSet[i];

        for (int l = 0; l < i; l++) {
            this.f_4837674[l] = new LongLinkedOpenHashSet(j, 0.5F) {
                @Override
                protected void rehash(int i) {
                    if (i > j) {
                        super.rehash(i);
                    }
                }
            };
        }

        this.f_1993126 = new Long2ByteOpenHashMap(k, 0.5F) {
            @Override
            protected void rehash(int i) {
                if (i > k) {
                    super.rehash(i);
                }
            }
        };
        this.f_1993126.defaultReturnValue((byte)-1);
        this.f_8132522 = i;
    }

    private int m_9296847(int i, int j) {
        int k = i;
        if (k > j) {
            k = j;
        }

        if (k > this.f_5831464 - 1) {
            k = this.f_5831464 - 1;
        }

        return k;
    }

    private void m_3669202(int i) {
        int j = this.f_8132522;
        this.f_8132522 = i;

        for (int k = j + 1; k < i; k++) {
            if (!this.f_4837674[k].isEmpty()) {
                this.f_8132522 = k;
                break;
            }
        }
    }

    protected void m_9837272(long l) {
        int i = this.f_1993126.get(l) & 255;
        if (i != 255) {
            int j = this.m_3448744(l);
            int k = this.m_9296847(j, i);
            this.m_1938177(l, k, this.f_5831464, true);
            this.f_4774877 = this.f_8132522 < this.f_5831464;
        }
    }

    private void m_1938177(long l, int i, int j, boolean bl) {
        if (bl) {
            this.f_1993126.remove(l);
        }

        this.f_4837674[i].remove(l);
        if (this.f_4837674[i].isEmpty() && this.f_8132522 == i) {
            this.m_3669202(j);
        }
    }

    private void m_9198906(long l, int i, int j) {
        this.f_1993126.put(l, (byte)i);
        this.f_4837674[j].add(l);
        if (this.f_8132522 > j) {
            this.f_8132522 = j;
        }
    }

    protected void m_6587250(long l) {
        this.m_2385119(l, l, this.f_5831464 - 1, false);
    }

    protected void m_2385119(long l, long m, int i, boolean bl) {
        this.m_7643190(l, m, i, this.m_3448744(m), this.f_1993126.get(m) & 255, bl);
        this.f_4774877 = this.f_8132522 < this.f_5831464;
    }

    private void m_7643190(long l, long m, int i, int j, int k, boolean bl) {
        if (!this.m_4295929(m)) {
            i = MathHelper.clamp(i, 0, this.f_5831464 - 1);
            j = MathHelper.clamp(j, 0, this.f_5831464 - 1);
            boolean bl2;
            if (k == 255) {
                bl2 = true;
                k = j;
            } else {
                bl2 = false;
            }

            int n;
            if (bl) {
                n = Math.min(k, i);
            } else {
                n = MathHelper.clamp(this.m_4689243(m, l, i), 0, this.f_5831464 - 1);
            }

            int p = this.m_9296847(j, k);
            if (j != n) {
                int q = this.m_9296847(j, n);
                if (p != q && !bl2) {
                    this.m_1938177(m, p, q, false);
                }

                this.m_9198906(m, n, q);
            } else if (!bl2) {
                this.m_1938177(m, p, this.f_5831464, true);
            }
        }
    }

    protected final void m_5889221(long l, long m, int i, boolean bl) {
        int j = this.f_1993126.get(m) & 255;
        int k = MathHelper.clamp(this.m_4438850(l, m, i), 0, this.f_5831464 - 1);
        if (bl) {
            this.m_7643190(l, m, k, this.m_3448744(m), j, true);
        } else {
            int n;
            boolean bl2;
            if (j == 255) {
                bl2 = true;
                n = MathHelper.clamp(this.m_3448744(m), 0, this.f_5831464 - 1);
            } else {
                n = j;
                bl2 = false;
            }

            if (k == n) {
                this.m_7643190(l, m, this.f_5831464 - 1, bl2 ? n : this.m_3448744(m), j, false);
            }
        }
    }

    protected final boolean m_4949222() {
        return this.f_4774877;
    }

    protected final int m_1026112(int i) {
        if (this.f_8132522 >= this.f_5831464) {
            return i;
        }

        while (this.f_8132522 < this.f_5831464 && i > 0) {
            i--;
            LongLinkedOpenHashSet longLinkedOpenHashSet = this.f_4837674[this.f_8132522];
            long l = longLinkedOpenHashSet.removeFirstLong();
            int j = MathHelper.clamp(this.m_3448744(l), 0, this.f_5831464 - 1);
            if (longLinkedOpenHashSet.isEmpty()) {
                this.m_3669202(this.f_5831464);
            }

            int k = this.f_1993126.remove(l) & 255;
            if (k < j) {
                this.m_5647383(l, k);
                this.m_9412711(l, k, true);
            } else if (k > j) {
                this.m_9198906(l, k, this.m_9296847(this.f_5831464 - 1, k));
                this.m_5647383(l, this.f_5831464 - 1);
                this.m_9412711(l, j, false);
            }
        }

        this.f_4774877 = this.f_8132522 < this.f_5831464;
        return i;
    }

    protected abstract boolean m_4295929(long l);

    protected abstract int m_4689243(long l, long m, int i);

    protected abstract void m_9412711(long l, int i, boolean bl);

    protected abstract int m_3448744(long l);

    protected abstract void m_5647383(long l, int i);

    protected abstract int m_4438850(long l, long m, int i);
}

