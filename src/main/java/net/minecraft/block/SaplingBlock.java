package net.minecraft.block;

import java.util.Random;
import net.minecraft.block.sapling.TreeGenerator;
import net.minecraft.block.shape.VoxelShape;
import net.minecraft.block.shape.VoxelShapes;
import net.minecraft.block.state.BlockState;
import net.minecraft.state.StateDefinition;
import net.minecraft.state.property.IntegerProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;

public class SaplingBlock extends PlantBlock implements Fertilizable {
    public static final IntegerProperty STAGE = net.minecraft.state.property.Properties.STAGE;
    protected static final VoxelShape SHAPE = VoxelShapes.block(0.099999994F, 0.0, 0.099999994F, 0.9F, 0.8F, 0.9F);
    private final TreeGenerator treeGenerator;

    protected SaplingBlock(TreeGenerator treeGenerator, Block.Properties properties) {
        super(properties);
        this.treeGenerator = treeGenerator;
        this.setDefaultState(this.stateDefinition.any().set(STAGE, 0));
    }

    @Override
    public VoxelShape getShape(BlockState blockState, BlockView blockView, BlockPos blockPos) {
        return SHAPE;
    }

    @Override
    public void tick(BlockState blockState, World world, BlockPos blockPos, Random random) {
        super.tick(blockState, world, blockPos, random);
        if (world.getRawBrightness(blockPos.up()) >= 9 && random.nextInt(7) == 0) {
            this.tryGrow(world, blockPos, blockState, random);
        }
    }

    public void tryGrow(WorldAccess worldAccess, BlockPos blockPos, BlockState blockState, Random random) {
        if (blockState.get(STAGE) == 0) {
            worldAccess.setBlockState(blockPos, blockState.next(STAGE), 4);
        } else {
            this.treeGenerator.grow(worldAccess, blockPos, blockState, random);
        }
    }

    @Override
    public boolean canGrow(BlockView blockView, BlockPos blockPos, BlockState blockState, boolean bl) {
        return true;
    }

    @Override
    public boolean canBeFertilized(World world, Random random, BlockPos blockPos, BlockState blockState) {
        return world.random.nextFloat() < 0.45;
    }

    @Override
    public void grow(World world, Random random, BlockPos blockPos, BlockState blockState) {
        this.tryGrow(world, blockPos, blockState, random);
    }

    @Override
    protected void buildStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STAGE);
    }
}

