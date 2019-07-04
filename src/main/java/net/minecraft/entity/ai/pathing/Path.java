package net.minecraft.entity.ai.pathing;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.unmapped.C_18014577;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

public class Path {
    private final List<PathNode> nodes;
    private PathNode[] open = new PathNode[0];
    private PathNode[] closed = new PathNode[0];
    @Environment(EnvType.CLIENT)
    private Set<C_18014577> f_83704937;
    private int currentIndex;
    private final BlockPos f_99681690;
    private final float f_17237269;
    private final boolean f_42238684;

    public Path(List<PathNode> list, BlockPos blockPos, boolean bl) {
        this.nodes = list;
        this.f_99681690 = blockPos;
        this.f_17237269 = list.isEmpty() ? Float.MAX_VALUE : this.nodes.get(this.nodes.size() - 1).m_54348254(this.f_99681690);
        this.f_42238684 = bl;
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

    public boolean m_69206874() {
        return this.f_42238684;
    }

    @Environment(EnvType.CLIENT)
    public PathNode[] getOpen() {
        return this.open;
    }

    @Environment(EnvType.CLIENT)
    public PathNode[] getClosed() {
        return this.closed;
    }

    @Environment(EnvType.CLIENT)
    public static Path fromPacket(PacketByteBuf packetByteBuf) {
        boolean bl = packetByteBuf.readBoolean();
        int i = packetByteBuf.readInt();
        int j = packetByteBuf.readInt();
        Set<C_18014577> set = Sets.newHashSet();

        for (int k = 0; k < j; k++) {
            set.add(C_18014577.m_34066235(packetByteBuf));
        }

        BlockPos blockPos = new BlockPos(packetByteBuf.readInt(), packetByteBuf.readInt(), packetByteBuf.readInt());
        List<PathNode> list = Lists.newArrayList();
        int l = packetByteBuf.readInt();

        for (int m = 0; m < l; m++) {
            list.add(PathNode.fromPacket(packetByteBuf));
        }

        PathNode[] pathNodes = new PathNode[packetByteBuf.readInt()];

        for (int n = 0; n < pathNodes.length; n++) {
            pathNodes[n] = PathNode.fromPacket(packetByteBuf);
        }

        PathNode[] pathNodes2 = new PathNode[packetByteBuf.readInt()];

        for (int o = 0; o < pathNodes2.length; o++) {
            pathNodes2[o] = PathNode.fromPacket(packetByteBuf);
        }

        Path path = new Path(list, blockPos, bl);
        path.open = pathNodes;
        path.closed = pathNodes2;
        path.f_83704937 = set;
        path.currentIndex = i;
        return path;
    }

    @Override
    public String toString() {
        return "Path(length=" + this.nodes.size() + ")";
    }

    public BlockPos getDebugTarget() {
        return this.f_99681690;
    }

    public float m_96477890() {
        return this.f_17237269;
    }
}

