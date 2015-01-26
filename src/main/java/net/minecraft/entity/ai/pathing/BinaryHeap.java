package net.minecraft.entity.ai.pathing;

public class BinaryHeap {
    private PathNode[] heap = new PathNode[1024];
    private int size;

    public PathNode insert(PathNode pathNode) {
        if (pathNode.heapIndex >= 0) {
            throw new IllegalStateException("OW KNOWS!");
        }

        if (this.size == this.heap.length) {
            PathNode[] pathNodes = new PathNode[this.size << 1];
            System.arraycopy(this.heap, 0, pathNodes, 0, this.size);
            this.heap = pathNodes;
        }

        this.heap[this.size] = pathNode;
        pathNode.heapIndex = this.size;
        this.upHeap(this.size++);
        return pathNode;
    }

    public void clear() {
        this.size = 0;
    }

    public PathNode pop() {
        PathNode pathNode = this.heap[0];
        this.heap[0] = this.heap[--this.size];
        this.heap[this.size] = null;
        if (this.size > 0) {
            this.shiftDown(0);
        }

        pathNode.heapIndex = -1;
        return pathNode;
    }

    public void setWeight(PathNode pathNode, float f) {
        float g = pathNode.weight;
        pathNode.weight = f;
        if (f < g) {
            this.upHeap(pathNode.heapIndex);
        } else {
            this.shiftDown(pathNode.heapIndex);
        }
    }

    private void upHeap(int i) {
        PathNode pathNode = this.heap[i];
        float f = pathNode.weight;

        while (i > 0) {
            int j = i - 1 >> 1;
            PathNode pathNode2 = this.heap[j];
            if (!(f < pathNode2.weight)) {
                break;
            }

            this.heap[i] = pathNode2;
            pathNode2.heapIndex = i;
            i = j;
        }

        this.heap[i] = pathNode;
        pathNode.heapIndex = i;
    }

    private void shiftDown(int i) {
        PathNode pathNode = this.heap[i];
        float f = pathNode.weight;

        while (true) {
            int j = 1 + (i << 1);
            int k = j + 1;
            if (j >= this.size) {
                break;
            }

            PathNode pathNode2 = this.heap[j];
            float g = pathNode2.weight;
            PathNode pathNode3;
            float h;
            if (k >= this.size) {
                pathNode3 = null;
                h = Float.POSITIVE_INFINITY;
            } else {
                pathNode3 = this.heap[k];
                h = pathNode3.weight;
            }

            if (g < h) {
                if (!(g < f)) {
                    break;
                }

                this.heap[i] = pathNode2;
                pathNode2.heapIndex = i;
                i = j;
            } else {
                if (!(h < f)) {
                    break;
                }

                this.heap[i] = pathNode3;
                pathNode3.heapIndex = i;
                i = k;
            }
        }

        this.heap[i] = pathNode;
        pathNode.heapIndex = i;
    }

    public boolean isEmpty() {
        return this.size == 0;
    }
}

