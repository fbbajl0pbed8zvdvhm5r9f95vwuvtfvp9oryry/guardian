package net.minecraft.item;

import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class FireChargeItem extends Item {
    public FireChargeItem() {
        this.setCreativeModeTab(CreativeModeTab.MISC);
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
        if (world.isClient) {
            return InteractionResult.SUCCESS;
        }

        blockPos = blockPos.offset(direction);
        if (!playerEntity.canUseItemOn(blockPos, direction, itemStack)) {
            return InteractionResult.CANT_USE;
        }

        if (world.getBlockState(blockPos).getBlock().getMaterial() == Material.AIR) {
            world.playSound(
                blockPos.getX() + 0.5,
                blockPos.getY() + 0.5,
                blockPos.getZ() + 0.5,
                "item.fireCharge.use",
                1.0F,
                (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F
            );
            world.setBlockState(blockPos, Blocks.FIRE.defaultState());
        }

        if (!playerEntity.abilities.creativeMode) {
            itemStack.size--;
        }

        return InteractionResult.SUCCESS;
    }
}

