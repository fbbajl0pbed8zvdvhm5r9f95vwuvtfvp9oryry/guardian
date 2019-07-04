package net.minecraft.entity.ai.pathing;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.unmapped.C_18014577;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldView;

public abstract class NodeEvaluator {
    protected WorldView world;
    protected MobEntity mob;
    protected final Int2ObjectMap<PathNode> nodes = new Int2ObjectOpenHashMap<>();
    protected int entityWidth;
    protected int entityHeight;
    protected int entityDepth;
    protected boolean canPassThroughDoors;
    protected boolean canOpenDoors;
    protected boolean canFloat;

    public void prepare(WorldView worldView, MobEntity mobEntity) {
        this.world = worldView;
        this.mob = mobEntity;
        this.nodes.clear();
        this.entityWidth = MathHelper.floor(mobEntity.m_64705399() + 1.0F);
        this.entityHeight = MathHelper.floor(mobEntity.m_94915055() + 1.0F);
        this.entityDepth = MathHelper.floor(mobEntity.m_64705399() + 1.0F);
    }

    public void done() {
        this.world = null;
        this.mob = null;
    }

    protected PathNode getNode(int i, int j, int k) {
        return this.nodes.computeIfAbsent(PathNode.hash(i, j, k), l -> new PathNode(i, j, k));
    }

    public abstract PathNode getStart();

    public abstract C_18014577 getTarget(double d, double e, double f);

    public abstract int getNeighbors(PathNode[] pathNodes, PathNode pathNode);

    public abstract PathBlockingType getBlockingType(
        BlockView blockView, int i, int j, int k, MobEntity mobEntity, int l, int m, int n, boolean bl, boolean bl2
    );

    public abstract PathBlockingType getBlockingType(BlockView blockView, int i, int j, int k);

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

