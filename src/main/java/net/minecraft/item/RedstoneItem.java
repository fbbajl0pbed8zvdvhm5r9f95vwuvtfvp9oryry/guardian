package net.minecraft.item;

import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.Blocks;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;

public class RedstoneItem extends Item {
    public RedstoneItem() {
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public InteractionResult useOn(
        PlayerEntity playerEntity, World world, BlockPos blockPos, InteractionHand interactionHand, Direction direction, float f, float g, float h
    ) {
        boolean bl = world.getBlockState(blockPos).getBlock().canBeReplaced(world, blockPos);
        BlockPos blockPos2 = bl ? blockPos : blockPos.offset(direction);
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (playerEntity.canUseItemOn(blockPos2, direction, itemStack)
            && world.canPlace(world.getBlockState(blockPos2).getBlock(), blockPos2, false, direction, null)
            && Blocks.REDSTONE_WIRE.canBePlaced(world, blockPos2)) {
            world.setBlockState(blockPos2, Blocks.REDSTONE_WIRE.defaultState());
            if (playerEntity instanceof ServerPlayerEntity) {
                CriterionTriggers.PLACED_BLOCK.run((ServerPlayerEntity)playerEntity, blockPos2, itemStack);
            }

            itemStack.decrease(1);
            return InteractionResult.SUCCESS;
        } else {
            return InteractionResult.FAIL;
        }
    }
}

