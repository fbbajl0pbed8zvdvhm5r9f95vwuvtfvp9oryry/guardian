package net.minecraft.item;

import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;

public class ShulkerBoxItem extends BlockItem {
    public ShulkerBoxItem(Block block, Item.Properties properties) {
        super(block, properties);
    }

    @Nullable
    @Override
    protected BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        PlayerEntity playerEntity = blockPlaceContext.getPlayer();
        return playerEntity != null && !playerEntity.canUseMasterBlocks() ? null : super.getPlacementState(blockPlaceContext);
    }
}

