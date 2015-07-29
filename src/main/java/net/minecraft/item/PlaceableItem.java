package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.SnowLayerBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class PlaceableItem extends Item {
    private Block block;

    public PlaceableItem(Block block) {
        this.block = block;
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
        BlockState blockState = world.getBlockState(blockPos);
        Block block = blockState.getBlock();
        if (block == Blocks.SNOW_LAYER && blockState.get(SnowLayerBlock.LAYERS) < 1) {
            direction = Direction.UP;
        } else if (!block.canBeReplaced(world, blockPos)) {
            blockPos = blockPos.offset(direction);
        }

        if (!playerEntity.canUseItemOn(blockPos, direction, itemStack)) {
            return InteractionResult.CANT_USE;
        }

        if (itemStack.size == 0) {
            return InteractionResult.CANT_USE;
        }

        if (world.canPlace(this.block, blockPos, false, direction, null, itemStack)) {
            BlockState blockState2 = this.block.getPlacementState(world, blockPos, direction, f, g, h, 0, playerEntity);
            if (world.setBlockState(blockPos, blockState2, 3)) {
                blockState2 = world.getBlockState(blockPos);
                if (blockState2.getBlock() == this.block) {
                    BlockItem.setBlockNbt(world, playerEntity, blockPos, itemStack);
                    blockState2.getBlock().onPlaced(world, blockPos, blockState2, playerEntity, itemStack);
                }

                world.playSound(
                    blockPos.getX() + 0.5F,
                    blockPos.getY() + 0.5F,
                    blockPos.getZ() + 0.5F,
                    this.block.sounds.getPlacing(),
                    (this.block.sounds.getVolume() + 1.0F) / 2.0F,
                    this.block.sounds.getPitch() * 0.8F
                );
                itemStack.size--;
                return InteractionResult.SUCCESS;
            }
        }

        return InteractionResult.CANT_USE;
    }
}

