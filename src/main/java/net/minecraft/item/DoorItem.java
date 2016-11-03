package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.sound.BlockSounds;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class DoorItem extends Item {
    private final Block block;

    public DoorItem(Block block) {
        this.block = block;
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public InteractionResult useOn(
        PlayerEntity playerEntity, World world, BlockPos blockPos, InteractionHand interactionHand, Direction direction, float f, float g, float h
    ) {
        if (direction != Direction.UP) {
            return InteractionResult.FAIL;
        }

        BlockState blockState = world.getBlockState(blockPos);
        Block block = blockState.getBlock();
        if (!block.canBeReplaced(world, blockPos)) {
            blockPos = blockPos.offset(direction);
        }

        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (playerEntity.canUseItemOn(blockPos, direction, itemStack) && this.block.canBePlaced(world, blockPos)) {
            Direction direction2 = Direction.byRotation(playerEntity.yaw);
            int i = direction2.getOffsetX();
            int j = direction2.getOffsetZ();
            boolean bl = i < 0 && h < 0.5F || i > 0 && h > 0.5F || j < 0 && f > 0.5F || j > 0 && f < 0.5F;
            place(world, blockPos, direction2, this.block, bl);
            BlockSounds blockSounds = this.block.getSounds();
            world.playSound(
                playerEntity, blockPos, blockSounds.getPlacing(), SoundCategory.BLOCKS, (blockSounds.getVolume() + 1.0F) / 2.0F, blockSounds.getPitch() * 0.8F
            );
            itemStack.decrease(1);
            return InteractionResult.SUCCESS;
        } else {
            return InteractionResult.FAIL;
        }
    }

    public static void place(World world, BlockPos blockPos, Direction direction, Block block, boolean bl) {
        BlockPos blockPos2 = blockPos.offset(direction.clockwiseY());
        BlockPos blockPos3 = blockPos.offset(direction.counterClockwiseY());
        int i = (world.getBlockState(blockPos3).isSolid() ? 1 : 0) + (world.getBlockState(blockPos3.up()).isSolid() ? 1 : 0);
        int j = (world.getBlockState(blockPos2).isSolid() ? 1 : 0) + (world.getBlockState(blockPos2.up()).isSolid() ? 1 : 0);
        boolean bl2 = world.getBlockState(blockPos3).getBlock() == block || world.getBlockState(blockPos3.up()).getBlock() == block;
        boolean bl3 = world.getBlockState(blockPos2).getBlock() == block || world.getBlockState(blockPos2.up()).getBlock() == block;
        if ((!bl2 || bl3) && j <= i) {
            if (bl3 && !bl2 || j < i) {
                bl = false;
            }
        } else {
            bl = true;
        }

        BlockPos blockPos4 = blockPos.up();
        boolean bl4 = world.hasNeighborSignal(blockPos) || world.hasNeighborSignal(blockPos4);
        BlockState blockState = block.defaultState()
            .set(DoorBlock.FACING, direction)
            .set(DoorBlock.HINGE, bl ? DoorBlock.Hinge.RIGHT : DoorBlock.Hinge.LEFT)
            .set(DoorBlock.POWERED, bl4)
            .set(DoorBlock.OPEN, bl4);
        world.setBlockState(blockPos, blockState.set(DoorBlock.HALF, DoorBlock.Half.LOWER), 2);
        world.setBlockState(blockPos4, blockState.set(DoorBlock.HALF, DoorBlock.Half.UPPER), 2);
        world.updateNeighbors(blockPos, block, false);
        world.updateNeighbors(blockPos4, block, false);
    }
}

