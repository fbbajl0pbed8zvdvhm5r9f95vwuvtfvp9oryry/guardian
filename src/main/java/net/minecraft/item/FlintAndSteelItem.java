package net.minecraft.item;

import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class FlintAndSteelItem extends Item {
    public FlintAndSteelItem() {
        this.maxStackSize = 1;
        this.setMaxDamage(64);
        this.setCreativeModeTab(CreativeModeTab.TOOLS);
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
        blockPos = blockPos.offset(direction);
        if (!playerEntity.canUseItemOn(blockPos, direction, itemStack)) {
            return InteractionResult.CANT_USE;
        }

        if (world.getBlockState(blockPos).getBlock().getMaterial() == Material.AIR) {
            world.playSound(blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5, "fire.ignite", 1.0F, random.nextFloat() * 0.4F + 0.8F);
            world.setBlockState(blockPos, Blocks.FIRE.defaultState());
        }

        itemStack.takeDamageAndBreak(1, playerEntity);
        return InteractionResult.SUCCESS;
    }
}

