package net.minecraft.entity.ai.goal;

import javax.annotation.Nullable;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;

public class EscapeDangerGoal extends Goal {
    protected final PathFinderMobEntity entity;
    protected double speed;
    protected double targetX;
    protected double targetY;
    protected double targetZ;

    public EscapeDangerGoal(PathFinderMobEntity pathFinderMobEntity, double d) {
        this.entity = pathFinderMobEntity;
        this.speed = d;
        this.setControls(1);
    }

    @Override
    public boolean canStart() {
        if (this.entity.getAttacker() == null && !this.entity.isOnFire()) {
            return false;
        }

        if (this.entity.isOnFire()) {
            BlockPos blockPos = this.locateNearestWater(this.entity.world, this.entity, 5, 4);
            if (blockPos != null) {
                this.targetX = blockPos.getX();
                this.targetY = blockPos.getY();
                this.targetZ = blockPos.getZ();
                return true;
            }
        }

        return this.findTarget();
    }

    protected boolean findTarget() {
        Vec3d vec3d = TargetFinder.getTarget(this.entity, 5, 4);
        if (vec3d == null) {
            return false;
        }

        this.targetX = vec3d.x;
        this.targetY = vec3d.y;
        this.targetZ = vec3d.z;
        return true;
    }

    @Override
    public void start() {
        this.entity.getNavigation().moveTo(this.targetX, this.targetY, this.targetZ, this.speed);
    }

    @Override
    public boolean shouldContinue() {
        return !this.entity.getNavigation().isDone();
    }

    @Nullable
    protected BlockPos locateNearestWater(BlockView blockView, Entity entity, int i, int j) {
        BlockPos blockPos = new BlockPos(entity);
        int k = blockPos.getX();
        int l = blockPos.getY();
        int m = blockPos.getZ();
        float f = i * i * j * 2;
        BlockPos blockPos2 = null;
        BlockPos.Mutable mutable = new BlockPos.Mutable();

        for (int n = k - i; n <= k + i; n++) {
            for (int o = l - j; o <= l + j; o++) {
                for (int p = m - i; p <= m + i; p++) {
                    mutable.set(n, o, p);
                    BlockState blockState = blockView.getBlockState(mutable);
                    if (blockState.getFluidState().getFluid() == Fluids.EMPTY) {
                        float g = (n - k) * (n - k) + (o - l) * (o - l) + (p - m) * (p - m);
                        if (g < f) {
                            f = g;
                            blockPos2 = new BlockPos(mutable);
                        }
                    }
                }
            }
        }

        return blockPos2;
    }
}

