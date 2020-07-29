package net.minecraft;

import net.minecraft.block.Blocks;
import net.minecraft.entity.ai.goal.MoveToTargetPosGoal;
import net.minecraft.entity.ai.pathing.NavigationType;
import net.minecraft.entity.passive.StriderEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

class class_4985$class_5494 extends MoveToTargetPosGoal {
    private final StriderEntity field_26632;

    private class_4985$class_5494(StriderEntity striderEntity, double d) {
        super(striderEntity, d, 8, 2);
        this.field_26632 = striderEntity;
    }

    @Override
    public BlockPos method_30953() {
        return this.targetPos;
    }

    @Override
    public boolean shouldContinue() {
        return !this.field_26632.isInLava() && this.isTargetPos(this.field_26632.world, this.targetPos);
    }

    @Override
    public boolean canStart() {
        return !this.field_26632.isInLava() && super.canStart();
    }

    @Override
    public boolean shouldResetPath() {
        return this.tryingTime % 20 == 0;
    }

    @Override
    protected boolean isTargetPos(WorldView world, BlockPos pos) {
        return world.getBlockState(pos).isOf(Blocks.LAVA) && world.getBlockState(pos.up()).canPathfindThrough(world, pos, NavigationType.LAND);
    }
}

