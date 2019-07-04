package net.minecraft.entity.ai.pathing;

import javax.annotation.Nullable;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.tag.FluidTags;
import net.minecraft.unmapped.C_18014577;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;

public class SwimNodeEvaluator extends NodeEvaluator {
    private final boolean f_80114906;

    public SwimNodeEvaluator(boolean bl) {
        this.f_80114906 = bl;
    }

    @Override
    public PathNode getStart() {
        return super.getNode(
            MathHelper.floor(this.mob.getShape().minX), MathHelper.floor(this.mob.getShape().minY + 0.5), MathHelper.floor(this.mob.getShape().minZ)
        );
    }

    @Override
    public C_18014577 getTarget(double d, double e, double f) {
        return new C_18014577(
            super.getNode(MathHelper.floor(d - this.mob.m_64705399() / 2.0F), MathHelper.floor(e + 0.5), MathHelper.floor(f - this.mob.m_64705399() / 2.0F))
        );
    }

    @Override
    public int getNeighbors(PathNode[] pathNodes, PathNode pathNode) {
        int i = 0;

        for (Direction direction : Direction.values()) {
            PathNode pathNode2 = this.getValidNode(
                pathNode.x + direction.getOffsetX(), pathNode.y + direction.getOffsetY(), pathNode.z + direction.getOffsetZ()
            );
            if (pathNode2 != null && !pathNode2.visited) {
                pathNodes[i++] = pathNode2;
            }
        }

        return i;
    }

    @Override
    public PathBlockingType getBlockingType(BlockView blockView, int i, int j, int k, MobEntity mobEntity, int l, int m, int n, boolean bl, boolean bl2) {
        return this.getBlockingType(blockView, i, j, k);
    }

    @Override
    public PathBlockingType getBlockingType(BlockView blockView, int i, int j, int k) {
        BlockPos blockPos = new BlockPos(i, j, k);
        FluidState fluidState = blockView.getFluidState(blockPos);
        BlockState blockState = blockView.getBlockState(blockPos);
        if (fluidState.isEmpty() && blockState.canWalkThrough(blockView, blockPos.down(), EntityNavigationType.WATER) && blockState.isAir()) {
            return PathBlockingType.BREACH;
        } else {
            return fluidState.is(FluidTags.WATER) && blockState.canWalkThrough(blockView, blockPos, EntityNavigationType.WATER)
                ? PathBlockingType.WATER
                : PathBlockingType.BLOCKED;
        }
    }

    @Nullable
    private PathNode getValidNode(int i, int j, int k) {
        PathBlockingType pathBlockingType = this.getBlockingType(i, j, k);
        return (!this.f_80114906 || pathBlockingType != PathBlockingType.BREACH) && pathBlockingType != PathBlockingType.WATER ? null : this.getNode(i, j, k);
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
            pathNode.f_34525936 = Math.max(pathNode.f_34525936, f);
            if (this.world.getFluidState(new BlockPos(i, j, k)).isEmpty()) {
                pathNode.f_34525936 += 8.0F;
            }
        }

        return pathBlockingType == PathBlockingType.OPEN ? pathNode : pathNode;
    }

    private PathBlockingType getBlockingType(int i, int j, int k) {
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int l = i; l < i + this.entityWidth; l++) {
            for (int m = j; m < j + this.entityHeight; m++) {
                for (int n = k; n < k + this.entityDepth; n++) {
                    FluidState fluidState = this.world.getFluidState(mutable.set(l, m, n));
                    BlockState blockState = this.world.getBlockState(mutable.set(l, m, n));
                    if (fluidState.isEmpty() && blockState.canWalkThrough(this.world, mutable.down(), EntityNavigationType.WATER) && blockState.isAir()) {
                        return PathBlockingType.BREACH;
                    }

                    if (!fluidState.is(FluidTags.WATER)) {
                        return PathBlockingType.BLOCKED;
                    }
                }
            }
        }

        BlockState blockState2 = this.world.getBlockState(mutable);
        return blockState2.canWalkThrough(this.world, mutable, EntityNavigationType.WATER) ? PathBlockingType.WATER : PathBlockingType.BLOCKED;
    }
}

