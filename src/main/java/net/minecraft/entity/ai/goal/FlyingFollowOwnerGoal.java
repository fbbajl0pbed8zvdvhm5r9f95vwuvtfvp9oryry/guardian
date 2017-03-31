package net.minecraft.entity.ai.goal;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.mob.passive.animal.tameable.TameableEntity;
import net.minecraft.util.math.BlockPos;

public class FlyingFollowOwnerGoal extends FollowOwnerGoal {
    public FlyingFollowOwnerGoal(TameableEntity tameableEntity, double d, float f, float g) {
        super(tameableEntity, d, f, g);
    }

    @Override
    protected boolean canTeleportTo(int i, int j, int k, int l, int m) {
        BlockState blockState = this.world.getBlockState(new BlockPos(i + l, k - 1, j + m));
        return (blockState.isFullBlock() || blockState.getMaterial() == Material.LEAVES)
            && this.canTeleportTo(new BlockPos(i + l, k, j + m))
            && this.canTeleportTo(new BlockPos(i + l, k + 1, j + m));
    }
}

