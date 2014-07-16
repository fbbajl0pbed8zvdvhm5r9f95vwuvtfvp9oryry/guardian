package net.minecraft.util;

public class Long2ObjectHashMap {
    private transient Long2ObjectHashMap__Node[] nodes;
    private transient int size;
    private int cap;
    private int threshold;
    private final float loadFactor = 0.75F;
    private transient volatile int modCount;

    public Long2ObjectHashMap() {
        this.threshold = 3072;
        this.nodes = new Long2ObjectHashMap__Node[4096];
        this.cap = this.nodes.length - 1;
    }

    private static int hash(long var0) {
        return hash((int)(var0 ^ var0 >>> 32));
    }

    private static int hash(int var0) {
        var0 ^= var0 >>> 20 ^ var0 >>> 12;
        return var0 ^ var0 >>> 7 ^ var0 >>> 4;
    }

    private static int index(int var0, int var1) {
        return var0 & var1;
    }

    public int size() {
        return this.size;
    }

    public Object get(long var1) {
        int var3 = hash(var1);

        for (Long2ObjectHashMap__Node var4 = this.nodes[index(var3, this.cap)]; var4 != null; var4 = var4.next) {
            if (var4.key == var1) {
                return var4.value;
            }
        }

        return null;
    }

    public boolean contains(long var1) {
        return this.getNode(var1) != null;
    }

    final Long2ObjectHashMap__Node getNode(long var1) {
        int var3 = hash(var1);

        for (Long2ObjectHashMap__Node var4 = this.nodes[index(var3, this.cap)]; var4 != null; var4 = var4.next) {
            if (var4.key == var1) {
                return var4;
            }
        }

        return null;
    }

    public void put(long var1, Object var3) {
        int var4 = hash(var1);
        int var5 = index(var4, this.cap);

        for (Long2ObjectHashMap__Node var6 = this.nodes[var5]; var6 != null; var6 = var6.next) {
            if (var6.key == var1) {
                var6.value = var3;
                return;
            }
        }

        this.modCount++;
        this.insertNode(var4, var1, var3, var5);
    }

    private void resize(int var1) {
        Long2ObjectHashMap__Node[] var2 = this.nodes;
        int var3 = var2.length;
        if (var3 == 1073741824) {
            this.threshold = Integer.MAX_VALUE;
        } else {
            Long2ObjectHashMap__Node[] var4 = new Long2ObjectHashMap__Node[var1];
            this.addAll(var4);
            this.nodes = var4;
            this.cap = this.nodes.length - 1;
            this.threshold = (int)(var1 * this.loadFactor);
        }
    }

    private void addAll(Long2ObjectHashMap__Node[] var1) {
        Long2ObjectHashMap__Node[] var2 = this.nodes;
        int var3 = var1.length;

        for (int var4 = 0; var4 < var2.length; var4++) {
            Long2ObjectHashMap__Node var5 = var2[var4];
            if (var5 != null) {
                var2[var4] = null;

                while (true) {
                    Long2ObjectHashMap__Node var6 = var5.next;
                    int var7 = index(var5.hash, var3 - 1);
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

    public Object remove(long var1) {
        Long2ObjectHashMap__Node var3 = this.removeNode(var1);
        return var3 == null ? null : var3.value;
    }

    final Long2ObjectHashMap__Node removeNode(long var1) {
        int var3 = hash(var1);
        int var4 = index(var3, this.cap);
        Long2ObjectHashMap__Node var5 = this.nodes[var4];
        Long2ObjectHashMap__Node var6 = var5;

        while (var6 != null) {
            Long2ObjectHashMap__Node var7 = var6.next;
            if (var6.key == var1) {
                this.modCount++;
                this.size--;
                if (var5 == var6) {
                    this.nodes[var4] = var7;
                } else {
                    var5.next = var7;
                }

                return var6;
            }

            var5 = var6;
            var6 = var7;
        }

        return var6;
    }

    private void insertNode(int var1, long var2, Object var4, int var5) {
        Long2ObjectHashMap__Node var6 = this.nodes[var5];
        this.nodes[var5] = new Long2ObjectHashMap__Node(var1, var2, var4, var6);
        if (this.size++ >= this.threshold) {
            this.resize(2 * this.nodes.length);
        }
    }
}

