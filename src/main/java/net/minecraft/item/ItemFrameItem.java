package net.minecraft.item;

import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class ItemFrameItem extends DecorationItem {
    public ItemFrameItem() {
        super(ItemFrameEntity.class);
    }

    @Override
    protected boolean canPlace(PlayerEntity playerEntity, Direction direction, ItemStack itemStack, BlockPos blockPos) {
        return !World.isOutsideWorldHeight(blockPos) && playerEntity.canUseItemOn(blockPos, direction, itemStack);
    }
}

