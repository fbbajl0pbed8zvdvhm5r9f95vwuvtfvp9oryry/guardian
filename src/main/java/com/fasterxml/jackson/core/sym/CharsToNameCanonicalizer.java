package com.fasterxml.jackson.core.sym;

import com.fasterxml.jackson.core.util.InternCache;
import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class CharsToNameCanonicalizer {
    public static final int HASH_MULT = 33;
    protected static final int DEFAULT_TABLE_SIZE = 64;
    protected static final int MAX_TABLE_SIZE = 65536;
    static final int MAX_ENTRIES_FOR_REUSE = 12000;
    static final int MAX_COLL_CHAIN_LENGTH = 255;
    static final int MAX_COLL_CHAIN_FOR_REUSE = 63;
    static final CharsToNameCanonicalizer sBootstrapSymbolTable = new CharsToNameCanonicalizer();
    protected CharsToNameCanonicalizer _parent;
    private final int _hashSeed;
    protected final boolean _intern;
    protected final boolean _canonicalize;
    protected String[] _symbols;
    protected CharsToNameCanonicalizer$Bucket[] _buckets;
    protected int _size;
    protected int _sizeThreshold;
    protected int _indexMask;
    protected int _longestCollisionList;
    protected boolean _dirty;

    public static CharsToNameCanonicalizer createRoot() {
        long var0 = System.currentTimeMillis();
        int var2 = (int)var0 + ((int)var0 >>> 32) | 1;
        return createRoot(var2);
    }

    protected static CharsToNameCanonicalizer createRoot(int var0) {
        return sBootstrapSymbolTable.makeOrphan(var0);
    }

    private CharsToNameCanonicalizer() {
        this._canonicalize = true;
        this._intern = true;
        this._dirty = true;
        this._hashSeed = 0;
        this._longestCollisionList = 0;
        this.initTables(64);
    }

    private void initTables(int var1) {
        this._symbols = new String[var1];
        this._buckets = new CharsToNameCanonicalizer$Bucket[var1 >> 1];
        this._indexMask = var1 - 1;
        this._size = 0;
        this._longestCollisionList = 0;
        this._sizeThreshold = _thresholdSize(var1);
    }

    private static final int _thresholdSize(int var0) {
        return var0 - (var0 >> 2);
    }

    private CharsToNameCanonicalizer(
        CharsToNameCanonicalizer var1, boolean var2, boolean var3, String[] var4, CharsToNameCanonicalizer$Bucket[] var5, int var6, int var7, int var8
    ) {
        this._parent = var1;
        this._canonicalize = var2;
        this._intern = var3;
        this._symbols = var4;
        this._buckets = var5;
        this._size = var6;
        this._hashSeed = var7;
        int var9 = var4.length;
        this._sizeThreshold = _thresholdSize(var9);
        this._indexMask = var9 - 1;
        this._longestCollisionList = var8;
        this._dirty = false;
    }

    public synchronized CharsToNameCanonicalizer makeChild(boolean var1, boolean var2) {
        return new CharsToNameCanonicalizer(this, var1, var2, this._symbols, this._buckets, this._size, this._hashSeed, this._longestCollisionList);
    }

    private CharsToNameCanonicalizer makeOrphan(int var1) {
        return new CharsToNameCanonicalizer(null, true, true, this._symbols, this._buckets, this._size, var1, this._longestCollisionList);
    }

    private synchronized void mergeChild(CharsToNameCanonicalizer var1) {
        if (var1.size() <= 12000 && var1._longestCollisionList <= 63) {
            if (var1.size() <= this.size()) {
                return;
            }

            this._symbols = var1._symbols;
            this._buckets = var1._buckets;
            this._size = var1._size;
            this._sizeThreshold = var1._sizeThreshold;
            this._indexMask = var1._indexMask;
            this._longestCollisionList = var1._longestCollisionList;
        } else {
            this.initTables(64);
        }

        this._dirty = false;
    }

    public void release() {
        if (this.maybeDirty()) {
            if (this._parent != null) {
                this._parent.mergeChild(this);
                this._dirty = false;
            }
        }
    }

    public int size() {
        return this._size;
    }

    public int bucketCount() {
        return this._symbols.length;
    }

    public boolean maybeDirty() {
        return this._dirty;
    }

    public int hashSeed() {
        return this._hashSeed;
    }

    public int collisionCount() {
        int var1 = 0;

        for (CharsToNameCanonicalizer$Bucket var5 : this._buckets) {
            if (var5 != null) {
                var1 += var5.length();
            }
        }

        return var1;
    }

    public int maxCollisionLength() {
        return this._longestCollisionList;
    }

    public String findSymbol(char[] var1, int var2, int var3, int var4) {
        if (var3 < 1) {
            return "";
        }

        if (!this._canonicalize) {
            return new String(var1, var2, var3);
        }

        int var5 = this._hashToIndex(var4);
        String var6 = this._symbols[var5];
        if (var6 != null) {
            if (var6.length() == var3) {
                int var7 = 0;

                while (var6.charAt(var7) == var1[var2 + var7] && ++var7 < var3) {
                }

                if (var7 == var3) {
                    return var6;
                }
            }

            CharsToNameCanonicalizer$Bucket var11 = this._buckets[var5 >> 1];
            if (var11 != null) {
                var6 = var11.find(var1, var2, var3);
                if (var6 != null) {
                    return var6;
                }
            }
        }

        if (!this._dirty) {
            this.copyArrays();
            this._dirty = true;
        } else if (this._size >= this._sizeThreshold) {
            this.rehash();
            var5 = this._hashToIndex(this.calcHash(var1, var2, var3));
        }

        String var12 = new String(var1, var2, var3);
        if (this._intern) {
            var12 = InternCache.instance.intern(var12);
        }

        this._size++;
        if (this._symbols[var5] == null) {
            this._symbols[var5] = var12;
        } else {
            int var8 = var5 >> 1;
            CharsToNameCanonicalizer$Bucket var9 = new CharsToNameCanonicalizer$Bucket(var12, this._buckets[var8]);
            this._buckets[var8] = var9;
            this._longestCollisionList = Math.max(var9.length(), this._longestCollisionList);
            if (this._longestCollisionList > 255) {
                this.reportTooManyCollisions(255);
            }
        }

        return var12;
    }

    public final int _hashToIndex(int var1) {
        var1 += var1 >>> 15;
        return var1 & this._indexMask;
    }

    public int calcHash(char[] var1, int var2, int var3) {
        int var4 = this._hashSeed;

        for (int var5 = 0; var5 < var3; var5++) {
            var4 = var4 * 33 + var1[var5];
        }

        return var4 == 0 ? 1 : var4;
    }

    public int calcHash(String var1) {
        int var2 = var1.length();
        int var3 = this._hashSeed;

        for (int var4 = 0; var4 < var2; var4++) {
            var3 = var3 * 33 + var1.charAt(var4);
        }

        return var3 == 0 ? 1 : var3;
    }

    private void copyArrays() {
        String[] var1 = this._symbols;
        int var2 = var1.length;
        this._symbols = new String[var2];
        System.arraycopy(var1, 0, this._symbols, 0, var2);
        CharsToNameCanonicalizer$Bucket[] var3 = this._buckets;
        var2 = var3.length;
        this._buckets = new CharsToNameCanonicalizer$Bucket[var2];
        System.arraycopy(var3, 0, this._buckets, 0, var2);
    }

    private void rehash() {
        int var1 = this._symbols.length;
        int var2 = var1 + var1;
        if (var2 > 65536) {
            this._size = 0;
            Arrays.fill(this._symbols, null);
            Arrays.fill(this._buckets, null);
            this._dirty = true;
        } else {
            String[] var3 = this._symbols;
            CharsToNameCanonicalizer$Bucket[] var4 = this._buckets;
            this._symbols = new String[var2];
            this._buckets = new CharsToNameCanonicalizer$Bucket[var2 >> 1];
            this._indexMask = var2 - 1;
            this._sizeThreshold = _thresholdSize(var2);
            int var5 = 0;
            int var6 = 0;

            for (int var7 = 0; var7 < var1; var7++) {
                String var8 = var3[var7];
                if (var8 != null) {
                    var5++;
                    int var9 = this._hashToIndex(this.calcHash(var8));
                    if (this._symbols[var9] == null) {
                        this._symbols[var9] = var8;
                    } else {
                        int var10 = var9 >> 1;
                        CharsToNameCanonicalizer$Bucket var11 = new CharsToNameCanonicalizer$Bucket(var8, this._buckets[var10]);
                        this._buckets[var10] = var11;
                        var6 = Math.max(var6, var11.length());
                    }
                }
            }

            var1 >>= 1;

            for (int var14 = 0; var14 < var1; var14++) {
                for (CharsToNameCanonicalizer$Bucket var15 = var4[var14]; var15 != null; var15 = var15.getNext()) {
                    var5++;
                    String var16 = var15.getSymbol();
                    int var17 = this._hashToIndex(this.calcHash(var16));
                    if (this._symbols[var17] == null) {
                        this._symbols[var17] = var16;
                    } else {
                        int var18 = var17 >> 1;
                        CharsToNameCanonicalizer$Bucket var12 = new CharsToNameCanonicalizer$Bucket(var16, this._buckets[var18]);
                        this._buckets[var18] = var12;
                        var6 = Math.max(var6, var12.length());
                    }
                }
            }

            this._longestCollisionList = var6;
            if (var5 != this._size) {
                throw new Error("Internal error on SymbolTable.rehash(): had " + this._size + " entries; now have " + var5 + ".");
            }
        }
    }

    protected void reportTooManyCollisions(int var1) {
        throw new IllegalStateException(
            "Longest collision chain in symbol table (of size "
                + this._size
                + ") now exceeds maximum, "
                + var1
                + " -- suspect a DoS attack based on hash collisions"
        );
    }
}

