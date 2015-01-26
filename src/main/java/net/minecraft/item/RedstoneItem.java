package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class RedstoneItem extends Item {
    public RedstoneItem() {
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public boolean useOn(ItemStack itemStack, PlayerEntity playerEntity, World world, BlockPos blockPos, Direction direction, float f, float g, float h) {
        boolean bl = world.getBlockState(blockPos).getBlock().canBeReplaced(world, blockPos);
        BlockPos blockPos2 = bl ? blockPos : blockPos.offset(direction);
        if (!playerEntity.canUseItemOn(blockPos2, direction, itemStack)) {
            return false;
        } else {
            Block block = world.getBlockState(blockPos2).getBlock();
            if (!world.canPlace(block, blockPos2, false, direction, null, itemStack)) {
                return false;
            } else if (Blocks.REDSTONE_WIRE.canBePlaced(world, blockPos2)) {
                itemStack.size--;
                world.setBlockState(blockPos2, Blocks.REDSTONE_WIRE.defaultState());
                return true;
            } else {
                return false;
            }
        }
    }
}

