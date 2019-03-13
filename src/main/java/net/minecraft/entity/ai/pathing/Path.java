package net.minecraft.entity.ai.pathing;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.math.Vec3d;

public class Path {
    private final PathNode[] nodes;
    private PathNode[] open = new PathNode[0];
    private PathNode[] closed = new PathNode[0];
    private PathNode debugTarget;
    private int currentIndex;
    private int length;

    public Path(PathNode[] pathNodes) {
        this.nodes = pathNodes;
        this.length = pathNodes.length;
    }

    public void advance() {
        this.currentIndex++;
    }

    public boolean isDone() {
        return this.currentIndex >= this.length;
    }

    @Nullable
    public PathNode getTarget() {
        return this.length > 0 ? this.nodes[this.length - 1] : null;
    }

    public PathNode getNode(int i) {
        return this.nodes[i];
    }

    public PathNode[] m_95183025() {
        return this.nodes;
    }

    public void setNode(int i, PathNode pathNode) {
        this.nodes[i] = pathNode;
    }

    public int length() {
        return this.length;
    }

    public void truncate(int i) {
        this.length = i;
    }

    public int getCurrentIndex() {
        return this.currentIndex;
    }

    public void setCurrentIndex(int i) {
        this.currentIndex = i;
    }

    public Vec3d getPos(Entity entity, int i) {
        double d = this.nodes[i].x + (int)(entity.m_64705399() + 1.0F) * 0.5;
        double e = this.nodes[i].y;
        double f = this.nodes[i].z + (int)(entity.m_64705399() + 1.0F) * 0.5;
        return new Vec3d(d, e, f);
    }

    public Vec3d getCurrentPos(Entity entity) {
        return this.getPos(entity, this.currentIndex);
    }

    public Vec3d getCurrentPos() {
        PathNode pathNode = this.nodes[this.currentIndex];
        return new Vec3d(pathNode.x, pathNode.y, pathNode.z);
    }

    public boolean equals(Path path) {
        if (path == null) {
            return false;
        }

        if (path.nodes.length != this.nodes.length) {
            return false;
        }

        for (int i = 0; i < this.nodes.length; i++) {
            if (this.nodes[i].x != path.nodes[i].x || this.nodes[i].y != path.nodes[i].y || this.nodes[i].z != path.nodes[i].z) {
                return false;
            }
        }

        return true;
    }

    public boolean m_68184273() {
        PathNode pathNode = this.getTarget();
        return pathNode != null && this.m_29569285(pathNode.m_01794095());
    }

    public boolean m_29569285(Vec3d vec3d) {
        PathNode pathNode = this.getTarget();
        return pathNode == null ? false : pathNode.x == (int)vec3d.x && pathNode.y == (int)vec3d.y && pathNode.z == (int)vec3d.z;
    }

    @Environment(EnvType.CLIENT)
    public PathNode[] getOpen() {
        return this.open;
    }

    @Environment(EnvType.CLIENT)
    public PathNode[] getClosed() {
        return this.closed;
    }

    @Nullable
    public PathNode getDebugTarget() {
        return this.debugTarget;
    }

    @Override
    public String toString() {
        return "Path(length=" + this.length + ")";
    }

    @Environment(EnvType.CLIENT)
    public static Path fromPacket(PacketByteBuf packetByteBuf) {
        int i = packetByteBuf.readInt();
        PathNode pathNode = PathNode.fromPacket(packetByteBuf);
        PathNode[] pathNodes = new PathNode[packetByteBuf.readInt()];

        for (int j = 0; j < pathNodes.length; j++) {
            pathNodes[j] = PathNode.fromPacket(packetByteBuf);
        }

        PathNode[] pathNodes2 = new PathNode[packetByteBuf.readInt()];

        for (int k = 0; k < pathNodes2.length; k++) {
            pathNodes2[k] = PathNode.fromPacket(packetByteBuf);
        }

        PathNode[] pathNodes3 = new PathNode[packetByteBuf.readInt()];

        for (int l = 0; l < pathNodes3.length; l++) {
            pathNodes3[l] = PathNode.fromPacket(packetByteBuf);
        }

        Path path = new Path(pathNodes);
        path.open = pathNodes2;
        path.closed = pathNodes3;
        path.debugTarget = pathNode;
        path.currentIndex = i;
        return path;
    }
}

