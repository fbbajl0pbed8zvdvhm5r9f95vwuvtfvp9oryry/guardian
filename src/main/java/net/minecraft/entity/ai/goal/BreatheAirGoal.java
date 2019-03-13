package net.minecraft.entity.ai.goal;

import java.util.EnumSet;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.ai.pathing.EntityNavigationType;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.WorldView;

public class BreatheAirGoal extends Goal {
    private final PathFinderMobEntity mob;

    public BreatheAirGoal(PathFinderMobEntity pathFinderMobEntity) {
        this.mob = pathFinderMobEntity;
        this.setControls(EnumSet.of(Goal.C_6614172.f_0740888, Goal.C_6614172.f_7007310));
    }

    @Override
    public boolean canStart() {
        return this.mob.getBreath() < 140;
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
        Iterable<BlockPos> iterable = BlockPos.iterateRegion(
            MathHelper.floor(this.mob.x - 1.0),
            MathHelper.floor(this.mob.y),
            MathHelper.floor(this.mob.z - 1.0),
            MathHelper.floor(this.mob.x + 1.0),
            MathHelper.floor(this.mob.y + 8.0),
            MathHelper.floor(this.mob.z + 1.0)
        );
        BlockPos blockPos = null;

        for (BlockPos blockPos2 : iterable) {
            if (this.givesAir(this.mob.world, blockPos2)) {
                blockPos = blockPos2;
                break;
            }
        }

        if (blockPos == null) {
            blockPos = new BlockPos(this.mob.x, this.mob.y + 8.0, this.mob.z);
        }

        this.mob.getNavigation().moveTo(blockPos.getX(), blockPos.getY() + 1, blockPos.getZ(), 1.0);
    }

    @Override
    public void tick() {
        this.findAir();
        this.mob.updateVelocity(0.02F, new Vec3d(this.mob.sidewaysSpeed, this.mob.verticalSpeed, this.mob.forwardSpeed));
        this.mob.move(MoverType.SELF, this.mob.m_9899189());
    }

    private boolean givesAir(WorldView worldView, BlockPos blockPos) {
        BlockState blockState = worldView.getBlockState(blockPos);
        return (worldView.getFluidState(blockPos).isEmpty() || blockState.getBlock() == Blocks.BUBBLE_COLUMN)
            && blockState.canWalkThrough(worldView, blockPos, EntityNavigationType.LAND);
    }
}

