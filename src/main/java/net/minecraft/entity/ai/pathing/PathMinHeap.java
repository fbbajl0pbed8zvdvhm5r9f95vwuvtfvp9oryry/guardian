package net.minecraft.entity.ai.pathing;

public class PathMinHeap {
    private PathNode[] nodes = new PathNode[1024];
    private int count = 0;

    public PathNode push(PathNode var1) {
        if (var1.heapIndex >= 0) {
            throw new IllegalStateException("OW KNOWS!");
        }

        if (this.count == this.nodes.length) {
            PathNode[] var2 = new PathNode[this.count << 1];
            System.arraycopy(this.nodes, 0, var2, 0, this.count);
            this.nodes = var2;
        }

        this.nodes[this.count] = var1;
        var1.heapIndex = this.count;
        this.shiftUp(this.count++);
        return var1;
    }

    public void clear() {
        this.count = 0;
    }

    public PathNode pop() {
        PathNode var1 = this.nodes[0];
        this.nodes[0] = this.nodes[--this.count];
        this.nodes[this.count] = null;
        if (this.count > 0) {
            this.shiftDown(0);
        }

        var1.heapIndex = -1;
        return var1;
    }

    public void setNodeWeight(PathNode var1, float var2) {
        float var3 = var1.heapWeight;
        var1.heapWeight = var2;
        if (var2 < var3) {
            this.shiftUp(var1.heapIndex);
        } else {
            this.shiftDown(var1.heapIndex);
        }
    }

    private void shiftUp(int var1) {
        PathNode var2 = this.nodes[var1];
        float var3 = var2.heapWeight;

        while (var1 > 0) {
            int var4 = var1 - 1 >> 1;
            PathNode var5 = this.nodes[var4];
            if (!(var3 < var5.heapWeight)) {
                break;
            }

            this.nodes[var1] = var5;
            var5.heapIndex = var1;
            var1 = var4;
        }

        this.nodes[var1] = var2;
        var2.heapIndex = var1;
    }

    private void shiftDown(int var1) {
        PathNode var2 = this.nodes[var1];
        float var3 = var2.heapWeight;

        while (true) {
            int var4 = 1 + (var1 << 1);
            int var5 = var4 + 1;
            if (var4 >= this.count) {
                break;
            }

            PathNode var6 = this.nodes[var4];
            float var7 = var6.heapWeight;
            PathNode var8;
            float var9;
            if (var5 >= this.count) {
                var8 = null;
                var9 = Float.POSITIVE_INFINITY;
            } else {
                var8 = this.nodes[var5];
                var9 = var8.heapWeight;
            }

            if (var7 < var9) {
                if (!(var7 < var3)) {
                    break;
                }

                this.nodes[var1] = var6;
                var6.heapIndex = var1;
                var1 = var4;
            } else {
                if (!(var9 < var3)) {
                    break;
                }

                this.nodes[var1] = var8;
                var8.heapIndex = var1;
                var1 = var5;
            }
        }

        this.nodes[var1] = var2;
        var2.heapIndex = var1;
    }

    public boolean isEmpty() {
        return this.count == 0;
    }
}

