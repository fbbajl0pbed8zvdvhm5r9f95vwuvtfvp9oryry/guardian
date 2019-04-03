package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.Queue;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.fluid.Fluids;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.tag.FluidTags;
import net.minecraft.util.Pair;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class SpongeBlock extends Block {
    protected SpongeBlock(Block.Properties properties) {
        super(properties);
    }

    @Override
    public void onAdded(BlockState blockState, World world, BlockPos blockPos, BlockState blockState2, boolean bl) {
        if (blockState2.getBlock() != blockState.getBlock()) {
            this.getWet(world, blockPos);
        }
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2, boolean bl) {
        this.getWet(world, blockPos);
        super.neighborChanged(blockState, world, blockPos, block, blockPos2, bl);
    }

    protected void getWet(World world, BlockPos blockPos) {
        if (this.removeWater(world, blockPos)) {
            world.setBlockState(blockPos, Blocks.WET_SPONGE.defaultState(), 2);
            world.m_19194712(2001, blockPos, Block.serialize(Blocks.WATER.defaultState()));
        }
    }

    private boolean removeWater(World world, BlockPos blockPos) {
        Queue<Pair<BlockPos, Integer>> queue = Lists.newLinkedList();
        queue.add(new Pair<>(blockPos, 0));
        int i = 0;

        while (!queue.isEmpty()) {
            Pair<BlockPos, Integer> pair = queue.poll();
            BlockPos blockPos2 = pair.getLeft();
            int j = pair.getRight();

            for (Direction direction : Direction.values()) {
                BlockPos blockPos3 = blockPos2.offset(direction);
                BlockState blockState = world.getBlockState(blockPos3);
                FluidState fluidState = world.getFluidState(blockPos3);
                Material material = blockState.getMaterial();
                if (fluidState.is(FluidTags.WATER)) {
                    if (blockState.getBlock() instanceof Bucketable
                        && ((Bucketable)blockState.getBlock()).takeLiquid(world, blockPos3, blockState) != Fluids.EMPTY) {
                        i++;
                        if (j < 6) {
                            queue.add(new Pair<>(blockPos3, j + 1));
                        }
                    } else if (blockState.getBlock() instanceof LiquidBlock) {
                        world.setBlockState(blockPos3, Blocks.AIR.defaultState(), 3);
                        i++;
                        if (j < 6) {
                            queue.add(new Pair<>(blockPos3, j + 1));
                        }
                    } else if (material == Material.WATER_PLANT || material == Material.REPLACEABLE_WATER_PLANT) {
                        BlockEntity blockEntity = blockState.getBlock().hasBlockEntity() ? world.getBlockEntity(blockPos3) : null;
                        dropItems(blockState, world, blockPos3, blockEntity);
                        world.setBlockState(blockPos3, Blocks.AIR.defaultState(), 3);
                        i++;
                        if (j < 6) {
                            queue.add(new Pair<>(blockPos3, j + 1));
                        }
                    }
                }
            }

            if (i > 64) {
                break;
            }
        }

        return i > 0;
    }
}

