package net.minecraft.entity.ai.goal;

import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.fluid.Fluids;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;

public class TryFindWaterGoal extends Goal {
    private final PathFinderMobEntity mob;

    public TryFindWaterGoal(PathFinderMobEntity pathFinderMobEntity) {
        this.mob = pathFinderMobEntity;
    }

    @Override
    public boolean canStart() {
        return this.mob.onGround && this.mob.world.getFluidState(new BlockPos(this.mob)).getFluid() != Fluids.EMPTY;
    }

    @Override
    public void start() {
        BlockPos blockPos = null;

        for (BlockPos blockPos2 : BlockPos.Mutable.iterateRegionMutable(
            MathHelper.floor(this.mob.x - 2.0),
            MathHelper.floor(this.mob.y - 2.0),
            MathHelper.floor(this.mob.z - 2.0),
            MathHelper.floor(this.mob.x + 2.0),
            MathHelper.floor(this.mob.y),
            MathHelper.floor(this.mob.z + 2.0)
        )) {
            if (this.mob.world.getFluidState(blockPos2).getFluid() == Fluids.EMPTY) {
                blockPos = blockPos2;
                break;
            }
        }

        if (blockPos != null) {
            this.mob.getMovementControl().update(blockPos.getX(), blockPos.getY(), blockPos.getZ(), 1.0);
        }
    }
}

