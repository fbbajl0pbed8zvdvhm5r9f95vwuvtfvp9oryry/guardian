package net.minecraft.item;

import net.minecraft.block.Blocks;
import net.minecraft.block.StandingSignBlock;
import net.minecraft.block.WallSignBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.entity.living.player.PlayerEntity;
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
        if (direction == Direction.DOWN) {
            return InteractionResult.CANT_USE;
        }

        if (!world.getBlockState(blockPos).getBlock().getMaterial().isSolid()) {
            return InteractionResult.CANT_USE;
        }

        blockPos = blockPos.offset(direction);
        if (!playerEntity.canUseItemOn(blockPos, direction, itemStack)) {
            return InteractionResult.CANT_USE;
        }

        if (!Blocks.STANDING_SIGN.canBePlaced(world, blockPos)) {
            return InteractionResult.CANT_USE;
        }

        if (world.isClient) {
            return InteractionResult.SUCCESS;
        }

        if (direction == Direction.UP) {
            int i = MathHelper.floor((playerEntity.yaw + 180.0F) * 16.0F / 360.0F + 0.5) & 15;
            world.setBlockState(blockPos, Blocks.STANDING_SIGN.defaultState().set(StandingSignBlock.ROTATION, i), 3);
        } else {
            world.setBlockState(blockPos, Blocks.WALL_SIGN.defaultState().set(WallSignBlock.FACING, direction), 3);
        }

        itemStack.size--;
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof SignBlockEntity && !BlockItem.setBlockNbt(world, playerEntity, blockPos, itemStack)) {
            playerEntity.openSignEditor((SignBlockEntity)blockEntity);
        }

        return InteractionResult.SUCCESS;
    }
}

