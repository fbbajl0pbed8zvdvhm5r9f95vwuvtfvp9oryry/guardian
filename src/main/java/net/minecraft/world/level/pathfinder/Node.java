package net.minecraft.world.level.pathfinder;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.Mth;

public class Node {
    public final int x;
    public final int y;
    public final int z;
    private final int hash;
    /**
     * The index in the PathHeap. -1 if not assigned.
     */
    public int heapIdx = -1;
    /**
     * The total cost of all path points up to this one. Corresponds to the A* g-score.
     */
    public float g;
    /**
     * The estimated cost from this path point to the target. Corresponds to the A* h-score.
     */
    public float h;
    /**
     * The total cost of the path containing this path point. Used as sort criteria in PathHeap. Corresponds to the A* f-score.
     */
    public float f;
    public Node cameFrom;
    public boolean closed;
    public float walkedDistance;
    /**
     * The additional cost of the path point. If negative, the path point will be sorted out by NodeProcessors.
     */
    public float costMalus;
    public BlockPathTypes type = BlockPathTypes.BLOCKED;

    public Node(int i, int j, int k) {
        this.x = i;
        this.y = j;
        this.z = k;
        this.hash = createHash(i, j, k);
    }

    public Node cloneAndMove(int x, int y, int z) {
        Node node = new Node(x, y, z);
        node.heapIdx = this.heapIdx;
        node.g = this.g;
        node.h = this.h;
        node.f = this.f;
        node.cameFrom = this.cameFrom;
        node.closed = this.closed;
        node.walkedDistance = this.walkedDistance;
        node.costMalus = this.costMalus;
        node.type = this.type;
        return node;
    }

    public static int createHash(int x, int y, int z) {
        return y & 0xFF | (x & 32767) << 8 | (z & 32767) << 24 | (x < 0 ? Integer.MIN_VALUE : 0) | (z < 0 ? 32768 : 0);
    }

    /**
     * Returns the linear distance to another path point
     */
    public float distanceTo(Node pathpoint) {
        float f = pathpoint.x - this.x;
        float g = pathpoint.y - this.y;
        float h = pathpoint.z - this.z;
        return Mth.sqrt(f * f + g * g + h * h);
    }

    /**
     * Returns the squared distance to another path point
     */
    public float distanceToSqr(Node pathpoint) {
        float f = pathpoint.x - this.x;
        float g = pathpoint.y - this.y;
        float h = pathpoint.z - this.z;
        return f * f + g * g + h * h;
    }

    public float distanceManhattan(Node node) {
        float f = Math.abs(node.x - this.x);
        float g = Math.abs(node.y - this.y);
        float h = Math.abs(node.z - this.z);
        return f + g + h;
    }

    public float distanceManhattan(BlockPos blockPos) {
        float f = Math.abs(blockPos.getX() - this.x);
        float g = Math.abs(blockPos.getY() - this.y);
        float h = Math.abs(blockPos.getZ() - this.z);
        return f + g + h;
    }

    public BlockPos asBlockPos() {
        return new BlockPos(this.x, this.y, this.z);
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof Node)) {
            return false;
        }

        Node node = (Node)object;
        return this.hash == node.hash && this.x == node.x && this.y == node.y && this.z == node.z;
    }

    @Override
    public int hashCode() {
        return this.hash;
    }

    /**
     * Returns true if this point has already been assigned to a path
     */
    public boolean inOpenSet() {
        return this.heapIdx >= 0;
    }

    @Override
    public String toString() {
        return "Node{x=" + this.x + ", y=" + this.y + ", z=" + this.z + '}';
    }

    @Environment(EnvType.CLIENT)
    public static Node createFromStream(FriendlyByteBuf buf) {
        Node node = new Node(buf.readInt(), buf.readInt(), buf.readInt());
        node.walkedDistance = buf.readFloat();
        node.costMalus = buf.readFloat();
        node.closed = buf.readBoolean();
        node.type = BlockPathTypes.values()[buf.readInt()];
        node.f = buf.readFloat();
        return node;
    }
}

