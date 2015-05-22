package net.minecraft.item;

import net.minecraft.block.Blocks;
import net.minecraft.block.StandingSignBlock;
import net.minecraft.block.WallSignBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class SignItem extends Item {
    public SignItem() {
        this.maxStackSize = 16;
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public boolean useOn(ItemStack itemStack, PlayerEntity playerEntity, World world, BlockPos blockPos, Direction direction, float f, float g, float h) {
        if (direction == Direction.DOWN) {
            return false;
        }

        if (!world.getBlockState(blockPos).getBlock().getMaterial().isSolid()) {
            return false;
        }

        blockPos = blockPos.offset(direction);
        if (!playerEntity.canUseItemOn(blockPos, direction, itemStack)) {
            return false;
        }

        if (!Blocks.STANDING_SIGN.canBePlaced(world, blockPos)) {
            return false;
        }

        if (world.isClient) {
            return true;
        }

        if (direction == Direction.UP) {
            int i = MathHelper.floor((playerEntity.yaw + 180.0F) * 16.0F / 360.0F + 0.5) & 15;
            world.setBlockState(blockPos, Blocks.STANDING_SIGN.defaultState().set(StandingSignBlock.ROTATION, i), 3);
        } else {
            world.setBlockState(blockPos, Blocks.WALL_SIGN.defaultState().set(WallSignBlock.FACING, direction), 3);
        }

        itemStack.size--;
        BlockEntity blockEntity = world.getBlockEntity(blockPos);
        if (blockEntity instanceof SignBlockEntity && !BlockItem.setBlockNbt(world, blockPos, itemStack)) {
            playerEntity.openSignEditor((SignBlockEntity)blockEntity);
        }

        return true;
    }

    public void m_96930865(ItemStack itemStack) {
        if (itemStack.getItem() == this) {
            NbtCompound nbtCompound = itemStack.getNbt();
            if (nbtCompound != null) {
                if (nbtCompound.contains("BlockEntityTag", 10)) {
                    NbtCompound nbtCompound2 = nbtCompound.getCompound("BlockEntityTag");
                    SignBlockEntity.m_72689010(nbtCompound2);
                }
            }
        }
    }
}

