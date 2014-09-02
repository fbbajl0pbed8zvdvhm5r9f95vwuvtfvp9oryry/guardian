package net.minecraft.util.collection;

public class LongObjectStorage {
    private transient class_836[] field_3076;
    private transient int usedEntriesCount;
    private int entriesMask;
    private int growthLimit;
    private final float growthFactor = 0.75F;
    private transient volatile int size;

    public LongObjectStorage() {
        this.growthLimit = 3072;
        this.field_3076 = new class_836[4096];
        this.entriesMask = this.field_3076.length - 1;
    }

    private static int hash(long var0) {
        return hash((int)(var0 ^ var0 >>> 32));
    }

    private static int hash(int var0) {
        var0 ^= var0 >>> 20 ^ var0 >>> 12;
        return var0 ^ var0 >>> 7 ^ var0 >>> 4;
    }

    private static int getEntryIndex(int var0, int var1) {
        return var0 & var1;
    }

    public int getUsedEntriesCount() {
        return this.usedEntriesCount;
    }

    public Object get(long var1) {
        int var3 = hash(var1);

        for (class_836 var4 = this.field_3076[getEntryIndex(var3, this.entriesMask)]; var4 != null; var4 = var4.field_3083) {
            if (var4.field_3081 == var1) {
                return var4.field_3082;
            }
        }

        return null;
    }

    public boolean contains(long var1) {
        return this.method_2326(var1) != null;
    }

    final class_836 method_2326(long var1) {
        int var3 = hash(var1);

        for (class_836 var4 = this.field_3076[getEntryIndex(var3, this.entriesMask)]; var4 != null; var4 = var4.field_3083) {
            if (var4.field_3081 == var1) {
                return var4;
            }
        }

        return null;
    }

    public void set(long var1, Object var3) {
        int var4 = hash(var1);
        int var5 = getEntryIndex(var4, this.entriesMask);

        for (class_836 var6 = this.field_3076[var5]; var6 != null; var6 = var6.field_3083) {
            if (var6.field_3081 == var1) {
                var6.field_3082 = var3;
                return;
            }
        }

        this.size++;
        this.insert(var4, var1, var3, var5);
    }

    private void expand(int var1) {
        class_836[] var2 = this.field_3076;
        int var3 = var2.length;
        if (var3 == 1073741824) {
            this.growthLimit = Integer.MAX_VALUE;
        } else {
            class_836[] var4 = new class_836[var1];
            this.method_2323(var4);
            this.field_3076 = var4;
            this.entriesMask = this.field_3076.length - 1;
            this.growthLimit = (int)(var1 * this.growthFactor);
        }
    }

    private void method_2323(class_836[] var1) {
        class_836[] var2 = this.field_3076;
        int var3 = var1.length;

        for (int var4 = 0; var4 < var2.length; var4++) {
            class_836 var5 = var2[var4];
            if (var5 != null) {
                var2[var4] = null;

                while (true) {
                    class_836 var6 = var5.field_3083;
                    int var7 = getEntryIndex(var5.field_3084, var3 - 1);
                    var5.field_3083 = var1[var7];
                    var1[var7] = var5;
                    var5 = var6;
                    if (var5 == null) {
                        break;
                    }
                }
            }
        }
    }

    public Object remove(long var1) {
        class_836 var3 = this.method_2328(var1);
        return var3 == null ? null : var3.field_3082;
    }

    final class_836 method_2328(long var1) {
        int var3 = hash(var1);
        int var4 = getEntryIndex(var3, this.entriesMask);
        class_836 var5 = this.field_3076[var4];
        class_836 var6 = var5;

        while (var6 != null) {
            class_836 var7 = var6.field_3083;
            if (var6.field_3081 == var1) {
                this.size++;
                this.usedEntriesCount--;
                if (var5 == var6) {
                    this.field_3076[var4] = var7;
                } else {
                    var5.field_3083 = var7;
                }

                return var6;
            }

            var5 = var6;
            var6 = var7;
        }

        return var6;
    }

    private void insert(int var1, long var2, Object var4, int var5) {
        class_836 var6 = this.field_3076[var5];
        this.field_3076[var5] = new class_836(var1, var2, var4, var6);
        if (this.usedEntriesCount++ >= this.growthLimit) {
            this.expand(2 * this.field_3076.length);
        }
    }
}

