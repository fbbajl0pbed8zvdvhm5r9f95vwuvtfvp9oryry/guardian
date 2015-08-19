package net.minecraft.entity.ai.pathing;

import net.minecraft.entity.Entity;
import net.minecraft.util.Int2ObjectHashMap;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldView;

public abstract class NodeEvaluator {
    protected WorldView world;
    protected Entity mob;
    protected final Int2ObjectHashMap<PathNode> nodes = new Int2ObjectHashMap<>();
    protected int entityWidth;
    protected int entityHeight;
    protected int entityDepth;

    public void prepare(WorldView worldView, Entity entity) {
        this.world = worldView;
        this.mob = entity;
        this.nodes.clear();
        this.entityWidth = MathHelper.floor(entity.width + 1.0F);
        this.entityHeight = MathHelper.floor(entity.height + 1.0F);
        this.entityDepth = MathHelper.floor(entity.width + 1.0F);
    }

    public void done() {
    }

    protected PathNode getNode(int i, int j, int k) {
        int l = PathNode.hash(i, j, k);
        PathNode pathNode = this.nodes.get(l);
        if (pathNode == null) {
            pathNode = new PathNode(i, j, k);
            this.nodes.put(l, pathNode);
        }

        return pathNode;
    }

    public abstract PathNode getStart();

    public abstract PathNode getTarget(double d, double e, double f);

    public abstract int getNeighbors(PathNode[] pathNodes, PathNode pathNode, PathNode pathNode2, float f);
}

