package net.minecraft.item;

import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.Block;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class WheatSeedsItem extends Item {
    private final Block plantBlock;
    private final Block soilBlock;

    public WheatSeedsItem(Block block, Block block2) {
        this.plantBlock = block;
        this.soilBlock = block2;
        this.setCreativeModeTab(CreativeModeTab.MATERIALS);
    }

    @Override
    public InteractionResult useOn(
        PlayerEntity playerEntity, World world, BlockPos blockPos, InteractionHand interactionHand, Direction direction, float f, float g, float h
    ) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (direction == Direction.UP
            && playerEntity.canUseItemOn(blockPos.offset(direction), direction, itemStack)
            && world.getBlockState(blockPos).getBlock() == this.soilBlock
            && world.isAir(blockPos.up())) {
            world.setBlockState(blockPos.up(), this.plantBlock.defaultState());
            if (playerEntity instanceof ServerPlayerEntity) {
                CriterionTriggers.PLACED_BLOCK.run((ServerPlayerEntity)playerEntity, blockPos.up(), itemStack);
            }

            itemStack.decrease(1);
            return InteractionResult.SUCCESS;
        } else {
            return InteractionResult.FAIL;
        }
    }
}

