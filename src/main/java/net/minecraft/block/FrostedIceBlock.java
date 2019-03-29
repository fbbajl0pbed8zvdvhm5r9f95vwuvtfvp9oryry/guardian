package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.IntegerProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class FrostedIceBlock extends IceBlock {
    public static final IntegerProperty AGE = net.minecraft.state.property.Properties.AGE_3;

    public FrostedIceBlock(Block.Properties properties) {
        super(properties);
        this.setDefaultState(this.stateDefinition.any().set(AGE, 0));
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        if ((random.nextInt(3) == 0 || this.hasFewerNeighborsThan(world, blockPos, 4))
            && world.getRawBrightness(blockPos) > 11 - blockState.get(AGE) - blockState.getOpacity(world, blockPos)
            && this.melt(blockState, world, blockPos)) {
            try (BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin()) {
                for (Direction direction : Direction.values()) {
                    pooledMutable.set(blockPos).move(direction);
                    BlockState blockState2 = world.getBlockState(pooledMutable);
                    if (blockState2.getBlock() == this && !this.melt(blockState2, world, pooledMutable)) {
                        world.getBlockTicks().scheduleTick(pooledMutable, this, MathHelper.nextInt(random, 20, 40));
                    }
                }
            }
        } else {
            world.getBlockTicks().scheduleTick(blockPos, this, MathHelper.nextInt(random, 20, 40));
        }
    }

    private boolean melt(BlockState blockState, World world, BlockPos blockPos) {
        int i = blockState.get(AGE);
        if (i < 3) {
            world.setBlockState(blockPos, blockState.set(AGE, i + 1), 2);
            return false;
        } else {
            this.melt(blockState, world, blockPos);
            return true;
        }
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block, BlockPos blockPos2, boolean bl) {
        if (block == this && this.hasFewerNeighborsThan(world, blockPos, 2)) {
            this.melt(blockState, world, blockPos);
        }

        super.neighborChanged(blockState, world, blockPos, block, blockPos2, bl);
    }

    private boolean hasFewerNeighborsThan(BlockView blockView, BlockPos blockPos, int i) {
        int j = 0;

        try (BlockPos.PooledMutable pooledMutable = BlockPos.PooledMutable.origin()) {
            for (Direction direction : Direction.values()) {
                pooledMutable.set(blockPos).move(direction);
                if (blockView.getBlockState(pooledMutable).getBlock() == this && ++j >= i) {
                    return false;
                }
            }
        }

        return true;
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public ItemStack getPickItem(BlockView blockView, BlockPos blockPos, BlockState blockState) {
        return ItemStack.EMPTY;
    }
}

