package net.minecraft.util;

public class Long2ObjectHashMap<V> {
    private transient Long2ObjectHashMap.Node<V>[] nodes;
    private transient int size;
    private int cap;
    private int threshold;
    private final float loadFactor = 0.75F;
    private transient volatile int modCount;

    public Long2ObjectHashMap() {
        this.threshold = 3072;
        this.nodes = new Long2ObjectHashMap.Node[4096];
        this.cap = this.nodes.length - 1;
    }

    private static int hash(long l) {
        return hash((int)(l ^ l >>> 32));
    }

    private static int hash(int i) {
        i ^= i >>> 20 ^ i >>> 12;
        return i ^ i >>> 7 ^ i >>> 4;
    }

    private static int index(int i, int j) {
        return i & j;
    }

    public int size() {
        return this.size;
    }

    public V get(long l) {
        int i = hash(l);

        for (Long2ObjectHashMap.Node<V> node = this.nodes[index(i, this.cap)]; node != null; node = node.next) {
            if (node.key == l) {
                return node.value;
            }
        }

        return null;
    }

    public boolean contains(long l) {
        return this.getNode(l) != null;
    }

    final Long2ObjectHashMap.Node<V> getNode(long l) {
        int i = hash(l);

        for (Long2ObjectHashMap.Node<V> node = this.nodes[index(i, this.cap)]; node != null; node = node.next) {
            if (node.key == l) {
                return node;
            }
        }

        return null;
    }

    public void put(long l, V object) {
        int i = hash(l);
        int j = index(i, this.cap);

        for (Long2ObjectHashMap.Node<V> node = this.nodes[j]; node != null; node = node.next) {
            if (node.key == l) {
                node.value = object;
                return;
            }
        }

        this.modCount++;
        this.insertNode(i, l, object, j);
    }

    private void resize(int i) {
        Long2ObjectHashMap.Node<V>[] nodes = this.nodes;
        int j = nodes.length;
        if (j == 1073741824) {
            this.threshold = Integer.MAX_VALUE;
        } else {
            Long2ObjectHashMap.Node<V>[] nodes2 = new Long2ObjectHashMap.Node[i];
            this.addAll(nodes2);
            this.nodes = nodes2;
            this.cap = this.nodes.length - 1;
            this.threshold = (int)(i * this.loadFactor);
        }
    }

    private void addAll(Long2ObjectHashMap.Node<V>[] nodes) {
        Long2ObjectHashMap.Node<V>[] nodes2 = this.nodes;
        int i = nodes.length;

        for (int j = 0; j < nodes2.length; j++) {
            Long2ObjectHashMap.Node<V> node = nodes2[j];
            if (node != null) {
                nodes2[j] = null;

                while (true) {
                    Long2ObjectHashMap.Node<V> node2 = node.next;
                    int k = index(node.hash, i - 1);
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

    public V remove(long l) {
        Long2ObjectHashMap.Node<V> node = this.removeNode(l);
        return node == null ? null : node.value;
    }

    final Long2ObjectHashMap.Node<V> removeNode(long l) {
        int i = hash(l);
        int j = index(i, this.cap);
        Long2ObjectHashMap.Node<V> node = this.nodes[j];
        Long2ObjectHashMap.Node<V> node2 = node;

        while (node2 != null) {
            Long2ObjectHashMap.Node<V> node3 = node2.next;
            if (node2.key == l) {
                this.modCount++;
                this.size--;
                if (node == node2) {
                    this.nodes[j] = node3;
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

    private void insertNode(int i, long l, V object, int j) {
        Long2ObjectHashMap.Node<V> node = this.nodes[j];
        this.nodes[j] = new Long2ObjectHashMap.Node<>(i, l, object, node);
        if (this.size++ >= this.threshold) {
            this.resize(2 * this.nodes.length);
        }
    }

    static class Node<V> {
        final long key;
        V value;
        Long2ObjectHashMap.Node<V> next;
        final int hash;

        Node(int i, long l, V object, Long2ObjectHashMap.Node<V> node) {
            this.value = object;
            this.next = node;
            this.key = l;
            this.hash = i;
        }

        public final long getKey() {
            return this.key;
        }

        public final V getValue() {
            return this.value;
        }

        @Override
        public final boolean equals(Object object) {
            if (!(object instanceof Long2ObjectHashMap.Node)) {
                return false;
            }

            Long2ObjectHashMap.Node<V> node = (Long2ObjectHashMap.Node<V>)object;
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
            return Long2ObjectHashMap.hash(this.key);
        }

        @Override
        public final String toString() {
            return this.getKey() + "=" + this.getValue();
        }
    }
}

