package net.minecraft.unmapped;

import it.unimi.dsi.fastutil.longs.Long2ByteFunction;
import it.unimi.dsi.fastutil.longs.Long2ByteOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;
import net.minecraft.util.math.MathHelper;

public abstract class C_33517948 {
    private final int f_81575827;
    private final LongLinkedOpenHashSet[] f_34952349;
    private final Long2ByteFunction f_67453616;
    private int f_28139016;
    private volatile boolean f_82923272;

    protected C_33517948(int i, final int j, final int k) {
        if (i >= 254) {
            throw new IllegalArgumentException("Level count must be < 254.");
        }

        this.f_81575827 = i;
        this.f_34952349 = new LongLinkedOpenHashSet[i];

        for (int l = 0; l < i; l++) {
            this.f_34952349[l] = new LongLinkedOpenHashSet(j, 0.5F) {
                @Override
                protected void rehash(int i) {
                    if (i > j) {
                        super.rehash(i);
                    }
                }
            };
        }

        this.f_67453616 = new Long2ByteOpenHashMap(k, 0.5F) {
            @Override
            protected void rehash(int i) {
                if (i > k) {
                    super.rehash(i);
                }
            }
        };
        this.f_67453616.defaultReturnValue((byte)-1);
        this.f_28139016 = i;
    }

    private int m_77098917(int i, int j) {
        int k = i;
        if (k > j) {
            k = j;
        }

        if (k > this.f_81575827 - 1) {
            k = this.f_81575827 - 1;
        }

        return k;
    }

    private void m_78310792(int i) {
        int j = this.f_28139016;
        this.f_28139016 = i;

        for (int k = j + 1; k < i; k++) {
            if (!this.f_34952349[k].isEmpty()) {
                this.f_28139016 = k;
                break;
            }
        }
    }

    protected void m_00965034(long l) {
        int i = this.f_67453616.get(l) & 255;
        if (i != 255) {
            int j = this.m_46092813(l);
            int k = this.m_77098917(j, i);
            this.m_40286059(l, k, this.f_81575827, true);
            this.f_82923272 = this.f_28139016 < this.f_81575827;
        }
    }

    private void m_40286059(long l, int i, int j, boolean bl) {
        if (bl) {
            this.f_67453616.remove(l);
        }

        this.f_34952349[i].remove(l);
        if (this.f_34952349[i].isEmpty() && this.f_28139016 == i) {
            this.m_78310792(j);
        }
    }

    private void m_74609601(long l, int i, int j) {
        this.f_67453616.put(l, (byte)i);
        this.f_34952349[j].add(l);
        if (this.f_28139016 > j) {
            this.f_28139016 = j;
        }
    }

    protected void m_88520906(long l) {
        this.m_47654842(l, l, this.f_81575827 - 1, false);
    }

    protected void m_47654842(long l, long m, int i, boolean bl) {
        this.m_81282475(l, m, i, this.m_46092813(m), this.f_67453616.get(m) & 255, bl);
        this.f_82923272 = this.f_28139016 < this.f_81575827;
    }

    private void m_81282475(long l, long m, int i, int j, int k, boolean bl) {
        if (!this.m_19391488(m)) {
            i = MathHelper.clamp(i, 0, this.f_81575827 - 1);
            j = MathHelper.clamp(j, 0, this.f_81575827 - 1);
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
                n = MathHelper.clamp(this.m_96527090(m, l, i), 0, this.f_81575827 - 1);
            }

            int p = this.m_77098917(j, k);
            if (j != n) {
                int q = this.m_77098917(j, n);
                if (p != q && !bl2) {
                    this.m_40286059(m, p, q, false);
                }

                this.m_74609601(m, n, q);
            } else if (!bl2) {
                this.m_40286059(m, p, this.f_81575827, true);
            }
        }
    }

    protected final void m_50680673(long l, long m, int i, boolean bl) {
        int j = this.f_67453616.get(m) & 255;
        int k = MathHelper.clamp(this.m_16781641(l, m, i), 0, this.f_81575827 - 1);
        if (bl) {
            this.m_81282475(l, m, k, this.m_46092813(m), j, true);
        } else {
            int n;
            boolean bl2;
            if (j == 255) {
                bl2 = true;
                n = MathHelper.clamp(this.m_46092813(m), 0, this.f_81575827 - 1);
            } else {
                n = j;
                bl2 = false;
            }

            if (k == n) {
                this.m_81282475(l, m, this.f_81575827 - 1, bl2 ? n : this.m_46092813(m), j, false);
            }
        }
    }

    protected final boolean m_00935784() {
        return this.f_82923272;
    }

    protected final int m_81276075(int i) {
        if (this.f_28139016 >= this.f_81575827) {
            return i;
        }

        while (this.f_28139016 < this.f_81575827 && i > 0) {
            i--;
            LongLinkedOpenHashSet longLinkedOpenHashSet = this.f_34952349[this.f_28139016];
            long l = longLinkedOpenHashSet.removeFirstLong();
            int j = MathHelper.clamp(this.m_46092813(l), 0, this.f_81575827 - 1);
            if (longLinkedOpenHashSet.isEmpty()) {
                this.m_78310792(this.f_81575827);
            }

            int k = this.f_67453616.remove(l) & 255;
            if (k < j) {
                this.m_96468888(l, k);
                this.m_43800339(l, k, true);
            } else if (k > j) {
                this.m_74609601(l, k, this.m_77098917(this.f_81575827 - 1, k));
                this.m_96468888(l, this.f_81575827 - 1);
                this.m_43800339(l, j, false);
            }
        }

        this.f_82923272 = this.f_28139016 < this.f_81575827;
        return i;
    }

    protected abstract boolean m_19391488(long l);

    protected abstract int m_96527090(long l, long m, int i);

    protected abstract void m_43800339(long l, int i, boolean bl);

    protected abstract int m_46092813(long l);

    protected abstract void m_96468888(long l, int i);

    protected abstract int m_16781641(long l, long m, int i);
}

