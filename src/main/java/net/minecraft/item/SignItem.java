package net.minecraft.item;

import net.minecraft.block.Blocks;
import net.minecraft.block.StandingSignBlock;
import net.minecraft.block.WallSignBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class SignItem extends Item {
    public SignItem() {
        this.maxCount = 16;
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Override
    public boolean use(ItemStack itemStack, PlayerEntity player, World world, BlockPos pos, Direction direction, float facingX, float facingY, float facingZ) {
        if (direction == Direction.DOWN) {
            return false;
        }

        if (!world.getBlockState(pos).getBlock().getMaterial().isSolid()) {
            return false;
        }

        pos = pos.offset(direction);
        if (!player.canModify(pos, direction, itemStack)) {
            return false;
        }

        if (!Blocks.STANDING_SIGN.canBePlacedAtPos(world, pos)) {
            return false;
        }

        if (world.isClient) {
            return true;
        }

        if (direction == Direction.UP) {
            int i = MathHelper.floor((player.yaw + 180.0F) * 16.0F / 360.0F + 0.5) & 15;
            world.setBlockState(pos, Blocks.STANDING_SIGN.getDefaultState().with(StandingSignBlock.ROTATION, i), 3);
        } else {
            world.setBlockState(pos, Blocks.WALL_SIGN.getDefaultState().with(WallSignBlock.FACING, direction), 3);
        }

        itemStack.count--;
        BlockEntity blockEntity = world.getBlockEntity(pos);
        if (blockEntity instanceof SignBlockEntity && !BlockItem.method_11270(world, pos, itemStack)) {
            player.openEditSignScreen((SignBlockEntity)blockEntity);
        }

        return true;
    }

    public void method_21794(ItemStack itemStack) {
        if (itemStack.getItem() == this) {
            NbtCompound nbtCompound = itemStack.getNbt();
            if (nbtCompound != null) {
                if (nbtCompound.contains("BlockEntityTag", 10)) {
                    NbtCompound nbtCompound2 = nbtCompound.getCompound("BlockEntityTag");
                    SignBlockEntity.method_21795(nbtCompound2);
                }
            }
        }
    }
}

