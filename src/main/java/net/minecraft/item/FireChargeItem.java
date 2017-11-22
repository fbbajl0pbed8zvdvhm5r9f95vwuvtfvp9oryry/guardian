package net.minecraft.item;

import net.minecraft.block.Blocks;
import net.minecraft.block.FireBlock;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class FireChargeItem extends Item {
    public FireChargeItem() {
        this.setCreativeModeTab(CreativeModeTab.MISC);
    }

    @Override
    public InteractionResult useOn(ItemUseContext itemUseContext) {
        World world = itemUseContext.getWorld();
        if (world.isClient) {
            return InteractionResult.SUCCESS;
        }

        BlockPos blockPos = itemUseContext.getPos().offset(itemUseContext.getFace());
        if (world.getBlockState(blockPos).isAir()) {
            world.playSound(
                null, blockPos, SoundEvents.ITEM_FIRECHARGE_USE, SoundCategory.BLOCKS, 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F
            );
            world.setBlockState(blockPos, ((FireBlock)Blocks.FIRE).getPlacementState(world, blockPos));
        }

        itemUseContext.getItem().decrease(1);
        return InteractionResult.SUCCESS;
    }
}

