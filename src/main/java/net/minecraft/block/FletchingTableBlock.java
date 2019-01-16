package net.minecraft.block;

import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockHitResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.World;

public class FletchingTableBlock extends CraftingTableBlock {
    protected FletchingTableBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public boolean use(
        BlockState blockState, World world, BlockPos blockPos, PlayerEntity playerEntity, InteractionHand interactionHand, BlockHitResult blockHitResult
    ) {
        return false;
    }
}

