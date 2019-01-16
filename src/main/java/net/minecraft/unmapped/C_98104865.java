package net.minecraft.unmapped;

import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.BlockItem;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class C_98104865 extends BlockItem {
    public C_98104865(Block block, Item.Properties properties) {
        super(block, properties);
    }

    @Nullable
    @Override
    public BlockPlaceContext m_57179932(BlockPlaceContext blockPlaceContext) {
        BlockPos blockPos = blockPlaceContext.getPos();
        World world = blockPlaceContext.getWorld();
        BlockState blockState = world.getBlockState(blockPos);
        Block block = this.getBlock();
        if (blockState.getBlock() != block) {
            return blockPlaceContext;
        }

        Direction direction;
        if (blockPlaceContext.isSneaking()) {
            direction = blockPlaceContext.m_56223526() ? blockPlaceContext.getFace().getOpposite() : blockPlaceContext.getFace();
        } else {
            direction = blockPlaceContext.getFace() == Direction.UP ? blockPlaceContext.getFacing() : Direction.UP;
        }

        int i = 0;
        BlockPos.Mutable mutable = new BlockPos.Mutable(blockPos).move(direction);

        while (i < 7 && World.contains(mutable)) {
            blockState = world.getBlockState(mutable);
            if (blockState.getBlock() != this.getBlock()) {
                if (blockState.canBeReplaced(blockPlaceContext)) {
                    return BlockPlaceContext.m_93300922(blockPlaceContext, mutable, direction);
                }

                return BlockPlaceContext.m_93300922(
                    blockPlaceContext, blockPlaceContext.getPos().offset(blockPlaceContext.getFace()), blockPlaceContext.getFace()
                );
            }

            mutable.move(direction);
            if (direction.getAxis().isHorizontal()) {
                i++;
            }
        }

        return null;
    }
}

