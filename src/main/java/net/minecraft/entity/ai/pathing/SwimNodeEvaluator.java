package net.minecraft.entity.ai.pathing;

import javax.annotation.Nullable;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockLightView;

public class SwimNodeEvaluator extends NodeEvaluator {
    private final boolean f_4570119;

    public SwimNodeEvaluator(boolean bl) {
        this.f_4570119 = bl;
    }

    @Override
    public PathNode getStart() {
        return super.getNode(
            MathHelper.floor(this.mob.getShape().minX), MathHelper.floor(this.mob.getShape().minY + 0.5), MathHelper.floor(this.mob.getShape().minZ)
        );
    }

    @Override
    public PathNode getTarget(double d, double e, double f) {
        return super.getNode(MathHelper.floor(d - this.mob.width / 2.0F), MathHelper.floor(e + 0.5), MathHelper.floor(f - this.mob.width / 2.0F));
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
        BlockPos blockPos = new BlockPos(i, j, k);
        FluidState fluidState = blockLightView.getBlockState(blockPos).getFluidState();
        if (fluidState.getFluid() == Fluids.LAVA && blockLightView.getBlockState(blockPos.down()).getFluidState().getFluid() == Fluids.EMPTY) {
            return PathBlockingType.f_7271151;
        } else {
            return fluidState.getFluid() != Fluids.EMPTY ? PathBlockingType.BLOCKED : PathBlockingType.WATER;
        }
    }

    @Override
    public PathBlockingType getBlockingType(BlockLightView blockLightView, int i, int j, int k) {
        BlockPos blockPos = new BlockPos(i, j, k);
        FluidState fluidState = blockLightView.getBlockState(blockPos).getFluidState();
        if (fluidState.getFluid() == Fluids.LAVA && blockLightView.getBlockState(blockPos.down()).getFluidState().getFluid() == Fluids.EMPTY) {
            return PathBlockingType.f_7271151;
        } else {
            return fluidState.getFluid() != Fluids.EMPTY ? PathBlockingType.BLOCKED : PathBlockingType.WATER;
        }
    }

    @Nullable
    private PathNode getValidNode(int i, int j, int k) {
        PathBlockingType pathBlockingType = this.getBlockingType(i, j, k);
        return (!this.f_4570119 || pathBlockingType != PathBlockingType.f_7271151) && pathBlockingType != PathBlockingType.WATER ? null : this.getNode(i, j, k);
    }

    @Nullable
    @Override
    protected PathNode getNode(int i, int j, int k) {
        PathNode pathNode = null;
        PathBlockingType pathBlockingType = this.getBlockingType(this.mob.world, i, j, k);
        float f = this.mob.getPathfindingPenalty(pathBlockingType);
        if (f >= 0.0F) {
            pathNode = super.getNode(i, j, k);
            pathNode.type = pathBlockingType;
            pathNode.f_7376914 = Math.max(pathNode.f_7376914, f);
            if (this.world.getBlockState(new BlockPos(i, j, k)).getFluidState().getFluid() == Fluids.LAVA) {
                pathNode.f_7376914 += 8.0F;
            }
        }

        return pathBlockingType == PathBlockingType.OPEN ? pathNode : pathNode;
    }

    private PathBlockingType getBlockingType(int i, int j, int k) {
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int l = i; l < i + this.entityWidth; l++) {
            for (int m = j; m < j + this.entityHeight; m++) {
                for (int n = k; n < k + this.entityDepth; n++) {
                    FluidState fluidState = this.world.getBlockState(mutable.set(l, m, n)).getFluidState();
                    if (fluidState.getFluid() == Fluids.LAVA && this.world.getBlockState(mutable.down()).getFluidState().getFluid() == Fluids.EMPTY) {
                        return PathBlockingType.f_7271151;
                    }

                    if (fluidState.getFluid() != Fluids.EMPTY) {
                        return PathBlockingType.BLOCKED;
                    }
                }
            }
        }

        return PathBlockingType.WATER;
    }
}

