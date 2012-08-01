package net.minecraft.util.collection;

import java.util.HashSet;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class IntObjectStorage {
    private transient class_834[] field_3066;
    private transient int size;
    private int capacity;
    private final float growthFactor;
    private transient volatile int field_3070;
    private Set field_3071 = new HashSet();

    public IntObjectStorage() {
        this.growthFactor = 0.75F;
        this.capacity = 12;
        this.field_3066 = new class_834[16];
    }

    private static int hash(int var0) {
        var0 ^= var0 >>> 20 ^ var0 >>> 12;
        return var0 ^ var0 >>> 7 ^ var0 >>> 4;
    }

    private static int getIndex(int var0, int var1) {
        return var0 & var1 - 1;
    }

    public Object get(int var1) {
        int var2 = hash(var1);

        for (class_834 var3 = this.field_3066[getIndex(var2, this.field_3066.length)]; var3 != null; var3 = var3.field_3074) {
            if (var3.field_3072 == var1) {
                return var3.field_3073;
            }
        }

        return null;
    }

    public boolean hasEntry(int var1) {
        return this.method_2308(var1) != null;
    }

    final class_834 method_2308(int var1) {
        int var2 = hash(var1);

        for (class_834 var3 = this.field_3066[getIndex(var2, this.field_3066.length)]; var3 != null; var3 = var3.field_3074) {
            if (var3.field_3072 == var1) {
                return var3;
            }
        }

        return null;
    }

    public void set(int var1, Object var2) {
        this.field_3071.add(var1);
        int var3 = hash(var1);
        int var4 = getIndex(var3, this.field_3066.length);

        for (class_834 var5 = this.field_3066[var4]; var5 != null; var5 = var5.field_3074) {
            if (var5.field_3072 == var1) {
                var5.field_3073 = var2;
                return;
            }
        }

        this.field_3070++;
        this.insert(var3, var1, var2, var4);
    }

    private void expandSize(int var1) {
        class_834[] var2 = this.field_3066;
        int var3 = var2.length;
        if (var3 == 1073741824) {
            this.capacity = Integer.MAX_VALUE;
        } else {
            class_834[] var4 = new class_834[var1];
            this.method_2305(var4);
            this.field_3066 = var4;
            this.capacity = (int)(var1 * this.growthFactor);
        }
    }

    private void method_2305(class_834[] var1) {
        class_834[] var2 = this.field_3066;
        int var3 = var1.length;

        for (int var4 = 0; var4 < var2.length; var4++) {
            class_834 var5 = var2[var4];
            if (var5 != null) {
                var2[var4] = null;

                while (true) {
                    class_834 var6 = var5.field_3074;
                    int var7 = getIndex(var5.field_3075, var3);
                    var5.field_3074 = var1[var7];
                    var1[var7] = var5;
                    var5 = var6;
                    if (var5 == null) {
                        break;
                    }
                }
            }
        }
    }

    public Object remove(int var1) {
        this.field_3071.remove(var1);
        class_834 var2 = this.method_2311(var1);
        return var2 == null ? null : var2.field_3073;
    }

    final class_834 method_2311(int var1) {
        int var2 = hash(var1);
        int var3 = getIndex(var2, this.field_3066.length);
        class_834 var4 = this.field_3066[var3];
        class_834 var5 = var4;

        while (var5 != null) {
            class_834 var6 = var5.field_3074;
            if (var5.field_3072 == var1) {
                this.field_3070++;
                this.size--;
                if (var4 == var5) {
                    this.field_3066[var3] = var6;
                } else {
                    var4.field_3074 = var6;
                }

                return var5;
            }

            var4 = var5;
            var5 = var6;
        }

        return var5;
    }

    public void clear() {
        this.field_3070++;
        class_834[] var1 = this.field_3066;

        for (int var2 = 0; var2 < var1.length; var2++) {
            var1[var2] = null;
        }

        this.size = 0;
    }

    private void insert(int var1, int var2, Object var3, int var4) {
        class_834 var5 = this.field_3066[var4];
        this.field_3066[var4] = new class_834(var1, var2, var3, var5);
        if (this.size++ >= this.capacity) {
            this.expandSize(2 * this.field_3066.length);
        }
    }

    @Environment(EnvType.CLIENT)
    public Set method_2309() {
        return this.field_3071;
    }
}

