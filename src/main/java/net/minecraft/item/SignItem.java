package net.minecraft.item;

import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.Blocks;
import net.minecraft.block.StandingSignBlock;
import net.minecraft.block.WallSignBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class SignItem extends Item {
    public SignItem() {
        this.maxStackSize = 16;
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public InteractionResult useOn(
        PlayerEntity playerEntity, World world, BlockPos blockPos, InteractionHand interactionHand, Direction direction, float f, float g, float h
    ) {
        BlockState blockState = world.getBlockState(blockPos);
        boolean bl = blockState.getBlock().canBeReplaced(world, blockPos);
        if (direction != Direction.DOWN && (blockState.getMaterial().isSolid() || bl) && (!bl || direction == Direction.UP)) {
            blockPos = blockPos.offset(direction);
            ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
            if (!playerEntity.canUseItemOn(blockPos, direction, itemStack) || !Blocks.STANDING_SIGN.canBePlaced(world, blockPos)) {
                return InteractionResult.FAIL;
            }

            if (world.isClient) {
                return InteractionResult.SUCCESS;
            }

            blockPos = bl ? blockPos.down() : blockPos;
            if (direction == Direction.UP) {
                int i = MathHelper.floor((playerEntity.yaw + 180.0F) * 16.0F / 360.0F + 0.5) & 15;
                world.setBlockState(blockPos, Blocks.STANDING_SIGN.defaultState().set(StandingSignBlock.ROTATION, i), 11);
            } else {
                world.setBlockState(blockPos, Blocks.WALL_SIGN.defaultState().set(WallSignBlock.FACING, direction), 11);
            }

            BlockEntity blockEntity = world.getBlockEntity(blockPos);
            if (blockEntity instanceof SignBlockEntity && !BlockItem.setBlockNbt(world, playerEntity, blockPos, itemStack)) {
                playerEntity.openSignEditor((SignBlockEntity)blockEntity);
            }

            if (playerEntity instanceof ServerPlayerEntity) {
                CriterionTriggers.PLACED_BLOCK.run((ServerPlayerEntity)playerEntity, blockPos, itemStack);
            }

            itemStack.decrease(1);
            return InteractionResult.SUCCESS;
        } else {
            return InteractionResult.FAIL;
        }
    }
}

