package net.minecraft.item;

import net.minecraft.advancement.criterion.CriterionTriggers;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.WorldAccess;

public class CocoaBeansItem extends DyeItem {
    public CocoaBeansItem(DyeColor dyeColor, Item.Properties properties) {
        super(dyeColor, properties);
    }

    @Override
    public InteractionResult useOn(ItemUseContext itemUseContext) {
        BlockPlaceContext blockPlaceContext = new BlockPlaceContext(itemUseContext);
        if (blockPlaceContext.canPlace()) {
            WorldAccess worldAccess = itemUseContext.getWorld();
            BlockState blockState = Blocks.COCOA.getPlacementState(blockPlaceContext);
            BlockPos blockPos = blockPlaceContext.getPos();
            if (blockState != null && worldAccess.setBlockState(blockPos, blockState, 2)) {
                ItemStack itemStack = itemUseContext.getItem();
                PlayerEntity playerEntity = blockPlaceContext.getPlayer();
                if (playerEntity instanceof ServerPlayerEntity) {
                    CriterionTriggers.PLACED_BLOCK.run((ServerPlayerEntity)playerEntity, blockPos, itemStack);
                }

                itemStack.decrease(1);
                return InteractionResult.SUCCESS;
            }
        }

        return InteractionResult.FAIL;
    }
}

