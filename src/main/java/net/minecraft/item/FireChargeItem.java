package net.minecraft.item;

import net.minecraft.block.Blocks;
import net.minecraft.block.CampfireBlock;
import net.minecraft.block.FireBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class FireChargeItem extends Item {
    public FireChargeItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(ItemUseContext itemUseContext) {
        World world = itemUseContext.getWorld();
        if (world.isClient) {
            return InteractionResult.SUCCESS;
        }

        BlockPos blockPos = itemUseContext.getPos();
        BlockState blockState = world.getBlockState(blockPos);
        if (blockState.getBlock() == Blocks.CAMPFIRE) {
            if (!blockState.get(CampfireBlock.LIT) && !blockState.get(CampfireBlock.WATERLOGGED)) {
                this.m_51938692(world, blockPos);
                world.setBlockState(blockPos, blockState.set(CampfireBlock.LIT, true));
            }
        } else {
            blockPos = blockPos.offset(itemUseContext.getFace());
            if (world.getBlockState(blockPos).isAir()) {
                this.m_51938692(world, blockPos);
                world.setBlockState(blockPos, ((FireBlock)Blocks.FIRE).getPlacementState(world, blockPos));
            }
        }

        itemUseContext.getItem().decrease(1);
        return InteractionResult.SUCCESS;
    }

    private void m_51938692(World world, BlockPos blockPos) {
        world.playSound(null, blockPos, SoundEvents.ITEM_FIRECHARGE_USE, SoundCategory.BLOCKS, 1.0F, (random.nextFloat() - random.nextFloat()) * 0.2F + 1.0F);
    }
}

