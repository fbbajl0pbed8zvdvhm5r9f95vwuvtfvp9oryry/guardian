package net.minecraft.entity.ai.pathing;

import net.minecraft.entity.Entity;
import net.minecraft.util.collection.IntObjectStorage;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;

public abstract class PathNodeMaker {
    protected BlockView blockView;
    protected IntObjectStorage pathNodeCache = new IntObjectStorage();
    protected int entityBlockXSize;
    protected int entityBlockYSize;
    protected int entityBlockZSize;

    public void init(BlockView var1, Entity var2) {
        this.blockView = var1;
        this.pathNodeCache.clear();
        this.entityBlockXSize = MathHelper.floor(var2.width + 1.0F);
        this.entityBlockYSize = MathHelper.floor(var2.height + 1.0F);
        this.entityBlockZSize = MathHelper.floor(var2.width + 1.0F);
    }

    public void clear() {
    }

    protected PathNode getNode(int var1, int var2, int var3) {
        int var4 = PathNode.hash(var1, var2, var3);
        PathNode var5 = (PathNode)this.pathNodeCache.get(var4);
        if (var5 == null) {
            var5 = new PathNode(var1, var2, var3);
            this.pathNodeCache.set(var4, var5);
        }

        return var5;
    }

    public abstract PathNode getStart(Entity entity);

    public abstract PathNode getNode(Entity entity, double x, double y, double z);

    public abstract int getSuccessors(PathNode[] nodes, Entity entity, PathNode currentNode, PathNode endNode, float maxDistance);
}

