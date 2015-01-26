package net.minecraft.util;

public class Int2ObjectHashMap<V> {
    private transient Int2ObjectHashMap.Node<V>[] nodes;
    private transient int size;
    private int threshold;
    private final float loadFactor = 0.75F;

    public Int2ObjectHashMap() {
        this.threshold = 12;
        this.nodes = new Int2ObjectHashMap.Node[16];
    }

    private static int hash(int i) {
        i ^= i >>> 20 ^ i >>> 12;
        return i ^ i >>> 7 ^ i >>> 4;
    }

    private static int index(int i, int j) {
        return i & j - 1;
    }

    public V get(int i) {
        int j = hash(i);

        for (Int2ObjectHashMap.Node<V> node = this.nodes[index(j, this.nodes.length)]; node != null; node = node.next) {
            if (node.key == i) {
                return node.value;
            }
        }

        return null;
    }

    public boolean containsKey(int i) {
        return this.getNode(i) != null;
    }

    final Int2ObjectHashMap.Node<V> getNode(int i) {
        int j = hash(i);

        for (Int2ObjectHashMap.Node<V> node = this.nodes[index(j, this.nodes.length)]; node != null; node = node.next) {
            if (node.key == i) {
                return node;
            }
        }

        return null;
    }

    public void put(int i, V object) {
        int j = hash(i);
        int k = index(j, this.nodes.length);

        for (Int2ObjectHashMap.Node<V> node = this.nodes[k]; node != null; node = node.next) {
            if (node.key == i) {
                node.value = object;
                return;
            }
        }

        this.insertNode(j, i, object, k);
    }

    private void resize(int i) {
        Int2ObjectHashMap.Node<V>[] nodes = this.nodes;
        int j = nodes.length;
        if (j == 1073741824) {
            this.threshold = Integer.MAX_VALUE;
        } else {
            Int2ObjectHashMap.Node<V>[] nodes2 = new Int2ObjectHashMap.Node[i];
            this.addAll(nodes2);
            this.nodes = nodes2;
            this.threshold = (int)(i * this.loadFactor);
        }
    }

    private void addAll(Int2ObjectHashMap.Node<V>[] nodes) {
        Int2ObjectHashMap.Node<V>[] nodes2 = this.nodes;
        int i = nodes.length;

        for (int j = 0; j < nodes2.length; j++) {
            Int2ObjectHashMap.Node<V> node = nodes2[j];
            if (node != null) {
                nodes2[j] = null;

                while (true) {
                    Int2ObjectHashMap.Node<V> node2 = node.next;
                    int k = index(node.hash, i);
                    node.next = nodes[k];
                    nodes[k] = node;
                    node = node2;
                    if (node == null) {
                        break;
                    }
                }
            }
        }
    }

    public V remove(int i) {
        Int2ObjectHashMap.Node<V> node = this.removeNode(i);
        return node == null ? null : node.value;
    }

    final Int2ObjectHashMap.Node<V> removeNode(int i) {
        int j = hash(i);
        int k = index(j, this.nodes.length);
        Int2ObjectHashMap.Node<V> node = this.nodes[k];
        Int2ObjectHashMap.Node<V> node2 = node;

        while (node2 != null) {
            Int2ObjectHashMap.Node<V> node3 = node2.next;
            if (node2.key == i) {
                this.size--;
                if (node == node2) {
                    this.nodes[k] = node3;
                } else {
                    node.next = node3;
                }

                return node2;
            }

            node = node2;
            node2 = node3;
        }

        return node2;
    }

    public void clear() {
        Int2ObjectHashMap.Node<V>[] nodes = this.nodes;

        for (int i = 0; i < nodes.length; i++) {
            nodes[i] = null;
        }

        this.size = 0;
    }

    private void insertNode(int i, int j, V object, int k) {
        Int2ObjectHashMap.Node<V> node = this.nodes[k];
        this.nodes[k] = new Int2ObjectHashMap.Node<>(i, j, object, node);
        if (this.size++ >= this.threshold) {
            this.resize(2 * this.nodes.length);
        }
    }

    static class Node<V> {
        final int key;
        V value;
        Int2ObjectHashMap.Node<V> next;
        final int hash;

        Node(int i, int j, V object, Int2ObjectHashMap.Node<V> node) {
            this.value = object;
            this.next = node;
            this.key = j;
            this.hash = i;
        }

        public final int getKey() {
            return this.key;
        }

        public final V getValue() {
            return this.value;
        }

        @Override
        public final boolean equals(Object object) {
            if (!(object instanceof Int2ObjectHashMap.Node)) {
                return false;
            }

            Int2ObjectHashMap.Node<V> node = (Int2ObjectHashMap.Node<V>)object;
            Object object2 = this.getKey();
            Object object3 = node.getKey();
            if (object2 == object3 || object2 != null && object2.equals(object3)) {
                Object object4 = this.getValue();
                Object object5 = node.getValue();
                if (object4 == object5 || object4 != null && object4.equals(object5)) {
                    return true;
                }
            }

            return false;
        }

        @Override
        public final int hashCode() {
            return Int2ObjectHashMap.hash(this.key);
        }

        @Override
        public final String toString() {
            return this.getKey() + "=" + this.getValue();
        }
    }
}

