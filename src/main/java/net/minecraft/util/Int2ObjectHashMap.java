package net.minecraft.util;

import java.util.HashSet;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class Int2ObjectHashMap<V> {
    private transient Int2ObjectHashMap__Node<V>[] nodes;
    private transient int size;
    private int threshold;
    private final float loadFactor;
    private transient volatile int modCount;
    private Set<Integer> ids = new HashSet<>();

    public Int2ObjectHashMap() {
        this.loadFactor = 0.75F;
        this.threshold = 12;
        this.nodes = new Int2ObjectHashMap__Node[16];
    }

    private static int hash(int var0) {
        var0 ^= var0 >>> 20 ^ var0 >>> 12;
        return var0 ^ var0 >>> 7 ^ var0 >>> 4;
    }

    private static int index(int var0, int var1) {
        return var0 & var1 - 1;
    }

    public V get(int var1) {
        int var2 = hash(var1);

        for (Int2ObjectHashMap__Node var3 = this.nodes[index(var2, this.nodes.length)]; var3 != null; var3 = var3.next) {
            if (var3.key == var1) {
                return var3.value;
            }
        }

        return null;
    }

    public boolean containsKey(int var1) {
        return this.getNode(var1) != null;
    }

    final Int2ObjectHashMap__Node<V> getNode(int var1) {
        int var2 = hash(var1);

        for (Int2ObjectHashMap__Node var3 = this.nodes[index(var2, this.nodes.length)]; var3 != null; var3 = var3.next) {
            if (var3.key == var1) {
                return var3;
            }
        }

        return null;
    }

    public void put(int var1, V var2) {
        this.ids.add(var1);
        int var3 = hash(var1);
        int var4 = index(var3, this.nodes.length);

        for (Int2ObjectHashMap__Node var5 = this.nodes[var4]; var5 != null; var5 = var5.next) {
            if (var5.key == var1) {
                var5.value = (V)var2;
                return;
            }
        }

        this.modCount++;
        this.insertNode(var3, var1, (V)var2, var4);
    }

    private void resize(int var1) {
        Int2ObjectHashMap__Node[] var2 = this.nodes;
        int var3 = var2.length;
        if (var3 == 1073741824) {
            this.threshold = Integer.MAX_VALUE;
        } else {
            Int2ObjectHashMap__Node[] var4 = new Int2ObjectHashMap__Node[var1];
            this.addAll(var4);
            this.nodes = var4;
            this.threshold = (int)(var1 * this.loadFactor);
        }
    }

    private void addAll(Int2ObjectHashMap__Node<V>[] var1) {
        Int2ObjectHashMap__Node[] var2 = this.nodes;
        int var3 = var1.length;

        for (int var4 = 0; var4 < var2.length; var4++) {
            Int2ObjectHashMap__Node var5 = var2[var4];
            if (var5 != null) {
                var2[var4] = null;

                while (true) {
                    Int2ObjectHashMap__Node var6 = var5.next;
                    int var7 = index(var5.hash, var3);
                    var5.next = var1[var7];
                    var1[var7] = var5;
                    var5 = var6;
                    if (var5 == null) {
                        break;
                    }
                }
            }
        }
    }

    public V remove(int var1) {
        this.ids.remove(var1);
        Int2ObjectHashMap__Node var2 = this.removeNode(var1);
        return var2 == null ? null : var2.value;
    }

    final Int2ObjectHashMap__Node<V> removeNode(int var1) {
        int var2 = hash(var1);
        int var3 = index(var2, this.nodes.length);
        Int2ObjectHashMap__Node var4 = this.nodes[var3];
        Int2ObjectHashMap__Node var5 = var4;

        while (var5 != null) {
            Int2ObjectHashMap__Node var6 = var5.next;
            if (var5.key == var1) {
                this.modCount++;
                this.size--;
                if (var4 == var5) {
                    this.nodes[var3] = var6;
                } else {
                    var4.next = var6;
                }

                return var5;
            }

            var4 = var5;
            var5 = var6;
        }

        return var5;
    }

    public void clear() {
        this.modCount++;
        Int2ObjectHashMap__Node[] var1 = this.nodes;

        for (int var2 = 0; var2 < var1.length; var2++) {
            var1[var2] = null;
        }

        this.size = 0;
    }

    private void insertNode(int var1, int var2, V var3, int var4) {
        Int2ObjectHashMap__Node var5 = this.nodes[var4];
        this.nodes[var4] = new Int2ObjectHashMap__Node<>(var1, var2, (V)var3, var5);
        if (this.size++ >= this.threshold) {
            this.resize(2 * this.nodes.length);
        }
    }

    @Environment(EnvType.CLIENT)
    public Set<Integer> getIds() {
        return this.ids;
    }
}

