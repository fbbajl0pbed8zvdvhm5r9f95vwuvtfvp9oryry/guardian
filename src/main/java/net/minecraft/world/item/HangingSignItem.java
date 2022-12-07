package net.minecraft.world.item;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class HangingSignItem extends StandingAndWallBlockItem {
    public HangingSignItem(Block block, Block wallBlock, Item.Properties properties) {
        super(block, wallBlock, properties, Direction.UP);
    }

    @Override
    protected boolean canPlace(LevelReader level, BlockState state, BlockPos pos) {
        return state.getBlock() instanceof WallHangingSignBlock wallHangingSignBlock && !wallHangingSignBlock.canPlace(state, level, pos)
            ? false
            : super.canPlace(level, state, pos);
    }

    @Override
    protected boolean updateCustomBlockEntityTag(BlockPos pos, Level level, @Nullable Player player, ItemStack stack, BlockState state) {
        boolean bl = super.updateCustomBlockEntityTag(pos, level, player, stack, state);
        if (!level.isClientSide && !bl && player != null && level.getBlockEntity(pos) instanceof SignBlockEntity signBlockEntity) {
            player.openTextEdit(signBlockEntity);
        }

        return bl;
    }
}

