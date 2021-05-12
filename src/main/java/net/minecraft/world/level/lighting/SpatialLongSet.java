package net.minecraft.world.level.lighting;

import it.unimi.dsi.fastutil.HashCommon;
import it.unimi.dsi.fastutil.longs.Long2LongLinkedOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongLinkedOpenHashSet;
import java.util.NoSuchElementException;
import net.minecraft.util.Mth;

public class SpatialLongSet extends LongLinkedOpenHashSet {
    private final InternalMap map;

    public SpatialLongSet(int i, float f) {
        super(i, f);
        this.map = new InternalMap(i / 64, f);
    }

    public boolean add(long l) {
        return this.map.addBit(l);
    }

    public boolean rem(long l) {
        return this.map.removeBit(l);
    }

    public long removeFirstLong() {
        return this.map.removeFirstBit();
    }

    public int size() {
        throw new UnsupportedOperationException();
    }

    public boolean isEmpty() {
        return this.map.isEmpty();
    }

    protected static class InternalMap extends Long2LongLinkedOpenHashMap {
        private static final int X_BITS = Mth.log2(60000000);
        private static final int Z_BITS = Mth.log2(60000000);
        private static final int Y_BITS;
        private static final int Y_OFFSET = 0;
        private static final int Z_OFFSET;
        private static final int X_OFFSET;
        private static final long OUTER_MASK;
        private int lastPos = -1;
        private long lastOuterKey;
        private final int minSize;

        public InternalMap(int i, float f) {
            super(i, f);
            this.minSize = i;
        }

        static long getOuterKey(long l) {
            return l & ~OUTER_MASK;
        }

        static int getInnerKey(long l) {
            int i = (int)(l >>> X_OFFSET & 3L);
            int j = (int)(l >>> 0 & 3L);
            int k = (int)(l >>> Z_OFFSET & 3L);
            return i << 4 | k << 2 | j;
        }

        static long getFullKey(long l, int i) {
            l |= (long)(i >>> 4 & 3) << X_OFFSET;
            l |= (long)(i >>> 2 & 3) << Z_OFFSET;
            l |= (long)(i >>> 0 & 3) << 0;
            return l;
        }

        public boolean addBit(long l) {
            long m = getOuterKey(l);
            int i = getInnerKey(l);
            long n = 1L << i;
            int k;
            if (m == 0L) {
                if (this.containsNullKey) {
                    return this.replaceBit(this.n, n);
                }

                this.containsNullKey = true;
                k = this.n;
            } else {
                if (this.lastPos != -1 && m == this.lastOuterKey) {
                    return this.replaceBit(this.lastPos, n);
                }

                long[] ls = this.key;
                k = (int)HashCommon.mix(m) & this.mask;

                for(long o = ls[k]; o != 0L; o = ls[k]) {
                    if (o == m) {
                        this.lastPos = k;
                        this.lastOuterKey = m;
                        return this.replaceBit(k, n);
                    }

                    k = k + 1 & this.mask;
                }
            }

            this.key[k] = m;
            this.value[k] = n;
            if (this.size == 0) {
                this.first = this.last = k;
                this.link[k] = -1L;
            } else {
                long[] var10000 = this.link;
                int var10001 = this.last;
                var10000[var10001] ^= (this.link[this.last] ^ (long)k & 4294967295L) & 4294967295L;
                this.link[k] = ((long)this.last & 4294967295L) << 32 | 4294967295L;
                this.last = k;
            }

            if (this.size++ >= this.maxFill) {
                this.rehash(HashCommon.arraySize(this.size + 1, this.f));
            }

            return false;
        }

        private boolean replaceBit(int i, long l) {
            boolean bl = (this.value[i] & l) != 0L;
            long[] var10000 = this.value;
            var10000[i] |= l;
            return bl;
        }

        public boolean removeBit(long l) {
            long m = getOuterKey(l);
            int i = getInnerKey(l);
            long n = 1L << i;
            if (m == 0L) {
                return this.containsNullKey ? this.removeFromNullEntry(n) : false;
            } else if (this.lastPos != -1 && m == this.lastOuterKey) {
                return this.removeFromEntry(this.lastPos, n);
            } else {
                long[] ls = this.key;
                int j = (int)HashCommon.mix(m) & this.mask;

                for(long o = ls[j]; o != 0L; o = ls[j]) {
                    if (m == o) {
                        this.lastPos = j;
                        this.lastOuterKey = m;
                        return this.removeFromEntry(j, n);
                    }

                    j = j + 1 & this.mask;
                }

                return false;
            }
        }

        private boolean removeFromNullEntry(long l) {
            if ((this.value[this.n] & l) == 0L) {
                return false;
            } else {
                long[] var10000 = this.value;
                int var10001 = this.n;
                var10000[var10001] &= ~l;
                if (this.value[this.n] != 0L) {
                    return true;
                } else {
                    this.containsNullKey = false;
                    --this.size;
                    this.fixPointers(this.n);
                    if (this.size < this.maxFill / 4 && this.n > 16) {
                        this.rehash(this.n / 2);
                    }

                    return true;
                }
            }
        }

        private boolean removeFromEntry(int i, long l) {
            if ((this.value[i] & l) == 0L) {
                return false;
            } else {
                long[] var10000 = this.value;
                var10000[i] &= ~l;
                if (this.value[i] != 0L) {
                    return true;
                } else {
                    this.lastPos = -1;
                    --this.size;
                    this.fixPointers(i);
                    this.shiftKeys(i);
                    if (this.size < this.maxFill / 4 && this.n > 16) {
                        this.rehash(this.n / 2);
                    }

                    return true;
                }
            }
        }

        public long removeFirstBit() {
            if (this.size == 0) {
                throw new NoSuchElementException();
            } else {
                int i = this.first;
                long l = this.key[i];
                int j = Long.numberOfTrailingZeros(this.value[i]);
                long[] var10000 = this.value;
                var10000[i] &= ~(1L << j);
                if (this.value[i] == 0L) {
                    this.removeFirstLong();
                    this.lastPos = -1;
                }

                return getFullKey(l, j);
            }
        }

        protected void rehash(int i) {
            if (i > this.minSize) {
                super.rehash(i);
            }

        }

        static {
            Y_BITS = 64 - X_BITS - Z_BITS;
            Z_OFFSET = Y_BITS;
            X_OFFSET = Y_BITS + Z_BITS;
            OUTER_MASK = 3L << X_OFFSET | 3L | 3L << Z_OFFSET;
        }
    }
}

