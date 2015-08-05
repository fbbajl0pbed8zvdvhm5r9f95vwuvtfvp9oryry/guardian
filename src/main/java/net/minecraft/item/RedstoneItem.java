package net.minecraft.item;

import net.minecraft.block.Blocks;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class RedstoneItem extends Item {
    public RedstoneItem() {
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public InteractionResult useOn(
        ItemStack itemStack,
        PlayerEntity playerEntity,
        World world,
        BlockPos blockPos,
        InteractionHand interactionHand,
        Direction direction,
        float f,
        float g,
        float h
    ) {
        boolean bl = world.getBlockState(blockPos).getBlock().canBeReplaced(world, blockPos);
        BlockPos blockPos2 = bl ? blockPos : blockPos.offset(direction);
        if (playerEntity.canUseItemOn(blockPos2, direction, itemStack)
            && world.canPlace(world.getBlockState(blockPos2).getBlock(), blockPos2, false, direction, null, itemStack)
            && Blocks.REDSTONE_WIRE.canBePlaced(world, blockPos2)) {
            itemStack.size--;
            world.setBlockState(blockPos2, Blocks.REDSTONE_WIRE.defaultState());
            return InteractionResult.SUCCESS;
        } else {
            return InteractionResult.FAIL;
        }
    }
}

