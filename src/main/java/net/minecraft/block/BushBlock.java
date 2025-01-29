package net.minecraft.block;

import com.mojang.serialization.MapCodec;
import java.util.Optional;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class BushBlock extends PlantBlock implements Fertilizable {
    public static final MapCodec<BushBlock> CODEC = createCodec(BushBlock::new);
    private static final VoxelShape SHAPE = Block.createCuboidShape(16.0, 12.0, 16.0);

    @Override
    public MapCodec<BushBlock> getCodec() {
        return CODEC;
    }

    protected BushBlock(AbstractBlock.Settings settings) {
        super(settings);
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return SHAPE;
    }

    @Override
    public boolean isFertilizable(WorldView world, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public boolean canGrow(World world, Random random, BlockPos pos, BlockState state) {
        return this.getGrowthPos(world, pos, state).isPresent();
    }

    @Override
    public void grow(ServerWorld world, Random random, BlockPos pos, BlockState state) {
        this.getGrowthPos(world, pos, state).ifPresent(posx -> world.setBlockState(posx, this.getDefaultState()));
    }

    private Optional<BlockPos> getGrowthPos(World world, BlockPos pos, BlockState state) {
        for (Direction direction : Direction.Type.HORIZONTAL.getShuffled(world.random)) {
            BlockPos blockPos = pos.offset(direction);
            if (world.isAir(blockPos) && this.getDefaultState().canPlaceAt(world, blockPos)) {
                return Optional.of(blockPos);
            }
        }

        return Optional.empty();
    }
}

