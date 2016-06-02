package net.minecraft.entity.ai.goal;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class EscapeDangerGoal extends Goal {
    private final PathFinderMobEntity entity;
    protected double speed;
    private double targetX;
    private double targetY;
    private double targetZ;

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

        if (!this.entity.isOnFire()) {
            Vec3d vec3d = TargetFinder.getTarget(this.entity, 5, 4);
            if (vec3d == null) {
                return false;
            }

            this.targetX = vec3d.x;
            this.targetY = vec3d.y;
            this.targetZ = vec3d.z;
            return true;
        } else {
            BlockPos blockPos = this.locateNearestWater(this.entity.world, this.entity, 5, 4);
            if (blockPos == null) {
                return false;
            }

            this.targetX = blockPos.getX();
            this.targetY = blockPos.getY();
            this.targetZ = blockPos.getZ();
            return true;
        }
    }

    @Override
    public void start() {
        this.entity.getNavigation().moveTo(this.targetX, this.targetY, this.targetZ, this.speed);
    }

    @Override
    public boolean shouldContinue() {
        return !this.entity.getNavigation().isDone();
    }

    private BlockPos locateNearestWater(World world, Entity entity, int i, int j) {
        BlockPos blockPos = new BlockPos(entity);
        BlockPos.Mutable mutable = new BlockPos.Mutable();
        int k = blockPos.getX();
        int l = blockPos.getY();
        int m = blockPos.getZ();
        float f = i * i * j * 2;
        BlockPos blockPos2 = null;

        for (int n = k - i; n <= k + i; n++) {
            for (int o = l - j; o <= l + j; o++) {
                for (int p = m - i; p <= m + i; p++) {
                    mutable.set(n, o, p);
                    BlockState blockState = world.getBlockState(mutable);
                    Block block = blockState.getBlock();
                    if (block == Blocks.WATER || block == Blocks.FLOWING_WATER) {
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

