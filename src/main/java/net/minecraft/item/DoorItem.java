package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.sound.BlockSounds;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class DoorItem extends Item {
    private Block block;

    public DoorItem(Block block) {
        this.block = block;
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
        if (direction != Direction.UP) {
            return InteractionResult.FAIL;
        }

        BlockState blockState = world.getBlockState(blockPos);
        Block block = blockState.getBlock();
        if (!block.canBeReplaced(world, blockPos)) {
            blockPos = blockPos.offset(direction);
        }

        if (playerEntity.canUseItemOn(blockPos, direction, itemStack) && this.block.canBePlaced(world, blockPos)) {
            place(world, blockPos, Direction.byRotation(playerEntity.yaw), this.block);
            BlockSounds blockSounds = this.block.getSounds();
            world.playSound(blockPos, blockSounds.getPlacing(), (blockSounds.getVolume() + 1.0F) / 2.0F, blockSounds.getPitch() * 0.8F);
            itemStack.size--;
            return InteractionResult.SUCCESS;
        } else {
            return InteractionResult.FAIL;
        }
    }

    public static void place(World world, BlockPos blockPos, Direction direction, Block block) {
        BlockPos blockPos2 = blockPos.offset(direction.clockwiseY());
        BlockPos blockPos3 = blockPos.offset(direction.counterClockwiseY());
        int i = (world.getBlockState(blockPos3).isSolid() ? 1 : 0) + (world.getBlockState(blockPos3.up()).isSolid() ? 1 : 0);
        int j = (world.getBlockState(blockPos2).isSolid() ? 1 : 0) + (world.getBlockState(blockPos2.up()).isSolid() ? 1 : 0);
        boolean bl = world.getBlockState(blockPos3).getBlock() == block || world.getBlockState(blockPos3.up()).getBlock() == block;
        boolean bl2 = world.getBlockState(blockPos2).getBlock() == block || world.getBlockState(blockPos2.up()).getBlock() == block;
        boolean bl3 = false;
        if (bl && !bl2 || j > i) {
            bl3 = true;
        }

        BlockPos blockPos4 = blockPos.up();
        BlockState blockState = block.defaultState().set(DoorBlock.FACING, direction).set(DoorBlock.HINGE, bl3 ? DoorBlock.Hinge.RIGHT : DoorBlock.Hinge.LEFT);
        world.setBlockState(blockPos, blockState.set(DoorBlock.HALF, DoorBlock.Half.LOWER), 2);
        world.setBlockState(blockPos4, blockState.set(DoorBlock.HALF, DoorBlock.Half.UPPER), 2);
        world.updateNeighbors(blockPos, block);
        world.updateNeighbors(blockPos4, block);
    }
}

