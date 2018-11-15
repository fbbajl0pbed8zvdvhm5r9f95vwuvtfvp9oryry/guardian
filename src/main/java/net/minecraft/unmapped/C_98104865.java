package net.minecraft.unmapped;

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

    @Override
    public BlockPlaceContext m_57179932(BlockPlaceContext blockPlaceContext) {
        BlockPos blockPos = blockPlaceContext.getPos();
        World world = blockPlaceContext.getWorld();
        BlockState blockState = world.getBlockState(blockPos);
        if (blockState.getBlock() == this.getBlock() && blockPlaceContext.getFace().getAxis() == Direction.Axis.Y) {
            BlockPos.Mutable mutable = new BlockPos.Mutable(blockPos).move(Direction.UP);

            while (blockState.getBlock() == this.getBlock() && !World.isOutsideWorldHeight(mutable)) {
                blockState = world.getBlockState(mutable);
                if (blockState.isAir()) {
                    return BlockPlaceContext.m_93300922(blockPlaceContext, mutable, Direction.UP);
                }

                mutable.move(Direction.UP);
            }
        }

        return blockPlaceContext;
    }
}

