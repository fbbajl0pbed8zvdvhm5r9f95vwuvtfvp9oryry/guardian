package net.minecraft.item;

import javax.annotation.Nullable;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class SignItem extends WheatSeedsItem {
    public SignItem(Item.Properties properties) {
        super(Blocks.STANDING_SIGN, Blocks.WALL_SIGN, properties);
    }

    @Override
    protected boolean setBlockNbt(BlockPos blockPos, World world, @Nullable PlayerEntity playerEntity, ItemStack itemStack, BlockState blockState) {
        boolean bl = super.setBlockNbt(blockPos, world, playerEntity, itemStack, blockState);
        if (!world.isClient && !bl && playerEntity != null) {
            playerEntity.openSignEditor((SignBlockEntity)world.getBlockEntity(blockPos));
        }

        return bl;
    }
}

