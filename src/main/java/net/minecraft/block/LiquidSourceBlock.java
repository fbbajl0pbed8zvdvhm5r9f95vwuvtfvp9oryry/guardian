package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class LiquidSourceBlock extends LiquidBlock {
    protected LiquidSourceBlock(Material material) {
        super(material);
        this.setTicksRandomly(false);
        if (material == Material.LAVA) {
            this.setTicksRandomly(true);
        }
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2) {
        if (!this.checkSpreadCollisions(world, blockPos, blockState)) {
            this.convertToFlowing(world, blockPos, blockState);
        }
    }

    private void convertToFlowing(World world, BlockPos blockPos, BlockState blockState) {
        FlowingLiquidBlock flowingLiquidBlock = getFlowing(this.material);
        world.setBlockState(blockPos, flowingLiquidBlock.defaultState().set(LEVEL, blockState.get(LEVEL)), 2);
        world.scheduleTick(blockPos, flowingLiquidBlock, this.getTickRate(world));
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if (this.material == Material.LAVA) {
            if (world.getGameRules().getBoolean("doFireTick")) {
                int i = random.nextInt(3);
                if (i > 0) {
                    BlockPos blockPos2 = blockPos;

                    for (int j = 0; j < i; j++) {
                        blockPos2 = blockPos2.add(random.nextInt(3) - 1, 1, random.nextInt(3) - 1);
                        if (!world.isLoaded(blockPos2)) {
                            return;
                        }

                        BlockState blockState2 = world.getBlockState(blockPos2);
                        if (blockState2.isAir()) {
                            if (this.hasFlammableNeighbor(world, blockPos2)) {
                                world.setBlockState(blockPos2, Blocks.FIRE.defaultState());
                                return;
                            }
                        } else if (blockState2.getMaterial().blocksMovement()) {
                            return;
                        }
                    }
                } else {
                    for (int k = 0; k < 3; k++) {
                        BlockPos blockPos3 = blockPos.add(random.nextInt(3) - 1, 0, random.nextInt(3) - 1);
                        if (!world.isLoaded(blockPos3)) {
                            return;
                        }

                        if (world.isAir(blockPos3.up()) && this.isFlammable(world, blockPos3)) {
                            world.setBlockState(blockPos3.up(), Blocks.FIRE.defaultState());
                        }
                    }
                }
            }
        }
    }

    protected boolean hasFlammableNeighbor(World world, BlockPos blockPos) {
        for (Direction direction : Direction.values()) {
            if (this.isFlammable(world, blockPos.offset(direction))) {
                return true;
            }
        }

        return false;
    }

    private boolean isFlammable(World world, BlockPos blockPos) {
        return blockPos.getY() >= 0 && blockPos.getY() < 256 && !world.isChunkLoaded(blockPos)
            ? false
            : world.getBlockState(blockPos).getMaterial().isFlammable();
    }
}

