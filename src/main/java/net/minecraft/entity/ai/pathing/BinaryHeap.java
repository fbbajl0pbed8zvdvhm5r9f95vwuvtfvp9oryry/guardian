package net.minecraft.entity.ai.pathing;

public class BinaryHeap {
    private PathNode[] heap = new PathNode[1024];
    private int size = 0;

    public PathNode insert(PathNode var1) {
        if (var1.heapIndex >= 0) {
            throw new IllegalStateException("OW KNOWS!");
        }

        if (this.size == this.heap.length) {
            PathNode[] var2 = new PathNode[this.size << 1];
            System.arraycopy(this.heap, 0, var2, 0, this.size);
            this.heap = var2;
        }

        this.heap[this.size] = var1;
        var1.heapIndex = this.size;
        this.upHeap(this.size++);
        return var1;
    }

    public void clear() {
        this.size = 0;
    }

    public PathNode pop() {
        PathNode var1 = this.heap[0];
        this.heap[0] = this.heap[--this.size];
        this.heap[this.size] = null;
        if (this.size > 0) {
            this.shiftDown(0);
        }

        var1.heapIndex = -1;
        return var1;
    }

    public void setWeight(PathNode var1, float var2) {
        float var3 = var1.weight;
        var1.weight = var2;
        if (var2 < var3) {
            this.upHeap(var1.heapIndex);
        } else {
            this.shiftDown(var1.heapIndex);
        }
    }

    private void upHeap(int var1) {
        PathNode var2 = this.heap[var1];
        float var3 = var2.weight;

        while (var1 > 0) {
            int var4 = var1 - 1 >> 1;
            PathNode var5 = this.heap[var4];
            if (!(var3 < var5.weight)) {
                break;
            }

            this.heap[var1] = var5;
            var5.heapIndex = var1;
            var1 = var4;
        }

        this.heap[var1] = var2;
        var2.heapIndex = var1;
    }

    private void shiftDown(int var1) {
        PathNode var2 = this.heap[var1];
        float var3 = var2.weight;

        while (true) {
            int var4 = 1 + (var1 << 1);
            int var5 = var4 + 1;
            if (var4 >= this.size) {
                break;
            }

            PathNode var6 = this.heap[var4];
            float var7 = var6.weight;
            PathNode var8;
            float var9;
            if (var5 >= this.size) {
                var8 = null;
                var9 = Float.POSITIVE_INFINITY;
            } else {
                var8 = this.heap[var5];
                var9 = var8.weight;
            }

            if (var7 < var9) {
                if (!(var7 < var3)) {
                    break;
                }

                this.heap[var1] = var6;
                var6.heapIndex = var1;
                var1 = var4;
            } else {
                if (!(var9 < var3)) {
                    break;
                }

                this.heap[var1] = var8;
                var8.heapIndex = var1;
                var1 = var5;
            }
        }

        this.heap[var1] = var2;
        var2.heapIndex = var1;
    }

    public boolean isEmpty() {
        return this.size == 0;
    }
}

