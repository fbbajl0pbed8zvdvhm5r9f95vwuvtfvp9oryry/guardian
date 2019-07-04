package net.minecraft.entity.ai.pathing;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

public class PathNode {
    public final int x;
    public final int y;
    public final int z;
    private final int hash;
    public int heapIndex = -1;
    public float distanceFromStart;
    public float distanceToTarget;
    public float weight;
    public PathNode prev;
    public boolean visited;
    public float f_91780392;
    public float f_34525936;
    public PathBlockingType type = PathBlockingType.BLOCKED;

    public PathNode(int i, int j, int k) {
        this.x = i;
        this.y = j;
        this.z = k;
        this.hash = hash(i, j, k);
    }

    public PathNode clone(int i, int j, int k) {
        PathNode pathNode = new PathNode(i, j, k);
        pathNode.heapIndex = this.heapIndex;
        pathNode.distanceFromStart = this.distanceFromStart;
        pathNode.distanceToTarget = this.distanceToTarget;
        pathNode.weight = this.weight;
        pathNode.prev = this.prev;
        pathNode.visited = this.visited;
        pathNode.f_91780392 = this.f_91780392;
        pathNode.f_34525936 = this.f_34525936;
        pathNode.type = this.type;
        return pathNode;
    }

    public static int hash(int i, int j, int k) {
        return j & 0xFF | (i & 32767) << 8 | (k & 32767) << 24 | (i < 0 ? Integer.MIN_VALUE : 0) | (k < 0 ? 32768 : 0);
    }

    public float distanceTo(PathNode pathNode) {
        float f = pathNode.x - this.x;
        float g = pathNode.y - this.y;
        float h = pathNode.z - this.z;
        return MathHelper.sqrt(f * f + g * g + h * h);
    }

    public float squaredDistanceTo(PathNode pathNode) {
        float f = pathNode.x - this.x;
        float g = pathNode.y - this.y;
        float h = pathNode.z - this.z;
        return f * f + g * g + h * h;
    }

    public float m_75225868(PathNode pathNode) {
        float f = Math.abs(pathNode.x - this.x);
        float g = Math.abs(pathNode.y - this.y);
        float h = Math.abs(pathNode.z - this.z);
        return f + g + h;
    }

    public float m_54348254(BlockPos blockPos) {
        float f = Math.abs(blockPos.getX() - this.x);
        float g = Math.abs(blockPos.getY() - this.y);
        float h = Math.abs(blockPos.getZ() - this.z);
        return f + g + h;
    }

    @Environment(EnvType.CLIENT)
    public BlockPos m_54481919() {
        return new BlockPos(this.x, this.y, this.z);
    }

    @Override
    public boolean equals(Object object) {
        if (!(object instanceof PathNode)) {
            return false;
        }

        PathNode pathNode = (PathNode)object;
        return this.hash == pathNode.hash && this.x == pathNode.x && this.y == pathNode.y && this.z == pathNode.z;
    }

    @Override
    public int hashCode() {
        return this.hash;
    }

    public boolean isInHeap() {
        return this.heapIndex >= 0;
    }

    @Override
    public String toString() {
        return "Node{x=" + this.x + ", y=" + this.y + ", z=" + this.z + '}';
    }

    @Environment(EnvType.CLIENT)
    public static PathNode fromPacket(PacketByteBuf packetByteBuf) {
        PathNode pathNode = new PathNode(packetByteBuf.readInt(), packetByteBuf.readInt(), packetByteBuf.readInt());
        pathNode.f_91780392 = packetByteBuf.readFloat();
        pathNode.f_34525936 = packetByteBuf.readFloat();
        pathNode.visited = packetByteBuf.readBoolean();
        pathNode.type = PathBlockingType.values()[packetByteBuf.readInt()];
        pathNode.weight = packetByteBuf.readFloat();
        return pathNode;
    }
}

