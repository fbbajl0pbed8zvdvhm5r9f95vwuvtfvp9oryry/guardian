package net.minecraft.item;

import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.unmapped.C_76113457;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.WorldView;

public class WheatSeedsItem extends BlockItem {
    protected final Block plantBlock;

    public WheatSeedsItem(Block block, Block block2, Item.Properties properties) {
        super(block, properties);
        this.plantBlock = block2;
    }

    @Nullable
    @Override
    protected BlockState getPlacementState(BlockPlaceContext blockPlaceContext) {
        BlockState blockState = this.plantBlock.getPlacementState(blockPlaceContext);
        BlockState blockState2 = null;
        WorldView worldView = blockPlaceContext.getWorld();
        BlockPos blockPos = blockPlaceContext.getPos();

        for (Direction direction : blockPlaceContext.getNearestLookingDirections()) {
            if (direction != Direction.UP) {
                BlockState blockState3 = direction == Direction.DOWN ? this.getBlock().getPlacementState(blockPlaceContext) : blockState;
                if (blockState3 != null && blockState3.canSurvive(worldView, blockPos)) {
                    blockState2 = blockState3;
                    break;
                }
            }
        }

        return blockState2 != null && worldView.canBuildIn(blockState2, blockPos, C_76113457.m_79502571()) ? blockState2 : null;
    }

    @Override
    public void register(Map<Block, Item> map, Item item) {
        super.register(map, item);
        map.put(this.plantBlock, item);
    }
}

