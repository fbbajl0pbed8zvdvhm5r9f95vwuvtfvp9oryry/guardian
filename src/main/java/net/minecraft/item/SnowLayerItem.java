package net.minecraft.item;

import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.Block;
import net.minecraft.block.SnowLayerBlock;
import net.minecraft.block.sound.BlockSounds;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class SnowLayerItem extends BlockItem {
    public SnowLayerItem(Block block) {
        super(block);
        this.setMaxDamage(0);
    }

    @Override
    public InteractionResult useOn(
        PlayerEntity playerEntity, World world, BlockPos blockPos, InteractionHand interactionHand, Direction direction, float f, float g, float h
    ) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (!itemStack.isEmpty() && playerEntity.canUseItemOn(blockPos, direction, itemStack)) {
            BlockState blockState = world.getBlockState(blockPos);
            Block block = blockState.getBlock();
            BlockPos blockPos2 = blockPos;
            if ((direction != Direction.UP || block != this.block) && !block.canBeReplaced(world, blockPos)) {
                blockPos2 = blockPos.offset(direction);
                blockState = world.getBlockState(blockPos2);
                block = blockState.getBlock();
            }

            if (block == this.block) {
                int i = blockState.get(SnowLayerBlock.LAYERS);
                if (i < 8) {
                    BlockState blockState2 = blockState.set(SnowLayerBlock.LAYERS, i + 1);
                    Box box = blockState2.getCollisionShape(world, blockPos2);
                    if (box != Block.EMPTY_BLOCK_SHAPE && world.isUnobstructed(box.move(blockPos2)) && world.setBlockState(blockPos2, blockState2, 10)) {
                        BlockSounds blockSounds = this.block.getSounds();
                        world.playSound(
                            playerEntity,
                            blockPos2,
                            blockSounds.getPlacing(),
                            SoundCategory.BLOCKS,
                            (blockSounds.getVolume() + 1.0F) / 2.0F,
                            blockSounds.getPitch() * 0.8F
                        );
                        if (playerEntity instanceof ServerPlayerEntity) {
                            CriterionTriggers.PLACED_BLOCK.run((ServerPlayerEntity)playerEntity, blockPos, itemStack);
                        }

                        itemStack.decrease(1);
                        return InteractionResult.SUCCESS;
                    }
                }
            }

            return super.useOn(playerEntity, world, blockPos, interactionHand, direction, f, g, h);
        } else {
            return InteractionResult.FAIL;
        }
    }

    @Override
    public int getBlockMetadata(int i) {
        return i;
    }
}

