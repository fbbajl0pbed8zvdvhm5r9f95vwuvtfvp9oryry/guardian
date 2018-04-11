package net.minecraft.entity.ai.goal;

import net.minecraft.block.Blocks;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.WorldAccess;

public class BreatheAirGoal extends Goal {
    private final PathFinderMobEntity mob;

    public BreatheAirGoal(PathFinderMobEntity pathFinderMobEntity) {
        this.mob = pathFinderMobEntity;
    }

    @Override
    public boolean canStart() {
        return this.mob.getBreath() < 100;
    }

    @Override
    public boolean shouldContinue() {
        return this.canStart();
    }

    @Override
    public boolean canStop() {
        return false;
    }

    @Override
    public void start() {
        this.findAir();
    }

    private void findAir() {
        Iterable<BlockPos.Mutable> iterable = BlockPos.Mutable.iterateRegionMutable(
            MathHelper.floor(this.mob.x - 2.0),
            MathHelper.floor(this.mob.y),
            MathHelper.floor(this.mob.z - 2.0),
            MathHelper.floor(this.mob.x + 2.0),
            MathHelper.floor(this.mob.y + 16.0),
            MathHelper.floor(this.mob.z + 2.0)
        );
        BlockPos blockPos = null;

        for (BlockPos blockPos2 : iterable) {
            if (this.givesAir(this.mob.world, blockPos2)) {
                blockPos = blockPos2;
                break;
            }
        }

        if (blockPos == null) {
            blockPos = new BlockPos(this.mob.x, this.mob.y + 16.0, this.mob.z);
        }

        this.mob.getNavigation().moveTo(blockPos.getX(), blockPos.getY() + 1, blockPos.getZ(), 1.0);
    }

    @Override
    public void tick() {
        if (this.mob.getNavigation().isDone() && !this.givesAir(this.mob.world, new BlockPos(this.mob))) {
            this.findAir();
        }

        this.mob.updateVelocity(this.mob.sidewaysSpeed, this.mob.verticalSpeed, this.mob.forwardSpeed, 0.02F);
        this.mob.move(MoverType.SELF, this.mob.velocityX, this.mob.velocityY, this.mob.velocityZ);
    }

    private boolean givesAir(WorldAccess worldAccess, BlockPos blockPos) {
        return worldAccess.getFluidState(blockPos).isEmpty() || worldAccess.getBlockState(blockPos).getBlock() == Blocks.BUBBLE_COLUMN;
    }
}

