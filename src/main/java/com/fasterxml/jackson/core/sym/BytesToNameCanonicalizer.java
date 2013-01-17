package com.fasterxml.jackson.core.sym;

import com.fasterxml.jackson.core.util.InternCache;
import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class BytesToNameCanonicalizer {
    protected static final int DEFAULT_TABLE_SIZE = 64;
    protected static final int MAX_TABLE_SIZE = 65536;
    static final int MAX_ENTRIES_FOR_REUSE = 6000;
    static final int MAX_COLL_CHAIN_LENGTH = 255;
    static final int MAX_COLL_CHAIN_FOR_REUSE = 63;
    static final int MIN_HASH_SIZE = 16;
    static final int INITIAL_COLLISION_LEN = 32;
    static final int LAST_VALID_BUCKET = 254;
    protected final BytesToNameCanonicalizer _parent;
    private final int _hashSeed;
    private final boolean _intern;
    private int _count;
    protected int _longestCollisionList;
    private int _mainHashMask;
    private int[] _mainHash;
    private Name[] _mainNames;
    private BytesToNameCanonicalizer$Bucket[] _collList;
    private int _collCount;
    private int _collEnd;
    private transient boolean _needRehash;
    private boolean _mainHashShared;
    private boolean _mainNamesShared;
    private boolean _collListShared;
    private static final int MULT = 33;
    private static final int MULT2 = 65599;
    private static final int MULT3 = 31;

    public static BytesToNameCanonicalizer createRoot() {
        long var0 = System.currentTimeMillis();
        int var2 = (int)var0 + ((int)var0 >>> 32) | 1;
        return createRoot(var2);
    }

    protected static BytesToNameCanonicalizer createRoot(int var0) {
        return new BytesToNameCanonicalizer(64, true, var0);
    }

    public synchronized BytesToNameCanonicalizer makeChild(boolean var1, boolean var2) {
        return new BytesToNameCanonicalizer(this, var2, this._hashSeed);
    }

    public void release() {
        if (this.maybeDirty() && this._parent != null) {
            this._parent.mergeChild(this);
            this.markAsShared();
        }
    }

    private BytesToNameCanonicalizer(int var1, boolean var2, int var3) {
        this._parent = null;
        this._hashSeed = var3;
        this._intern = var2;
        if (var1 < 16) {
            var1 = 16;
        } else if ((var1 & var1 - 1) != 0) {
            byte var4 = 16;

            while (var4 < var1) {
                var4 += var4;
            }

            var1 = var4;
        }

        this.initTables(var1);
    }

    private BytesToNameCanonicalizer(BytesToNameCanonicalizer var1, boolean var2, int var3) {
        this._parent = var1;
        this._hashSeed = var3;
        this._intern = var2;
        this._count = var1._count;
        this._mainHashMask = var1._mainHashMask;
        this._mainHash = var1._mainHash;
        this._mainNames = var1._mainNames;
        this._collList = var1._collList;
        this._collCount = var1._collCount;
        this._collEnd = var1._collEnd;
        this._longestCollisionList = var1._longestCollisionList;
        this._needRehash = false;
        this._mainHashShared = true;
        this._mainNamesShared = true;
        this._collListShared = true;
    }

    private void initTables(int var1) {
        this._count = 0;
        this._longestCollisionList = 0;
        this._mainHash = new int[var1];
        this._mainNames = new Name[var1];
        this._mainHashShared = false;
        this._mainNamesShared = false;
        this._mainHashMask = var1 - 1;
        this._collListShared = true;
        this._collList = null;
        this._collEnd = 0;
        this._needRehash = false;
    }

    private synchronized void mergeChild(BytesToNameCanonicalizer var1) {
        int var2 = var1._count;
        if (var2 > this._count) {
            if (var1.size() <= 6000 && var1._longestCollisionList <= 63) {
                this._count = var1._count;
                this._longestCollisionList = var1._longestCollisionList;
                this._mainHash = var1._mainHash;
                this._mainNames = var1._mainNames;
                this._mainHashShared = true;
                this._mainNamesShared = true;
                this._mainHashMask = var1._mainHashMask;
                this._collList = var1._collList;
                this._collCount = var1._collCount;
                this._collEnd = var1._collEnd;
            } else {
                this.initTables(64);
            }
        }
    }

    private void markAsShared() {
        this._mainHashShared = true;
        this._mainNamesShared = true;
        this._collListShared = true;
    }

    public int size() {
        return this._count;
    }

    public int bucketCount() {
        return this._mainHash.length;
    }

    public boolean maybeDirty() {
        return !this._mainHashShared;
    }

    public int hashSeed() {
        return this._hashSeed;
    }

    public int collisionCount() {
        return this._collCount;
    }

    public int maxCollisionLength() {
        return this._longestCollisionList;
    }

    public static Name getEmptyName() {
        return Name1.getEmptyName();
    }

    public Name findName(int var1) {
        int var2 = this.calcHash(var1);
        int var3 = var2 & this._mainHashMask;
        int var4 = this._mainHash[var3];
        if ((var4 >> 8 ^ var2) << 8 == 0) {
            Name var5 = this._mainNames[var3];
            if (var5 == null) {
                return null;
            }

            if (var5.equals(var1)) {
                return var5;
            }
        } else if (var4 == 0) {
            return null;
        }

        var4 &= 255;
        if (var4 > 0) {
            BytesToNameCanonicalizer$Bucket var8 = this._collList[--var4];
            if (var8 != null) {
                return var8.find(var2, var1, 0);
            }
        }

        return null;
    }

    public Name findName(int var1, int var2) {
        int var3 = var2 == 0 ? this.calcHash(var1) : this.calcHash(var1, var2);
        int var4 = var3 & this._mainHashMask;
        int var5 = this._mainHash[var4];
        if ((var5 >> 8 ^ var3) << 8 == 0) {
            Name var6 = this._mainNames[var4];
            if (var6 == null) {
                return null;
            }

            if (var6.equals(var1, var2)) {
                return var6;
            }
        } else if (var5 == 0) {
            return null;
        }

        var5 &= 255;
        if (var5 > 0) {
            BytesToNameCanonicalizer$Bucket var9 = this._collList[--var5];
            if (var9 != null) {
                return var9.find(var3, var1, var2);
            }
        }

        return null;
    }

    public Name findName(int[] var1, int var2) {
        if (var2 < 3) {
            return this.findName(var1[0], var2 < 2 ? 0 : var1[1]);
        }

        int var3 = this.calcHash(var1, var2);
        int var4 = var3 & this._mainHashMask;
        int var5 = this._mainHash[var4];
        if ((var5 >> 8 ^ var3) << 8 == 0) {
            Name var6 = this._mainNames[var4];
            if (var6 == null || var6.equals(var1, var2)) {
                return var6;
            }
        } else if (var5 == 0) {
            return null;
        }

        var5 &= 255;
        if (var5 > 0) {
            BytesToNameCanonicalizer$Bucket var9 = this._collList[--var5];
            if (var9 != null) {
                return var9.find(var3, var1, var2);
            }
        }

        return null;
    }

    public Name addName(String var1, int var2, int var3) {
        if (this._intern) {
            var1 = InternCache.instance.intern(var1);
        }

        int var4 = var3 == 0 ? this.calcHash(var2) : this.calcHash(var2, var3);
        Name var5 = constructName(var4, var1, var2, var3);
        this._addSymbol(var4, var5);
        return var5;
    }

    public Name addName(String var1, int[] var2, int var3) {
        if (this._intern) {
            var1 = InternCache.instance.intern(var1);
        }

        int var4;
        if (var3 < 3) {
            var4 = var3 == 1 ? this.calcHash(var2[0]) : this.calcHash(var2[0], var2[1]);
        } else {
            var4 = this.calcHash(var2, var3);
        }

        Name var5 = constructName(var4, var1, var2, var3);
        this._addSymbol(var4, var5);
        return var5;
    }

    public final int calcHash(int var1) {
        int var2 = var1 ^ this._hashSeed;
        var2 += var2 >>> 15;
        return var2 ^ var2 >>> 9;
    }

    public final int calcHash(int var1, int var2) {
        int var3 = var1;
        var3 ^= var3 >>> 15;
        var3 += var2 * 33;
        var3 ^= this._hashSeed;
        return var3 + (var3 >>> 7);
    }

    public final int calcHash(int[] var1, int var2) {
        if (var2 < 3) {
            throw new IllegalArgumentException();
        }

        int var3 = var1[0] ^ this._hashSeed;
        var3 += var3 >>> 9;
        var3 *= 33;
        int var4 = var1[1];
        var3 += var1[1];
        var3 *= 65599;
        var3 += var3 >>> 15;
        var3 ^= var1[2];
        var3 += var3 >>> 17;

        for (int var5 = 3; var5 < var2; var5++) {
            var3 = var3 * 31 ^ var1[var5];
            var3 += var3 >>> 3;
            var3 ^= var3 << 7;
        }

        var3 += var3 >>> 15;
        return var3 ^ var3 << 9;
    }

    protected static int[] calcQuads(byte[] var0) {
        int var1 = var0.length;
        int[] var2 = new int[(var1 + 3) / 4];

        for (int var3 = 0; var3 < var1; var3++) {
            int var4 = var0[var3] & 255;
            if (++var3 < var1) {
                var4 = var4 << 8 | var0[var3] & 255;
                if (++var3 < var1) {
                    var4 = var4 << 8 | var0[var3] & 255;
                    if (++var3 < var1) {
                        var4 = var4 << 8 | var0[var3] & 255;
                    }
                }
            }

            var2[var3 >> 2] = var4;
        }

        return var2;
    }

    private void _addSymbol(int var1, Name var2) {
        if (this._mainHashShared) {
            this.unshareMain();
        }

        if (this._needRehash) {
            this.rehash();
        }

        this._count++;
        int var3 = var1 & this._mainHashMask;
        if (this._mainNames[var3] == null) {
            this._mainHash[var3] = var1 << 8;
            if (this._mainNamesShared) {
                this.unshareNames();
            }

            this._mainNames[var3] = var2;
        } else {
            if (this._collListShared) {
                this.unshareCollision();
            }

            this._collCount++;
            int var4 = this._mainHash[var3];
            int var5 = var4 & 0xFF;
            if (var5 == 0) {
                if (this._collEnd <= 254) {
                    var5 = this._collEnd++;
                    if (var5 >= this._collList.length) {
                        this.expandCollision();
                    }
                } else {
                    var5 = this.findBestBucket();
                }

                this._mainHash[var3] = var4 & -256 | var5 + 1;
            } else {
                var5--;
            }

            BytesToNameCanonicalizer$Bucket var6 = new BytesToNameCanonicalizer$Bucket(var2, this._collList[var5]);
            this._collList[var5] = var6;
            this._longestCollisionList = Math.max(var6.length(), this._longestCollisionList);
            if (this._longestCollisionList > 255) {
                this.reportTooManyCollisions(255);
            }
        }

        int var7 = this._mainHash.length;
        if (this._count > var7 >> 1) {
            int var9 = var7 >> 2;
            if (this._count > var7 - var9) {
                this._needRehash = true;
            } else if (this._collCount >= var9) {
                this._needRehash = true;
            }
        }
    }

    private void rehash() {
        this._needRehash = false;
        this._mainNamesShared = false;
        int[] var1 = this._mainHash;
        int var2 = var1.length;
        int var3 = var2 + var2;
        if (var3 > 65536) {
            this.nukeSymbols();
        } else {
            this._mainHash = new int[var3];
            this._mainHashMask = var3 - 1;
            Name[] var4 = this._mainNames;
            this._mainNames = new Name[var3];
            int var5 = 0;

            for (int var6 = 0; var6 < var2; var6++) {
                Name var7 = var4[var6];
                if (var7 != null) {
                    var5++;
                    int var8 = var7.hashCode();
                    int var9 = var8 & this._mainHashMask;
                    this._mainNames[var9] = var7;
                    this._mainHash[var9] = var8 << 8;
                }
            }

            int var17 = this._collEnd;
            if (var17 == 0) {
                this._longestCollisionList = 0;
            } else {
                this._collCount = 0;
                this._collEnd = 0;
                this._collListShared = false;
                int var18 = 0;
                BytesToNameCanonicalizer$Bucket[] var19 = this._collList;
                this._collList = new BytesToNameCanonicalizer$Bucket[var19.length];

                for (int var20 = 0; var20 < var17; var20++) {
                    for (BytesToNameCanonicalizer$Bucket var10 = var19[var20]; var10 != null; var10 = var10._next) {
                        var5++;
                        Name var11 = var10._name;
                        int var12 = var11.hashCode();
                        int var13 = var12 & this._mainHashMask;
                        int var14 = this._mainHash[var13];
                        if (this._mainNames[var13] == null) {
                            this._mainHash[var13] = var12 << 8;
                            this._mainNames[var13] = var11;
                        } else {
                            this._collCount++;
                            int var15 = var14 & 0xFF;
                            if (var15 == 0) {
                                if (this._collEnd <= 254) {
                                    var15 = this._collEnd++;
                                    if (var15 >= this._collList.length) {
                                        this.expandCollision();
                                    }
                                } else {
                                    var15 = this.findBestBucket();
                                }

                                this._mainHash[var13] = var14 & -256 | var15 + 1;
                            } else {
                                var15--;
                            }

                            BytesToNameCanonicalizer$Bucket var16 = new BytesToNameCanonicalizer$Bucket(var11, this._collList[var15]);
                            this._collList[var15] = var16;
                            var18 = Math.max(var18, var16.length());
                        }
                    }
                }

                this._longestCollisionList = var18;
                if (var5 != this._count) {
                    throw new RuntimeException("Internal error: count after rehash " + var5 + "; should be " + this._count);
                }
            }
        }
    }

    private void nukeSymbols() {
        this._count = 0;
        this._longestCollisionList = 0;
        Arrays.fill(this._mainHash, 0);
        Arrays.fill(this._mainNames, null);
        Arrays.fill(this._collList, null);
        this._collCount = 0;
        this._collEnd = 0;
    }

    private int findBestBucket() {
        BytesToNameCanonicalizer$Bucket[] var1 = this._collList;
        int var2 = Integer.MAX_VALUE;
        int var3 = -1;
        int var4 = 0;

        for (int var5 = this._collEnd; var4 < var5; var4++) {
            int var6 = var1[var4].length();
            if (var6 < var2) {
                if (var6 == 1) {
                    return var4;
                }

                var2 = var6;
                var3 = var4;
            }
        }

        return var3;
    }

    private void unshareMain() {
        int[] var1 = this._mainHash;
        int var2 = this._mainHash.length;
        this._mainHash = new int[var2];
        System.arraycopy(var1, 0, this._mainHash, 0, var2);
        this._mainHashShared = false;
    }

    private void unshareCollision() {
        BytesToNameCanonicalizer$Bucket[] var1 = this._collList;
        if (var1 == null) {
            this._collList = new BytesToNameCanonicalizer$Bucket[32];
        } else {
            int var2 = var1.length;
            this._collList = new BytesToNameCanonicalizer$Bucket[var2];
            System.arraycopy(var1, 0, this._collList, 0, var2);
        }

        this._collListShared = false;
    }

    private void unshareNames() {
        Name[] var1 = this._mainNames;
        int var2 = var1.length;
        this._mainNames = new Name[var2];
        System.arraycopy(var1, 0, this._mainNames, 0, var2);
        this._mainNamesShared = false;
    }

    private void expandCollision() {
        BytesToNameCanonicalizer$Bucket[] var1 = this._collList;
        int var2 = var1.length;
        this._collList = new BytesToNameCanonicalizer$Bucket[var2 + var2];
        System.arraycopy(var1, 0, this._collList, 0, var2);
    }

    private static Name constructName(int var0, String var1, int var2, int var3) {
        return var3 == 0 ? new Name1(var1, var0, var2) : new Name2(var1, var0, var2, var3);
    }

    private static Name constructName(int var0, String var1, int[] var2, int var3) {
        if (var3 < 4) {
            switch (var3) {
                case 1:
                    return new Name1(var1, var0, var2[0]);
                case 2:
                    return new Name2(var1, var0, var2[0], var2[1]);
                case 3:
                    return new Name3(var1, var0, var2[0], var2[1], var2[2]);
            }
        }

        int[] var4 = new int[var3];

        for (int var5 = 0; var5 < var3; var5++) {
            var4[var5] = var2[var5];
        }

        return new NameN(var1, var0, var4, var3);
    }

    protected void reportTooManyCollisions(int var1) {
        throw new IllegalStateException(
            "Longest collision chain in symbol table (of size "
                + this._count
                + ") now exceeds maximum, "
                + var1
                + " -- suspect a DoS attack based on hash collisions"
        );
    }
}

