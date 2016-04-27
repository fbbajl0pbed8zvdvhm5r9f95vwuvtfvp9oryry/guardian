package net.minecraft.block;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class FrostedIceBlock extends IceBlock {
    public static final IntegerProperty AGE = IntegerProperty.of("age", 0, 3);

    public FrostedIceBlock() {
        this.setDefaultState(this.stateDefinition.any().set(AGE, 0));
    }

    @Override
    public int getMetadataFromState(BlockState blockState) {
        return blockState.get(AGE);
    }

    @Override
    public BlockState getStateFromMetadata(int i) {
        return this.defaultState().set(AGE, MathHelper.clamp(i, 0, 3));
    }

    @Override
    public void tick(World world, BlockPos blockPos, BlockState blockState, Random random) {
        if ((random.nextInt(3) == 0 || this.countNeighbors(world, blockPos) < 4)
            && world.getRawBrightness(blockPos) > 11 - blockState.get(AGE) - blockState.getOpacity()) {
            this.melt(world, blockPos, blockState, random, true);
        } else {
            world.scheduleTick(blockPos, this, MathHelper.nextInt(random, 20, 40));
        }
    }

    @Override
    public void neighborChanged(BlockState blockState, World world, BlockPos blockPos, Block block) {
        if (block == this) {
            int i = this.countNeighbors(world, blockPos);
            if (i < 2) {
                this.melt(world, blockPos);
            }
        }
    }

    private int countNeighbors(World world, BlockPos blockPos) {
        int i = 0;

        for (Direction direction : Direction.values()) {
            if (world.getBlockState(blockPos.offset(direction)).getBlock() == this && ++i >= 4) {
                return i;
            }
        }

        return i;
    }

    protected void melt(World world, BlockPos blockPos, BlockState blockState, Random random, boolean bl) {
        int i = blockState.get(AGE);
        if (i < 3) {
            world.setBlockState(blockPos, blockState.set(AGE, i + 1), 2);
            world.scheduleTick(blockPos, this, MathHelper.nextInt(random, 20, 40));
        } else {
            this.melt(world, blockPos);
            if (bl) {
                for (Direction direction : Direction.values()) {
                    BlockPos blockPos2 = blockPos.offset(direction);
                    BlockState blockState2 = world.getBlockState(blockPos2);
                    if (blockState2.getBlock() == this) {
                        this.melt(world, blockPos2, blockState2, random, false);
                    }
                }
            }
        }
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, AGE);
    }

    @Nullable
    @Override
    public ItemStack getPickItem(World world, BlockPos blockPos, BlockState blockState) {
        return null;
    }
}

