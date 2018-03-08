package net.minecraft.entity.ai.pathing;

import javax.annotation.Nullable;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockLightView;

public class SwimNodeEvaluator extends NodeEvaluator {
    @Override
    public PathNode getStart() {
        return this.getNode(
            MathHelper.floor(this.mob.getShape().minX), MathHelper.floor(this.mob.getShape().minY + 0.5), MathHelper.floor(this.mob.getShape().minZ)
        );
    }

    @Override
    public PathNode getTarget(double d, double e, double f) {
        return this.getNode(MathHelper.floor(d - this.mob.width / 2.0F), MathHelper.floor(e + 0.5), MathHelper.floor(f - this.mob.width / 2.0F));
    }

    @Override
    public int getNeighbors(PathNode[] pathNodes, PathNode pathNode, PathNode pathNode2, float f) {
        int i = 0;

        for (Direction direction : Direction.values()) {
            PathNode pathNode3 = this.getValidNode(
                pathNode.x + direction.getOffsetX(), pathNode.y + direction.getOffsetY(), pathNode.z + direction.getOffsetZ()
            );
            if (pathNode3 != null && !pathNode3.visited && pathNode3.distanceTo(pathNode2) < f) {
                pathNodes[i++] = pathNode3;
            }
        }

        return i;
    }

    @Override
    public PathBlockingType getBlockingType(
        BlockLightView blockLightView, int i, int j, int k, MobEntity mobEntity, int l, int m, int n, boolean bl, boolean bl2
    ) {
        return PathBlockingType.WATER;
    }

    @Override
    public PathBlockingType getBlockingType(BlockLightView blockLightView, int i, int j, int k) {
        return PathBlockingType.WATER;
    }

    @Nullable
    private PathNode getValidNode(int i, int j, int k) {
        PathBlockingType pathBlockingType = this.getBlockingType(i, j, k);
        return pathBlockingType == PathBlockingType.WATER ? this.getNode(i, j, k) : null;
    }

    private PathBlockingType getBlockingType(int i, int j, int k) {
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int l = i; l < i + this.entityWidth; l++) {
            for (int m = j; m < j + this.entityHeight; m++) {
                for (int n = k; n < k + this.entityDepth; n++) {
                    BlockState blockState = this.world.getBlockState(mutable.set(l, m, n));
                    if (blockState.getFluidState().getFluid() != Fluids.EMPTY) {
                        return PathBlockingType.BLOCKED;
                    }
                }
            }
        }

        return PathBlockingType.WATER;
    }
}

