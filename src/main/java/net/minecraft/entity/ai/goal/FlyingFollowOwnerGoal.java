package net.minecraft.entity.ai.goal;

import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.mob.passive.animal.tameable.TameableEntity;
import net.minecraft.tag.BlockTags;
import net.minecraft.util.math.BlockPos;

public class FlyingFollowOwnerGoal extends FollowOwnerGoal {
    public FlyingFollowOwnerGoal(TameableEntity tameableEntity, double d, float f, float g) {
        super(tameableEntity, d, f, g);
    }

    @Override
    protected boolean canTeleportTo(BlockPos blockPos) {
        BlockState blockState = this.world.getBlockState(blockPos);
        return (blockState.isFullBlock(this.world, blockPos, this.pet) || blockState.is(BlockTags.LEAVES))
            && this.world.isAir(blockPos.up())
            && this.world.isAir(blockPos.up(2));
    }
}

