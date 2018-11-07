package net.minecraft.unmapped;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.BlockItem;
import net.minecraft.item.BlockPlaceContext;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.InteractionResult;

public class C_98104865 extends BlockItem {
    public C_98104865(Block block, Item.Properties properties) {
        super(block, properties);
    }

    @Override
    public InteractionResult place(BlockPlaceContext blockPlaceContext) {
        if (blockPlaceContext.getFace() == Direction.UP) {
            BlockState blockState = blockPlaceContext.getWorld().getBlockState(blockPlaceContext.getPos());
            if (blockState.getBlock() == Blocks.SCAFFOLDING) {
                try (BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.m_20579376(blockPlaceContext.getPos())) {
                    BlockState blockState2 = blockState;

                    while (blockState2.getBlock() == this.getBlock() && pooledMutable.getY() < blockPlaceContext.getWorld().getHeight()) {
                        blockState2 = blockPlaceContext.getWorld().getBlockState(pooledMutable);
                        if (blockState2.isAir()) {
                            return super.place(
                                new BlockPlaceContext(
                                    blockPlaceContext.getWorld(),
                                    blockPlaceContext.getPlayer(),
                                    blockPlaceContext.getItem(),
                                    pooledMutable.immutable(),
                                    blockPlaceContext.getFace(),
                                    blockPlaceContext.getFaceX(),
                                    blockPlaceContext.getFaceY(),
                                    blockPlaceContext.getFaceZ()
                                )
                            );
                        }

                        pooledMutable.move(Direction.UP);
                    }
                }

                return InteractionResult.FAIL;
            }
        } else if (blockPlaceContext.getFace() == Direction.DOWN) {
            BlockState blockState3 = blockPlaceContext.getWorld().getBlockState(blockPlaceContext.getPos());
            if (blockState3.getBlock() == Blocks.SCAFFOLDING) {
                return super.place(
                    new BlockPlaceContext(
                        blockPlaceContext.getWorld(),
                        blockPlaceContext.getPlayer(),
                        blockPlaceContext.getItem(),
                        blockPlaceContext.getPos().up(),
                        blockPlaceContext.getFacing().getOpposite(),
                        blockPlaceContext.getFaceX(),
                        blockPlaceContext.getFaceY(),
                        blockPlaceContext.getFaceZ()
                    )
                );
            }
        }

        return super.place(blockPlaceContext);
    }
}

