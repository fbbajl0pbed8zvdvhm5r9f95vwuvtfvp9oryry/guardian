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
    protected boolean canTeleportTo(int i, int j, int k, int l, int m) {
        BlockPos blockPos = new BlockPos(i + l, k - 1, j + m);
        BlockState blockState = this.world.getBlockState(blockPos);
        return (blockState.isFullBlock(this.world, blockPos) || blockState.is(BlockTags.LEAVES))
            && this.world.isAir(new BlockPos(i + l, k, j + m))
            && this.world.isAir(new BlockPos(i + l, k + 1, j + m));
    }
}

