package net.minecraft.entity.ai.pathing;

import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.util.Int2ObjectHashMap;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockLightView;

public abstract class NodeEvaluator {
    protected BlockLightView world;
    protected MobEntity mob;
    protected final Int2ObjectHashMap<PathNode> nodes = new Int2ObjectHashMap<>();
    protected int entityWidth;
    protected int entityHeight;
    protected int entityDepth;
    protected boolean canPassThroughDoors;
    protected boolean canOpenDoors;
    protected boolean canFloat;

    public void prepare(BlockLightView blockLightView, MobEntity mobEntity) {
        this.world = blockLightView;
        this.mob = mobEntity;
        this.nodes.clear();
        this.entityWidth = MathHelper.floor(mobEntity.width + 1.0F);
        this.entityHeight = MathHelper.floor(mobEntity.height + 1.0F);
        this.entityDepth = MathHelper.floor(mobEntity.width + 1.0F);
    }

    public void done() {
        this.world = null;
        this.mob = null;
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

    public abstract PathBlockingType getBlockingType(
        BlockLightView blockLightView, int i, int j, int k, MobEntity mobEntity, int l, int m, int n, boolean bl, boolean bl2
    );

    public abstract PathBlockingType getBlockingType(BlockLightView blockLightView, int i, int j, int k);

    public void setCanPassThroughDoors(boolean bl) {
        this.canPassThroughDoors = bl;
    }

    public void setCanOpenDoors(boolean bl) {
        this.canOpenDoors = bl;
    }

    public void setCanFloat(boolean bl) {
        this.canFloat = bl;
    }

    public boolean canPassThroughDoors() {
        return this.canPassThroughDoors;
    }

    public boolean canOpenDoors() {
        return this.canOpenDoors;
    }

    public boolean canFloat() {
        return this.canFloat;
    }
}

