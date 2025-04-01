package net.minecraft.world.item;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;

public class ShimmeringKeyItem extends Item {
    public ShimmeringKeyItem(Item.Properties properties) {
        super(properties);
    }

    @Override
    public boolean isFoil(ItemStack itemStack) {
        return true;
    }

    @Override
    public InteractionResult useOn(UseOnContext useOnContext) {
        Player player = useOnContext.getPlayer();
        Level level = useOnContext.getLevel();
        BlockPos blockPos = useOnContext.getClickedPos();
        BlockState blockState = level.getBlockState(blockPos);
        if (blockState.is(Blocks.SHIMMERING_DOOR)) {
            if (blockState.getValue(DoorBlock.OPEN)) {
                return InteractionResult.FAIL;
            }

            if (player instanceof ServerPlayer serverPlayer) {
                serverPlayer.openDoor(useOnContext.getItemInHand(), blockPos, blockState.getValue(DoorBlock.FACING), blockState.getValue(DoorBlock.HALF));
            }

            return InteractionResult.SUCCESS_SERVER;
        } else {
            return super.useOn(useOnContext);
        }
    }
}

