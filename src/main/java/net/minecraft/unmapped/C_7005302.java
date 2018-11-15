package net.minecraft.unmapped;

import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.BlockItem;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class C_7005302 extends BlockItem {
    public C_7005302(Block block, Item.Properties properties) {
        super(block, properties);
    }

    @Override
    public BlockPlaceContext m_0016982(BlockPlaceContext blockPlaceContext) {
        BlockPos blockPos = blockPlaceContext.getPos();
        World world = blockPlaceContext.getWorld();
        BlockState blockState = world.getBlockState(blockPos);
        if (blockState.getBlock() == this.getBlock() && blockPlaceContext.getFace().getAxis() == Direction.Axis.Y) {
            BlockPos.Mutable mutable = new BlockPos.Mutable(blockPos).move(Direction.UP);

            while (blockState.getBlock() == this.getBlock() && !World.isOutsideWorldHeight(mutable)) {
                blockState = world.getBlockState(mutable);
                if (blockState.isAir()) {
                    return BlockPlaceContext.m_7193696(blockPlaceContext, mutable, Direction.UP);
                }

                mutable.move(Direction.UP);
            }
        }

        return blockPlaceContext;
    }
}

