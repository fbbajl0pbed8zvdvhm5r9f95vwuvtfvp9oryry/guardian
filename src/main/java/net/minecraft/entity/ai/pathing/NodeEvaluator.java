package net.minecraft.entity.ai.pathing;

import net.minecraft.entity.Entity;
import net.minecraft.util.Int2ObjectHashMap;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldView;

public abstract class NodeEvaluator {
    protected WorldView world;
    protected Int2ObjectHashMap nodes = new Int2ObjectHashMap();
    protected int entityWidth;
    protected int entityHeight;
    protected int entityDepth;

    public void prepare(WorldView var1, Entity var2) {
        this.world = var1;
        this.nodes.clear();
        this.entityWidth = MathHelper.floor(var2.width + 1.0F);
        this.entityHeight = MathHelper.floor(var2.height + 1.0F);
        this.entityDepth = MathHelper.floor(var2.width + 1.0F);
    }

    public void done() {
    }

    protected PathNode getNode(int var1, int var2, int var3) {
        int var4 = PathNode.hash(var1, var2, var3);
        PathNode var5 = (PathNode)this.nodes.get(var4);
        if (var5 == null) {
            var5 = new PathNode(var1, var2, var3);
            this.nodes.put(var4, var5);
        }

        return var5;
    }

    public abstract PathNode getStart(Entity entity);

    public abstract PathNode getTarget(Entity entity, double d, double e, double f);

    public abstract int getNeighbors(PathNode[] pathNodes, Entity entity, PathNode pathNode, PathNode pathNode2, float f);
}

