package net.minecraft.item;

import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.SnowLayerBlock;
import net.minecraft.block.sound.BlockSounds;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class PlaceableItem extends Item {
    private final Block block;

    public PlaceableItem(Block block) {
        this.block = block;
    }

    @Override
    public InteractionResult useOn(
        PlayerEntity playerEntity, World world, BlockPos blockPos, InteractionHand interactionHand, Direction direction, float f, float g, float h
    ) {
        BlockState blockState = world.getBlockState(blockPos);
        Block block = blockState.getBlock();
        if (block == Blocks.SNOW_LAYER && blockState.get(SnowLayerBlock.LAYERS) < 1) {
            direction = Direction.UP;
        } else if (!block.canBeReplaced(world, blockPos)) {
            blockPos = blockPos.offset(direction);
        }

        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (!itemStack.isEmpty() && playerEntity.canUseItemOn(blockPos, direction, itemStack) && world.canPlace(this.block, blockPos, false, direction, null)) {
            BlockState blockState2 = this.block.getPlacementState(world, blockPos, direction, f, g, h, 0, playerEntity);
            if (!world.setBlockState(blockPos, blockState2, 11)) {
                return InteractionResult.FAIL;
            }

            blockState2 = world.getBlockState(blockPos);
            if (blockState2.getBlock() == this.block) {
                BlockItem.setBlockNbt(world, playerEntity, blockPos, itemStack);
                blockState2.getBlock().onPlaced(world, blockPos, blockState2, playerEntity, itemStack);
                if (playerEntity instanceof ServerPlayerEntity) {
                    CriterionTriggers.PLACED_BLOCK.run((ServerPlayerEntity)playerEntity, blockPos, itemStack);
                }
            }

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
}

