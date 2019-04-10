package net.minecraft.entity.ai.pathing;

import com.google.common.collect.Lists;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.math.Vec3d;

public class Path {
    private final List<PathNode> nodes;
    private PathNode[] open = new PathNode[0];
    private PathNode[] closed = new PathNode[0];
    private PathNode debugTarget;
    private int currentIndex;

    public Path(List<PathNode> list) {
        this.nodes = list;
    }

    public void advance() {
        this.currentIndex++;
    }

    public boolean isDone() {
        return this.currentIndex >= this.nodes.size();
    }

    @Nullable
    public PathNode getTarget() {
        return !this.nodes.isEmpty() ? this.nodes.get(this.nodes.size() - 1) : null;
    }

    public PathNode getNode(int i) {
        return this.nodes.get(i);
    }

    public List<PathNode> m_95183025() {
        return this.nodes;
    }

    public void truncate(int i) {
        if (this.nodes.size() > i) {
            this.nodes.subList(i, this.nodes.size()).clear();
        }
    }

    public void setNode(int i, PathNode pathNode) {
        this.nodes.set(i, pathNode);
    }

    public int length() {
        return this.nodes.size();
    }

    public int getCurrentIndex() {
        return this.currentIndex;
    }

    public void setCurrentIndex(int i) {
        this.currentIndex = i;
    }

    public Vec3d getPos(Entity entity, int i) {
        PathNode pathNode = this.nodes.get(i);
        double d = pathNode.x + (int)(entity.m_64705399() + 1.0F) * 0.5;
        double e = pathNode.y;
        double f = pathNode.z + (int)(entity.m_64705399() + 1.0F) * 0.5;
        return new Vec3d(d, e, f);
    }

    public Vec3d getCurrentPos(Entity entity) {
        return this.getPos(entity, this.currentIndex);
    }

    public Vec3d getCurrentPos() {
        PathNode pathNode = this.nodes.get(this.currentIndex);
        return new Vec3d(pathNode.x, pathNode.y, pathNode.z);
    }

    public boolean equals(@Nullable Path path) {
        if (path == null) {
            return false;
        }

        if (path.nodes.size() != this.nodes.size()) {
            return false;
        }

        for (int i = 0; i < this.nodes.size(); i++) {
            PathNode pathNode = this.nodes.get(i);
            PathNode pathNode2 = path.nodes.get(i);
            if (pathNode.x != pathNode2.x || pathNode.y != pathNode2.y || pathNode.z != pathNode2.z) {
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
        return "Path(length=" + this.nodes.size() + ")";
    }

    @Environment(EnvType.CLIENT)
    public static Path fromPacket(PacketByteBuf packetByteBuf) {
        int i = packetByteBuf.readInt();
        PathNode pathNode = PathNode.fromPacket(packetByteBuf);
        List<PathNode> list = Lists.newArrayList();
        int j = packetByteBuf.readInt();

        for (int k = 0; k < j; k++) {
            list.add(PathNode.fromPacket(packetByteBuf));
        }

        PathNode[] pathNodes = new PathNode[packetByteBuf.readInt()];

        for (int l = 0; l < pathNodes.length; l++) {
            pathNodes[l] = PathNode.fromPacket(packetByteBuf);
        }

        PathNode[] pathNodes2 = new PathNode[packetByteBuf.readInt()];

        for (int m = 0; m < pathNodes2.length; m++) {
            pathNodes2[m] = PathNode.fromPacket(packetByteBuf);
        }

        Path path = new Path(list);
        path.open = pathNodes;
        path.closed = pathNodes2;
        path.debugTarget = pathNode;
        path.currentIndex = i;
        return path;
    }
}

