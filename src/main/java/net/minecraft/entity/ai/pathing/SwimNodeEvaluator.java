package net.minecraft.entity.ai.pathing;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldView;

public class SwimNodeEvaluator extends NodeEvaluator {
    @Override
    public void prepare(WorldView worldView, Entity entity) {
        super.prepare(worldView, entity);
    }

    @Override
    public void done() {
        super.done();
    }

    @Override
    public PathNode getStart(Entity entity) {
        return this.getNode(MathHelper.floor(entity.getShape().minX), MathHelper.floor(entity.getShape().minY + 0.5), MathHelper.floor(entity.getShape().minZ));
    }

    @Override
    public PathNode getTarget(Entity entity, double d, double e, double f) {
        return this.getNode(MathHelper.floor(d - entity.width / 2.0F), MathHelper.floor(e + 0.5), MathHelper.floor(f - entity.width / 2.0F));
    }

    @Override
    public int getNeighbors(PathNode[] pathNodes, Entity entity, PathNode pathNode, PathNode pathNode2, float f) {
        int i = 0;

        for (Direction direction : Direction.values()) {
            PathNode pathNode3 = this.getValidNode(
                entity, pathNode.x + direction.getOffsetX(), pathNode.y + direction.getOffsetY(), pathNode.z + direction.getOffsetZ()
            );
            if (pathNode3 != null && !pathNode3.visited && pathNode3.distanceTo(pathNode2) < f) {
                pathNodes[i++] = pathNode3;
            }
        }

        return i;
    }

    private PathNode getValidNode(Entity entity, int i, int j, int k) {
        int l = this.getBlockingType(entity, i, j, k);
        return l == -1 ? this.getNode(i, j, k) : null;
    }

    private int getBlockingType(Entity entity, int i, int j, int k) {
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int l = i; l < i + this.entityWidth; l++) {
            for (int m = j; m < j + this.entityHeight; m++) {
                for (int n = k; n < k + this.entityDepth; n++) {
                    Block block = this.world.getBlockState(mutable.set(l, m, n)).getBlock();
                    if (block.getMaterial() != Material.WATER) {
                        return 0;
                    }
                }
            }
        }

        return -1;
    }
}

