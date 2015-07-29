package net.minecraft.item;

import net.minecraft.block.Block;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class WheatSeedsItem extends Item {
    private Block plantBlock;
    private Block soilBlock;

    public WheatSeedsItem(Block block, Block block2) {
        this.plantBlock = block;
        this.soilBlock = block2;
        this.setCreativeModeTab(CreativeModeTab.MATERIALS);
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
        if (direction != Direction.UP) {
            return InteractionResult.CANT_USE;
        } else if (!playerEntity.canUseItemOn(blockPos.offset(direction), direction, itemStack)) {
            return InteractionResult.CANT_USE;
        } else if (world.getBlockState(blockPos).getBlock() == this.soilBlock && world.isAir(blockPos.up())) {
            world.setBlockState(blockPos.up(), this.plantBlock.defaultState());
            itemStack.size--;
            return InteractionResult.SUCCESS;
        } else {
            return InteractionResult.CANT_USE;
        }
    }
}

