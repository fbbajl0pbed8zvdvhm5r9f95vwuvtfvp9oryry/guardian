package net.minecraft.world.level.pathfinder;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.VisibleForDebug;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class Path {
    private final List<Node> nodes;
    private Node[] openSet = new Node[0];
    private Node[] closedSet = new Node[0];
    @Nullable
    private Set<Target> targetNodes;
    private int nextNodeIndex;
    private final BlockPos target;
    private final float distToTarget;
    private final boolean reached;

    public Path(List<Node> list, BlockPos blockPos, boolean bl) {
        this.nodes = list;
        this.target = blockPos;
        this.distToTarget = list.isEmpty() ? Float.MAX_VALUE : this.nodes.get(this.nodes.size() - 1).distanceManhattan(this.target);
        this.reached = bl;
    }

    /**
     * Directs this path to the next point in its array
     */
    public void advance() {
        this.nextNodeIndex++;
    }

    public boolean notStarted() {
        return this.nextNodeIndex <= 0;
    }

    /**
     * Returns true if this path has reached the end
     */
    public boolean isDone() {
        return this.nextNodeIndex >= this.nodes.size();
    }

    /**
     * returns the last PathPoint of the Array
     */
    @Nullable
    public Node getEndNode() {
        return !this.nodes.isEmpty() ? this.nodes.get(this.nodes.size() - 1) : null;
    }

    /**
     * return the PathPoint located at the specified PathIndex, usually the current one
     */
    public Node getNode(int index) {
        return this.nodes.get(index);
    }

    public void truncateNodes(int length) {
        if (this.nodes.size() > length) {
            this.nodes.subList(length, this.nodes.size()).clear();
        }
    }

    public void replaceNode(int index, Node point) {
        this.nodes.set(index, point);
    }

    public int getNodeCount() {
        return this.nodes.size();
    }

    public int getNextNodeIndex() {
        return this.nextNodeIndex;
    }

    public void setNextNodeIndex(int currentPathIndex) {
        this.nextNodeIndex = currentPathIndex;
    }

    /**
     * Gets the vector of the PathPoint associated with the given index.
     */
    public Vec3 getEntityPosAtNode(Entity entity, int index) {
        Node node = this.nodes.get(index);
        double d = node.x + (int)(entity.getBbWidth() + 1.0F) * 0.5;
        double e = node.y;
        double f = node.z + (int)(entity.getBbWidth() + 1.0F) * 0.5;
        return new Vec3(d, e, f);
    }

    public BlockPos getNodePos(int i) {
        return this.nodes.get(i).asBlockPos();
    }

    /**
     * returns the current PathEntity target node as Vec3D
     */
    public Vec3 getNextEntityPos(Entity entity) {
        return this.getEntityPosAtNode(entity, this.nextNodeIndex);
    }

    public BlockPos getNextNodePos() {
        return this.nodes.get(this.nextNodeIndex).asBlockPos();
    }

    public Node getNextNode() {
        return this.nodes.get(this.nextNodeIndex);
    }

    @Nullable
    public Node getPreviousNode() {
        return this.nextNodeIndex > 0 ? this.nodes.get(this.nextNodeIndex - 1) : null;
    }

    /**
     * Returns true if the EntityPath are the same. Non instance related equals.
     */
    public boolean sameAs(@Nullable Path pathentity) {
        if (pathentity == null) {
            return false;
        }

        if (pathentity.nodes.size() != this.nodes.size()) {
            return false;
        }

        for (int i = 0; i < this.nodes.size(); i++) {
            Node node = this.nodes.get(i);
            Node node2 = pathentity.nodes.get(i);
            if (node.x != node2.x || node.y != node2.y || node.z != node2.z) {
                return false;
            }
        }

        return true;
    }

    public boolean canReach() {
        return this.reached;
    }

    @VisibleForDebug
    void setDebug(Node[] nodes, Node[] nodes2, Set<Target> set) {
        this.openSet = nodes;
        this.closedSet = nodes2;
        this.targetNodes = set;
    }

    @VisibleForDebug
    public Node[] getOpenSet() {
        return this.openSet;
    }

    @VisibleForDebug
    public Node[] getClosedSet() {
        return this.closedSet;
    }

    public void writeToStream(FriendlyByteBuf friendlyByteBuf) {
        if (this.targetNodes != null && !this.targetNodes.isEmpty()) {
            friendlyByteBuf.writeBoolean(this.reached);
            friendlyByteBuf.writeInt(this.nextNodeIndex);
            friendlyByteBuf.writeInt(this.targetNodes.size());
            this.targetNodes.forEach(target -> target.writeToStream(friendlyByteBuf));
            friendlyByteBuf.writeInt(this.target.getX());
            friendlyByteBuf.writeInt(this.target.getY());
            friendlyByteBuf.writeInt(this.target.getZ());
            friendlyByteBuf.writeInt(this.nodes.size());

            for (Node node : this.nodes) {
                node.writeToStream(friendlyByteBuf);
            }

            friendlyByteBuf.writeInt(this.openSet.length);

            for (Node node2 : this.openSet) {
                node2.writeToStream(friendlyByteBuf);
            }

            friendlyByteBuf.writeInt(this.closedSet.length);

            for (Node node3 : this.closedSet) {
                node3.writeToStream(friendlyByteBuf);
            }
        }
    }

    public static Path createFromStream(FriendlyByteBuf buf) {
        boolean bl = buf.readBoolean();
        int i = buf.readInt();
        int j = buf.readInt();
        Set<Target> set = Sets.newHashSet();

        for (int k = 0; k < j; k++) {
            set.add(Target.createFromStream(buf));
        }

        BlockPos blockPos = new BlockPos(buf.readInt(), buf.readInt(), buf.readInt());
        List<Node> list = Lists.newArrayList();
        int l = buf.readInt();

        for (int m = 0; m < l; m++) {
            list.add(Node.createFromStream(buf));
        }

        Node[] nodes = new Node[buf.readInt()];

        for (int n = 0; n < nodes.length; n++) {
            nodes[n] = Node.createFromStream(buf);
        }

        Node[] nodes2 = new Node[buf.readInt()];

        for (int o = 0; o < nodes2.length; o++) {
            nodes2[o] = Node.createFromStream(buf);
        }

        Path path = new Path(list, blockPos, bl);
        path.openSet = nodes;
        path.closedSet = nodes2;
        path.targetNodes = set;
        path.nextNodeIndex = i;
        return path;
    }

    @Override
    public String toString() {
        return "Path(length=" + this.nodes.size() + ")";
    }

    public BlockPos getTarget() {
        return this.target;
    }

    public float getDistToTarget() {
        return this.distToTarget;
    }
}

